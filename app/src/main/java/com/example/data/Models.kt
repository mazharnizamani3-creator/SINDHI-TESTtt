package com.example.data

enum class AppLanguage(val code: String, val nativeLabel: String, val englishLabel: String) {
    SINDHI("sd", "سنڌي", "Sindhi"),
    ENGLISH("en", "English", "English");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: SINDHI
    }
}

enum class SubjectId(
    val titleSd: String,
    val titleEn: String,
    val subtitleSd: String,
    val subtitleEn: String
) {
    SINDHI("سنڌي", "Sindhi", "گرامر ۽ ادب", "Grammar & Literature"),
    ENGLISH("English", "English", "گرامر ۽ لفظي ذخيرو", "Grammar & Vocabulary"),
    GENERAL_KNOWLEDGE("جنرل نالج", "General Knowledge", "دنيا ۽ پاڪستان", "World & Pakistan"),
    MATHEMATICS("رياضي", "Mathematics", "انگ ۽ فارمولا", "Numbers & Formulas"),
    SCIENCE("سائنس", "Science", "حياتيات ۽ فزڪس", "Biology & Physics"),
    COMPUTER("ڪمپيوٽر", "Computer", "آءِ ٽي ۽ ٽيڪنالاجي", "IT & Technology"),
    PAKISTAN_STUDIES("پاڪستان اسٽڊيز", "Pakistan Studies", "تاريخ ۽ جاگرافي", "History & Geography"),
    ISLAMIAT("اسلاميات", "Islamiat", "اسلامي معلومات", "Islamic Knowledge");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) titleSd else titleEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) subtitleSd else subtitleEn
}

enum class ExamCategoryId(
    val titleSd: String,
    val titleEn: String,
    val subtitleSd: String,
    val subtitleEn: String
) {
    STS("STS", "STS", "سيبا ٽيسٽنگ سروس", "SIBA Testing Service"),
    SPSC("SPSC", "SPSC", "سنڌ پبلڪ سروس ڪميشن", "Sindh Public Service Comm."),
    SINDH_POLICE("Sindh Police", "Sindh Police", "ڪانسٽيبل ۽ اي ايس آءِ", "Constable & ASI Exams"),
    TEACHING("Teaching", "Teaching", "پي ايس ٽي، جي اي ايس ٽي", "PST, JEST & HST"),
    IBA_SUKKUR("IBA Sukkur", "IBA Sukkur", "داخلا ۽ جاب ٽيسٽ", "Entry & Screening Tests"),
    OTHER_GOVT("ٻيا سرڪاري امتحان", "Other Govt Exams", "مختلف کاتا", "Federal & Provincial");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) titleSd else titleEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) subtitleSd else subtitleEn
}

enum class QuizMode {
    MCQS_PRACTICE,
    MOCK_TEST,
    PAST_PAPERS,
    BOOKMARKS,
    AI_GENERATED
}

enum class ScienceNoteCategory(
    val titleSd: String,
    val titleEn: String,
    val gradeLabel: String
) {
    GENERAL_SCIENCE("جنرل سائنس", "General Science", "6–8"),
    BIOLOGY("حياتيات (Biology)", "Biology", "9–10"),
    CHEMISTRY("ڪيميا (Chemistry)", "Chemistry", "9–10"),
    PHYSICS("طبعيات (Physics)", "Physics", "9–10");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) titleSd else titleEn
}

enum class SindhCity(
    val nameEn: String,
    val nameSd: String,
    val lat: Double,
    val lon: Double
) {
    JAMSHORO("Jamshoro", "ڄامشورو", 25.4304, 68.2809),
    HYDERABAD("Hyderabad", "حيدرآباد", 25.3960, 68.3578),
    TANDO_GHULAM_HYDER("Tando Ghulam Hyder", "ٽنڊو غلام حيدر", 25.1256, 68.7042),
    KARACHI("Karachi", "ڪراچي", 24.8607, 67.0011),
    SUKKUR("Sukkur", "سکر", 27.7052, 68.8574),
    LARKANA("Larkana", "لاڙڪاڻو", 27.5570, 68.2028);

    fun displayName(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) nameSd else nameEn
}

data class LocationPlace(
    val id: String,
    val nameEn: String,
    val nameSd: String,
    val region: String,
    val lat: Double,
    val lon: Double
) {
    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) nameSd.ifBlank { nameEn } else nameEn.ifBlank { nameSd }
}

