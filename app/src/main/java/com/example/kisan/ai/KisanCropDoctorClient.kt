package com.example.kisan.ai

import android.util.Log
import com.example.kisan.data.CropDiagnosisRecord
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

object KisanCropDoctorClient {
    private const val TAG = "KisanCropDoctorClient"
    private const val PRIMARY_MODEL = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val TRANSIENT_HTTP = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP = Regex("\\b(?:400|401|403)\\b")

    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "possibleIssueEn" to Schema.string(description = "Always frame as 'Possible ...' never confirmed"),
            "possibleIssueSd" to Schema.string(description = "Simple Sindhi name framed as ممکنه ..."),
            "confidenceLabel" to Schema.string(description = "e.g. Low / Moderate Preliminary Visual Assessment"),
            "symptomsEn" to Schema.string(),
            "causesEn" to Schema.string(),
            "preventionSd" to Schema.string(),
            "treatmentSd" to Schema.string(),
            "treatmentEn" to Schema.string(),
            "whenToVisitLabSd" to Schema.string(),
            "whenToVisitLabEn" to Schema.string()
        )
    )

    private fun createModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            systemInstruction = content {
                text(
                    "You are Smart Sindh's AI Crop Doctor assistant for farmers in Sindh, Pakistan. " +
                        "NEVER claim a diagnosis is 100% confirmed — ALWAYS present findings as a POSSIBLE issue requiring field verification. " +
                        "Give safe, low-cost, integrated pest management (cultural/organic first, safe registered chemicals only as last resort with protective gear warning). " +
                        "Write clear, simple, farmer-friendly Sindhi (UTF-8 RTL) alongside English. " +
                        "If the photo is blurry or non-crop, explicitly say so and advise retaking a clear daylight close-up or consulting the nearest Agriculture Extension office / lab. " +
                        "Respond strictly in JSON matching the schema."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = diagnosisSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryModel: GenerativeModel by lazy { createModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackModel: GenerativeModel by lazy { createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val m = e.message.orEmpty().lowercase()
            if ("app check" in m || NON_TRANSIENT_HTTP.containsMatchIn(m)) return false
            return TRANSIENT_HTTP.containsMatchIn(m) || "overload" in m || "unavailable" in m || "quota" in m
        }
        return false
    }

    suspend fun analyzeCrop(
        cropType: String,
        symptoms: String,
        imageBytes: ByteArray?,
        imageMime: String = "image/jpeg"
    ): Result<CropDiagnosisRecord> = withContext(Dispatchers.IO) {
        if (imageBytes == null && symptoms.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Attach a crop photo or describe the visible symptoms."))
        }
        try {
            val payload = content {
                text(
                    """
                    Crop Type: $cropType
                    Farmer-described symptoms: ${symptoms.ifBlank { "No text description provided — examine photo carefully." }}
                    Provide possible disease/pest/nutrient deficiency guidance in simple Sindhi & English.
                    """.trimIndent()
                )
                if (imageBytes != null) {
                    inlineData(imageBytes, imageMime)
                }
            }

            val rawJson = try {
                withTimeout(PRIMARY_TIMEOUT_MS) {
                    val acc = StringBuilder()
                    primaryModel.generateContentStream(payload).collect { c ->
                        c.text?.let(acc::append)
                    }
                    acc.toString().trim()
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    val acc = StringBuilder()
                    fallbackModel.generateContentStream(payload).collect { c -> c.text?.let(acc::append) }
                    acc.toString().trim()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransient(e)) throw e
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    val acc = StringBuilder()
                    fallbackModel.generateContentStream(payload).collect { c -> c.text?.let(acc::append) }
                    acc.toString().trim()
                }
            }

            val o = JSONObject(rawJson)
            Result.success(
                CropDiagnosisRecord(
                    id = "diag_${System.currentTimeMillis()}",
                    cropType = cropType,
                    symptomsInput = symptoms,
                    possibleIssueEn = o.optString("possibleIssueEn", "Possible crop stress (verify in field)"),
                    possibleIssueSd = o.optString("possibleIssueSd", "ممڪنه فصل جو مسئلو (ٻني ۾ تصديق ڪريو)"),
                    confidenceLabel = o.optString("confidenceLabel", "Preliminary AI Assessment (Not Confirmed)"),
                    symptomsEn = o.optString("symptomsEn"),
                    causesEn = o.optString("causesEn"),
                    preventionSd = o.optString("preventionSd"),
                    treatmentSd = o.optString("treatmentSd"),
                    treatmentEn = o.optString("treatmentEn"),
                    whenToVisitLabSd = o.optString("whenToVisitLabSd"),
                    whenToVisitLabEn = o.optString("whenToVisitLabEn"),
                    createdAt = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "analyzeCrop failed", e)
            val msg = e.message.orEmpty()
            val readable = if ("app check" in msg.lowercase() || "403" in msg) {
                "Firebase AI / App Check rejected the request. Please check internet connection and retry."
            } else {
                e.localizedMessage ?: "Crop analysis failed. Please try again."
            }
            Result.failure(IllegalStateException(readable, e))
        }
    }
}
