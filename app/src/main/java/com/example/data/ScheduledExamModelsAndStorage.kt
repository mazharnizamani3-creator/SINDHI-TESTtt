package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class ScheduledExamSubmission(
    @DocumentId val id: String = "",
    val mockTestId: String = "default_scheduled_mock",
    val mockTitle: String = "Smart Sindh Scheduled Mock Test",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val submittedAtEpochMs: Long = 0L,
    val resultAnnouncementLabel: String = "",
    val status: String = "pending", // "pending" | "published"
    val resultPublishedAtEpochMs: Long = 0L,
    val percentage: Int = 0,
    val performanceRemark: String = "",
    val rankPosition: Int = 0,
    val positionLabel: String = "",
    val certificateId: String = ""
)

object ScheduledExamLocalStorage {
    private const val PREFS_NAME = "smart_sindh_exam_submissions_prefs"
    private const val KEY_SUBMISSIONS_JSON = "submissions_json"
    private const val KEY_POPUP_DISMISSED_FOR = "popup_dismissed_for_key"

    fun saveSubmission(context: Context, submission: ScheduledExamSubmission): List<ScheduledExamSubmission> {
        return try {
            val current = loadAll(context).toMutableList()
            val idx = current.indexOfFirst { it.id == submission.id }
            if (idx >= 0) current[idx] = submission else current.add(0, submission)
            persist(context, current)
            current.sortedByDescending { it.submittedAtEpochMs }
        } catch (e: Exception) {
            Log.w("ScheduledExamStorage", "Failed saving submission: ${e.message}")
            loadAll(context)
        }
    }

    fun loadAll(context: Context): List<ScheduledExamSubmission> {
        return try {
            val raw = context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_SUBMISSIONS_JSON, "")
                .orEmpty()
            if (raw.isBlank()) return emptyList()
            val arr = JSONArray(raw)
            val list = mutableListOf<ScheduledExamSubmission>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val answersObj = obj.optJSONObject("selectedAnswers")
                val answersMap = mutableMapOf<String, Int>()
                if (answersObj != null) {
                    val keys = answersObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        answersMap[k] = answersObj.optInt(k, -1)
                    }
                }
                list.add(
                    ScheduledExamSubmission(
                        id = obj.optString("id"),
                        mockTestId = obj.optString("mockTestId", "default_scheduled_mock"),
                        mockTitle = obj.optString("mockTitle", "Smart Sindh Scheduled Mock Test"),
                        userId = obj.optString("userId"),
                        fullName = obj.optString("fullName"),
                        email = obj.optString("email"),
                        phone = obj.optString("phone"),
                        selectedAnswers = answersMap,
                        score = obj.optInt("score", 0),
                        totalQuestions = obj.optInt("totalQuestions", 0),
                        submittedAtEpochMs = obj.optLong("submittedAtEpochMs", 0L),
                        resultAnnouncementLabel = obj.optString("resultAnnouncementLabel"),
                        status = obj.optString("status", "pending").ifBlank { "pending" },
                        resultPublishedAtEpochMs = obj.optLong("resultPublishedAtEpochMs", 0L),
                        percentage = obj.optInt("percentage", 0),
                        performanceRemark = obj.optString("performanceRemark", ""),
                        rankPosition = obj.optInt("rankPosition", 0),
                        positionLabel = obj.optString("positionLabel", ""),
                        certificateId = obj.optString("certificateId", "")
                    )
                )
            }
            list.sortedByDescending { it.submittedAtEpochMs }
        } catch (e: Exception) {
            Log.w("ScheduledExamStorage", "Failed loading submissions: ${e.message}")
            emptyList()
        }
    }

    fun loadForUser(context: Context, userId: String, email: String): List<ScheduledExamSubmission> {
        val normUid = userId.trim()
        val normEmail = email.trim().lowercase()
        return loadAll(context).filter { item ->
            (normUid.isNotBlank() && item.userId == normUid) ||
                (normEmail.isNotBlank() && item.email.trim().lowercase() == normEmail)
        }
    }

    fun mergeRemote(context: Context, remote: List<ScheduledExamSubmission>): List<ScheduledExamSubmission> {
        val local = loadAll(context)
        val mergedMap = linkedMapOf<String, ScheduledExamSubmission>()
        remote.forEach { if (it.id.isNotBlank()) mergedMap[it.id] = it }
        local.forEach { item ->
            val existing = mergedMap[item.id]
            if (existing == null) {
                mergedMap[item.id] = item
            } else {
                val localPublishedNewer = item.status == "published" && existing.status != "published"
                val localHasMoreCertData =
                    existing.certificateId.isBlank() && item.certificateId.isNotBlank() &&
                        existing.status == item.status
                val localHasMoreRankData =
                    existing.rankPosition <= 0 && item.rankPosition > 0 &&
                        existing.status == item.status
                if (localPublishedNewer || localHasMoreCertData || localHasMoreRankData) {
                    mergedMap[item.id] = item
                }
            }
        }
        val sorted = CertificateRankingHelper.enrichWithRankings(mergedMap.values.toList())
            .sortedByDescending { it.submittedAtEpochMs }
        persist(context, sorted)
        return sorted
    }

    fun publishAllLocally(context: Context, mockTestId: String? = null): List<ScheduledExamSubmission> {
        val now = System.currentTimeMillis()
        val updatedRaw = loadAll(context).map { item ->
            val matches = mockTestId.isNullOrBlank() || item.mockTestId == mockTestId
            if (matches && item.status != "published") {
                item.copy(status = "published", resultPublishedAtEpochMs = now)
            } else {
                item
            }
        }
        val updated = CertificateRankingHelper.enrichWithRankings(updatedRaw)
        persist(context, updated)
        return updated
    }

    fun getLastDismissedAnnouncementKey(context: Context): String {
        return try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_POPUP_DISMISSED_FOR, "")
                .orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    fun setLastDismissedAnnouncementKey(context: Context, key: String) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_POPUP_DISMISSED_FOR, key)
                .apply()
        } catch (_: Exception) {
        }
    }

    private fun persist(context: Context, list: List<ScheduledExamSubmission>) {
        try {
            val arr = JSONArray()
            list.forEach { item ->
                val ansJson = JSONObject()
                item.selectedAnswers.forEach { (k, v) -> ansJson.put(k, v) }
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("mockTestId", item.mockTestId)
                        put("mockTitle", item.mockTitle)
                        put("userId", item.userId)
                        put("fullName", item.fullName)
                        put("email", item.email)
                        put("phone", item.phone)
                        put("selectedAnswers", ansJson)
                        put("score", item.score)
                        put("totalQuestions", item.totalQuestions)
                        put("submittedAtEpochMs", item.submittedAtEpochMs)
                        put("resultAnnouncementLabel", item.resultAnnouncementLabel)
                        put("status", item.status)
                        put("resultPublishedAtEpochMs", item.resultPublishedAtEpochMs)
                        put("percentage", item.percentage)
                        put("performanceRemark", item.performanceRemark)
                        put("rankPosition", item.rankPosition)
                        put("positionLabel", item.positionLabel)
                        put("certificateId", item.certificateId)
                    }
                )
            }
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SUBMISSIONS_JSON, arr.toString())
                .apply()
        } catch (e: Exception) {
            Log.w("ScheduledExamStorage", "Failed persisting submissions: ${e.message}")
        }
    }
}