object SindhQuickLocations {
    val all: List<LocationPlace> = listOf(
        LocationPlace("sohrab_khan_nizamani", "Village Sohrab Khan Nizamani", "ڳوٺ سهراب خان نظاماڻي", "Tando Muhammad Khan, Sindh", 25.0950, 68.7200),
        LocationPlace("kario_ghanwer", "Kario Ghanwer", "ڪاريو گهنور", "Badin, Sindh", 24.8126, 68.6152),
        LocationPlace("tando_ghulam_hyder", "Tando Ghulam Hyder", "ٽنڊو غلام حيدر", "Tando Muhammad Khan, Sindh", 25.1256, 68.7042),
        LocationPlace("badin", "Badin", "بدين", "Sindh, Pakistan", 24.6559, 68.8384),
        LocationPlace("tando_muhammad_khan", "Tando Muhammad Khan", "ٽنڊو محمد خان", "Sindh, Pakistan", 25.1239, 68.5389),
        LocationPlace("tando_allahyar", "Tando Allahyar", "ٽنڊو الهيار", "Sindh, Pakistan", 25.4605, 68.7195),
        LocationPlace("hyderabad", "Hyderabad", "حيدرآباد", "Sindh, Pakistan", 25.3960, 68.3578),
        LocationPlace("jamshoro", "Jamshoro", "ڄامشورو", "Sindh, Pakistan", 25.4304, 68.2809),
        LocationPlace("karachi", "Karachi", "ڪراچي", "Sindh, Pakistan", 24.8607, 67.0011),
        LocationPlace("sukkur", "Sukkur", "سکر", "Sindh, Pakistan", 27.7052, 68.8574),
        LocationPlace("larkana", "Larkana", "لاڙڪاڻو", "Sindh, Pakistan", 27.5570, 68.2028),
        LocationPlace("mirpurkhas", "Mirpurkhas", "ميرپورخاص", "Sindh, Pakistan", 25.5276, 69.0159),
        LocationPlace("nawabshah", "Nawabshah", "نوابشاهه (شهيد بينظير آباد)", "Sindh, Pakistan", 26.2442, 68.4100),
        LocationPlace("thatta", "Thatta", "ٺٽو", "Sindh, Pakistan", 24.7475, 67.9235),
        LocationPlace("khairpur", "Khairpur", "خيرپور", "Sindh, Pakistan", 27.5295, 68.7592),
        LocationPlace("dadu", "Dadu", "دادو", "Sindh, Pakistan", 26.7319, 67.7750),
        LocationPlace("shikarpur", "Shikarpur", "شڪارپور", "Sindh, Pakistan", 27.9556, 68.6382),
        LocationPlace("jacobabad", "Jacobabad", "جيڪب آباد", "Sindh, Pakistan", 28.2819, 68.4376),
        LocationPlace("umerkot", "Umerkot", "عمرڪوٽ", "Sindh, Pakistan", 25.3616, 69.7362),
        LocationPlace("tharparkar", "Tharparkar", "ٿرپارڪر (مٺي)", "Sindh, Pakistan", 24.7370, 69.7971)
    )

    val defaultLocation: LocationPlace = all.first()

    fun fromCity(city: SindhCity): LocationPlace =
        all.firstOrNull { it.nameEn.equals(city.nameEn, ignoreCase = true) }
            ?: LocationPlace(city.name.lowercase(), city.nameEn, city.nameSd, "Sindh, Pakistan", city.lat, city.lon)
}

const val DEFAULT_REMOTE_NOTES_URL =
    "https://raw.githubusercontent.com/mazharnizamani3-creator/SINDHI-TESTtt/main/app/src/main/assets/notes.json"

const val DEFAULT_REMOTE_TESTS_URL =
    "https://raw.githubusercontent.com/mazharnizamani3-creator/SINDHI-TESTtt/main/app/src/main/assets/tests.json"

const val DEFAULT_REMOTE_QUIZZES_URL =
    "https://raw.githubusercontent.com/mazharnizamani3-creator/SINDHI-TESTtt/main/app/src/main/assets/quizzes.json"

data class UserPreferences(
    val language: AppLanguage = AppLanguage.SINDHI,
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val offlineModeEnabled: Boolean = true,
    val loggedInUserId: Int? = null,
    val isLoggedIn: Boolean = false,
    val geminiApiKey: String = "",
    val selectedCity: SindhCity = SindhCity.JAMSHORO,
    val remoteNotesUrl: String = DEFAULT_REMOTE_NOTES_URL,
    val remoteMcqsUrl: String = "",
    val remoteConfigUrl: String = "",
    val supabaseUrl: String = "",
    val supabaseAnonKey: String = "",
    val adminEmail: String = "mazharnizamani903@gmail.com",
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0.0",
    val forceUpdate: Boolean = false,
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val updateDownloadUrl: String = "",
    val supportEmail: String = "support@sindhtesttayari.edu.pk",
    val supportWhatsapp: String = "+923000000000",
    val notifiedEcosystemIds: Set<String> = emptySet(),
    val supportReportsJson: String = "[]",
    val notesLastSyncAt: Long = 0L
)

