package com.example.provincial.data

import org.json.JSONArray
import org.json.JSONObject

enum class ProvincialLang(val code: String, val label: String, val isRtl: Boolean) {
    EN("en", "English", false),
    SD("sd", "سنڌي", true),
    UR("ur", "اردو", true);

    companion object {
        fun fromCode(code: String): ProvincialLang =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class UserProfession(val labelEn: String, val labelSd: String, val labelUr: String) {
    STUDENT("Student", "شاگرد", "طالب علم"),
    TEACHER("Teacher", "استاد", "استاد"),
    FARMER("Farmer", "هارِي / ڪسان", "کسان"),
    LABOURER("Labourer", "مزدور", "مزدور"),
    JOB_SEEKER("Job Seeker", "نوڪري ڳوليندڙ", "ملازمت کے متلاشی"),
    BUSINESS_OWNER("Business / Shopkeeper", "واپاري / دڪاندار", "کاروبار / دکاندار"),
    WOMAN_ENTREPRENEUR("Woman Entrepreneur", "عورت ڪاروباري", "خاتون کاروباری"),
    SENIOR_CITIZEN("Senior Citizen", "بزرگ شهري", "بزرگ شہری"),
    CITIZEN("Citizen", "شهري", "شہری");

    fun label(lang: ProvincialLang): String = when (lang) {
        ProvincialLang.EN -> labelEn
        ProvincialLang.SD -> labelSd
        ProvincialLang.UR -> labelUr
    }

    companion object {
        fun fromName(raw: String): UserProfession =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.labelEn.equals(raw, ignoreCase = true) }
                ?: CITIZEN
    }
}

enum class ProvincialSection(val titleEn: String, val titleSd: String, val titleUr: String) {
    EXPLORE_HUB("Explore Services", "سڀ سهولتون", "تمام خدمات"),
    MY_SINDH("My Sindh Profile", "منهنجي سنڌ پروفائيل", "میرا سندھ پروفائل"),
    MY_DISTRICT("My District", "منهنجو ضلعو", "میرا ضلع"),
    JOBS_PORTAL("Jobs & Career", "نوڪريون ۽ ڪيريئر", "ملازمتیں اور کیریئر"),
    STUDENT_ZONE("Student Zone", "شاگرد زون", "اسٹوڈنٹ زون"),
    HEALTH_BLOOD("Health & Blood", "صحت ۽ رت عطيو", "صحت اور بلڈ"),
    CITIZEN_SERVICES("Govt Services", "سرڪاري سهولتون", "سرکاری خدمات"),
    BUSINESS_HUB("Business Hub", "ڪاروبار هب", "بزنس ہب"),
    LABOUR_ZONE("Labour Zone", "مزدور زون", "مزدور زون"),
    WOMEN_ZONE("Women Zone", "عورتن جو زون", "خواتین زون"),
    LIVESTOCK("Livestock Care", "مال ۽ پولٽري", "مویشی اور پولٹری"),
    SINDH_AI("Sindh AI", "سنڌ AI", "سندھ AI"),
    ALERTS("Smart Alerts", "سمارٽ الرٽس", "اسمارٹ الرٹس");

    fun title(lang: ProvincialLang): String = when (lang) {
        ProvincialLang.EN -> titleEn
        ProvincialLang.SD -> titleSd
        ProvincialLang.UR -> titleUr
    }
}

data class SindhDistrictInfo(
    val id: String,
    val nameEn: String,
    val nameSd: String,
    val division: String,
    val lat: Double,
    val lon: Double
)

data class MySindhProfile(
    val ownerUid: String = "",
    val district: String = "Hyderabad",
    val profession: String = UserProfession.CITIZEN.name,
    val educationLevel: String = "Graduate",
    val interests: List<String> = emptyList(),
    val preferredLanguage: String = "en",
    val alertTopics: List<String> = listOf("Govt Jobs", "Weather/Rain Alerts", "Health/Blood Alerts"),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("ownerUid", ownerUid)
        put("district", district)
        put("profession", profession)
        put("educationLevel", educationLevel)
        put("interests", JSONArray(interests))
        put("preferredLanguage", preferredLanguage)
        put("alertTopics", JSONArray(alertTopics))
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): MySindhProfile {
            val ints = o.optJSONArray("interests") ?: JSONArray()
            val topics = o.optJSONArray("alertTopics") ?: JSONArray()
            return MySindhProfile(
                ownerUid = o.optString("ownerUid"),
                district = o.optString("district", "Hyderabad"),
                profession = o.optString("profession", UserProfession.CITIZEN.name),
                educationLevel = o.optString("educationLevel", "Graduate"),
                interests = buildList { for (i in 0 until ints.length()) add(ints.optString(i)) }.filter { it.isNotBlank() },
                preferredLanguage = o.optString("preferredLanguage", "en"),
                alertTopics = buildList { for (i in 0 until topics.length()) add(topics.optString(i)) }.filter { it.isNotBlank() },
                updatedAt = o.optLong("updatedAt", 0L)
            )
        }
    }
}