object CsvExportHelper {
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    /** RFC 4180 quoting plus spreadsheet formula-injection neutralization. */
    fun escapeCell(raw: String): String {
        val cleaned = raw.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ').trim()
        val safe = if (cleaned.isNotEmpty() && cleaned[0] in listOf('=', '+', '-', '@', '\t', '\r')) {
            "'$cleaned"
        } else {
            cleaned
        }
        return "\"${safe.replace("\"", "\"\"")}\""
    }

    fun formatTimestamp(epochMs: Long): String {
        if (epochMs <= 0L) return "N/A"
        return try {
            dateFormatter.format(Date(epochMs))
        } catch (_: Exception) {
            "N/A"
        }
    }

    fun buildUsersCsv(users: List<RegisteredUserRecord>): String {
        return buildString {
            appendLine("Full Name,Email,Phone Number,Joined Date,Role")
            users.forEach { user ->
                append(escapeCell(user.fullName)).append(',')
                append(escapeCell(user.email)).append(',')
                append(escapeCell(user.phone)).append(',')
                append(escapeCell(formatTimestamp(user.signupDateMillis))).append(',')
                appendLine(escapeCell(user.role))
            }
        }
    }

    fun buildResultsCsv(submissions: List<ScheduledExamSubmission>): String {
        val enriched = CertificateRankingHelper.enrichWithRankings(submissions)
        return buildString {
            appendLine("Candidate Name,Email,Phone Number,Mock Test,Score,Total Questions,Percentage,Position,Certificate ID,Remark,Status,Submitted At")
            enriched.forEach { sub ->
                val pct = if (sub.percentage > 0 || sub.score == 0) {
                    sub.percentage
                } else {
                    PerformanceFeedbackHelper.calculatePercentage(sub.score, sub.totalQuestions)
                }
                val remark = sub.performanceRemark.ifBlank {
                    PerformanceFeedbackHelper.getRemark(pct)
                }
                append(escapeCell(sub.fullName)).append(',')
                append(escapeCell(sub.email)).append(',')
                append(escapeCell(sub.phone)).append(',')
                append(escapeCell(sub.mockTitle)).append(',')
                append(escapeCell(sub.score.toString())).append(',')
                append(escapeCell(sub.totalQuestions.toString())).append(',')
                append(escapeCell("$pct%")).append(',')
                append(escapeCell(sub.positionLabel)).append(',')
                append(escapeCell(sub.certificateId)).append(',')
                append(escapeCell(remark)).append(',')
                append(escapeCell(sub.status)).append(',')
                appendLine(escapeCell(formatTimestamp(sub.submittedAtEpochMs)))
            }
        }
    }

    fun writeCsvToUri(context: Context, uri: Uri, csvContent: String): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                // Write UTF-8 BOM so Excel displays Sindhi/Urdu names correctly.
                out.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                    writer.write(csvContent)
                    writer.flush()
                }
            } != null
        } catch (e: Exception) {
            Log.w("CsvExportHelper", "CSV write failed: ${e.message}")
            false
        }
    }

    fun shareCsvTextFallback(context: Context, title: String, csvContent: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, csvContent)
            }
            context.startActivity(Intent.createChooser(intent, title))
        } catch (_: Exception) {
        }
    }
}