data class SupportReportItem(
    val id: Long,
    val category: String,
    val reference: String,
    val message: String,
    val timestampLabel: String
)

enum class EcosystemService(
    val id: String,
    val titleSd: String,
    val titleEn: String,
    val descriptionSd: String,
    val descriptionEn: String
) {
    AGRICULTURAL_EXPERT(
        id = "agricultural_expert",
        titleSd = "زرعي ماھر",
        titleEn = "Agricultural Expert",
        descriptionSd = "سنڌ جي فصلن، بيمارين ۽ موسم مطابق سڌي زرعي رهنمائي.",
        descriptionEn = "Crop care, pest control, and seasonal farming advice for Sindh."
    ),
    SINDHI_POETRY(
        id = "sindhi_poetry",
        titleSd = "سنڌي شاعري",
        titleEn = "Sindhi Poetry",
        descriptionSd = "شاھ لطيف، سچل، سامي ۽ جديد سنڌي شاعرن جو منتخب ڪلام.",
        descriptionEn = "Curated verses from Shah Latif, Sachal, Sami & modern poets."
    ),
    VIDEO_EDITING(
        id = "video_editing",
        titleSd = "ويڊيو ايڊيٽنگ سروس",
        titleEn = "Video Editing Service",
        descriptionSd = "تعليمي، يوٽيوب ۽ ڪاروباري وڊيوز لاءِ پيشه ورانه ايڊيٽنگ.",
        descriptionEn = "Professional editing support for educational & creator videos."
    ),
    FREELANCING_ACADEMY(
        id = "freelancing_academy",
        titleSd = "فري لانسنگ اڪيڊمي",
        titleEn = "Freelancing Academy",
        descriptionSd = "سنڌي ۾ آن لائن ڪمائڻ جا مهارت وارا ڪورس ۽ رهنمائي.",
        descriptionEn = "Step-by-step online earning skills and courses in Sindhi."
    ),
    JOBS_SCHOLARSHIPS(
        id = "jobs_scholarships",
        titleSd = "نوڪريون ۽ اسڪالرشپ",
        titleEn = "Jobs & Scholarships Alert",
        descriptionSd = "سرڪاري نوڪرين، STS/SPSC اشتهارن ۽ اسڪالرشپس جا بروقت الرٽس.",
        descriptionEn = "Timely alerts for Sindh govt jobs and scholarship deadlines."
    ),
    CV_RESUME_BUILDER(
        id = "cv_resume_builder",
        titleSd = "سي وي ٺاهيو",
        titleEn = "CV & Resume Builder",
        descriptionSd = "منٽن ۾ پيشه ورانه نوڪري لاءِ جديد سي وي ۽ ريزيوم تيار ڪريو.",
        descriptionEn = "Create clean, job-ready PDF CVs and resumes in minutes."
    ),
    BLOOD_DONOR_NETWORK(
        id = "blood_donor_network",
        titleSd = "بلڊ ڊونر نيٽ ورڪ",
        titleEn = "Sindh Blood Donor Network",
        descriptionSd = "سنڌ جي شهرن ۾ هنگامي حالت لاءِ تصديق ٿيل رت ڏيندڙن جو رابطو.",
        descriptionEn = "Quick emergency network connecting verified blood donors in Sindh."
    ),
    SINDHI_AI_VOICE(
        id = "sindhi_ai_voice",
        titleSd = "سنڌي آواز مددگار",
        titleEn = "Sindhi AI Voice Assistant",
        descriptionSd = "سنڌي ٻولي ۾ ڳالهائي سوال پڇو ۽ فوري آوازن ۾ جواب ٻڌو.",
        descriptionEn = "Ask study questions by voice and hear answers in Sindhi."
    );

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) titleSd else titleEn
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.SINDHI) descriptionSd else descriptionEn
}

data class QuizSessionConfig(
    val titleSd: String,
    val titleEn: String,
    val mode: QuizMode,
    val subjectId: SubjectId? = null,
    val categoryId: ExamCategoryId? = null,
    val durationSeconds: Int = 1200,
    val isScheduledExamMode: Boolean = false,
    val scheduledMockId: String = "",
    val scheduledResultDateLabel: String = ""
)

data class StudySummary(
    val completedTests: Int = 0,
    val totalMinutes: Int = 0,
    val averagePercentage: Int = 0
)
