package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PerformanceFeedbackHelper {

    const val DEFAULT_BELOW_40 = "Don't give up! Every expert starts somewhere. Review your weak topics, practice daily quizzes, and you'll definitely bounce back stronger."
    const val DEFAULT_40_TO_49 = "You're getting close! With a little more consistent revision and practice, you can easily push your score higher."
    const val DEFAULT_50_TO_59 = "Average / Fair Result — Good effort! You have a solid base, now focus on your weak areas and keep improving."
    const val DEFAULT_60_TO_69 = "Good Job! You're on the right track. A bit more focused practice will take you to the top tier."
    const val DEFAULT_70_TO_79 = "Very Good! Strong performance. Keep up the consistency and aim for 80%+ next time."
    const val DEFAULT_80_TO_89 = "Excellent! Outstanding effort and preparation. You're very close to perfection!"
    const val DEFAULT_90_PLUS = "Exceptional / Top Performer! Brilliant work—keep shining and inspire others!"

    @Volatile
    private var dynamicRemarks: DynamicRemarksConfigDoc? = null

    fun applyDynamicRemarks(cfg: DynamicRemarksConfigDoc?) {
        dynamicRemarks = cfg
    }

    fun calculatePercentage(score: Int, totalQuestions: Int): Int {
        if (totalQuestions <= 0) return 0
        return ((score.coerceAtLeast(0).toDouble() / totalQuestions.toDouble()) * 100.0)
            .toInt()
            .coerceIn(0, 100)
    }

    fun getRemark(percentage: Int): String {
        val custom = dynamicRemarks
        return when {
            percentage < 40 -> custom?.below40?.takeIf { it.isNotBlank() } ?: DEFAULT_BELOW_40
            percentage < 50 -> custom?.range40to49?.takeIf { it.isNotBlank() } ?: DEFAULT_40_TO_49
            percentage < 60 -> custom?.range50to59?.takeIf { it.isNotBlank() } ?: DEFAULT_50_TO_59
            percentage < 70 -> custom?.range60to69?.takeIf { it.isNotBlank() } ?: DEFAULT_60_TO_69
            percentage < 80 -> custom?.range70to79?.takeIf { it.isNotBlank() } ?: DEFAULT_70_TO_79
            percentage < 90 -> custom?.range80to89?.takeIf { it.isNotBlank() } ?: DEFAULT_80_TO_89
            else -> custom?.range90plus?.takeIf { it.isNotBlank() } ?: DEFAULT_90_PLUS
        }
    }

    fun getRemarkForScore(score: Int, totalQuestions: Int): String {
        return getRemark(calculatePercentage(score, totalQuestions))
    }
}

@Keep
@IgnoreExtraProperties
data class CertificateConfigDoc(
    @DocumentId val id: String = "certificate_config",
    val title1st: String = DEFAULT_TITLE_1ST,
    val message1st: String = DEFAULT_MESSAGE_1ST,
    val title2nd: String = DEFAULT_TITLE_2ND,
    val message2nd: String = DEFAULT_MESSAGE_2ND,
    val title3rd: String = DEFAULT_TITLE_3RD,
    val message3rd: String = DEFAULT_MESSAGE_3RD,
    val signatoryName: String = DEFAULT_SIGNATORY,
    val sendCertificateLinksInEmail: Boolean = true,
    val certificateBaseUrl: String = DEFAULT_BASE_URL,
    val updatedAt: Timestamp? = null
) {
    fun titleForPosition(position: Int): String = when (position) {
        1 -> title1st.ifBlank { DEFAULT_TITLE_1ST }
        2 -> title2nd.ifBlank { DEFAULT_TITLE_2ND }
        3 -> title3rd.ifBlank { DEFAULT_TITLE_3RD }
        else -> DEFAULT_TITLE_1ST
    }

    fun messageForPosition(position: Int): String = when (position) {
        1 -> message1st.ifBlank { DEFAULT_MESSAGE_1ST }
        2 -> message2nd.ifBlank { DEFAULT_MESSAGE_2ND }
        3 -> message3rd.ifBlank { DEFAULT_MESSAGE_3RD }
        else -> DEFAULT_MESSAGE_1ST
    }

    companion object {
        const val DEFAULT_TITLE_1ST = "Certificate of Excellence — 1st Position"
        const val DEFAULT_MESSAGE_1ST = "Awarded with highest honors for securing 1st Position through extraordinary preparation, accuracy, and dedication."
        const val DEFAULT_TITLE_2ND = "Certificate of Achievement — 2nd Position"
        const val DEFAULT_MESSAGE_2ND = "Awarded with pride for achieving 2nd Position with outstanding performance, consistency, and competitive spirit."
        const val DEFAULT_TITLE_3RD = "Certificate of Distinction — 3rd Position"
        const val DEFAULT_MESSAGE_3RD = "Awarded in recognition of earning 3rd Position through remarkable hard work, perseverance, and strong subject mastery."
        const val DEFAULT_SIGNATORY = "Program Director, Smart Sindh"
        const val DEFAULT_BASE_URL = "smartsindh://certificate/"
    }
}