data class ResultEmailConfig(
    val provider: String = "EMAILJS", // "EMAILJS" | "RESEND"
    val emailJsServiceId: String = "",
    val emailJsTemplateId: String = "",
    val emailJsPublicKey: String = "",
    val resendApiKey: String = "",
    val resendFromEmail: String = ""
) {
    fun isConfigured(): Boolean = when (provider.uppercase()) {
        "RESEND" -> resendApiKey.isNotBlank() && resendFromEmail.isNotBlank()
        else -> emailJsServiceId.isNotBlank() && emailJsTemplateId.isNotBlank() && emailJsPublicKey.isNotBlank()
    }
}

/**
 * Optional EmailJS / Resend integration configured solely inside the Admin Panel.
 * Zero hardcoded credentials — keys live only in Admin device SharedPreferences.
 */
object ResultEmailSender {
    private const val PREFS_NAME = "smart_sindh_admin_email_hook_prefs"

    fun saveConfig(context: Context, config: ResultEmailConfig) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("provider", config.provider)
                .putString("emailjs_service_id", config.emailJsServiceId.trim())
                .putString("emailjs_template_id", config.emailJsTemplateId.trim())
                .putString("emailjs_public_key", config.emailJsPublicKey.trim())
                .putString("resend_api_key", config.resendApiKey.trim())
                .putString("resend_from_email", config.resendFromEmail.trim())
                .apply()
        } catch (_: Exception) {
        }
    }

    fun loadConfig(context: Context): ResultEmailConfig {
        return try {
            val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ResultEmailConfig(
                provider = p.getString("provider", "EMAILJS").orEmpty().ifBlank { "EMAILJS" },
                emailJsServiceId = p.getString("emailjs_service_id", "").orEmpty(),
                emailJsTemplateId = p.getString("emailjs_template_id", "").orEmpty(),
                emailJsPublicKey = p.getString("emailjs_public_key", "").orEmpty(),
                resendApiKey = p.getString("resend_api_key", "").orEmpty(),
                resendFromEmail = p.getString("resend_from_email", "").orEmpty()
            )
        } catch (_: Exception) {
            ResultEmailConfig()
        }
    }

    data class BulkEmailResult(
        val sent: Int,
        val failed: Int,
        val total: Int,
        val summary: String,
        val lastError: String = ""
    )

    suspend fun sendBatchResults(
        context: Context,
        submissions: List<ScheduledExamSubmission>,
        certificateConfig: CertificateConfigDoc = CertificateConfigDoc(),
        delayMs: Long = 250L,
        onProgress: (sent: Int, failed: Int, current: Int, total: Int) -> Unit = { _, _, _, _ -> }
    ): BulkEmailResult = withContext(Dispatchers.IO) {
        val config = loadConfig(context)
        if (!config.isConfigured()) {
            return@withContext BulkEmailResult(
                sent = 0,
                failed = 0,
                total = 0,
                summary = "Email service not configured yet. Add EmailJS or Resend keys first."
            )
        }
        val ranked = CertificateRankingHelper.enrichWithRankings(submissions)
        val targets = ranked.filter { it.email.contains("@") }
        if (targets.isEmpty()) {
            return@withContext BulkEmailResult(
                sent = 0,
                failed = 0,
                total = 0,
                summary = "No candidates with valid email addresses found."
            )
        }
        var sentCount = 0
        var failedCount = 0
        var lastError = ""
        targets.forEachIndexed { index, sub ->
            try {
                val ok = if (config.provider.equals("RESEND", ignoreCase = true)) {
                    sendViaResend(config, sub, certificateConfig)
                } else {
                    sendViaEmailJs(config, sub, certificateConfig)
                }
                if (ok) {
                    sentCount++
                } else {
                    failedCount++
                    lastError = "Server rejected email for ${sub.email}"
                }
            } catch (e: Exception) {
                failedCount++
                lastError = e.localizedMessage ?: "Network error"
            }
            val current = index + 1
            withContext(Dispatchers.Main) {
                onProgress(sentCount, failedCount, current, targets.size)
            }
            if (index < targets.lastIndex && delayMs > 0L) {
                delay(delayMs)
            }
        }
        val summary = if (failedCount == 0) {
            "Result emails sent to $sentCount/${targets.size} candidate(s)."
        } else {
            "Sent $sentCount, failed $failedCount (of ${targets.size}). ${lastError.take(80)}"
        }
        BulkEmailResult(
            sent = sentCount,
            failed = failedCount,
            total = targets.size,
            summary = summary,
            lastError = lastError
        )
    }

    private fun sendViaEmailJs(
        config: ResultEmailConfig,
        sub: ScheduledExamSubmission,
        certificateConfig: CertificateConfigDoc
    ): Boolean {
        val pct = PerformanceFeedbackHelper.calculatePercentage(sub.score, sub.totalQuestions)
        val remark = sub.performanceRemark.ifBlank { PerformanceFeedbackHelper.getRemark(pct) }
        val isWinner = sub.rankPosition in 1..3 && sub.certificateId.isNotBlank()
        val positionText = if (sub.rankPosition in 1..3) sub.positionLabel else ""
        val certUrl = if (certificateConfig.sendCertificateLinksInEmail && isWinner) {
            CertificateRankingHelper.buildCertificateUrl(sub.certificateId, certificateConfig)
        } else {
            ""
        }
        val conn = (URL("https://api.emailjs.com/api/v1.0/email/send").openConnection() as HttpURLConnection)
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            val body = JSONObject().apply {
                put("service_id", config.emailJsServiceId)
                put("template_id", config.emailJsTemplateId)
                put("user_id", config.emailJsPublicKey)
                put(
                    "template_params",
                    JSONObject().apply {
                        put("to_email", sub.email)
                        put("to_name", sub.fullName.ifBlank { "Candidate" })
                        put("test_title", sub.mockTitle)
                        put("score", sub.score.toString())
                        put("total", sub.totalQuestions.toString())
                        put("percentage", "$pct%")
                        put("performance_remark", remark)
                        put("position", positionText)
                        put("certificate_url", certUrl)
                        put("status", sub.status)
                    }
                )
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body.toString()) }
            conn.responseCode in 200..299
        } finally {
            conn.disconnect()
        }
    }

    private fun sendViaResend(
        config: ResultEmailConfig,
        sub: ScheduledExamSubmission,
        certificateConfig: CertificateConfigDoc
    ): Boolean {
        val pct = PerformanceFeedbackHelper.calculatePercentage(sub.score, sub.totalQuestions)
        val remark = sub.performanceRemark.ifBlank { PerformanceFeedbackHelper.getRemark(pct) }
        val isWinner = sub.rankPosition in 1..3 && sub.certificateId.isNotBlank()
        val certUrl = if (certificateConfig.sendCertificateLinksInEmail && isWinner) {
            CertificateRankingHelper.buildCertificateUrl(sub.certificateId, certificateConfig)
        } else {
            ""
        }
        val conn = (URL("https://api.resend.com/emails").openConnection() as HttpURLConnection)
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.doOutput = true
            conn.setRequestProperty("Authorization", "Bearer ${config.resendApiKey}")
            conn.setRequestProperty("Content-Type", "application/json")
            val textBody = buildString {
                appendLine("Assalam-o-Alaikum ${sub.fullName.ifBlank { "Candidate" }},")
                appendLine()
                appendLine("Your Smart Sindh Scheduled Mock Test result has been announced!")
                appendLine("Test: ${sub.mockTitle}")
                appendLine("Score: ${sub.score} / ${sub.totalQuestions} ($pct%)")
                if (sub.rankPosition in 1..3 && sub.positionLabel.isNotBlank()) {
                    appendLine("Position: ${sub.positionLabel}")
                }
                appendLine()
                appendLine("Feedback: $remark")
                if (certUrl.isNotBlank()) {
                    appendLine()
                    appendLine("Winner Certificate: $certUrl")
                }
                appendLine()
                append("Best wishes,\nSmart Sindh Team")
            }
            val body = JSONObject().apply {
                put("from", config.resendFromEmail)
                put("to", JSONArray().put(sub.email))
                put("subject", "Smart Sindh Result: ${sub.mockTitle}")
                put("text", textBody)
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body.toString()) }
            conn.responseCode in 200..299
        } finally {
            conn.disconnect()
        }
    }
}
