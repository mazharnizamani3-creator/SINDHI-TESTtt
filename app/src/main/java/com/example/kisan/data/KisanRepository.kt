package com.example.kisan.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class KisanRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val auth: FirebaseAuth? get() = try { FirebaseAuth.getInstance() } catch (_: Exception) { null }
    private val db: FirebaseFirestore? get() = try { FirebaseFirestore.getInstance() } catch (_: Exception) { null }
    private val storage: FirebaseStorage? get() = try { FirebaseStorage.getInstance() } catch (_: Exception) { null }

    fun currentUid(): String? = auth?.currentUser?.uid
    fun isSignedIn(): Boolean = auth?.currentUser != null

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "id_${System.currentTimeMillis()}" }

    private fun readList(key: String): List<JSONObject> = try {
        val arr = JSONArray(prefs.getString(key, "[]") ?: "[]")
        buildList { for (i in 0 until arr.length()) arr.optJSONObject(i)?.let(::add) }
    } catch (_: Exception) { emptyList() }

    private fun writeList(key: String, list: List<JSONObject>) {
        prefs.edit().putString(key, JSONArray(list).toString()).apply()
    }

    // -------- Selected District / Language --------
    fun loadSelectedDistrict(): String = prefs.getString(KEY_DISTRICT, "Badin") ?: "Badin"
    fun saveSelectedDistrict(name: String) { prefs.edit().putString(KEY_DISTRICT, name).apply() }

    fun loadSindhiMode(): Boolean = prefs.getBoolean(KEY_SINDHI_MODE, false)
    fun saveSindhiMode(enabled: Boolean) { prefs.edit().putBoolean(KEY_SINDHI_MODE, enabled).apply() }

    // -------- Mandi Rates (Auto Reset @ 7:00 AM PKT via dateKey) --------
    suspend fun loadMandiRates(province: String = "Sindh"): List<MandiRateRecord> = withContext(Dispatchers.IO) {
        val local = readList(KEY_MANDI).map(MandiRateRecord::fromJson)
        val firestore = db ?: return@withContext local
        if (!isSignedIn()) return@withContext local
        try {
            val snap = firestore.collection("kisan_mandi_rates")
                .whereEqualTo("province", province)
                .get()
                .await()
            val remote = snap.documents.mapNotNull { d ->
                val cropEn = d.getString("cropNameEn") ?: return@mapNotNull null
                MandiRateRecord(
                    id = d.id,
                    province = d.getString("province") ?: province,
                    district = d.getString("district").orEmpty(),
                    marketName = d.getString("marketName").orEmpty(),
                    cropNameEn = cropEn,
                    cropNameSd = d.getString("cropNameSd").orEmpty(),
                    category = d.getString("category") ?: "Crop",
                    unitLabel = d.getString("unitLabel") ?: "40 kg",
                    minPricePkr = (d.getLong("minPricePkr") ?: 0L).toInt(),
                    maxPricePkr = (d.getLong("maxPricePkr") ?: 0L).toInt(),
                    modalPricePkr = (d.getLong("modalPricePkr") ?: 0L).toInt(),
                    dateKey = d.getString("dateKey").orEmpty(),
                    sourceLabel = d.getString("sourceLabel").orEmpty(),
                    isOfficialVerified = d.getBoolean("isOfficialVerified") ?: false,
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }.sortedByDescending { it.updatedAt }
            writeList(KEY_MANDI, remote.map { it.toJson() })
            remote
        } catch (e: Exception) {
            Log.w(TAG, "loadMandiRates fallback: ${e.message}")
            local
        }
    }

    suspend fun saveMandiRate(rate: MandiRateRecord): Result<Unit> = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
        try {
            val docId = safeId(rate.id.ifBlank { "${rate.district}_${rate.cropNameEn}_${rate.dateKey}" })
            val payload = mapOf(
                "province" to rate.province,
                "district" to rate.district,
                "marketName" to rate.marketName.ifBlank { "${rate.district} Sabzi/Grain Mandi" },
                "cropNameEn" to rate.cropNameEn.trim(),
                "cropNameSd" to rate.cropNameSd.trim(),
                "category" to rate.category,
                "unitLabel" to rate.unitLabel,
                "minPricePkr" to rate.minPricePkr,
                "maxPricePkr" to rate.maxPricePkr,
                "modalPricePkr" to rate.modalPricePkr,
                "dateKey" to rate.dateKey.ifBlank { MandiDateHelper.currentActiveDateKey() },
                "sourceLabel" to rate.sourceLabel.ifBlank { "Admin Verified Entry" },
                "isOfficialVerified" to rate.isOfficialVerified,
                "updatedAt" to System.currentTimeMillis()
            )
            firestore.collection("kisan_mandi_rates").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMandiRate(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            db?.collection("kisan_mandi_rates")?.document(safeId(id))?.delete()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // -------- Official Announcements / Canal Updates --------
    suspend fun loadAnnouncements(): List<KisanAnnouncement> = withContext(Dispatchers.IO) {
        val local = readList(KEY_ANNOUNCEMENTS).map(KisanAnnouncement::fromJson)
        val firestore = db ?: return@withContext local
        if (!isSignedIn()) return@withContext local
        try {
            val snap = firestore.collection("kisan_announcements").get().await()
            val remote = snap.documents.mapNotNull { d ->
                val title = d.getString("titleEn") ?: return@mapNotNull null
                KisanAnnouncement(
                    id = d.id,
                    province = d.getString("province") ?: "Sindh",
                    category = d.getString("category") ?: "General",
                    titleEn = title,
                    titleSd = d.getString("titleSd").orEmpty(),
                    bodyEn = d.getString("bodyEn").orEmpty(),
                    bodySd = d.getString("bodySd").orEmpty(),
                    sourceLabel = d.getString("sourceLabel").orEmpty(),
                    isOfficialVerified = d.getBoolean("isOfficialVerified") ?: false,
                    active = d.getBoolean("active") ?: true,
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }.filter { it.active }.sortedByDescending { it.updatedAt }
            writeList(KEY_ANNOUNCEMENTS, remote.map { it.toJson() })
            remote
        } catch (e: Exception) {
            Log.w(TAG, "loadAnnouncements fallback: ${e.message}")
            local
        }
    }

    suspend fun saveAnnouncement(item: KisanAnnouncement): Result<Unit> = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
        try {
            val id = safeId(item.id.ifBlank { "ann_${System.currentTimeMillis()}" })
            firestore.collection("kisan_announcements").document(id).set(
                mapOf(
                    "province" to item.province,
                    "category" to item.category,
                    "titleEn" to item.titleEn.trim(),
                    "titleSd" to item.titleSd.trim(),
                    "bodyEn" to item.bodyEn.trim(),
                    "bodySd" to item.bodySd.trim(),
                    "sourceLabel" to item.sourceLabel.trim(),
                    "isOfficialVerified" to item.isOfficialVerified,
                    "active" to item.active,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            db?.collection("kisan_announcements")?.document(safeId(id))?.delete()?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // -------- Farmer Profile & Leaderboard --------
    suspend fun loadFarmerProfile(): FarmerProfile = withContext(Dispatchers.IO) {
        val local = prefs.getString(KEY_PROFILE, null)?.let {
            try { FarmerProfile.fromJson(JSONObject(it)) } catch (_: Exception) { null }
        } ?: FarmerProfile(district = loadSelectedDistrict())
        val uid = currentUid() ?: return@withContext local
        val firestore = db ?: return@withContext local
        try {
            val d = firestore.collection("kisan_profiles").document(uid).get().await()
            if (!d.exists()) return@withContext local.copy(ownerUid = uid)
            @Suppress("UNCHECKED_CAST")
            val remote = FarmerProfile(
                ownerUid = uid,
                fullName = d.getString("fullName").orEmpty(),
                province = d.getString("province") ?: "Sindh",
                district = d.getString("district") ?: "Badin",
                village = d.getString("village").orEmpty(),
                experienceYears = (d.getLong("experienceYears") ?: 0L).toInt(),
                landAreaAcres = d.getDouble("landAreaAcres") ?: 0.0,
                cultivatedCrops = (d.get("cultivatedCrops") as? List<String>) ?: emptyList(),
                preferredLanguage = d.getString("preferredLanguage") ?: "en",
                cropNotificationsEnabled = d.getBoolean("cropNotificationsEnabled") ?: true,
                quizPoints = (d.getLong("quizPoints") ?: 0L).toInt(),
                badges = (d.get("badges") as? List<String>) ?: emptyList(),
                lastQuizDateKey = d.getString("lastQuizDateKey").orEmpty(),
                weeklyChallengeDone = d.getBoolean("weeklyChallengeDone") ?: false,
                updatedAt = d.getLong("updatedAt") ?: 0L
            )
            prefs.edit().putString(KEY_PROFILE, remote.toJson().toString()).apply()
            remote
        } catch (_: Exception) {
            local
        }
    }

    suspend fun saveFarmerProfile(profile: FarmerProfile): Boolean = withContext(Dispatchers.IO) {
        val updated = profile.copy(ownerUid = currentUid().orEmpty(), updatedAt = System.currentTimeMillis())
        prefs.edit().putString(KEY_PROFILE, updated.toJson().toString()).apply()
        saveSelectedDistrict(updated.district)
        val uid = currentUid() ?: return@withContext false
        val firestore = db ?: return@withContext false
        try {
            firestore.collection("kisan_profiles").document(uid).set(
                mapOf(
                    "ownerUid" to uid,
                    "fullName" to updated.fullName.take(120),
                    "province" to updated.province,
                    "district" to updated.district,
                    "village" to updated.village.take(120),
                    "experienceYears" to updated.experienceYears,
                    "landAreaAcres" to updated.landAreaAcres,
                    "cultivatedCrops" to updated.cultivatedCrops,
                    "preferredLanguage" to updated.preferredLanguage,
                    "cropNotificationsEnabled" to updated.cropNotificationsEnabled,
                    "quizPoints" to updated.quizPoints,
                    "badges" to updated.badges,
                    "lastQuizDateKey" to updated.lastQuizDateKey,
                    "weeklyChallengeDone" to updated.weeklyChallengeDone,
                    "updatedAt" to updated.updatedAt
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun loadTopFarmerOfWeek(): FarmerProfile? = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext null
        if (!isSignedIn()) return@withContext null
        try {
            val snap = firestore.collection("kisan_profiles").get().await()
            snap.documents.mapNotNull { d ->
                val name = d.getString("fullName")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                FarmerProfile(
                    ownerUid = d.id,
                    fullName = name,
                    district = d.getString("district").orEmpty(),
                    quizPoints = (d.getLong("quizPoints") ?: 0L).toInt()
                )
            }.filter { it.quizPoints > 0 }.maxByOrNull { it.quizPoints }
        } catch (_: Exception) { null }
    }

    // -------- AI Crop Doctor Diagnosis History --------
    suspend fun loadDiagnoses(): List<CropDiagnosisRecord> = withContext(Dispatchers.IO) {
        val local = readList(KEY_DIAGNOSES).map(CropDiagnosisRecord::fromJson)
        val uid = currentUid() ?: return@withContext local.sortedByDescending { it.createdAt }
        val firestore = db ?: return@withContext local
        try {
            val snap = firestore.collection("kisan_diagnoses").whereEqualTo("ownerUid", uid).get().await()
            val remote = snap.documents.mapNotNull { d ->
                val raw = d.getString("jsonPayload") ?: return@mapNotNull null
                try { CropDiagnosisRecord.fromJson(JSONObject(raw)) } catch (_: Exception) { null }
            }
            val merged = (remote + local).associateBy { it.id }.values.sortedByDescending { it.createdAt }
            writeList(KEY_DIAGNOSES, merged.map { it.toJson() })
            merged
        } catch (_: Exception) {
            local.sortedByDescending { it.createdAt }
        }
    }

    suspend fun saveDiagnosis(record: CropDiagnosisRecord): Boolean = withContext(Dispatchers.IO) {
        val list = readList(KEY_DIAGNOSES).map(CropDiagnosisRecord::fromJson).toMutableList()
        list.removeAll { it.id == record.id }
        list.add(0, record)
        writeList(KEY_DIAGNOSES, list.take(50).map { it.toJson() })
        val uid = currentUid() ?: return@withContext false
        val firestore = db ?: return@withContext false
        try {
            firestore.collection("kisan_diagnoses").document(safeId(record.id)).set(
                mapOf(
                    "ownerUid" to uid,
                    "cropType" to record.cropType.take(80),
                    "jsonPayload" to record.toJson().toString(),
                    "updatedAt" to record.createdAt
                )
            ).await()
            true
        } catch (_: Exception) { false }
    }

    // -------- Photo Upload Helper --------
    suspend fun uploadCropPhoto(bytes: ByteArray, prefix: String): String? = withContext(Dispatchers.IO) {
        val uid = currentUid() ?: return@withContext null
        val st = storage ?: return@withContext null
        try {
            val ref = st.reference.child("kisan_photos/$uid/${safeId(prefix)}_${System.currentTimeMillis()}.jpg")
            val meta = StorageMetadata.Builder().setContentType("image/jpeg").build()
            ref.putBytes(bytes, meta).await()
            ref.downloadUrl.await().toString()
        } catch (_: Exception) { null }
    }

    // -------- Community Q&A --------
    suspend fun loadCommunityPosts(): List<KisanCommunityPost> = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext emptyList()
        if (!isSignedIn()) return@withContext emptyList()
        try {
            val snap = firestore.collection("kisan_community_posts").get().await()
            snap.documents.mapNotNull { d ->
                val q = d.getString("questionText") ?: return@mapNotNull null
                @Suppress("UNCHECKED_CAST")
                KisanCommunityPost(
                    id = d.id,
                    authorUid = d.getString("authorUid").orEmpty(),
                    authorName = d.getString("authorName") ?: "Farmer",
                    province = d.getString("province") ?: "Sindh",
                    district = d.getString("district") ?: "Badin",
                    cropType = d.getString("cropType") ?: "General",
                    questionText = q,
                    photoUrl = d.getString("photoUrl").orEmpty(),
                    likesCount = (d.getLong("likesCount") ?: 0L).toInt(),
                    likedBy = (d.get("likedBy") as? List<String>) ?: emptyList(),
                    reportsCount = (d.getLong("reportsCount") ?: 0L).toInt(),
                    reportedBy = (d.get("reportedBy") as? List<String>) ?: emptyList(),
                    helpfulCommentId = d.getString("helpfulCommentId").orEmpty(),
                    comments = KisanCommunityPost.parseComments(d.getString("commentsJson").orEmpty()),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun createCommunityPost(post: KisanCommunityPost): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = currentUid() ?: return@withContext Result.failure(IllegalStateException("Please sign in to post in Kisan Community."))
        val firestore = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
        try {
            val id = safeId("post_${System.currentTimeMillis()}")
            firestore.collection("kisan_community_posts").document(id).set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to post.authorName.ifBlank { "Sindh Farmer" }.take(100),
                    "province" to post.province,
                    "district" to post.district,
                    "cropType" to post.cropType,
                    "questionText" to post.questionText.trim().take(2400),
                    "photoUrl" to post.photoUrl,
                    "likesCount" to 0,
                    "likedBy" to emptyList<String>(),
                    "reportsCount" to 0,
                    "reportedBy" to emptyList<String>(),
                    "helpfulCommentId" to "",
                    "commentsJson" to "[]",
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateCommunityPostInteraction(post: KisanCommunityPost): Result<Unit> = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
        try {
            firestore.collection("kisan_community_posts").document(safeId(post.id)).update(
                mapOf(
                    "likesCount" to post.likesCount,
                    "likedBy" to post.likedBy,
                    "reportsCount" to post.reportsCount,
                    "reportedBy" to post.reportedBy,
                    "helpfulCommentId" to post.helpfulCommentId,
                    "commentsJson" to post.commentsToJson(),
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            db?.collection("kisan_community_posts")?.document(safeId(postId))?.delete()?.await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // -------- Complaints --------
    suspend fun submitComplaint(complaint: KisanComplaint): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = currentUid() ?: return@withContext Result.failure(IllegalStateException("Please sign in to submit a complaint."))
        val firestore = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))
        try {
            val id = safeId("cmp_${System.currentTimeMillis()}")
            firestore.collection("kisan_complaints").document(id).set(
                mapOf(
                    "ownerUid" to uid,
                    "farmerName" to complaint.farmerName.trim().take(120),
                    "district" to complaint.district.trim().take(80),
                    "contactPhone" to complaint.contactPhone.trim().take(32),
                    "category" to complaint.category,
                    "subject" to complaint.subject.trim().take(180),
                    "details" to complaint.details.trim().take(2800),
                    "status" to "Submitted",
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun loadComplaints(): List<KisanComplaint> = withContext(Dispatchers.IO) {
        val firestore = db ?: return@withContext emptyList()
        if (!isSignedIn()) return@withContext emptyList()
        try {
            val snap = firestore.collection("kisan_complaints").get().await()
            snap.documents.mapNotNull { d ->
                KisanComplaint(
                    id = d.id,
                    ownerUid = d.getString("ownerUid").orEmpty(),
                    farmerName = d.getString("farmerName").orEmpty(),
                    district = d.getString("district").orEmpty(),
                    contactPhone = d.getString("contactPhone").orEmpty(),
                    category = d.getString("category") ?: "General",
                    subject = d.getString("subject").orEmpty(),
                    details = d.getString("details").orEmpty(),
                    status = d.getString("status") ?: "Submitted",
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) { emptyList() }
    }

    companion object {
        private const val TAG = "KisanRepository"
        private const val PREFS_NAME = "smart_sindh_kisan_cache"
        private const val KEY_DISTRICT = "kisan_district"
        private const val KEY_SINDHI_MODE = "kisan_sindhi_mode"
        private const val KEY_MANDI = "kisan_mandi_cache"
        private const val KEY_ANNOUNCEMENTS = "kisan_ann_cache"
        private const val KEY_PROFILE = "kisan_profile_cache"
        private const val KEY_DIAGNOSES = "kisan_diag_cache"
    }
}