object CertificateConfigStorage {
    private const val PREFS_NAME = "smart_sindh_certificate_config_prefs"

    fun save(context: Context, config: CertificateConfigDoc) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("title1st", config.title1st.trim())
                .putString("message1st", config.message1st.trim())
                .putString("title2nd", config.title2nd.trim())
                .putString("message2nd", config.message2nd.trim())
                .putString("title3rd", config.title3rd.trim())
                .putString("message3rd", config.message3rd.trim())
                .putString("signatoryName", config.signatoryName.trim())
                .putBoolean("sendLinksInEmail", config.sendCertificateLinksInEmail)
                .putString("certificateBaseUrl", config.certificateBaseUrl.trim())
                .apply()
        } catch (_: Exception) {
        }
    }

    fun load(context: Context): CertificateConfigDoc {
        return try {
            val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            CertificateConfigDoc(
                title1st = p.getString("title1st", CertificateConfigDoc.DEFAULT_TITLE_1ST).orEmpty()
                    .ifBlank { CertificateConfigDoc.DEFAULT_TITLE_1ST },
                message1st = p.getString("message1st", CertificateConfigDoc.DEFAULT_MESSAGE_1ST).orEmpty()
                    .ifBlank { CertificateConfigDoc.DEFAULT_MESSAGE_1ST },
                title2nd = p.getString("title2nd", CertificateConfigDoc.DEFAULT_TITLE_2ND).orEmpty()
                    .ifBlank { CertificateConfigDoc.DEFAULT_TITLE_2ND },
                message2nd = p.getString("message2nd", CertificateConfigDoc.DEFAULT_MESSAGE_2ND).orEmpty()
                    .ifBlank { CertificateConfigDoc.DEFAULT_MESSAGE_2ND },
                title3rd = p.getString("title3rd", CertificateConfigDoc.DEFAULT_TITLE_3RD).orEmpty()
                    .ifBlank { CertificateConfigDoc.DEFAULT_TITLE_3RD },
                message3rd = p.getString("message3rd", CertificateConfigDoc.DEFAULT_MESSAGE_3RD).orEmpty()
                    .ifBlank { CertificateConfigDoc.DEFAULT_MESSAGE_3RD },
                signatoryName = p.getString("signatoryName", CertificateConfigDoc.DEFAULT_SIGNATORY).orEmpty()
                    .ifBlank { CertificateConfigDoc.DEFAULT_SIGNATORY },
                sendCertificateLinksInEmail = p.getBoolean("sendLinksInEmail", true),
                certificateBaseUrl = p.getString("certificateBaseUrl", CertificateConfigDoc.DEFAULT_BASE_URL).orEmpty()
                    .ifBlank { CertificateConfigDoc.DEFAULT_BASE_URL }
            )
        } catch (_: Exception) {
            CertificateConfigDoc()
        }
    }
}

