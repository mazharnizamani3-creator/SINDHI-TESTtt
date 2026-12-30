package com.example.kisan.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class KisanSectionTab(val labelEn: String, val labelSd: String) {
    DASHBOARD("Home", "هوم"),
    CALENDAR("Calendar", "ڪئلينڊر"),
    WEATHER("Weather", "موسم"),
    CALCULATOR("Calculator", "حساب"),
    CROP_DOCTOR("Crop Doctor", "ڊاڪٽر"),
    MANDI("Mandi Rates", "اگهه"),
    WATER("Water", "پاڻي"),
    COMMUNITY("Community", "ڪميونٽي"),
    ACADEMY("Academy", "سکيا"),
    SUPPORT("Support", "مدد"),
    PROFILE("My Farm", "منهنجو فارم")
}

data class KisanDistrict(
    val id: String,
    val nameEn: String,
    val nameSd: String,
    val province: String = "Sindh",
    val lat: Double,
    val lon: Double
)

object KisanDistricts {
    val all: List<KisanDistrict> = listOf(
        KisanDistrict("badin", "Badin", "بدين", "Sindh", 24.6559, 68.8384),
        KisanDistrict("tando_ghulam_hyder", "Tando Ghulam Hyder", "ٽنڊو غلام حيدر", "Sindh", 25.0604, 68.7982),
        KisanDistrict("hyderabad", "Hyderabad", "حيدرآباد", "Sindh", 25.3960, 68.3578),
        KisanDistrict("mirpurkhas", "Mirpurkhas", "ميرپورخاص", "Sindh", 25.5276, 69.0159),
        KisanDistrict("sanghar", "Sanghar", "سانگهڙ", "Sindh", 26.0466, 68.9481),
        KisanDistrict("karachi", "Karachi", "ڪراچي", "Sindh", 24.8607, 67.0011),
        KisanDistrict("sukkur", "Sukkur", "سکر", "Sindh", 27.7052, 68.8574),
        KisanDistrict("larkana", "Larkana", "لاڙڪاڻو", "Sindh", 27.5590, 68.2120),
        KisanDistrict("sba", "Shaheed Benazirabad", "شهيد بينظير آباد", "Sindh", 26.2442, 68.4100),
        KisanDistrict("thatta", "Thatta", "ٺٽو", "Sindh", 24.7461, 67.9243),
        KisanDistrict("umerkot", "Umerkot", "عمرڪوٽ", "Sindh", 25.3616, 69.7362),
        KisanDistrict("tando_allahyar", "Tando Allahyar", "ٽنڊو الهيار", "Sindh", 25.4605, 68.7195),
        KisanDistrict("dadu", "Dadu", "دادو", "Sindh", 26.7319, 67.7763),
        KisanDistrict("khairpur", "Khairpur", "خيرپور", "Sindh", 27.5295, 68.7592),
        KisanDistrict("jamshoro", "Jamshoro", "ڄامشورو", "Sindh", 25.4361, 68.2802)
    )

    fun findByName(name: String): KisanDistrict =
        all.firstOrNull { it.nameEn.equals(name, ignoreCase = true) || it.id.equals(name, ignoreCase = true) }
            ?: all.first()
}

/**
 * Computes the active Mandi market dateKey resetting strictly at 7:00 AM PKT (Asia/Karachi).
 * Before 07:00 PKT, the previous market day's dateKey remains active; at/after 07:00 PKT,
 * today's dateKey becomes active so stale yesterday rates automatically clear until Admin publishes fresh rates.
 */
object MandiDateHelper {
    private val pktZone: TimeZone = TimeZone.getTimeZone("Asia/Karachi")

    fun currentActiveDateKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(pktZone).apply { timeInMillis = nowMs }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        if (hour < 7) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = pktZone }.format(cal.time)
    }

    fun formatUpdatedLabel(epochMs: Long): String {
        if (epochMs <= 0L) return "Not updated yet"
        return SimpleDateFormat("dd MMM yyyy, hh:mm a 'PKT'", Locale.US)
            .apply { timeZone = pktZone }
            .format(java.util.Date(epochMs))
    }

    fun isBeforeDailyPublishWindow(nowMs: Long = System.currentTimeMillis()): Boolean {
        val cal = Calendar.getInstance(pktZone).apply { timeInMillis = nowMs }
        return cal.get(Calendar.HOUR_OF_DAY) < 7
    }
}

