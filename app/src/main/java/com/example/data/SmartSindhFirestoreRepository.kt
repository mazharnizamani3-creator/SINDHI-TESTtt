package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.example.quran.QuranBroadcastState
import com.example.quran.QuranTranslationLang
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val FS_TAG = "SmartSindhFirestore"

class SmartSindhFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth? = try { Firebase.auth } catch (_: Exception) { null }
) {
    constructor(context: Context) : this(
        createConfiguredInstance(context.applicationContext)
    )

    companion object {
        @Volatile
        private var configured = false

        fun createConfiguredInstance(context: Context): FirebaseFirestore {
            val appCtx = context.applicationContext
            try {
                if (FirebaseApp.getApps(appCtx).isEmpty()) {
                    FirebaseApp.initializeApp(appCtx)
                }
            } catch (e: Exception) {
                Log.w(FS_TAG, "FirebaseApp init failed inside repository: ${e.message}")
            }
            val databaseId = try {
                appCtx.getString(R.string.firestore_database_id).trim()
            } catch (_: Exception) {
                ""
            }
            val instance = if (databaseId.isNotBlank()) {
                try {
                    FirebaseFirestore.getInstance(databaseId)
                } catch (e: Exception) {
                    Log.w(FS_TAG, "Named Firestore instance unavailable, falling back to default: ${e.message}")
                    FirebaseFirestore.getInstance()
                }
            } else {
                FirebaseFirestore.getInstance()
            }
            if (!configured) {
                synchronized(this) {
                    if (!configured) {
                        try {
                            instance.firestoreSettings = FirebaseFirestoreSettings.Builder()
                                .setLocalCacheSettings(
                                    PersistentCacheSettings.newBuilder()
                                        .setSizeBytes(50L * 1024L * 1024L)
                                        .build()
                                )
                                .build()
                            configured = true
                        } catch (e: IllegalStateException) {
                            Log.w(FS_TAG, "Firestore settings already locked: ${e.message}")
                            configured = true
                        } catch (e: Exception) {
                            Log.w(FS_TAG, "Firestore settings config skipped: ${e.message}")
                            configured = true
                        }
                    }
                }
            }
            return instance
        }
    }

    private fun requireUserId(): String =
        auth?.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync with Smart Sindh cloud.")

    fun isCurrentUserAdmin(): Boolean {
        val user = auth?.currentUser ?: return false
        val email = user.email?.trim().orEmpty()
        return user.isEmailVerified && email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun upsertUserProfile(
        displayName: String,
        photoUrl: String?,
        languageCode: String,
        email: String = "",
        phone: String = "",
        signupDateMillis: Long = 0L
    ): Result<Unit> {
        val uid = auth?.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        val cleanEmail = email.trim().ifBlank { auth.currentUser?.email.orEmpty().trim() }.take(160)
        val cleanPhone = phone.trim().take(32)
        val effectiveSignup = if (signupDateMillis > 0L) signupDateMillis else System.currentTimeMillis()
        return try {
            val ref = db.collection("users").document(uid)
            val existing = ref.get().await()
            if (existing.exists()) {
                val mutablePayload = mutableMapOf<String, Any>(
                    "displayName" to displayName.trim().ifBlank { "Smart Sindh User" }.take(100),
                    "preferredLanguage" to if (languageCode == "en") "en" else "sd",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                photoUrl?.take(500)?.let { mutablePayload["photoUrl"] = it }
                if (cleanEmail.isNotBlank()) mutablePayload["email"] = cleanEmail
                if (cleanPhone.isNotBlank()) mutablePayload["phone"] = cleanPhone
                ref.update(mutablePayload).await()
            } else {
                val mutablePayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayName.trim().ifBlank { "Smart Sindh User" }.take(100),
                    "email" to cleanEmail,
                    "phone" to cleanPhone,
                    "signupDateMillis" to effectiveSignup,
                    "role" to "student",
                    "preferredLanguage" to if (languageCode == "en") "en" else "sd",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                photoUrl?.take(500)?.let { mutablePayload["photoUrl"] = it }
                ref.set(mutablePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeAllUsers(): Flow<List<UserProfileDoc>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.signupDateMillis.takeIf { ms -> ms > 0L } ?: ((it.createdAt?.seconds ?: 0L) * 1000L) }
            }
            .unwrapFirestoreError(OperationType.LIST, "users")

    // =====================================================
    // REAL-TIME STREAMS (Authenticated only; callers gate on uid)
    // =====================================================
    private fun <T> Flow<T>.unwrapFirestoreError(op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            handleFirestoreError(fsError ?: error, op, path)
            throw fsError ?: error
        }

    fun observeMcqs(): Flow<List<McqDoc>> =
        db.collection("mcqs")
            .snapshots()
            .map { snap -> snap.toObjects(McqDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .unwrapFirestoreError(OperationType.LIST, "mcqs")

    fun observeGrammarChapters(): Flow<List<GrammarChapterDoc>> =
        db.collection("grammar_chapters")
            .snapshots()
            .map { snap ->
                snap.toObjects(GrammarChapterDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.number }
            }
            .unwrapFirestoreError(OperationType.LIST, "grammar_chapters")

    fun observeGrammarTopics(): Flow<List<GrammarTopicDoc>> =
        db.collection("grammar_topics")
            .snapshots()
            .map { snap ->
                snap.toObjects(GrammarTopicDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy({ it.chapterNumber }, { it.orderIndex }))
            }
            .unwrapFirestoreError(OperationType.LIST, "grammar_topics")

    fun observeCropGuides(): Flow<List<CropGuideDoc>> =
        db.collection("crop_guides")
            .snapshots()
            .map { snap -> snap.toObjects(CropGuideDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .unwrapFirestoreError(OperationType.LIST, "crop_guides")

    fun observeCropDiseases(): Flow<List<CropDiseaseDoc>> =
        db.collection("crop_diseases")
            .snapshots()
            .map { snap -> snap.toObjects(CropDiseaseDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .unwrapFirestoreError(OperationType.LIST, "crop_diseases")

    fun observeMockSchedule(): Flow<MockScheduleDoc?> =
        db.collection("app_config").document("mock_schedule")
            .snapshots()
            .map { snap ->
                if (snap.exists()) snap.toObject(MockScheduleDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                else null
            }
            .unwrapFirestoreError(OperationType.GET, "app_config/mock_schedule")

    fun observeCertificateConfig(): Flow<CertificateConfigDoc?> =
        db.collection("app_config").document("certificate_config")
            .snapshots()
            .map { snap ->
                if (snap.exists()) snap.toObject(CertificateConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                else null
            }
            .unwrapFirestoreError(OperationType.GET, "app_config/certificate_config")

    fun observeDailyWord(): Flow<DailyWordDoc?> =
        db.collection("app_config").document("daily_word")
            .snapshots()
            .map { snap ->
                if (snap.exists()) snap.toObject(DailyWordDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                else null
            }
            .unwrapFirestoreError(OperationType.GET, "app_config/daily_word")

    fun observeNotices(): Flow<List<NoticeDoc>> =
        db.collection("notices")
            .snapshots()
            .map { snap ->
                snap.toObjects(NoticeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .unwrapFirestoreError(OperationType.LIST, "notices")

    // =====================================================
    // ADMIN CRUD — MCQs
    // =====================================================
    suspend fun saveMcq(existingId: String?, doc: McqDoc): Result<String> {
        val targetId = existingId?.takeIf { it.isNotBlank() }
        val path = "mcqs/${targetId ?: "new"}"
        return try {
            requireUserId()
            val ref = if (targetId != null) db.collection("mcqs").document(targetId)
            else db.collection("mcqs").document()
            if (targetId != null) {
                val payload = mutableMapOf<String, Any?>(
                    "subjectId" to doc.subjectId.take(64),
                    "categoryId" to doc.categoryId.take(64),
                    "questionSd" to doc.questionSd.take(2000),
                    "questionEn" to doc.questionEn.take(2000),
                    "optionASd" to doc.optionASd.take(500),
                    "optionBSd" to doc.optionBSd.take(500),
                    "optionCSd" to doc.optionCSd.take(500),
                    "optionDSd" to doc.optionDSd.take(500),
                    "optionAEn" to doc.optionAEn.take(500),
                    "optionBEn" to doc.optionBEn.take(500),
                    "optionCEn" to doc.optionCEn.take(500),
                    "optionDEn" to doc.optionDEn.take(500),
                    "correctIndex" to doc.correctIndex.coerceIn(0L, 3L),
                    "explanationSd" to doc.explanationSd.take(2000),
                    "explanationEn" to doc.explanationEn.take(2000),
                    "pastPaper" to doc.pastPaper,
                    "pastPaperYear" to doc.pastPaperYear,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(payload).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "subjectId" to doc.subjectId.take(64),
                    "categoryId" to doc.categoryId.take(64),
                    "questionSd" to doc.questionSd.take(2000),
                    "questionEn" to doc.questionEn.take(2000),
                    "optionASd" to doc.optionASd.take(500),
                    "optionBSd" to doc.optionBSd.take(500),
                    "optionCSd" to doc.optionCSd.take(500),
                    "optionDSd" to doc.optionDSd.take(500),
                    "optionAEn" to doc.optionAEn.take(500),
                    "optionBEn" to doc.optionBEn.take(500),
                    "optionCEn" to doc.optionCEn.take(500),
                    "optionDEn" to doc.optionDEn.take(500),
                    "correctIndex" to doc.correctIndex.coerceIn(0L, 3L),
                    "explanationSd" to doc.explanationSd.take(2000),
                    "explanationEn" to doc.explanationEn.take(2000),
                    "pastPaper" to doc.pastPaper,
                    "pastPaperYear" to doc.pastPaperYear,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (targetId != null) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMcq(id: String): Result<Unit> = deleteById("mcqs", id)

    // =====================================================
    // ADMIN CRUD — GRAMMAR CHAPTERS & TOPICS
    // =====================================================
    suspend fun saveGrammarChapter(existingId: String?, doc: GrammarChapterDoc): Result<String> {
        val targetId = existingId?.takeIf { it.isNotBlank() }
        val path = "grammar_chapters/${targetId ?: "new"}"
        return try {
            requireUserId()
            val ref = if (targetId != null) db.collection("grammar_chapters").document(targetId)
            else db.collection("grammar_chapters").document()
            if (targetId != null) {
                ref.update(
                    mapOf(
                        "number" to doc.number.coerceIn(1L, 200L),
                        "titleEn" to doc.titleEn.trim().take(160),
                        "titleSd" to doc.titleSd.trim().take(160),
                        "subtitleEn" to doc.subtitleEn.trim().take(400),
                        "subtitleSd" to doc.subtitleSd.trim().take(400),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "number" to doc.number.coerceIn(1L, 200L),
                        "titleEn" to doc.titleEn.trim().take(160),
                        "titleSd" to doc.titleSd.trim().take(160),
                        "subtitleEn" to doc.subtitleEn.trim().take(400),
                        "subtitleSd" to doc.subtitleSd.trim().take(400),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (targetId != null) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGrammarChapter(id: String): Result<Unit> = deleteById("grammar_chapters", id)

    suspend fun saveGrammarTopic(existingId: String?, doc: GrammarTopicDoc): Result<String> {
        val targetId = existingId?.takeIf { it.isNotBlank() }
        val path = "grammar_topics/${targetId ?: "new"}"
        return try {
            requireUserId()
            val ref = if (targetId != null) db.collection("grammar_topics").document(targetId)
            else db.collection("grammar_topics").document()
            val examplesSafe = doc.examples.map { it.trim() }.filter { it.isNotEmpty() }.take(30)
            if (targetId != null) {
                ref.update(
                    mapOf(
                        "chapterNumber" to doc.chapterNumber.coerceIn(1L, 200L),
                        "orderIndex" to doc.orderIndex.coerceIn(0L, 500L),
                        "titleEn" to doc.titleEn.trim().take(200),
                        "titleSd" to doc.titleSd.trim().take(200),
                        "definitionEn" to doc.definitionEn.trim().take(3000),
                        "definitionSd" to doc.definitionSd.trim().take(3000),
                        "examples" to examplesSafe,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "chapterNumber" to doc.chapterNumber.coerceIn(1L, 200L),
                        "orderIndex" to doc.orderIndex.coerceIn(0L, 500L),
                        "titleEn" to doc.titleEn.trim().take(200),
                        "titleSd" to doc.titleSd.trim().take(200),
                        "definitionEn" to doc.definitionEn.trim().take(3000),
                        "definitionSd" to doc.definitionSd.trim().take(3000),
                        "examples" to examplesSafe,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (targetId != null) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGrammarTopic(id: String): Result<Unit> = deleteById("grammar_topics", id)

    // =====================================================
    // ADMIN CRUD — CROPS & DISEASE GUIDES
    // =====================================================
    suspend fun saveCropGuide(existingId: String?, doc: CropGuideDoc): Result<String> {
        val targetId = existingId?.takeIf { it.isNotBlank() }
        val path = "crop_guides/${targetId ?: "new"}"
        return try {
            requireUserId()
            val ref = if (targetId != null) db.collection("crop_guides").document(targetId)
            else db.collection("crop_guides").document()
            if (targetId != null) {
                ref.update(
                    mapOf(
                        "nameSd" to doc.nameSd.trim().take(120),
                        "nameEn" to doc.nameEn.trim().take(120),
                        "seasonSd" to doc.seasonSd.trim().take(200),
                        "seasonEn" to doc.seasonEn.trim().take(200),
                        "imageUrl" to doc.imageUrl.trim().take(800),
                        "soilSd" to doc.soilSd.trim().take(500),
                        "soilEn" to doc.soilEn.trim().take(500),
                        "waterSd" to doc.waterSd.trim().take(500),
                        "waterEn" to doc.waterEn.trim().take(500),
                        "summarySd" to doc.summarySd.trim().take(2000),
                        "summaryEn" to doc.summaryEn.trim().take(2000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "nameSd" to doc.nameSd.trim().take(120),
                        "nameEn" to doc.nameEn.trim().take(120),
                        "seasonSd" to doc.seasonSd.trim().take(200),
                        "seasonEn" to doc.seasonEn.trim().take(200),
                        "imageUrl" to doc.imageUrl.trim().take(800),
                        "soilSd" to doc.soilSd.trim().take(500),
                        "soilEn" to doc.soilEn.trim().take(500),
                        "waterSd" to doc.waterSd.trim().take(500),
                        "waterEn" to doc.waterEn.trim().take(500),
                        "summarySd" to doc.summarySd.trim().take(2000),
                        "summaryEn" to doc.summaryEn.trim().take(2000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (targetId != null) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCropGuide(id: String): Result<Unit> = deleteById("crop_guides", id)

    suspend fun saveCropDisease(existingId: String?, doc: CropDiseaseDoc): Result<String> {
        val targetId = existingId?.takeIf { it.isNotBlank() }
        val path = "crop_diseases/${targetId ?: "new"}"
        return try {
            requireUserId()
            val ref = if (targetId != null) db.collection("crop_diseases").document(targetId)
            else db.collection("crop_diseases").document()
            val similarSafe = doc.similarNames.map { it.trim() }.filter { it.isNotEmpty() }.take(15)
            val fields = mapOf(
                "cropId" to doc.cropId.trim().take(128),
                "nameSd" to doc.nameSd.trim().take(160),
                "nameEn" to doc.nameEn.trim().take(160),
                "symptomsSd" to doc.symptomsSd.trim().take(2000),
                "symptomsEn" to doc.symptomsEn.trim().take(2000),
                "impactSd" to doc.impactSd.trim().take(1500),
                "impactEn" to doc.impactEn.trim().take(1500),
                "causeSd" to doc.causeSd.trim().take(1500),
                "causeEn" to doc.causeEn.trim().take(1500),
                "treatmentSd" to doc.treatmentSd.trim().take(2000),
                "treatmentEn" to doc.treatmentEn.trim().take(2000),
                "organicPreventionSd" to doc.organicPreventionSd.trim().take(2000),
                "organicPreventionEn" to doc.organicPreventionEn.trim().take(2000),
                "similarNames" to similarSafe,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (targetId != null) {
                ref.update(fields).await()
            } else {
                ref.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (targetId != null) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCropDisease(id: String): Result<Unit> = deleteById("crop_diseases", id)

    // =====================================================
    // ADMIN CONFIG — MOCK SCHEDULE & DAILY WORD
    // =====================================================
    suspend fun saveMockSchedule(schedule: MockScheduleDoc): Result<Unit> {
        val path = "app_config/mock_schedule"
        return try {
            requireUserId()
            db.collection("app_config").document("mock_schedule").set(
                mapOf(
                    "titleSd" to schedule.titleSd.trim().ifBlank { "موڪ ٽيسٽ" }.take(200),
                    "titleEn" to schedule.titleEn.trim().ifBlank { "Scheduled Mock Test" }.take(200),
                    "scheduledStartEpochMs" to schedule.scheduledStartEpochMs.coerceAtLeast(0L),
                    "testDateTimeLabel" to schedule.testDateTimeLabel.trim().take(120),
                    "resultAnnouncementEpochMs" to schedule.resultAnnouncementEpochMs.coerceAtLeast(0L),
                    "resultDateTimeLabel" to schedule.resultDateTimeLabel.trim().take(120),
                    "customMessage" to schedule.customMessage.trim().take(600),
                    "announcePopupEnabled" to schedule.announcePopupEnabled,
                    "resultsPublished" to schedule.resultsPublished,
                    "durationPerQuestionSec" to schedule.durationPerQuestionSec.coerceIn(10L, 300L),
                    "totalQuestions" to schedule.totalQuestions.coerceIn(5L, 200L),
                    "enabled" to schedule.enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCertificateConfig(config: CertificateConfigDoc): Result<Unit> {
        val path = "app_config/certificate_config"
        return try {
            requireUserId()
            db.collection("app_config").document("certificate_config").set(
                mapOf(
                    "title1st" to config.title1st.trim().ifBlank { CertificateConfigDoc.DEFAULT_TITLE_1ST }.take(160),
                    "message1st" to config.message1st.trim().ifBlank { CertificateConfigDoc.DEFAULT_MESSAGE_1ST }.take(600),
                    "title2nd" to config.title2nd.trim().ifBlank { CertificateConfigDoc.DEFAULT_TITLE_2ND }.take(160),
                    "message2nd" to config.message2nd.trim().ifBlank { CertificateConfigDoc.DEFAULT_MESSAGE_2ND }.take(600),
                    "title3rd" to config.title3rd.trim().ifBlank { CertificateConfigDoc.DEFAULT_TITLE_3RD }.take(160),
                    "message3rd" to config.message3rd.trim().ifBlank { CertificateConfigDoc.DEFAULT_MESSAGE_3RD }.take(600),
                    "signatoryName" to config.signatoryName.trim().ifBlank { CertificateConfigDoc.DEFAULT_SIGNATORY }.take(120),
                    "certificateBaseUrl" to config.certificateBaseUrl.trim().take(300),
                    "sendCertificateLinksInEmail" to config.sendCertificateLinksInEmail,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDailyWord(doc: DailyWordDoc): Result<Unit> {
        val path = "app_config/daily_word"
        return try {
            requireUserId()
            db.collection("app_config").document("daily_word").set(
                mapOf(
                    "word" to doc.word.trim().take(100),
                    "pronunciation" to doc.pronunciation.trim().take(120),
                    "meaningEn" to doc.meaningEn.trim().take(500),
                    "meaningSd" to doc.meaningSd.trim().take(500),
                    "exampleEn" to doc.exampleEn.trim().take(600),
                    "exampleSd" to doc.exampleSd.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // =====================================================
    // ADMIN CRUD — NOTICES
    // =====================================================
    suspend fun saveNotice(existingId: String?, doc: NoticeDoc): Result<String> {
        val targetId = existingId?.takeIf { it.isNotBlank() }
        val path = "notices/${targetId ?: "new"}"
        return try {
            requireUserId()
            val ref = if (targetId != null) db.collection("notices").document(targetId)
            else db.collection("notices").document()
            if (targetId != null) {
                ref.update(
                    mapOf(
                        "titleSd" to doc.titleSd.trim().take(200),
                        "titleEn" to doc.titleEn.trim().take(200),
                        "bodySd" to doc.bodySd.trim().take(2000),
                        "bodyEn" to doc.bodyEn.trim().take(2000),
                        "badgeText" to doc.badgeText.trim().ifBlank { "INFO" }.take(40),
                        "active" to doc.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "titleSd" to doc.titleSd.trim().take(200),
                        "titleEn" to doc.titleEn.trim().take(200),
                        "bodySd" to doc.bodySd.trim().take(2000),
                        "bodyEn" to doc.bodyEn.trim().take(2000),
                        "badgeText" to doc.badgeText.trim().ifBlank { "INFO" }.take(40),
                        "active" to doc.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (targetId != null) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(id: String): Result<Unit> = deleteById("notices", id)

    // =====================================================
    // ADMIN & LIVE SYNC — OPPORTUNITIES (Jobs, Scholarships, Internships)
    // =====================================================
    fun observeOpportunities(): Flow<List<OpportunityDoc>> =
        db.collection("opportunities")
            .snapshots()
            .map { snap ->
                snap.toObjects(OpportunityDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<OpportunityDoc> { it.featured }.thenByDescending { it.createdAt?.seconds ?: 0L })
            }
            .unwrapFirestoreError(OperationType.LIST, "opportunities")

    suspend fun saveOpportunity(existingId: String?, doc: OpportunityDoc): Result<String> {
        val targetId = existingId?.takeIf { it.isNotBlank() }
        val path = "opportunities/${targetId ?: "new"}"
        return try {
            requireUserId()
            val ref = if (targetId != null) db.collection("opportunities").document(targetId)
            else db.collection("opportunities").document()
            val cleanType = when (doc.type.trim().uppercase()) {
                "SCHOLARSHIP" -> "SCHOLARSHIP"
                "INTERNSHIP" -> "INTERNSHIP"
                else -> "JOB"
            }
            val safeTitleEn = doc.titleEn.trim().ifBlank { doc.titleSd.trim() }.take(200)
            val safeTitleSd = doc.titleSd.trim().ifBlank { doc.titleEn.trim() }.take(200)
            val fields = mapOf(
                "type" to cleanType,
                "category" to doc.category.trim().ifBlank { "BPS / Govt" }.take(60),
                "titleEn" to safeTitleEn,
                "titleSd" to safeTitleSd,
                "organizationEn" to doc.organizationEn.trim().ifBlank { doc.organizationSd.trim() }.ifBlank { "Official Portal" }.take(160),
                "organizationSd" to doc.organizationSd.trim().ifBlank { doc.organizationEn.trim() }.ifBlank { "سرڪاري پورٽل" }.take(160),
                "locationEn" to doc.locationEn.trim().ifBlank { "Sindh" }.take(120),
                "locationSd" to doc.locationSd.trim().ifBlank { "سنڌ" }.take(120),
                "lastDate" to doc.lastDate.trim().ifBlank { "Verify on portal" }.take(80),
                "applyUrl" to doc.applyUrl.trim().take(500),
                "detailsEn" to doc.detailsEn.trim().take(2000),
                "detailsSd" to doc.detailsSd.trim().take(2000),
                "featured" to doc.featured,
                "active" to doc.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (targetId != null) {
                ref.update(fields).await()
            } else {
                ref.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (targetId != null) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOpportunity(id: String): Result<Unit> = deleteById("opportunities", id)

    // =====================================================
    // ADMIN & LIVE SYNC — HERITAGE EXPLORER (Risalo, Artisans, Traditions)
    // =====================================================
    fun observeHeritageItems(): Flow<List<HeritageItemDoc>> =
        db.collection("heritage")
            .snapshots()
            .map { snap ->
                snap.toObjects(HeritageItemDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<HeritageItemDoc> { it.orderIndex }.thenBy { it.titleEn })
            }
            .unwrapFirestoreError(OperationType.LIST, "heritage")

    suspend fun saveHeritageItem(existingId: String?, doc: HeritageItemDoc): Result<String> {
        val targetId = existingId?.takeIf { it.isNotBlank() }
        val path = "heritage/${targetId ?: "new"}"
        return try {
            requireUserId()
            val ref = if (targetId != null) db.collection("heritage").document(targetId)
            else db.collection("heritage").document()
            val cleanSection = when (doc.section.trim().uppercase()) {
                HeritageSection.RISALO -> HeritageSection.RISALO
                HeritageSection.TRADITION -> HeritageSection.TRADITION
                else -> HeritageSection.ARTISAN
            }
            val safeTitleEn = doc.titleEn.trim().ifBlank { doc.titleSd.trim() }.take(140)
            val safeTitleSd = doc.titleSd.trim().ifBlank { doc.titleEn.trim() }.take(140)
            val fields = mapOf(
                "section" to cleanSection,
                "titleEn" to safeTitleEn,
                "titleSd" to safeTitleSd,
                "subtitleEn" to doc.subtitleEn.trim().take(160),
                "subtitleSd" to doc.subtitleSd.trim().take(160),
                "poetrySd" to doc.poetrySd.trim().take(600),
                "meaningEn" to doc.meaningEn.trim().take(1000),
                "meaningSd" to doc.meaningSd.trim().take(1000),
                "imageUrl" to doc.imageUrl.trim().take(600),
                "orderIndex" to doc.orderIndex.coerceIn(0L, 10000L),
                "active" to doc.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (targetId != null) {
                ref.update(fields).await()
            } else {
                ref.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (targetId != null) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHeritageItem(id: String): Result<Unit> = deleteById("heritage", id)

    // =====================================================
    // LIVE SYNC — BLOOD DONORS DIRECTORY
    // =====================================================
    fun observeBloodDonors(): Flow<List<BloodDonorDoc>> =
        db.collection("blood_donors")
            .snapshots()
            .map { snap ->
                snap.toObjects(BloodDonorDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .unwrapFirestoreError(OperationType.LIST, "blood_donors")

    suspend fun saveBloodDonor(donor: BloodDonor): Result<String> {
        val targetId = donor.id.takeIf { it.isNotBlank() }
        val path = "blood_donors/${targetId ?: "new"}"
        return try {
            val uid = requireUserId()
            val ref = if (targetId != null) db.collection("blood_donors").document(targetId)
            else db.collection("blood_donors").document()
            val payload = mapOf(
                "ownerUid" to uid,
                "fullName" to donor.fullName.trim().take(120),
                "bloodGroup" to donor.bloodGroup.trim().uppercase().take(8),
                "phone" to donor.phone.trim().take(32),
                "email" to donor.email.trim().take(160),
                "area" to donor.area.trim().take(140),
                "nearestHospital" to donor.nearestHospital.trim().take(160),
                "available" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBloodDonor(id: String): Result<Unit> = deleteById("blood_donors", id)

    // =====================================================
    // SCHEDULED EXAM SUBMISSIONS (Exam Mode)
    // =====================================================
    fun observeAllExamSubmissions(): Flow<List<ScheduledExamSubmission>> =
        db.collection("exam_submissions")
            .snapshots()
            .map { snap ->
                snap.toObjects(ScheduledExamSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.submittedAtEpochMs }
            }
            .unwrapFirestoreError(OperationType.LIST, "exam_submissions")

    fun observeMyExamSubmissions(userId: String): Flow<List<ScheduledExamSubmission>> =
        db.collection("exam_submissions")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ScheduledExamSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.submittedAtEpochMs }
            }
            .unwrapFirestoreError(OperationType.LIST, "exam_submissions")

    suspend fun submitScheduledExam(submission: ScheduledExamSubmission): Result<String> {
        val docId = submission.id.ifBlank { "${submission.mockTestId}_${System.currentTimeMillis()}" }
        val path = "exam_submissions/$docId"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "mockTestId" to submission.mockTestId.trim().ifBlank { "default_scheduled_mock" }.take(128),
                "mockTitle" to submission.mockTitle.trim().ifBlank { "Scheduled Mock Test" }.take(200),
                "userId" to uid,
                "fullName" to submission.fullName.trim().ifBlank { "Candidate" }.take(120),
                "email" to submission.email.trim().take(160),
                "phone" to submission.phone.trim().take(32),
                "selectedAnswers" to submission.selectedAnswers,
                "score" to submission.score.coerceIn(0, 500),
                "totalQuestions" to submission.totalQuestions.coerceIn(1, 500),
                "submittedAtEpochMs" to submission.submittedAtEpochMs.coerceAtLeast(1L),
                "resultAnnouncementLabel" to submission.resultAnnouncementLabel.trim().take(120),
                "status" to "pending",
                "resultPublishedAtEpochMs" to 0L
            )
            db.collection("exam_submissions").document(docId).set(payload).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishAllExamResults(mockTestId: String? = null): Result<Int> {
        val path = "exam_submissions"
        return try {
            requireUserId()
            val query = if (!mockTestId.isNullOrBlank()) {
                db.collection("exam_submissions").whereEqualTo("mockTestId", mockTestId)
            } else {
                db.collection("exam_submissions")
            }
            val snap = query.get().await()
            val rawSubmissions = snap.toObjects(ScheduledExamSubmission::class.java)
            val enrichedById = CertificateRankingHelper.enrichWithRankings(rawSubmissions)
                .associateBy { it.id }
            val now = System.currentTimeMillis()
            val docsToUpdate = snap.documents.filter { doc ->
                val enriched = enrichedById[doc.id]
                doc.getString("status") != "published" ||
                    (enriched != null && (doc.getString("certificateId").orEmpty() != enriched.certificateId ||
                        (doc.getLong("rankPosition") ?: 0L).toInt() != enriched.rankPosition ||
                        doc.getString("performanceRemark").orEmpty().isBlank()))
            }
            var count = 0
            docsToUpdate.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc ->
                    val enriched = enrichedById[doc.id] ?: return@forEach
                    val publishedAt = if (doc.getString("status") == "published") {
                        (doc.getLong("resultPublishedAtEpochMs") ?: now).takeIf { it > 0L } ?: now
                    } else {
                        now
                    }
                    batch.update(
                        doc.reference,
                        mapOf(
                            "status" to "published",
                            "resultPublishedAtEpochMs" to publishedAt,
                            "percentage" to enriched.percentage,
                            "performanceRemark" to enriched.performanceRemark.take(500),
                            "rankPosition" to enriched.rankPosition,
                            "positionLabel" to enriched.positionLabel.take(40),
                            "certificateId" to enriched.certificateId.take(80)
                        )
                    )
                    count++
                }
                batch.commit().await()
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // =====================================================
    // ADMIN AI COMMAND ASSISTANT — LOGS, MEDIA & REMARKS
    // =====================================================
    suspend fun batchSaveMcqs(mcqs: List<McqDoc>): Result<Int> {
        val path = "mcqs"
        if (mcqs.isEmpty()) return Result.success(0)
        return try {
            requireUserId()
            var savedCount = 0
            mcqs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc ->
                    val ref = db.collection("mcqs").document()
                    val payload = mutableMapOf<String, Any?>(
                        "subjectId" to doc.subjectId.trim().ifBlank { "GENERAL_KNOWLEDGE" }.take(64),
                        "categoryId" to doc.categoryId.trim().ifBlank { "TEACHING" }.take(64),
                        "questionSd" to doc.questionSd.trim().take(2000),
                        "questionEn" to doc.questionEn.trim().take(2000),
                        "optionASd" to doc.optionASd.trim().take(500),
                        "optionBSd" to doc.optionBSd.trim().take(500),
                        "optionCSd" to doc.optionCSd.trim().take(500),
                        "optionDSd" to doc.optionDSd.trim().take(500),
                        "optionAEn" to doc.optionAEn.trim().take(500),
                        "optionBEn" to doc.optionBEn.trim().take(500),
                        "optionCEn" to doc.optionCEn.trim().take(500),
                        "optionDEn" to doc.optionDEn.trim().take(500),
                        "correctIndex" to doc.correctIndex.coerceIn(0L, 3L),
                        "explanationSd" to doc.explanationSd.trim().take(2000),
                        "explanationEn" to doc.explanationEn.trim().take(2000),
                        "pastPaper" to doc.pastPaper,
                        "pastPaperYear" to doc.pastPaperYear?.takeIf { it in 1990L..2100L },
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    if ((payload["questionSd"] as? String).isNullOrBlank() &&
                        (payload["questionEn"] as? String).isNullOrBlank()
                    ) {
                        return@forEach
                    }
                    batch.set(ref, payload)
                    savedCount++
                }
                batch.commit().await()
            }
            Result.success(savedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeAiActionLogs(): Flow<List<AiActionLogDoc>> =
        db.collection("ai_action_logs")
            .snapshots()
            .map { snap ->
                snap.toObjects(AiActionLogDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .unwrapFirestoreError(OperationType.LIST, "ai_action_logs")

    suspend fun logAiAction(log: AiActionLogDoc): Result<String> {
        val path = "ai_action_logs/new"
        return try {
            requireUserId()
            val ref = db.collection("ai_action_logs").document()
            val safeAttachments = log.attachmentNames.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(10)
            val safeStatus = if (log.status == "failed") "failed" else "applied"
            ref.set(
                mapOf(
                    "prompt" to log.prompt.trim().take(2000),
                    "actionType" to log.actionType.trim().ifBlank { "update_content" }.take(64),
                    "summary" to log.summary.trim().take(1000),
                    "attachmentNames" to safeAttachments,
                    "status" to safeStatus,
                    "adminEmail" to log.adminEmail.trim().take(160),
                    "mediaUrl" to log.mediaUrl.trim().take(1000),
                    "itemsAffected" to log.itemsAffected.coerceIn(0L, 10000L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeMediaOverrides(): Flow<List<MediaOverrideDoc>> =
        db.collection("media_overrides")
            .snapshots()
            .map { snap ->
                snap.toObjects(MediaOverrideDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .unwrapFirestoreError(OperationType.LIST, "media_overrides")

    suspend fun saveMediaOverride(doc: MediaOverrideDoc): Result<Unit> {
        val safeSlot = doc.slot.lowercase()
            .replace(Regex("[^a-z0-9_\\-]+"), "_")
            .trim('_')
            .take(120)
            .ifBlank { "home_banner" }
        val path = "media_overrides/$safeSlot"
        return try {
            requireUserId()
            val safeKind = when {
                doc.kind.equals("audio", ignoreCase = true) -> "audio"
                doc.kind.equals("video", ignoreCase = true) -> "video"
                else -> "image"
            }
            db.collection("media_overrides").document(safeSlot).set(
                mapOf(
                    "url" to doc.url.trim().take(1200),
                    "kind" to safeKind,
                    "label" to doc.label.trim().take(160),
                    "mimeType" to doc.mimeType.trim().take(120),
                    "updatedBy" to doc.updatedBy.trim().take(160),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeRemarksConfig(): Flow<DynamicRemarksConfigDoc?> =
        db.collection("app_config").document("remarks_config")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(DynamicRemarksConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .unwrapFirestoreError(OperationType.GET, "app_config/remarks_config")

    suspend fun saveRemarksConfig(config: DynamicRemarksConfigDoc): Result<Unit> {
        val path = "app_config/remarks_config"
        return try {
            requireUserId()
            db.collection("app_config").document("remarks_config").set(
                mapOf(
                    "below40" to config.below40.trim().ifBlank { PerformanceFeedbackHelper.DEFAULT_BELOW_40 }.take(500),
                    "range40to49" to config.range40to49.trim().ifBlank { PerformanceFeedbackHelper.DEFAULT_40_TO_49 }.take(500),
                    "range50to59" to config.range50to59.trim().ifBlank { PerformanceFeedbackHelper.DEFAULT_50_TO_59 }.take(500),
                    "range60to69" to config.range60to69.trim().ifBlank { PerformanceFeedbackHelper.DEFAULT_60_TO_69 }.take(500),
                    "range70to79" to config.range70to79.trim().ifBlank { PerformanceFeedbackHelper.DEFAULT_70_TO_79 }.take(500),
                    "range80to89" to config.range80to89.trim().ifBlank { PerformanceFeedbackHelper.DEFAULT_80_TO_89 }.take(500),
                    "range90plus" to config.range90plus.trim().ifBlank { PerformanceFeedbackHelper.DEFAULT_90_PLUS }.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // =====================================================
    // LIVE QURAN BROADCAST BOOKMARK (quran_broadcast/state)
    // =====================================================
    fun observeQuranBroadcastState(): Flow<QuranBroadcastState> =
        db.collection(QuranBroadcastState.COLLECTION)
            .document(QuranBroadcastState.DOCUMENT)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) {
                    QuranBroadcastState()
                } else {
                    QuranBroadcastState(
                        currentSurah = (snap.getLong("currentSurah") ?: 1L).toInt(),
                        currentAyah = (snap.getLong("currentAyah") ?: 1L).toInt(),
                        lastTimestamp = snap.getLong("lastTimestamp") ?: 0L,
                        isActive = snap.getBoolean("isActive") ?: true,
                        startTime = snap.getString("startTime") ?: QuranBroadcastState.DEFAULT_START_TIME,
                        endTime = snap.getString("endTime") ?: QuranBroadcastState.DEFAULT_END_TIME,
                        translationLang = snap.getString("translationLang") ?: QuranTranslationLang.SINDHI.code,
                        updatedBy = snap.getString("updatedBy").orEmpty()
                    ).normalized()
                }
            }
            .unwrapFirestoreError(OperationType.GET, "${QuranBroadcastState.COLLECTION}/${QuranBroadcastState.DOCUMENT}")

    suspend fun saveQuranBroadcastState(state: QuranBroadcastState): Result<Unit> {
        val clean = state.normalized()
        val path = "${QuranBroadcastState.COLLECTION}/${QuranBroadcastState.DOCUMENT}"
        return try {
            requireUserId()
            db.collection(QuranBroadcastState.COLLECTION)
                .document(QuranBroadcastState.DOCUMENT)
                .set(
                    mapOf(
                        "currentSurah" to clean.currentSurah.toLong(),
                        "currentAyah" to clean.currentAyah.toLong(),
                        "lastTimestamp" to clean.lastTimestamp.coerceAtLeast(0L),
                        "isActive" to clean.isActive,
                        "startTime" to clean.startTime,
                        "endTime" to clean.endTime,
                        "translationLang" to clean.translationLang,
                        "updatedBy" to clean.updatedBy.trim().take(160)
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuranBroadcastCheckpoint(surah: Int, ayah: Int): Result<Unit> {
        val path = "${QuranBroadcastState.COLLECTION}/${QuranBroadcastState.DOCUMENT}"
        return try {
            requireUserId()
            val ref = db.collection(QuranBroadcastState.COLLECTION)
                .document(QuranBroadcastState.DOCUMENT)
            ref.update(
                mapOf(
                    "currentSurah" to surah.coerceIn(1, 114).toLong(),
                    "currentAyah" to ayah.coerceIn(1, 286).toLong(),
                    "lastTimestamp" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // =====================================================
    // ADMOB READINESS CONFIG (app_config/ads_config)
    // =====================================================
    fun observeAdsConfig(): Flow<AdsConfig?> =
        db.collection(AdsConfig.COLLECTION)
            .document(AdsConfig.DOCUMENT)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) {
                    null
                } else {
                    AdsConfig(
                        adsEnabled = snap.getBoolean("adsEnabled") ?: false,
                        bannerEnabled = snap.getBoolean("bannerEnabled") ?: true,
                        nativeEnabled = snap.getBoolean("nativeEnabled") ?: true,
                        bannerAdUnitId = snap.getString("bannerAdUnitId").orEmpty(),
                        nativeAdUnitId = snap.getString("nativeAdUnitId").orEmpty(),
                        updatedAt = snap.getLong("updatedAt") ?: 0L
                    )
                }
            }
            .unwrapFirestoreError(OperationType.GET, "${AdsConfig.COLLECTION}/${AdsConfig.DOCUMENT}")

    suspend fun saveAdsConfig(config: AdsConfig): Result<Unit> {
        val path = "${AdsConfig.COLLECTION}/${AdsConfig.DOCUMENT}"
        return try {
            requireUserId()
            db.collection(AdsConfig.COLLECTION)
                .document(AdsConfig.DOCUMENT)
                .set(
                    mapOf(
                        "adsEnabled" to config.adsEnabled,
                        "bannerEnabled" to config.bannerEnabled,
                        "nativeEnabled" to config.nativeEnabled,
                        "bannerAdUnitId" to config.bannerAdUnitId.trim().take(200),
                        "nativeAdUnitId" to config.nativeAdUnitId.trim().take(200),
                        "updatedAt" to System.currentTimeMillis()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // =====================================================
    // LIBRARY VIDEOS (library_videos/{videoId})
    // =====================================================
    fun observeLibraryVideos(): Flow<List<VideoItem>> =
        db.collection("library_videos")
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    val title = doc.getString("title")?.trim().orEmpty()
                    val videoUrl = doc.getString("videoUrl")?.trim().orEmpty()
                    val youtubeUrl = doc.getString("youtubeUrl")?.trim().orEmpty()
                    if (title.isBlank() || (videoUrl.isBlank() && youtubeUrl.isBlank())) {
                        null
                    } else {
                        VideoItem(
                            id = doc.id,
                            title = title,
                            creator = doc.getString("creator")?.trim().orEmpty().ifBlank { "Smart Sindh" },
                            category = VideoCategory.fromKey(doc.getString("category")),
                            youtubeUrl = youtubeUrl.ifBlank { videoUrl },
                            durationLabel = doc.getString("durationLabel")?.trim().orEmpty()
                                .ifBlank { doc.getString("duration")?.trim().orEmpty() }
                                .ifBlank { "Video" },
                            description = doc.getString("description")?.trim().orEmpty(),
                            isCustom = true,
                            videoUrl = videoUrl.ifBlank { youtubeUrl },
                            thumbnailUrl = doc.getString("thumbnailUrl")?.trim().orEmpty(),
                            isDirectUpload = doc.getBoolean("isDirectUpload") ?: false
                        )
                    }
                }
            }
            .unwrapFirestoreError(OperationType.LIST, "library_videos")

    suspend fun saveLibraryVideo(video: VideoItem): Result<Unit> {
        val safeId = video.id.trim()
            .replace(Regex("[^a-zA-Z0-9_\\-]+"), "_")
            .take(120)
            .ifBlank { "vid_${System.currentTimeMillis()}" }
        val path = "library_videos/$safeId"
        val effectiveUrl = video.effectivePlayableUrl()
        return try {
            requireUserId()
            db.collection("library_videos").document(safeId).set(
                mapOf(
                    "title" to video.title.trim().take(200),
                    "creator" to video.creator.trim().take(120),
                    "category" to video.category.key,
                    "durationLabel" to video.durationLabel.trim().take(60),
                    "youtubeUrl" to video.youtubeUrl.trim().ifBlank { effectiveUrl }.take(1200),
                    "videoUrl" to video.videoUrl.trim().ifBlank { effectiveUrl }.take(1200),
                    "thumbnailUrl" to video.thumbnailUrl.trim().take(1200),
                    "description" to video.description.trim().take(1000),
                    "isDirectUpload" to video.isDirectUpload,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLibraryVideo(id: String): Result<Unit> = deleteById("library_videos", id)

    private suspend fun deleteById(collection: String, id: String): Result<Unit> {
        val path = "$collection/$id"
        return try {
            requireUserId()
            require(id.isNotBlank()) { "Document ID must not be blank" }
            db.collection(collection).document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