data class WinnerCertificateRecord(
    val certificateId: String,
    val submissionId: String,
    val mockTestId: String,
    val mockTitle: String,
    val candidateName: String,
    val email: String,
    val score: Int,
    val totalQuestions: Int,
    val percentage: Int,
    val position: Int,
    val positionLabel: String,
    val issueDateLabel: String,
    val performanceRemark: String,
    val title: String,
    val message: String,
    val signatoryName: String
)

object CertificateRankingHelper {
    private val issueDateFormatter = SimpleDateFormat("dd MMMM yyyy", Locale.US)

    fun formatIssueDate(epochMs: Long): String {
        val target = if (epochMs > 0L) epochMs else System.currentTimeMillis()
        return try {
            issueDateFormatter.format(Date(target))
        } catch (_: Exception) {
            "Official Issue"
        }
    }

    fun positionLabelFor(position: Int): String = when (position) {
        1 -> "1st Position"
        2 -> "2nd Position"
        3 -> "3rd Position"
        else -> ""
    }

    fun deterministicCertificateId(mockTestId: String, position: Int, submissionId: String): String {
        val mockPart = mockTestId.filter(Char::isLetterOrDigit).uppercase(Locale.US).take(6).ifBlank { "MOCK" }
        val subRaw = submissionId.filter(Char::isLetterOrDigit).uppercase(Locale.US)
        val subPart = if (subRaw.length > 6) subRaw.takeLast(6) else subRaw.ifBlank { "0001" }
        return "SS-$mockPart-P$position-$subPart"
    }

    fun buildCertificateUrl(certificateId: String, config: CertificateConfigDoc): String {
        if (certificateId.isBlank()) return ""
        val base = config.certificateBaseUrl.trim().ifBlank { CertificateConfigDoc.DEFAULT_BASE_URL }
        return if (base.endsWith("/") || base.endsWith("=") || base.endsWith("#")) {
            "$base$certificateId"
        } else {
            "$base/$certificateId"
        }
    }

    /**
     * Ranks candidates per mockTestId:
     * 1) Highest score descending
     * 2) Tie-breaker: earliest submittedAtEpochMs ascending
     * Assigns Top-3 positions, deterministic certificate IDs, percentage, and motivational remark.
     */
    fun enrichWithRankings(submissions: List<ScheduledExamSubmission>): List<ScheduledExamSubmission> {
        if (submissions.isEmpty()) return emptyList()
        val enrichedById = mutableMapOf<String, ScheduledExamSubmission>()
        submissions.groupBy { it.mockTestId.ifBlank { "default_scheduled_mock" } }.forEach { (mockId, group) ->
            val sorted = group.sortedWith(
                compareByDescending<ScheduledExamSubmission> { it.score }
                    .thenBy { if (it.submittedAtEpochMs > 0L) it.submittedAtEpochMs else Long.MAX_VALUE }
                    .thenBy { it.id }
            )
            sorted.forEachIndexed { index, sub ->
                val rank = index + 1
                val pct = PerformanceFeedbackHelper.calculatePercentage(sub.score, sub.totalQuestions)
                val remark = PerformanceFeedbackHelper.getRemark(pct)
                val posLabel = if (rank in 1..3) positionLabelFor(rank) else ""
                val certId = if (rank in 1..3) {
                    sub.certificateId.ifBlank { deterministicCertificateId(mockId, rank, sub.id) }
                } else ""
                enrichedById[sub.id] = sub.copy(
                    percentage = pct,
                    performanceRemark = remark,
                    rankPosition = if (rank in 1..3) rank else 0,
                    positionLabel = posLabel,
                    certificateId = certId
                )
            }
        }
        return submissions.map { enrichedById[it.id] ?: it }
    }

