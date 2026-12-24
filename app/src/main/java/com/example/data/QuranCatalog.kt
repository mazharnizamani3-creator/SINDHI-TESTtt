package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val ayahCount: Int,
    val revelationType: String // Meccan / Medinan
)

data class QuranAyah(
    val numberInSurah: Int,
    val arabic: String,
    val translation: String
)

data class SurahBookmark(
    val surahNumber: Int = 1,
    val surahNameEn: String = "Al-Fatihah",
    val ayahNumber: Int = 1
)

data class DailyHadithItem(
    val id: String = "hadith_1",
    val arabic: String = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
    val translationSd: String = "عملن جو دارومدار نيتن تي آهي.",
    val translationEn: String = "Actions are judged by intentions.",
    val reference: String = "Sahih al-Bukhari 1"
) {
    fun translation(lang: AppLanguage) =
        if (lang == AppLanguage.SINDHI) translationSd.ifBlank { translationEn } else translationEn.ifBlank { translationSd }
}

object QuranCatalog {

    val allSurahs: List<SurahMeta> = listOf(
        SurahMeta(1, "الفاتحة", "Al-Fatihah", 7, "Meccan"),
        SurahMeta(2, "البقرة", "Al-Baqarah", 286, "Medinan"),
        SurahMeta(3, "آل عمران", "Ali 'Imran", 200, "Medinan"),
        SurahMeta(4, "النساء", "An-Nisa", 176, "Medinan"),
        SurahMeta(5, "المائدة", "Al-Ma'idah", 120, "Medinan"),
        SurahMeta(6, "الأنعام", "Al-An'am", 165, "Meccan"),
        SurahMeta(7, "الأعراف", "Al-A'raf", 206, "Meccan"),
        SurahMeta(8, "الأنفال", "Al-Anfal", 75, "Medinan"),
        SurahMeta(9, "التوبة", "At-Tawbah", 129, "Medinan"),
        SurahMeta(10, "يونس", "Yunus", 109, "Meccan"),
        SurahMeta(11, "هود", "Hud", 123, "Meccan"),
        SurahMeta(12, "يوسف", "Yusuf", 111, "Meccan"),
        SurahMeta(13, "الرعد", "Ar-Ra'd", 43, "Medinan"),
        SurahMeta(14, "إبراهيم", "Ibrahim", 52, "Meccan"),
        SurahMeta(15, "الحجر", "Al-Hijr", 99, "Meccan"),
        SurahMeta(16, "النحل", "An-Nahl", 128, "Meccan"),
        SurahMeta(17, "الإسراء", "Al-Isra", 111, "Meccan"),
        SurahMeta(18, "الكهف", "Al-Kahf", 110, "Meccan"),
        SurahMeta(19, "مريم", "Maryam", 98, "Meccan"),
        SurahMeta(20, "طه", "Taha", 135, "Meccan"),
        SurahMeta(21, "الأنبياء", "Al-Anbiya", 112, "Meccan"),
        SurahMeta(22, "الحج", "Al-Hajj", 78, "Medinan"),
        SurahMeta(23, "المؤمنون", "Al-Mu'minun", 118, "Meccan"),
        SurahMeta(24, "النور", "An-Nur", 64, "Medinan"),
        SurahMeta(25, "الفرقان", "Al-Furqan", 77, "Meccan"),
        SurahMeta(26, "الشعراء", "Ash-Shu'ara", 227, "Meccan"),
        SurahMeta(27, "النمل", "An-Naml", 93, "Meccan"),
        SurahMeta(28, "القصص", "Al-Qasas", 88, "Meccan"),
        SurahMeta(29, "العنكبوت", "Al-'Ankabut", 69, "Meccan"),
        SurahMeta(30, "الروم", "Ar-Rum", 60, "Meccan"),
        SurahMeta(31, "لقمان", "Luqman", 34, "Meccan"),
        SurahMeta(32, "السجدة", "As-Sajdah", 30, "Meccan"),
        SurahMeta(33, "الأحزاب", "Al-Ahzab", 73, "Medinan"),
        SurahMeta(34, "سبإ", "Saba", 54, "Meccan"),
        SurahMeta(35, "فاطر", "Fatir", 45, "Meccan"),
        SurahMeta(36, "يس", "Ya-Sin", 83, "Meccan"),
        SurahMeta(37, "الصافات", "As-Saffat", 182, "Meccan"),
        SurahMeta(38, "ص", "Sad", 88, "Meccan"),
        SurahMeta(39, "الزمر", "Az-Zumar", 75, "Meccan"),
        SurahMeta(40, "غافر", "Ghafir", 85, "Meccan"),
        SurahMeta(41, "فصلت", "Fussilat", 54, "Meccan"),
        SurahMeta(42, "الشورى", "Ash-Shuraa", 53, "Meccan"),
        SurahMeta(43, "الزخرف", "Az-Zukhruf", 89, "Meccan"),
        SurahMeta(44, "الدخان", "Ad-Dukhan", 59, "Meccan"),
        SurahMeta(45, "الجاثية", "Al-Jathiyah", 37, "Meccan"),
        SurahMeta(46, "الأحقاف", "Al-Ahqaf", 35, "Meccan"),
        SurahMeta(47, "محمد", "Muhammad", 38, "Medinan"),
        SurahMeta(48, "الفتح", "Al-Fath", 29, "Medinan"),
        SurahMeta(49, "الحجرات", "Al-Hujurat", 18, "Medinan"),
        SurahMeta(50, "ق", "Qaf", 45, "Meccan"),
        SurahMeta(51, "الذاريات", "Adh-Dhariyat", 60, "Meccan"),
        SurahMeta(52, "الطور", "At-Tur", 49, "Meccan"),
        SurahMeta(53, "النجم", "An-Najm", 62, "Meccan"),
        SurahMeta(54, "القمر", "Al-Qamar", 55, "Meccan"),
        SurahMeta(55, "الرحمن", "Ar-Rahman", 78, "Medinan"),
        SurahMeta(56, "الواقعة", "Al-Waqi'ah", 96, "Meccan"),
        SurahMeta(57, "الحديد", "Al-Hadid", 29, "Medinan"),
        SurahMeta(58, "المجادلة", "Al-Mujadila", 22, "Medinan"),
        SurahMeta(59, "الحشر", "Al-Hashr", 24, "Medinan"),
        SurahMeta(60, "الممتحنة", "Al-Mumtahanah", 13, "Medinan"),
        SurahMeta(61, "الصف", "As-Saf", 14, "Medinan"),
        SurahMeta(62, "الجمعة", "Al-Jumu'ah", 11, "Medinan"),
        SurahMeta(63, "المنافقون", "Al-Munafiqun", 11, "Medinan"),
        SurahMeta(64, "التغابن", "At-Taghabun", 18, "Medinan"),
        SurahMeta(65, "الطلاق", "At-Talaq", 12, "Medinan"),
        SurahMeta(66, "التحريم", "At-Tahrim", 12, "Medinan"),
        SurahMeta(67, "الملك", "Al-Mulk", 30, "Meccan"),
        SurahMeta(68, "القلم", "Al-Qalam", 52, "Meccan"),
        SurahMeta(69, "الحاقة", "Al-Haqqah", 52, "Meccan"),
        SurahMeta(70, "المعارج", "Al-Ma'arij", 44, "Meccan"),
        SurahMeta(71, "نوح", "Nuh", 28, "Meccan"),
        SurahMeta(72, "الجن", "Al-Jinn", 28, "Meccan"),
        SurahMeta(73, "المزمل", "Al-Muzzammil", 20, "Meccan"),
        SurahMeta(74, "المدثر", "Al-Muddaththir", 56, "Meccan"),
        SurahMeta(75, "القيامة", "Al-Qiyamah", 40, "Meccan"),
        SurahMeta(76, "الإنسان", "Al-Insan", 31, "Medinan"),
        SurahMeta(77, "المرسلات", "Al-Mursalat", 50, "Meccan"),
        SurahMeta(78, "النبإ", "An-Naba", 40, "Meccan"),
        SurahMeta(79, "النازعات", "An-Nazi'at", 46, "Meccan"),
        SurahMeta(80, "عبس", "'Abasa", 42, "Meccan"),
        SurahMeta(81, "التكوير", "At-Takwir", 29, "Meccan"),
        SurahMeta(82, "الانفطار", "Al-Infitar", 19, "Meccan"),
        SurahMeta(83, "المطففين", "Al-Mutaffifin", 36, "Meccan"),
        SurahMeta(84, "الانشقاق", "Al-Inshiqaq", 25, "Meccan"),
        SurahMeta(85, "البروج", "Al-Buruj", 22, "Meccan"),
        SurahMeta(86, "الطارق", "At-Tariq", 17, "Meccan"),
        SurahMeta(87, "الأعلى", "Al-A'la", 19, "Meccan"),
        SurahMeta(88, "الغاشية", "Al-Ghashiyah", 26, "Meccan"),
        SurahMeta(89, "الفجر", "Al-Fajr", 30, "Meccan"),
        SurahMeta(90, "البلد", "Al-Balad", 20, "Meccan"),
        SurahMeta(91, "الشمس", "Ash-Shams", 15, "Meccan"),
        SurahMeta(92, "الليل", "Al-Layl", 21, "Meccan"),
        SurahMeta(93, "الضحى", "Ad-Duhaa", 11, "Meccan"),
        SurahMeta(94, "الشرح", "Ash-Sharh", 8, "Meccan"),
        SurahMeta(95, "التين", "At-Tin", 8, "Meccan"),
        SurahMeta(96, "العلق", "Al-'Alaq", 19, "Meccan"),
        SurahMeta(97, "القدر", "Al-Qadr", 5, "Meccan"),
        SurahMeta(98, "البينة", "Al-Bayyinah", 8, "Medinan"),
        SurahMeta(99, "الزلزلة", "Az-Zalzalah", 8, "Medinan"),
        SurahMeta(100, "العاديات", "Al-'Adiyat", 11, "Meccan"),
        SurahMeta(101, "القارعة", "Al-Qari'ah", 11, "Meccan"),
        SurahMeta(102, "التكاثر", "At-Takathur", 8, "Meccan"),
        SurahMeta(103, "العصر", "Al-'Asr", 3, "Meccan"),
        SurahMeta(104, "الهمزة", "Al-Humazah", 9, "Meccan"),
        SurahMeta(105, "الفيل", "Al-Fil", 5, "Meccan"),
        SurahMeta(106, "قريش", "Quraysh", 4, "Meccan"),
        SurahMeta(107, "الماعون", "Al-Ma'un", 7, "Meccan"),
        SurahMeta(108, "الكوثر", "Al-Kawthar", 3, "Meccan"),
        SurahMeta(109, "الكافرون", "Al-Kafirun", 6, "Meccan"),
        SurahMeta(110, "النصر", "An-Nasr", 3, "Medinan"),
        SurahMeta(111, "المسد", "Al-Masad", 5, "Meccan"),
        SurahMeta(112, "الإخلاص", "Al-Ikhlas", 4, "Meccan"),
        SurahMeta(113, "الفلق", "Al-Falaq", 5, "Meccan"),
        SurahMeta(114, "الناس", "An-Nas", 6, "Meccan")
    )

