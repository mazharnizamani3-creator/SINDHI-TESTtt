package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

sealed class CropScanException(message: String) : Exception(message) {
    class MissingConfiguration(message: String) : CropScanException(message)
    class ImageLoadError(message: String) : CropScanException(message)
    class NetworkError(message: String) : CropScanException(message)
    class ApiError(val code: Int, message: String) : CropScanException(message)
}

/**
 * Real multimodal Gemini Vision crop disease scanner.
 * Routes through the user's configured Gemini API key (via Settings) until
 * Firebase AI Logic terms are enabled on the project.
 */
class CropDiseaseScannerClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    }

    suspend fun loadCompressedJpegBase64(context: Context, uri: Uri): Pair<Bitmap, String> =
        withContext(Dispatchers.IO) {
            val rawStream = context.contentResolver.openInputStream(uri)
                ?: throw CropScanException.ImageLoadError("Unable to open selected image.")
            val original = rawStream.use { BitmapFactory.decodeStream(it) }
                ?: throw CropScanException.ImageLoadError("Selected file is not a valid image.")
            val maxDim = 960
            val scale = minOf(
                maxDim.toFloat() / original.width.coerceAtLeast(1),
                maxDim.toFloat() / original.height.coerceAtLeast(1),
                1f
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else original
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            scaled to encoded
        }

    suspend fun scanCropImage(
        apiKey: String,
        jpegBase64: String,
        cropHintEn: String,
        language: AppLanguage
    ): DiseaseScanReport {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            throw CropScanException.MissingConfiguration(
                if (language == AppLanguage.SINDHI) {
                    "AI فصل اسڪينر استعمال ڪرڻ لاءِ پهرين سيٽنگز ۾ پنهنجي Gemini API Key شامل ڪريو (يا Firebase Console ۾ AI Logic جون شرطون قبول ڪريو)."
                } else {
                    "Please add your Gemini API Key in Settings to run live AI Vision scans (or enable AI Logic terms in Firebase Console)."
                }
            )
        }

        val prompt = """
            You are an expert Sindh (Pakistan) agricultural plant pathologist helping farmers diagnose crop diseases, pests, and nutrient deficiencies.
            Crop context (if provided): ${cropHintEn.ifBlank { "Auto-detect crop" }}.
            Analyze the attached crop/leaf/insect photo carefully and respond strictly with valid JSON (no markdown fences) matching this exact schema:
            {
              "cropNameEn": "Detected crop name in English",
              "cropNameSd": "Detected crop name in easy Sindhi script",
              "diseaseNameEn": "Primary disease/pest/deficiency name in English (or Healthy Plant)",
              "diseaseNameSd": "Primary disease/pest name in simple natural Sindhi script",
              "confidenceLabel": "High / Medium / Low",
              "similarDiseases": ["Similar condition 1 (English + short Sindhi)", "Similar condition 2", "Similar condition 3"],
              "identificationDetailsEn": "Clear observable symptoms on leaf/stem/fruit/insect",
              "identificationDetailsSd": "آسان سنڌي ۾ سڃاڻپ جون نشانيون",
              "impactLossEn": "Expected crop damage and estimated yield loss %",
              "impactLossSd": "فصل تي اثر ۽ پيداوار جو اندازي مطابق نقصان",
              "mainCauseEn": "Primary fungal/bacterial/viral/insect/environmental cause",
              "mainCauseSd": "بيماري يا جيت جو بنيادي سبب",
              "treatmentPesticidesEn": "Recommended pesticide/fungicide active ingredient and safe dosage guidance",
              "treatmentPesticidesSd": "مناسب دوائون ۽ محفوظ اسپري جو مقدار (زرعي ماهر جي صلاح سان)",
              "organicPreventionEn": "Practical chemical-free / organic prevention steps",
              "organicPreventionSd": "بنا دوائي جي فصل کي بچائڻ جا قدرتي طريقا"
            }
        """.trimIndent()

        val parts = JSONArray().apply {
            put(JSONObject().put("text", prompt))
            put(
                JSONObject().put(
                    "inline_data",
                    JSONObject()
                        .put("mime_type", "image/jpeg")
                        .put("data", jpegBase64)
                )
            )
        }

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts)))
            put(
                "generationConfig",
                JSONObject()
                    .put("responseMimeType", "application/json")
                    .put("temperature", 0.25)
                    .put("maxOutputTokens", 2048)
            )
        }.toString()

        val rawText = try {
            withTimeout(25_000L) { executeRequest(PRIMARY_MODEL, cleanKey, bodyJson) }
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            withTimeout(35_000L) { executeRequest(FALLBACK_MODEL, cleanKey, bodyJson) }
        } catch (e: CropScanException.ApiError) {
            if (e.code == 429 || e.code == 503 || e.code == 504 || e.code == 404) {
                withTimeout(35_000L) { executeRequest(FALLBACK_MODEL, cleanKey, bodyJson) }
            } else {
                throw e
            }
        }

        val cleanJson = rawText.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val obj = JSONObject(cleanJson)
        val simArray = obj.optJSONArray("similarDiseases") ?: JSONArray()
        val similars = (0 until simArray.length()).mapNotNull { simArray.optString(it).takeIf { s -> s.isNotBlank() } }

        return DiseaseScanReport(
            cropNameEn = obj.optString("cropNameEn", cropHintEn),
            cropNameSd = obj.optString("cropNameSd", ""),
            diseaseNameEn = obj.optString("diseaseNameEn", "Unknown Condition"),
            diseaseNameSd = obj.optString("diseaseNameSd", "اڻڄاتل بيماري"),
            confidenceLabel = obj.optString("confidenceLabel", "Medium"),
            similarDiseases = similars,
            identificationDetailsEn = obj.optString("identificationDetailsEn", ""),
            identificationDetailsSd = obj.optString("identificationDetailsSd", ""),
            impactLossEn = obj.optString("impactLossEn", ""),
            impactLossSd = obj.optString("impactLossSd", ""),
            mainCauseEn = obj.optString("mainCauseEn", ""),
            mainCauseSd = obj.optString("mainCauseSd", ""),
            treatmentPesticidesEn = obj.optString("treatmentPesticidesEn", ""),
            treatmentPesticidesSd = obj.optString("treatmentPesticidesSd", ""),
            organicPreventionEn = obj.optString("organicPreventionEn", ""),
            organicPreventionSd = obj.optString("organicPreventionSd", "")
        )
    }

    private suspend fun executeRequest(model: String, apiKey: String, bodyJson: String): String =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$BASE_URL/$model:generateContent")
                .header("x-goog-api-key", apiKey)
                .post(bodyJson.toRequestBody(jsonMediaType))
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val errMsg = try {
                            JSONObject(raw).optJSONObject("error")?.optString("message").orEmpty()
                        } catch (_: Exception) {
                            ""
                        }.ifBlank { "HTTP ${response.code}" }
                        throw CropScanException.ApiError(response.code, errMsg)
                    }
                    val root = JSONObject(raw)
                    val candidates = root.optJSONArray("candidates") ?: JSONArray()
                    if (candidates.length() == 0) throw CropScanException.ApiError(500, "Empty AI response")
                    val textParts = candidates.getJSONObject(0)
                        .optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?: JSONArray()
                    val sb = StringBuilder()
                    for (i in 0 until textParts.length()) {
                        sb.append(textParts.getJSONObject(i).optString("text", ""))
                    }
                    sb.toString()
                }
            } catch (e: CropScanException) {
                throw e
            } catch (e: Exception) {
                throw CropScanException.NetworkError(e.localizedMessage ?: "Network error while scanning crop photo.")
            }
        }
}
