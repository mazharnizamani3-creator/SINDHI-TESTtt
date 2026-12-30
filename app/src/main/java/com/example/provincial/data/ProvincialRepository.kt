package com.example.provincial.data

import android.content.Context
import android.util.Xml
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.net.HttpURLConnection
import java.net.URL

class ProvincialRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val auth: FirebaseAuth? get() = try { FirebaseAuth.getInstance() } catch (_: Exception) { null }
    private val db: FirebaseFirestore? get() = try { FirebaseFirestore.getInstance() } catch (_: Exception) { null }

    fun currentUid(): String? = auth?.currentUser?.uid
    fun isSignedIn(): Boolean = auth?.currentUser != null

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "id_${System.currentTimeMillis()}" }

    // -------- My Sindh Profile (offline cache + Firestore) --------
    fun loadCachedProfile(): MySindhProfile =
        prefs.getString(KEY_PROFILE, null)?.let {
            try { MySindhProfile.fromJson(JSONObject(it)) } catch (_: Exception) { null }
        } ?: MySindhProfile()

    suspend fun loadProfile(): MySindhProfile = withContext(Dispatchers.IO) {
        val local = loadCachedProfile()
        val uid = currentUid() ?: return@withContext local
        val fs = db ?: return@withContext local
        try {
            val d = fs.collection("provincial_profiles").document(uid).get().await()
            if (!d.exists()) return@withContext local.copy(ownerUid = uid)
            @Suppress("UNCHECKED_CAST")
            val remote = MySindhProfile(
                ownerUid = uid,
                district = d.getString("district") ?: local.district,
                profession = d.getString("profession") ?: local.profession,
                educationLevel = d.getString("educationLevel") ?: local.educationLevel,
                interests = (d.get("interests") as? List<String>) ?: emptyList(),
                preferredLanguage = d.getString("preferredLanguage") ?: local.preferredLanguage,
                alertTopics = (d.get("alertTopics") as? List<String>) ?: local.alertTopics,
                updatedAt = d.getLong("updatedAt") ?: System.currentTimeMillis()
            )
            prefs.edit().putString(KEY_PROFILE, remote.toJson().toString()).apply()
            remote
        } catch (_: Exception) {
            local
        }
    }

    suspend fun saveProfile(profile: MySindhProfile): Boolean = withContext(Dispatchers.IO) {
        val clean = profile.copy(ownerUid = currentUid().orEmpty(), updatedAt = System.currentTimeMillis())
        prefs.edit().putString(KEY_PROFILE, clean.toJson().toString()).apply()
        val uid = currentUid() ?: return@withContext false
        val fs = db ?: return@withContext false
        try {
            fs.collection("provincial_profiles").document(uid).set(
                mapOf(
                    "ownerUid" to uid,
                    "district" to clean.district,
                    "profession" to clean.profession,
                    "educationLevel" to clean.educationLevel,
                    "interests" to clean.interests,
                    "preferredLanguage" to clean.preferredLanguage,
                    "alertTopics" to clean.alertTopics,
                    "updatedAt" to clean.updatedAt
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    // -------- My District Directory --------
    suspend fun loadDistrictResources(district: String): List<DistrictResource> = withContext(Dispatchers.IO) {
        val fs = db ?: return@withContext emptyList()
        if (!isSignedIn()) return@withContext emptyList()
        try {
            val snap = fs.collection("district_directory")
                .whereEqualTo("district", district)
                .get()
                .await()
            snap.documents.mapNotNull { d ->
                val title = d.getString("title") ?: return@mapNotNull null
                DistrictResource(
                    id = d.id,
                    district = d.getString("district") ?: district,
                    category = d.getString("category") ?: "Office",
                    title = title,
                    addressOrPhone = d.getString("addressOrPhone").orEmpty(),
                    sourceLabel = d.getString("sourceLabel") ?: "Admin Verified",
                    isVerified = d.getBoolean("isVerified") ?: true,
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }
        } catch (_: Exception) { emptyList() }
    }

    // -------- Job Application Tracker (per user) --------
    suspend fun loadJobApplications(): List<JobApplicationRecord> = withContext(Dispatchers.IO) {
        val uid = currentUid() ?: return@withContext emptyList()
        val fs = db ?: return@withContext emptyList()
        try {
            val snap = fs.collection("job_applications").whereEqualTo("ownerUid", uid).get().await()
            snap.documents.mapNotNull { d ->
                val title = d.getString("jobTitle") ?: return@mapNotNull null
                JobApplicationRecord(
                    id = d.id,
                    ownerUid = uid,
                    jobTitle = title,
                    organization = d.getString("organization").orEmpty(),
                    district = d.getString("district").orEmpty(),
                    deadline = d.getString("deadline").orEmpty(),
                    status = d.getString("status") ?: "Saved",
                    notes = d.getString("notes").orEmpty(),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun saveJobApplication(rec: JobApplicationRecord): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = currentUid() ?: return@withContext Result.failure(IllegalStateException("Sign in to track job applications."))
        val fs = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        try {
            val id = safeId(rec.id.ifBlank { "app_${System.currentTimeMillis()}" })
            fs.collection("job_applications").document(id).set(
                mapOf(
                    "ownerUid" to uid,
                    "jobTitle" to rec.jobTitle.trim().take(200),
                    "organization" to rec.organization.trim().take(160),
                    "district" to rec.district.trim().take(80),
                    "deadline" to rec.deadline.trim().take(80),
                    "status" to rec.status,
                    "notes" to rec.notes.trim().take(1000),
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteJobApplication(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            db?.collection("job_applications")?.document(safeId(id))?.delete()?.await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // -------- Urgent Blood Requests --------
    suspend fun loadUrgentBloodRequests(): List<UrgentBloodRequest> = withContext(Dispatchers.IO) {
        val fs = db ?: return@withContext emptyList()
        if (!isSignedIn()) return@withContext emptyList()
        try {
            val snap = fs.collection("urgent_blood_requests").get().await()
            snap.documents.mapNotNull { d ->
                UrgentBloodRequest(
                    id = d.id,
                    ownerUid = d.getString("ownerUid").orEmpty(),
                    patientOrContact = d.getString("patientOrContact").orEmpty(),
                    bloodGroup = d.getString("bloodGroup") ?: "O+",
                    district = d.getString("district").orEmpty(),
                    cityTaluka = d.getString("cityTaluka").orEmpty(),
                    hospital = d.getString("hospital").orEmpty(),
                    phone = d.getString("phone").orEmpty(),
                    notes = d.getString("notes").orEmpty(),
                    fulfilled = d.getBoolean("fulfilled") ?: false,
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }.filter { !it.fulfilled }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun postUrgentBloodRequest(req: UrgentBloodRequest): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = currentUid() ?: return@withContext Result.failure(IllegalStateException("Sign in to post an urgent blood request."))
        val fs = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        try {
            val id = safeId("br_${System.currentTimeMillis()}")
            fs.collection("urgent_blood_requests").document(id).set(
                mapOf(
                    "ownerUid" to uid,
                    "patientOrContact" to req.patientOrContact.trim().take(120),
                    "bloodGroup" to req.bloodGroup,
                    "district" to req.district.trim().take(80),
                    "cityTaluka" to req.cityTaluka.trim().take(80),
                    "hospital" to req.hospital.trim().take(180),
                    "phone" to req.phone.trim().take(32),
                    "notes" to req.notes.trim().take(400),
                    "fulfilled" to false,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // -------- Labour: Skilled Worker Directory & Jobs --------
    suspend fun loadSkilledWorkers(): List<SkilledWorkerEntry> = withContext(Dispatchers.IO) {
        val fs = db ?: return@withContext emptyList()
        if (!isSignedIn()) return@withContext emptyList()
        try {
            val snap = fs.collection("skilled_workers").get().await()
            snap.documents.mapNotNull { d ->
                SkilledWorkerEntry(
                    id = d.id,
                    ownerUid = d.getString("ownerUid").orEmpty(),
                    fullName = d.getString("fullName").orEmpty(),
                    skill = d.getString("skill").orEmpty(),
                    district = d.getString("district").orEmpty(),
                    cityTaluka = d.getString("cityTaluka").orEmpty(),
                    phone = d.getString("phone").orEmpty(),
                    experienceYears = (d.getLong("experienceYears") ?: 1L).toInt(),
                    notes = d.getString("notes").orEmpty(),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun registerSkilledWorker(entry: SkilledWorkerEntry): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = currentUid() ?: return@withContext Result.failure(IllegalStateException("Sign in to register in the Skilled Worker Directory."))
        val fs = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        try {
            val id = safeId("sw_${uid}_${entry.skill}")
            fs.collection("skilled_workers").document(id).set(
                mapOf(
                    "ownerUid" to uid,
                    "fullName" to entry.fullName.trim().take(120),
                    "skill" to entry.skill.trim().take(80),
                    "district" to entry.district.trim().take(80),
                    "cityTaluka" to entry.cityTaluka.trim().take(80),
                    "phone" to entry.phone.trim().take(32),
                    "experienceYears" to entry.experienceYears.coerceIn(0, 60),
                    "notes" to entry.notes.trim().take(400),
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun loadWorkerJobs(): List<WorkerJobEntry> = withContext(Dispatchers.IO) {
        val fs = db ?: return@withContext emptyList()
        if (!isSignedIn()) return@withContext emptyList()
        try {
            val snap = fs.collection("worker_jobs").get().await()
            snap.documents.mapNotNull { d ->
                WorkerJobEntry(
                    id = d.id,
                    ownerUid = d.getString("ownerUid").orEmpty(),
                    title = d.getString("title").orEmpty(),
                    category = d.getString("category") ?: "Daily Wage",
                    district = d.getString("district").orEmpty(),
                    wageInfo = d.getString("wageInfo").orEmpty(),
                    contactPhone = d.getString("contactPhone").orEmpty(),
                    sourceLabel = d.getString("sourceLabel").orEmpty(),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) { emptyList() }
    }

    // -------- Admin RSS/Feed Manager + Pending Review Queue --------
    suspend fun loadRssFeeds(): List<RssFeedSource> = withContext(Dispatchers.IO) {
        val fs = db ?: return@withContext emptyList()
        try {
            val snap = fs.collection("rss_feeds").get().await()
            snap.documents.mapNotNull { d ->
                RssFeedSource(
                    id = d.id,
                    name = d.getString("name").orEmpty(),
                    url = d.getString("url").orEmpty(),
                    targetCategory = d.getString("targetCategory") ?: "Notice",
                    enabled = d.getBoolean("enabled") ?: true,
                    lastFetchedAt = d.getLong("lastFetchedAt") ?: 0L
                )
            }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun saveRssFeed(feed: RssFeedSource): Result<Unit> = withContext(Dispatchers.IO) {
        val fs = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        try {
            val id = safeId(feed.id.ifBlank { "feed_${System.currentTimeMillis()}" })
            fs.collection("rss_feeds").document(id).set(
                mapOf(
                    "name" to feed.name.trim(),
                    "url" to feed.url.trim(),
                    "targetCategory" to feed.targetCategory,
                    "enabled" to feed.enabled,
                    "lastFetchedAt" to feed.lastFetchedAt
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteRssFeed(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            db?.collection("rss_feeds")?.document(safeId(id))?.delete()?.await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun loadPendingQueue(): List<RssPendingItem> = withContext(Dispatchers.IO) {
        val fs = db ?: return@withContext emptyList()
        try {
            val snap = fs.collection("rss_pending_queue").get().await()
            snap.documents.mapNotNull { d ->
                RssPendingItem(
                    id = d.id,
                    feedName = d.getString("feedName").orEmpty(),
                    targetCategory = d.getString("targetCategory") ?: "Notice",
                    title = d.getString("title").orEmpty(),
                    summary = d.getString("summary").orEmpty(),
                    link = d.getString("link").orEmpty(),
                    sourcePubDate = d.getString("sourcePubDate").orEmpty(),
                    status = d.getString("status") ?: "pending",
                    fetchedAt = d.getLong("fetchedAt") ?: 0L
                )
            }.filter { it.status == "pending" }.sortedByDescending { it.fetchedAt }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun fetchFeedIntoQueue(feed: RssFeedSource): Result<Int> = withContext(Dispatchers.IO) {
        val fs = db ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))
        if (!feed.url.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Only verified HTTPS RSS feed URLs are allowed."))
        }
        try {
            val conn = (URL(feed.url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 12_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "SmartSindh/1.0")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Feed returned HTTP $code"))
            }
            val parsed = conn.inputStream.use { stream -> parseRssItems(stream, feed) }.take(12)
            conn.disconnect()
            parsed.forEach { item ->
                val docId = safeId("rss_${feed.id}_${item.title.hashCode()}")
                fs.collection("rss_pending_queue").document(docId).set(
                    mapOf(
                        "feedName" to item.feedName,
                        "targetCategory" to item.targetCategory,
                        "title" to item.title.take(200),
                        "summary" to item.summary.take(1000),
                        "link" to item.link.take(500),
                        "sourcePubDate" to item.sourcePubDate.take(100),
                        "status" to "pending",
                        "fetchedAt" to System.currentTimeMillis()
                    )
                ).await()
            }
            fs.collection("rss_feeds").document(safeId(feed.id)).update("lastFetchedAt", System.currentTimeMillis()).await()
            Result.success(parsed.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resolvePendingItem(itemId: String, status: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            db?.collection("rss_pending_queue")?.document(safeId(itemId))?.update("status", status)?.await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    private fun parseRssItems(stream: java.io.InputStream, feed: RssFeedSource): List<RssPendingItem> {
        val out = mutableListOf<RssPendingItem>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(stream, null)
        var event = parser.eventType
        var insideItem = false
        var title = ""
        var desc = ""
        var link = ""
        var pubDate = ""
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name.lowercase()) {
                    "item", "entry" -> {
                        insideItem = true
                        title = ""; desc = ""; link = ""; pubDate = ""
                    }
                    "title" -> if (insideItem) title = parser.nextText().trim()
                    "description", "summary" -> if (insideItem) desc = parser.nextText().replace(Regex("<[^>]+>"), "").trim()
                    "link" -> if (insideItem) link = parser.getAttributeValue(null, "href") ?: parser.nextText().trim()
                    "pubdate", "updated" -> if (insideItem) pubDate = parser.nextText().trim()
                }
                XmlPullParser.END_TAG -> if (insideItem && (parser.name.equals("item", true) || parser.name.equals("entry", true))) {
                    insideItem = false
                    if (title.isNotBlank()) {
                        out.add(
                            RssPendingItem(
                                feedName = feed.name,
                                targetCategory = feed.targetCategory,
                                title = title,
                                summary = desc,
                                link = link,
                                sourcePubDate = pubDate
                            )
                        )
                    }
                }
            }
            event = parser.next()
        }
        return out
    }

    companion object {
        private const val PREFS_NAME = "smart_sindh_provincial_prefs"
        private const val KEY_PROFILE = "my_sindh_profile_json"
    }
}