    val offlineSurahs: Map<Int, List<QuranAyah>> = mapOf(
        1 to listOf(
            QuranAyah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "شروع الله جي نالي سان جيڪو نهايت رحم وارو ۽ مهربان آهي."),
            QuranAyah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "سڀ تعريفون الله لاءِ آهن جيڪو سڀني جھانن جو پالڻهار آهي."),
            QuranAyah(3, "الرَّحْمَٰنِ الرَّحِيمِ", "نهايت رحم وارو، وڏو مهربان."),
            QuranAyah(4, "مَالِكِ يَوْمِ الدِّينِ", "انصاف جي ڏينهن جو مالڪ."),
            QuranAyah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "اسين رڳو تنهنجي عبادت ڪريون ٿا ۽ رڳو توکان مدد گهرون ٿا."),
            QuranAyah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "اسان کي سڌي واٽ ڏيکار."),
            QuranAyah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "انهن ماڻهن جي واٽ جن تي تو انعام ڪيو، نه انهن جي جن تي غضب ٿيو ۽ نه گمراهن جي.")
        ),
        103 to listOf(
            QuranAyah(1, "وَالْعَصْرِ", "قسم آهي زماني جو."),
            QuranAyah(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "بيشڪ انسان نقصان ۾ آهي."),
            QuranAyah(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "سواءِ انهن جي جيڪي ايمان آڻيندا، نيڪ عمل ڪندا، حق جي تلقين ۽ صبر جي وصيت ڪندا.")
        ),
        108 to listOf(
            QuranAyah(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "بيشڪ اسان توهان کي ڪوثر عطا ڪيو."),
            QuranAyah(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "پوءِ پنهنجي رب لاءِ نماز پڙهو ۽ قرباني ڪريو."),
            QuranAyah(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "بيشڪ توهان جو دشمن ئي بي نالو آهي.")
        ),
        112 to listOf(
            QuranAyah(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "چئو ته اهو الله هڪ آهي."),
            QuranAyah(2, "اللَّهُ الصَّمَدُ", "الله بي نياز آهي."),
            QuranAyah(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "نه هن ڪنهن کي ڄڻيو آهي ۽ نه هو ڄائو آهي."),
            QuranAyah(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "۽ نه ئي ڪو ان جو مٽ آهي.")
        ),
        113 to listOf(
            QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "چئو ته آءٌ صبح جي رب جي پناهه گهران ٿو."),
            QuranAyah(2, "مِن شَرِّ مَا خَلَقَ", "هر ان شيءِ جي شر کان جيڪا هن پيدا ڪئي."),
            QuranAyah(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "۽ اونداهي رات جي شر کان جڏهن اها ڇائنجي وڃي."),
            QuranAyah(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "۽ ڳنڍين ۾ ڦوڪون هڻندڙن جي شر کان."),
            QuranAyah(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "۽ حسد ڪندڙ جي شر کان جڏهن هو حسد ڪري.")
        ),
        114 to listOf(
            QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "چئو ته آءٌ انسانن جي رب جي پناهه گهران ٿو."),
            QuranAyah(2, "مَلِكِ النَّاسِ", "انسانن جو بادشاهه."),
            QuranAyah(3, "إِلَٰهِ النَّاسِ", "انسانن جو معبود."),
            QuranAyah(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "وسوسو وجهندڙ ۽ لڪي ويندڙ جي شر کان."),
            QuranAyah(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "جيڪو انسانن جي سينن ۾ وسوسا وجهي ٿو."),
            QuranAyah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "جنن مان هجي يا انسانن مان.")
        )
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchSurahAyahs(context: Context, surahNumber: Int): Result<List<QuranAyah>> =
        withContext(Dispatchers.IO) {
            val cacheFile = File(context.filesDir, "quran_surah_$surahNumber.json")
            if (cacheFile.exists() && cacheFile.length() > 10L) {
                val cached = parseCachedAyahs(cacheFile.readText())
                if (cached.isNotEmpty()) return@withContext Result.success(cached)
            }
            val online = runCatching {
                val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,ur.jalandhry"
                val req = Request.Builder().url(url).get().build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val body = resp.body?.string().orEmpty()
                    val dataArr = JSONObject(body).getJSONArray("data")
                    val arAyahs = dataArr.getJSONObject(0).getJSONArray("ayahs")
                    val trAyahs = dataArr.getJSONObject(1).getJSONArray("ayahs")
                    val list = buildList {
                        for (i in 0 until arAyahs.length()) {
                            val a = arAyahs.getJSONObject(i)
                            val t = trAyahs.optJSONObject(i)
                            add(
                                QuranAyah(
                                    numberInSurah = a.optInt("numberInSurah", i + 1),
                                    arabic = a.optString("text"),
                                    translation = t?.optString("text").orEmpty()
                                )
                            )
                        }
                    }
                    runCatching {
                        val arr = org.json.JSONArray()
                        list.forEach {
                            arr.put(JSONObject().apply {
                                put("n", it.numberInSurah)
                                put("ar", it.arabic)
                                put("tr", it.translation)
                            })
                        }
                        cacheFile.writeText(arr.toString())
                    }
                    list
                }
            }
            if (online.isSuccess) return@withContext online
            val bundled = offlineSurahs[surahNumber]
            if (!bundled.isNullOrEmpty()) return@withContext Result.success(bundled)
            online
        }

    private fun parseCachedAyahs(raw: String): List<QuranAyah> = runCatching {
        val arr = org.json.JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(QuranAyah(o.optInt("n", i + 1), o.optString("ar"), o.optString("tr")))
            }
        }
    }.getOrDefault(emptyList())

    fun loadBookmark(context: Context): SurahBookmark = runCatching {
        val f = File(context.filesDir, "quran_bookmark.json")
        if (!f.exists()) return@runCatching SurahBookmark()
        val o = JSONObject(f.readText())
        SurahBookmark(
            surahNumber = o.optInt("surahNumber", 1),
            surahNameEn = o.optString("surahNameEn", "Al-Fatihah"),
            ayahNumber = o.optInt("ayahNumber", 1)
        )
    }.getOrDefault(SurahBookmark())

    fun saveBookmark(context: Context, bookmark: SurahBookmark) {
        runCatching {
            val f = File(context.filesDir, "quran_bookmark.json")
            f.writeText(
                JSONObject().apply {
                    put("surahNumber", bookmark.surahNumber)
                    put("surahNameEn", bookmark.surahNameEn)
                    put("ayahNumber", bookmark.ayahNumber)
                }.toString()
            )
        }
    }

    val fallbackHadiths: List<DailyHadithItem> = listOf(
        DailyHadithItem(
            id = "h1",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
            translationSd = "عملن جو دارومدار نيتن تي آهي.",
            translationEn = "Actions are judged by intentions.",
            reference = "Sahih al-Bukhari 1"
        ),
        DailyHadithItem(
            id = "h2",
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            translationSd = "توهان مان بهترين اهو آهي جيڪو قرآن سکي ۽ سيکاري.",
            translationEn = "The best among you are those who learn the Quran and teach it.",
            reference = "Sahih al-Bukhari 5027"
        ),
        DailyHadithItem(
            id = "h3",
            arabic = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            translationSd = "علم حاصل ڪرڻ هر مسلمان تي فرض آهي.",
            translationEn = "Seeking knowledge is obligatory upon every Muslim.",
            reference = "Sunan Ibn Majah 224"
        )
    )
}