data class DistrictResource(
    val id: String = "",
    val district: String = "",
    val category: String = "Office", // Hospital, Office, Event, Emergency, Job
    val title: String = "",
    val addressOrPhone: String = "",
    val sourceLabel: String = "Verified Official",
    val isVerified: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

data class JobApplicationRecord(
    val id: String = "",
    val ownerUid: String = "",
    val jobTitle: String = "",
    val organization: String = "",
    val district: String = "",
    val deadline: String = "",
    val status: String = "Saved", // Saved, Applied, Interview, Offer, Closed
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class UrgentBloodRequest(
    val id: String = "",
    val ownerUid: String = "",
    val patientOrContact: String = "",
    val bloodGroup: String = "O+",
    val district: String = "Hyderabad",
    val cityTaluka: String = "",
    val hospital: String = "",
    val phone: String = "",
    val notes: String = "",
    val fulfilled: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

data class HealthcareEntry(
    val name: String,
    val district: String,
    val type: String, // Government, Private, Emergency
    val phone: String,
    val address: String
)

data class CitizenServiceGuide(
    val id: String,
    val titleEn: String,
    val titleSd: String,
    val department: String,
    val officialUrl: String,
    val stepsEn: List<String>,
    val stepsSd: List<String>,
    val requiredDocs: List<String>
)

data class SkilledWorkerEntry(
    val id: String = "",
    val ownerUid: String = "",
    val fullName: String = "",
    val skill: String = "Electrician",
    val district: String = "Hyderabad",
    val cityTaluka: String = "",
    val phone: String = "",
    val experienceYears: Int = 1,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class WorkerJobEntry(
    val id: String = "",
    val ownerUid: String = "",
    val title: String = "",
    val category: String = "Daily Wage", // Daily Wage, Factory, Construction, Driving
    val district: String = "Hyderabad",
    val wageInfo: String = "",
    val contactPhone: String = "",
    val sourceLabel: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class WomenResourceItem(
    val titleEn: String,
    val titleSd: String,
    val category: String,
    val descriptionEn: String,
    val descriptionSd: String,
    val actionInfo: String
)

data class LivestockGuide(
    val id: String,
    val animalEn: String,
    val animalSd: String,
    val careTipsEn: String,
    val careTipsSd: String,
    val vaccinationSchedule: String,
    val emergencySignEn: String
)

data class RssFeedSource(
    val id: String = "",
    val name: String = "",
    val url: String = "",
    val targetCategory: String = "Notice", // Notice, Govt Job, Scholarship
    val enabled: Boolean = true,
    val lastFetchedAt: Long = 0L
)

data class RssPendingItem(
    val id: String = "",
    val feedName: String = "",
    val targetCategory: String = "Notice",
    val title: String = "",
    val summary: String = "",
    val link: String = "",
    val sourcePubDate: String = "",
    val status: String = "pending", // pending, approved, rejected
    val fetchedAt: Long = System.currentTimeMillis()
)

data class SindhAiMessage(
    val id: String = "msg_${System.currentTimeMillis()}",
    val isUser: Boolean,
    val text: String,
    val category: String = "General",
    val timestampMs: Long = System.currentTimeMillis()
)

object AlertTopics {
    val all = listOf(
        "Govt Jobs",
        "Private Jobs",
        "Scholarships",
        "Weather/Rain Alerts",
        "Agriculture Updates",
        "Health/Blood Alerts",
        "Cultural Events"
    )
}
