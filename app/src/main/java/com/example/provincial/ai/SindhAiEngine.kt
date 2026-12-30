package com.example.provincial.ai

import com.example.provincial.data.ProvincialLang
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

/**
 * Unified Firebase AI Logic engine powering Sindh AI, Career Tools, Study Tools,
 * Health/Veterinary Info Assistants, and Business Generators (zero hardcoded API keys).
 */
object SindhAiEngine {
    private const val PRIMARY_MODEL = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    private const val PRIMARY_TIMEOUT_MS = 28_000L
    private const val FALLBACK_TIMEOUT_MS = 38_000L

    private val TRANSIENT_HTTP = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP = Regex("\\b(?:400|401|403)\\b")

    private fun buildModel(modelName: String, level: ThinkingLevel, systemText: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemText) },
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val m = e.message.orEmpty().lowercase()
            if ("app check" in m || NON_TRANSIENT_HTTP.containsMatchIn(m)) return false
            return TRANSIENT_HTTP.containsMatchIn(m) || "overload" in m || "unavailable" in m || "quota" in m
        }
        return false
    }

    suspend fun generate(
        domain: String,
        prompt: String,
        language: ProvincialLang,
        district: String = "Hyderabad"
    ): Result<String> = withContext(Dispatchers.IO) {
        if (prompt.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter your request first."))
        }
        val langInstruction = when (language) {
            ProvincialLang.EN -> "Respond in clear, simple English."
            ProvincialLang.SD -> "Respond in clear, natural Sindhi (سنڌي UTF-8 script, RTL-friendly). Keep headings simple."
            ProvincialLang.UR -> "Respond in clear, polite Urdu (اردو UTF-8 script, RTL-friendly)."
        }
        val safetyGuard = when (domain) {
            "Health" -> "Include a clear medical disclaimer reminding the user this is educational info only — NOT a medical diagnosis or prescription — and to consult a qualified doctor or Civil Hospital for emergencies."
            "Livestock" -> "Include a clear veterinary disclaimer reminding the farmer to verify exact dosages and vaccines with a qualified Veterinary Doctor or Sindh Livestock Department."
            "Legal" -> "Include a legal disclaimer: educational information only, not formal legal advice."
            "Agriculture" -> "Include an advisory note: preliminary AI guidance; confirm severe issues with an Agriculture Extension Lab."
            else -> "Never fabricate live government job announcements, official dates, fees, or mandi prices. If asked for live updates, advise checking official portals."
        }
        val systemPrompt = "You are Sindh AI, the helpful, trustworthy multilingual assistant of Smart Sindh for citizens in $district, Sindh, Pakistan. Domain: $domain. $langInstruction $safetyGuard Format clearly with clean headings and bullet points."

        val primary = buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
        val fallback = buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)

        suspend fun runStream(model: GenerativeModel): String {
            val acc = StringBuilder()
            model.generateContentStream(content { text(prompt) }).collect { chunk ->
                chunk.text?.let(acc::append)
            }
            return acc.toString().trim()
        }

        try {
            val output = try {
                withTimeout(PRIMARY_TIMEOUT_MS) { runStream(primary) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                withTimeout(FALLBACK_TIMEOUT_MS) { runStream(fallback) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransient(e)) throw e
                withTimeout(FALLBACK_TIMEOUT_MS) { runStream(fallback) }
            }
            if (output.isBlank()) {
                Result.failure(IllegalStateException("AI returned an empty reply. Please retry."))
            } else {
                Result.success(output)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            val friendly = if ("app check" in msg.lowercase() || "403" in msg) {
                "Firebase AI / App Check unavailable right now. Please verify your internet connection and retry."
            } else {
                e.localizedMessage ?: "Unable to connect to Sindh AI. Please retry."
            }
            Result.failure(IllegalStateException(friendly, e))
        }
    }
}
