package com.example.data

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

const val ADMIN_EMAIL = "mazharnizamani903@gmail.com"

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val signupDateMillis: Long = 0L,
    val photoUrl: String? = null,
    val role: String = "student",
    val preferredLanguage: String = "sd",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class McqDoc(
    @DocumentId val id: String = "",
    val subjectId: String = "GENERAL_KNOWLEDGE",
    val categoryId: String = "TEACHING",
    val questionSd: String = "",
    val questionEn: String = "",
    val optionASd: String = "",
    val optionBSd: String = "",
    val optionCSd: String = "",
    val optionDSd: String = "",
    val optionAEn: String = "",
    val optionBEn: String = "",
    val optionCEn: String = "",
    val optionDEn: String = "",
    val correctIndex: Long = 0L,
    val explanationSd: String = "",
    val explanationEn: String = "",
    val pastPaper: Boolean = false,
    val pastPaperYear: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toQuestionEntity(syntheticId: Int): QuestionEntity = QuestionEntity(
        id = syntheticId,
        subjectId = subjectId,
        categoryId = categoryId,
        questionSd = questionSd,
        questionEn = questionEn,
        optionASd = optionASd,
        optionBSd = optionBSd,
        optionCSd = optionCSd,
        optionDSd = optionDSd,
        optionAEn = optionAEn,
        optionBEn = optionBEn,
        optionCEn = optionCEn,
        optionDEn = optionDEn,
        correctIndex = correctIndex.toInt().coerceIn(0, 3),
        explanationSd = explanationSd,
        explanationEn = explanationEn,
        isPastPaper = pastPaper,
        pastPaperYear = pastPaperYear?.toInt()
    )
}

@Keep
@IgnoreExtraProperties
data class GrammarChapterDoc(
    @DocumentId val id: String = "",
    val number: Long = 1L,
    val titleEn: String = "",
    val titleSd: String = "",
    val subtitleEn: String = "",
    val subtitleSd: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GrammarTopicDoc(
    @DocumentId val id: String = "",
    val chapterNumber: Long = 1L,
    val orderIndex: Long = 0L,
    val titleEn: String = "",
    val titleSd: String = "",
    val definitionEn: String = "",
    val definitionSd: String = "",
    val examples: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toGrammarTopic(): GrammarTopic = GrammarTopic(
        id = id.ifBlank { "fs_${chapterNumber}_$orderIndex" },
        titleEn = titleEn,
        titleSd = titleSd,
        definitionEn = definitionEn,
        definitionSd = definitionSd,
        examples = examples
    )
}

@Keep
@IgnoreExtraProperties
data class CropGuideDoc(
    @DocumentId val id: String = "",
    val nameSd: String = "",
    val nameEn: String = "",
    val seasonSd: String = "",
    val seasonEn: String = "",
    val imageUrl: String = "",
    val soilSd: String = "",
    val soilEn: String = "",
    val waterSd: String = "",
    val waterEn: String = "",
    val summarySd: String = "",
    val summaryEn: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CropDiseaseDoc(
    @DocumentId val id: String = "",
    val cropId: String = "",
    val nameSd: String = "",
    val nameEn: String = "",
    val symptomsSd: String = "",
    val symptomsEn: String = "",
    val impactSd: String = "",
    val impactEn: String = "",
    val causeSd: String = "",
    val causeEn: String = "",
    val treatmentSd: String = "",
    val treatmentEn: String = "",
    val organicPreventionSd: String = "",
    val organicPreventionEn: String = "",
    val similarNames: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MockScheduleDoc(
    @DocumentId val id: String = "mock_schedule",
    val titleSd: String = "سماٽ سنڌ شيڊولڊ موڪ ٽيسٽ",
    val titleEn: String = "Smart Sindh Scheduled Mock Test",
    val scheduledStartEpochMs: Long = 0L,
    val testDateTimeLabel: String = "",
    val resultAnnouncementEpochMs: Long = 0L,
    val resultDateTimeLabel: String = "",
    val customMessage: String = "",
    val announcePopupEnabled: Boolean = false,
    val resultsPublished: Boolean = false,
    val durationPerQuestionSec: Long = 30L,
    val totalQuestions: Long = 100L,
    val enabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyWordDoc(
    @DocumentId val id: String = "daily_word",
    val word: String = "",
    val pronunciation: String = "",
    val meaningEn: String = "",
    val meaningSd: String = "",
    val exampleEn: String = "",
    val exampleSd: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoticeDoc(
    @DocumentId val id: String = "",
    val titleSd: String = "",
    val titleEn: String = "",
    val bodySd: String = "",
    val bodyEn: String = "",
    val badgeText: String = "INFO",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OpportunityDoc(
    @DocumentId val id: String = "",
    val type: String = "JOB", // JOB | SCHOLARSHIP | INTERNSHIP
    val category: String = "BPS / Govt",
    val titleEn: String = "",
    val titleSd: String = "",
    val organizationEn: String = "",
    val organizationSd: String = "",
    val locationEn: String = "Sindh",
    val locationSd: String = "سنڌ",
    val lastDate: String = "Verify on portal",
    val applyUrl: String = "",
    val detailsEn: String = "",
    val detailsSd: String = "",
    val featured: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HeritageItemDoc(
    @DocumentId val id: String = "",
    val section: String = "ARTISAN", // RISALO | ARTISAN | TRADITION
    val titleEn: String = "",
    val titleSd: String = "",
    val subtitleEn: String = "",
    val subtitleSd: String = "",
    val poetrySd: String = "",
    val meaningEn: String = "",
    val meaningSd: String = "",
    val imageUrl: String = "",
    val orderIndex: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BloodDonorDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val fullName: String = "",
    val bloodGroup: String = "",
    val phone: String = "",
    val email: String = "",
    val area: String = "",
    val nearestHospital: String = "",
    val available: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)


