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
        val email = user.email?.trim()?.lowercase().orEmpty()
        return user.isEmailVerified && email in SMART_SINDH_ADMIN_EMAILS
    }

    suspend fun upsertUserProfile(displayName: String, photoUrl: String?, languageCode: String): Result<Unit> {
        val uid = auth?.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val ref = db.collection("users").document(uid)
            val existing = ref.get().await()
            if (existing.exists()) {
                val payload = mapOf(
                    "displayName" to displayName.trim().ifBlank { "Smart Sindh User" }.take(100),
                    "photoUrl" to photoUrl?.take(500),
                    "preferredLanguage" to if (languageCode == "en") "en" else "sd",
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(payload).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().ifBlank { "Smart Sindh User" }.take(100),
                    "photoUrl" to photoUrl?.take(500),
                    "role" to "student",
                    "preferredLanguage" to if (languageCode == "en") "en" else "sd",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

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