    fun buildWinnerCertificates(
        submissions: List<ScheduledExamSubmission>,
        config: CertificateConfigDoc
    ): List<WinnerCertificateRecord> {
        val ranked = enrichWithRankings(submissions)
        return ranked
            .filter { it.rankPosition in 1..3 }
            .sortedWith(
                compareByDescending<ScheduledExamSubmission> {
                    it.resultPublishedAtEpochMs.takeIf { ts -> ts > 0L } ?: it.submittedAtEpochMs
                }.thenBy { it.rankPosition }
            )
            .map { sub ->
                WinnerCertificateRecord(
                    certificateId = sub.certificateId.ifBlank {
                        deterministicCertificateId(sub.mockTestId, sub.rankPosition, sub.id)
                    },
                    submissionId = sub.id,
                    mockTestId = sub.mockTestId,
                    mockTitle = sub.mockTitle.ifBlank { "Smart Sindh Scheduled Mock Test" },
                    candidateName = sub.fullName.ifBlank { "Honored Candidate" },
                    email = sub.email,
                    score = sub.score,
                    totalQuestions = sub.totalQuestions,
                    percentage = sub.percentage.takeIf { it > 0 || sub.score == 0 }
                        ?: PerformanceFeedbackHelper.calculatePercentage(sub.score, sub.totalQuestions),
                    position = sub.rankPosition,
                    positionLabel = sub.positionLabel.ifBlank { positionLabelFor(sub.rankPosition) },
                    issueDateLabel = formatIssueDate(
                        sub.resultPublishedAtEpochMs.takeIf { it > 0L } ?: sub.submittedAtEpochMs
                    ),
                    performanceRemark = sub.performanceRemark.ifBlank {
                        PerformanceFeedbackHelper.getRemarkForScore(sub.score, sub.totalQuestions)
                    },
                    title = config.titleForPosition(sub.rankPosition),
                    message = config.messageForPosition(sub.rankPosition),
                    signatoryName = config.signatoryName.ifBlank { CertificateConfigDoc.DEFAULT_SIGNATORY }
                )
            }
    }

    fun findCertificateById(
        certificateId: String,
        submissions: List<ScheduledExamSubmission>,
        config: CertificateConfigDoc
    ): WinnerCertificateRecord? {
        val clean = certificateId.trim()
        if (clean.isBlank()) return null
        val winners = buildWinnerCertificates(submissions, config)
        return winners.firstOrNull { it.certificateId.equals(clean, ignoreCase = true) }
            ?: submissions.firstOrNull {
                it.certificateId.equals(clean, ignoreCase = true) ||
                    (it.rankPosition in 1..3 && deterministicCertificateId(it.mockTestId, it.rankPosition, it.id).equals(clean, ignoreCase = true))
            }?.let { sub ->
                val pos = sub.rankPosition.coerceIn(1, 3)
                WinnerCertificateRecord(
                    certificateId = clean,
                    submissionId = sub.id,
                    mockTestId = sub.mockTestId,
                    mockTitle = sub.mockTitle.ifBlank { "Smart Sindh Scheduled Mock Test" },
                    candidateName = sub.fullName.ifBlank { "Honored Candidate" },
                    email = sub.email,
                    score = sub.score,
                    totalQuestions = sub.totalQuestions,
                    percentage = PerformanceFeedbackHelper.calculatePercentage(sub.score, sub.totalQuestions),
                    position = pos,
                    positionLabel = sub.positionLabel.ifBlank { positionLabelFor(pos) },
                    issueDateLabel = formatIssueDate(
                        sub.resultPublishedAtEpochMs.takeIf { it > 0L } ?: sub.submittedAtEpochMs
                    ),
                    performanceRemark = sub.performanceRemark.ifBlank {
                        PerformanceFeedbackHelper.getRemarkForScore(sub.score, sub.totalQuestions)
                    },
                    title = config.titleForPosition(pos),
                    message = config.messageForPosition(pos),
                    signatoryName = config.signatoryName.ifBlank { CertificateConfigDoc.DEFAULT_SIGNATORY }
                )
            }
    }
}