data class MandiRateRecord(
    val id: String = "",
    val province: String = "Sindh",
    val district: String = "Badin",
    val marketName: String = "",
    val cropNameEn: String = "",
    val cropNameSd: String = "",
    val category: String = "Crop", // Crop, Vegetable, Fruit
    val unitLabel: String = "40 kg",
    val minPricePkr: Int = 0,
    val maxPricePkr: Int = 0,
    val modalPricePkr: Int = 0,
    val dateKey: String = MandiDateHelper.currentActiveDateKey(),
    val sourceLabel: String = "",
    val isOfficialVerified: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("province", province); put("district", district)
        put("marketName", marketName); put("cropNameEn", cropNameEn); put("cropNameSd", cropNameSd)
        put("category", category); put("unitLabel", unitLabel)
        put("minPricePkr", minPricePkr); put("maxPricePkr", maxPricePkr); put("modalPricePkr", modalPricePkr)
        put("dateKey", dateKey); put("sourceLabel", sourceLabel)
        put("isOfficialVerified", isOfficialVerified); put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): MandiRateRecord = MandiRateRecord(
            id = o.optString("id"),
            province = o.optString("province", "Sindh"),
            district = o.optString("district", "Badin"),
            marketName = o.optString("marketName"),
            cropNameEn = o.optString("cropNameEn"),
            cropNameSd = o.optString("cropNameSd"),
            category = o.optString("category", "Crop"),
            unitLabel = o.optString("unitLabel", "40 kg"),
            minPricePkr = o.optInt("minPricePkr"),
            maxPricePkr = o.optInt("maxPricePkr"),
            modalPricePkr = o.optInt("modalPricePkr"),
            dateKey = o.optString("dateKey"),
            sourceLabel = o.optString("sourceLabel"),
            isOfficialVerified = o.optBoolean("isOfficialVerified", false),
            updatedAt = o.optLong("updatedAt", 0L)
        )
    }
}

data class KisanAnnouncement(
    val id: String = "",
    val province: String = "Sindh",
    val category: String = "General", // Alert, CanalWater, Scheme, News
    val titleEn: String = "",
    val titleSd: String = "",
    val bodyEn: String = "",
    val bodySd: String = "",
    val sourceLabel: String = "",
    val isOfficialVerified: Boolean = false,
    val active: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("province", province); put("category", category)
        put("titleEn", titleEn); put("titleSd", titleSd); put("bodyEn", bodyEn); put("bodySd", bodySd)
        put("sourceLabel", sourceLabel); put("isOfficialVerified", isOfficialVerified)
        put("active", active); put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): KisanAnnouncement = KisanAnnouncement(
            id = o.optString("id"),
            province = o.optString("province", "Sindh"),
            category = o.optString("category", "General"),
            titleEn = o.optString("titleEn"),
            titleSd = o.optString("titleSd"),
            bodyEn = o.optString("bodyEn"),
            bodySd = o.optString("bodySd"),
            sourceLabel = o.optString("sourceLabel"),
            isOfficialVerified = o.optBoolean("isOfficialVerified", false),
            active = o.optBoolean("active", true),
            updatedAt = o.optLong("updatedAt", 0L)
        )
    }
}

data class FarmerProfile(
    val ownerUid: String = "",
    val fullName: String = "",
    val province: String = "Sindh",
    val district: String = "Badin",
    val village: String = "",
    val experienceYears: Int = 0,
    val landAreaAcres: Double = 0.0,
    val cultivatedCrops: List<String> = emptyList(),
    val preferredLanguage: String = "en",
    val cropNotificationsEnabled: Boolean = true,
    val quizPoints: Int = 0,
    val badges: List<String> = emptyList(),
    val lastQuizDateKey: String = "",
    val weeklyChallengeDone: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("ownerUid", ownerUid); put("fullName", fullName); put("province", province)
        put("district", district); put("village", village)
        put("experienceYears", experienceYears); put("landAreaAcres", landAreaAcres)
        put("cultivatedCrops", JSONArray(cultivatedCrops))
        put("preferredLanguage", preferredLanguage)
        put("cropNotificationsEnabled", cropNotificationsEnabled)
        put("quizPoints", quizPoints); put("badges", JSONArray(badges))
        put("lastQuizDateKey", lastQuizDateKey); put("weeklyChallengeDone", weeklyChallengeDone)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): FarmerProfile {
            val cropsArr = o.optJSONArray("cultivatedCrops") ?: JSONArray()
            val crops = buildList { for (i in 0 until cropsArr.length()) add(cropsArr.optString(i)) }.filter { it.isNotBlank() }
            val badgesArr = o.optJSONArray("badges") ?: JSONArray()
            val badges = buildList { for (i in 0 until badgesArr.length()) add(badgesArr.optString(i)) }.filter { it.isNotBlank() }
            return FarmerProfile(
                ownerUid = o.optString("ownerUid"),
                fullName = o.optString("fullName"),
                province = o.optString("province", "Sindh"),
                district = o.optString("district", "Badin"),
                village = o.optString("village"),
                experienceYears = o.optInt("experienceYears"),
                landAreaAcres = o.optDouble("landAreaAcres", 0.0),
                cultivatedCrops = crops,
                preferredLanguage = o.optString("preferredLanguage", "en"),
                cropNotificationsEnabled = o.optBoolean("cropNotificationsEnabled", true),
                quizPoints = o.optInt("quizPoints"),
                badges = badges,
                lastQuizDateKey = o.optString("lastQuizDateKey"),
                weeklyChallengeDone = o.optBoolean("weeklyChallengeDone", false),
                updatedAt = o.optLong("updatedAt", 0L)
            )
        }
    }
}

data class CropCalendarEntry(
    val id: String,
    val nameEn: String,
    val nameSd: String,
    val season: String, // Kharif, Rabi, Perennial
    val sowingWindow: String,
    val harvestingWindow: String,
    val growthStagesEn: List<String>,
    val growthStagesSd: List<String>,
    val irrigationScheduleEn: String,
    val irrigationScheduleSd: String,
    val fertilizerGuideEn: String,
    val fertilizerGuideSd: String,
    val pestReminderEn: String,
    val pestReminderSd: String,
    val waterReqMm: String,
    val seedRatePerAcreKg: Double,
    val expectedYieldPerAcreMaunds: Double
)

data class CropDiagnosisRecord(
    val id: String = "diag_${System.currentTimeMillis()}",
    val cropType: String = "",
    val symptomsInput: String = "",
    val possibleIssueEn: String = "",
    val possibleIssueSd: String = "",
    val confidenceLabel: String = "Preliminary AI Assessment",
    val symptomsEn: String = "",
    val causesEn: String = "",
    val preventionSd: String = "",
    val treatmentSd: String = "",
    val treatmentEn: String = "",
    val whenToVisitLabSd: String = "",
    val whenToVisitLabEn: String = "",
    val photoUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("cropType", cropType); put("symptomsInput", symptomsInput)
        put("possibleIssueEn", possibleIssueEn); put("possibleIssueSd", possibleIssueSd)
        put("confidenceLabel", confidenceLabel); put("symptomsEn", symptomsEn)
        put("causesEn", causesEn); put("preventionSd", preventionSd)
        put("treatmentSd", treatmentSd); put("treatmentEn", treatmentEn)
        put("whenToVisitLabSd", whenToVisitLabSd); put("whenToVisitLabEn", whenToVisitLabEn)
        put("photoUrl", photoUrl); put("createdAt", createdAt)
    }

    companion object {
        fun fromJson(o: JSONObject): CropDiagnosisRecord = CropDiagnosisRecord(
            id = o.optString("id"),
            cropType = o.optString("cropType"),
            symptomsInput = o.optString("symptomsInput"),
            possibleIssueEn = o.optString("possibleIssueEn"),
            possibleIssueSd = o.optString("possibleIssueSd"),
            confidenceLabel = o.optString("confidenceLabel", "Preliminary AI Assessment"),
            symptomsEn = o.optString("symptomsEn"),
            causesEn = o.optString("causesEn"),
            preventionSd = o.optString("preventionSd"),
            treatmentSd = o.optString("treatmentSd"),
            treatmentEn = o.optString("treatmentEn"),
            whenToVisitLabSd = o.optString("whenToVisitLabSd"),
            whenToVisitLabEn = o.optString("whenToVisitLabEn"),
            photoUrl = o.optString("photoUrl"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis())
        )
    }
}

data class KisanComment(
    val id: String,
    val authorName: String,
    val isVerifiedExpert: Boolean = false,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class KisanCommunityPost(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val province: String = "Sindh",
    val district: String = "Badin",
    val cropType: String = "General",
    val questionText: String = "",
    val photoUrl: String = "",
    val likesCount: Int = 0,
    val likedBy: List<String> = emptyList(),
    val reportsCount: Int = 0,
    val reportedBy: List<String> = emptyList(),
    val helpfulCommentId: String = "",
    val comments: List<KisanComment> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun commentsToJson(): String = JSONArray().apply {
        comments.forEach { c ->
            put(JSONObject().apply {
                put("id", c.id); put("authorName", c.authorName)
                put("isVerifiedExpert", c.isVerifiedExpert)
                put("text", c.text); put("createdAt", c.createdAt)
            })
        }
    }.toString()

    companion object {
        fun parseComments(raw: String): List<KisanComment> = try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        KisanComment(
                            id = o.optString("id"),
                            authorName = o.optString("authorName", "Farmer"),
                            isVerifiedExpert = o.optBoolean("isVerifiedExpert", false),
                            text = o.optString("text"),
                            createdAt = o.optLong("createdAt", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

data class KisanComplaint(
    val id: String = "",
    val ownerUid: String = "",
    val farmerName: String = "",
    val district: String = "",
    val contactPhone: String = "",
    val category: String = "General",
    val subject: String = "",
    val details: String = "",
    val status: String = "Submitted",
    val updatedAt: Long = System.currentTimeMillis()
)

data class KisanQuizQuestion(
    val questionEn: String,
    val questionSd: String,
    val options: List<String>,
    val correctIndex: Int
)

data class KisanAcademyGuide(
    val id: String,
    val category: String,
    val titleEn: String,
    val titleSd: String,
    val summaryEn: String,
    val summarySd: String,
    val keyStepsEn: List<String>,
    val keyStepsSd: List<String>
)
