package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object PastPapersConfig {
    const val GITHUB_PAST_PAPERS_RAW_URL =
        "https://raw.githubusercontent.com/mazharnizamani3-creator/SINDHI-TESTtt/main/app/src/main/assets/past_papers.json"
}

enum class PastPaperSection(val titleEn: String, val titleSd: String) {
    ALL("All Subjects", "سڀ مضمون"),
    ENGLISH("English", "انگريزي"),
    MATHEMATICS("Mathematics", "رياضي"),
    GENERAL_SCIENCE("General Science", "جنرل سائنس"),
    SINDHI_URDU("Sindhi / Urdu", "سنڌي / اردو")
}

data class PastPaperQuestion(
    val id: Int,
    val examLabel: String, // e.g., "PST 2021", "JEST 2021"
    val section: PastPaperSection,
    val passageEn: String = "",
    val passageSd: String = "",
    val questionEn: String,
    val questionSd: String,
    val optionsEn: List<String>,
    val optionsSd: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationSd: String
) {
    fun toQuestionEntity(): QuestionEntity {
        val subj = when (section) {
            PastPaperSection.ENGLISH -> SubjectId.ENGLISH.name
            PastPaperSection.MATHEMATICS -> SubjectId.MATHEMATICS.name
            PastPaperSection.GENERAL_SCIENCE -> SubjectId.SCIENCE.name
            PastPaperSection.SINDHI_URDU -> SubjectId.SINDHI.name
            PastPaperSection.ALL -> SubjectId.GENERAL_KNOWLEDGE.name
        }
        val qEnFull = if (passageEn.isNotBlank()) "Passage: \"$passageEn\"\n\n$questionEn" else questionEn
        val qSdFull = if (passageSd.isNotBlank()) "پيراگراف: \"$passageSd\"\n\n$questionSd" else questionSd
        return QuestionEntity(
            id = 90_000 + id,
            subjectId = subj,
            categoryId = ExamCategoryId.TEACHING.name,
            questionSd = qSdFull,
            questionEn = qEnFull,
            optionASd = optionsSd.getOrElse(0) { optionsEn.getOrElse(0) { "" } },
            optionBSd = optionsSd.getOrElse(1) { optionsEn.getOrElse(1) { "" } },
            optionCSd = optionsSd.getOrElse(2) { optionsEn.getOrElse(2) { "" } },
            optionDSd = optionsSd.getOrElse(3) { optionsEn.getOrElse(3) { "" } },
            optionAEn = optionsEn.getOrElse(0) { "" },
            optionBEn = optionsEn.getOrElse(1) { "" },
            optionCEn = optionsEn.getOrElse(2) { "" },
            optionDEn = optionsEn.getOrElse(3) { "" },
            correctIndex = correctIndex.coerceIn(0, 3),
            explanationSd = explanationSd.ifBlank { explanationEn },
            explanationEn = explanationEn.ifBlank { explanationSd },
            isPastPaper = true,
            pastPaperYear = examLabel.filter(Char::isDigit).take(4).toIntOrNull() ?: 2021
        )
    }
}

object PastPapersCatalog {
    const val READING_PASSAGE_EN =
        "Education is the foundation of a prosperous society. In Sindh, dedicated teachers working in rural and urban schools shape the minds of future scientists, doctors, and citizens. When a community values honest learning and equal opportunity for both boys and girls, progress follows naturally across every village and town."

    const val READING_PASSAGE_SD =
        "تعليم هڪ خوشحال معاشري جو بنياد آهي. سنڌ ۾ ڳوٺن ۽ شهرن جي اسڪولن ۾ پڙهائيندڙ محنتي استاد مستقبل جي سائنسدانن، ڊاڪٽرن ۽ ذميوار شهرين جي تربيت ڪن ٿا."

    val builtInQuestions: List<PastPaperQuestion> = listOf(
        // ENGLISH — Reading Comprehension
        PastPaperQuestion(
            id = 1,
            examLabel = "PST 2021",
            section = PastPaperSection.ENGLISH,
            passageEn = READING_PASSAGE_EN,
            passageSd = READING_PASSAGE_SD,
            questionEn = "According to the passage, what is the foundation of a prosperous society?",
            questionSd = "پيراگراف موجب هڪ خوشحال معاشري جو بنياد ڇا آهي؟",
            optionsEn = listOf("Industry", "Education", "Trade", "Tourism"),
            optionsSd = listOf("صنعت", "تعليم", "واپار", "سياحت"),
            correctIndex = 1,
            explanationEn = "The very first sentence states: 'Education is the foundation of a prosperous society.'",
            explanationSd = "پهرين ئي جملي ۾ ڄاڻايل آهي ته تعليم خوشحال معاشري جو بنياد آهي."
        ),
        PastPaperQuestion(
            id = 2,
            examLabel = "JEST 2021",
            section = PastPaperSection.ENGLISH,
            passageEn = READING_PASSAGE_EN,
            passageSd = READING_PASSAGE_SD,
            questionEn = "Which word in the passage is closest in meaning to 'dedicated'?",
            questionSd = "پيراگراف ۾ 'dedicated' لفظ جي ويجهو معنيٰ ڪهڙي آهي؟",
            optionsEn = listOf("Careless", "Committed", "Tired", "Hesitant"),
            optionsSd = listOf("لاپرواه", "محنتي ۽ پرعزم", "ٿڪل", "شڪي"),
            correctIndex = 1,
            explanationEn = "'Dedicated' means devoted and committed to a task or purpose.",
            explanationSd = "'Dedicated' جو مطلب آهي پنهنجي فرض سان مخلص ۽ پرعزم."
        ),
        // ENGLISH — Synonyms / Antonyms / Prepositions
        PastPaperQuestion(
            id = 3,
            examLabel = "PST 2021",
            section = PastPaperSection.ENGLISH,
            questionEn = "Choose the correct synonym of 'ABUNDANT':",
            questionSd = "'ABUNDANT' جو صحيح هم معنيٰ لفظ چونڊيو:",
            optionsEn = listOf("Scarce", "Plentiful", "Empty", "Weak"),
            optionsSd = listOf("گهٽ", "وافر / گهڻو", "خالي", "ڪمزور"),
            correctIndex = 1,
            explanationEn = "'Abundant' means existing in large quantities — synonymous with 'Plentiful'.",
            explanationSd = "'Abundant' جي معنيٰ گهڻو يا وافر مقدار آهي."
        ),
        PastPaperQuestion(
            id = 4,
            examLabel = "JEST 2021",
            section = PastPaperSection.ENGLISH,
            questionEn = "Choose the correct antonym of 'OPTIMISTIC':",
            questionSd = "'OPTIMISTIC' جو صحيح ضد لفظ چونڊيو:",
            optionsEn = listOf("Hopeful", "Cheerful", "Pessimistic", "Confident"),
            optionsSd = listOf("پراميد", "خوش", "نااميد (Pessimistic)", "پراعتماد"),
            correctIndex = 2,
            explanationEn = "Optimistic means hopeful; its direct opposite is Pessimistic.",
            explanationSd = "پراميد جو ضد نااميد (Pessimistic) آهي."
        ),
        PastPaperQuestion(
            id = 5,
            examLabel = "PST 2021",
            section = PastPaperSection.ENGLISH,
            questionEn = "Fill in the blank with the correct preposition: She is good ___ Mathematics.",
            questionSd = "خالي جاءِ ڀريو: She is good ___ Mathematics.",
            optionsEn = listOf("in", "at", "on", "with"),
            optionsSd = listOf("in", "at", "on", "with"),
            correctIndex = 1,
            explanationEn = "We always use 'good at' when referring to a subject or skill.",
            explanationSd = "ڪنهن مضمون يا هنر ۾ مهارت لاءِ هميشه 'good at' استعمال ٿيندو آهي."
        ),
        PastPaperQuestion(
            id = 6,
            examLabel = "JEST 2021",
            section = PastPaperSection.ENGLISH,
            questionEn = "Fill in the blank: The train arrived ___ the station on time.",
            questionSd = "خالي جاءِ ڀريو: The train arrived ___ the station on time.",
            optionsEn = listOf("to", "at", "into", "over"),
            optionsSd = listOf("to", "at", "into", "over"),
            correctIndex = 1,
            explanationEn = "For a specific point or place such as a station, use 'arrived at'.",
            explanationSd = "اسٽيشن جھڙي خاص هنڌ لاءِ 'arrived at' صحيح آهي."
        ),

        // MATHEMATICS
        PastPaperQuestion(
            id = 7,
            examLabel = "PST 2021",
            section = PastPaperSection.MATHEMATICS,
            questionEn = "What is 25% of 360?",
            questionSd = "360 جو 25 سيڪڙو ڪيترو ٿيندو؟",
            optionsEn = listOf("75", "85", "90", "105"),
            optionsSd = listOf("75", "85", "90", "105"),
            correctIndex = 2,
            explanationEn = "25% equals 1/4. Dividing 360 by 4 gives 90.",
            explanationSd = "25% جو مطلب 1/4 آهي، ۽ 360 ÷ 4 = 90."
        ),
        PastPaperQuestion(
            id = 8,
            examLabel = "JEST 2021",
            section = PastPaperSection.MATHEMATICS,
            questionEn = "If 3x + 7 = 22, what is the value of x?",
            questionSd = "جيڪڏهن 3x + 7 = 22 هجي ته x جي قيمت ڇا هوندي؟",
            optionsEn = listOf("3", "4", "5", "6"),
            optionsSd = listOf("3", "4", "5", "6"),
            correctIndex = 2,
            explanationEn = "3x = 22 - 7 = 15, therefore x = 15 / 3 = 5.",
            explanationSd = "3x = 15، تنهنڪري x = 5."
        ),
        PastPaperQuestion(
            id = 9,
            examLabel = "PST 2021",
            section = PastPaperSection.MATHEMATICS,
            questionEn = "The sum of the interior angles of a triangle is:",
            questionSd = "هڪ مثلث جي اندروني ڪنڊن جو مجموعو ڪيترو هوندو آهي؟",
            optionsEn = listOf("90°", "180°", "270°", "360°"),
            optionsSd = listOf("90°", "180°", "270°", "360°"),
            correctIndex = 1,
            explanationEn = "The three interior angles of any Euclidean triangle always add up to 180°.",
            explanationSd = "هر مثلث جي ٽنهي اندروني ڪنڊن جو جوڙ 180° هوندو آهي."
        ),
        PastPaperQuestion(
            id = 10,
            examLabel = "JEST 2021",
            section = PastPaperSection.MATHEMATICS,
            questionEn = "What is the LCM (Least Common Multiple) of 12 and 18?",
            questionSd = "12 ۽ 18 جو ذواضعاف اقل (LCM) ڇا آهي؟",
            optionsEn = listOf("24", "36", "48", "54"),
            optionsSd = listOf("24", "36", "48", "54"),
            correctIndex = 1,
            explanationEn = "Multiples of 12: 12, 24, 36. Multiples of 18: 18, 36. LCM = 36.",
            explanationSd = "12 ۽ 18 جو سڀ کان ننڍو گڏيل ضربي عدد 36 آهي."
        ),
        PastPaperQuestion(
            id = 11,
            examLabel = "PST 2021",
            section = PastPaperSection.MATHEMATICS,
            questionEn = "Find the average of 10, 20, 30, 40, and 50:",
            questionSd = "10، 20، 30، 40 ۽ 50 جو سراسري (Average) ڳوليو:",
            optionsEn = listOf("25", "30", "35", "40"),
            optionsSd = listOf("25", "30", "35", "40"),
            correctIndex = 1,
            explanationEn = "(10 + 20 + 30 + 40 + 50) / 5 = 150 / 5 = 30.",
            explanationSd = "مجموعو 150 ÷ 5 = 30."
        ),

        // GENERAL SCIENCE
        PastPaperQuestion(
            id = 12,
            examLabel = "PST 2021",
            section = PastPaperSection.GENERAL_SCIENCE,
            questionEn = "Which vitamin is produced in the human skin by sunlight?",
            questionSd = "سج جي روشني سان انساني چمڙي ۾ ڪهڙو وٽامن ٺهي ٿو؟",
            optionsEn = listOf("Vitamin A", "Vitamin B12", "Vitamin C", "Vitamin D"),
            optionsSd = listOf("وٽامن A", "وٽامن B12", "وٽامن C", "وٽامن D"),
            correctIndex = 3,
            explanationEn = "Ultraviolet-B rays from sunlight help the skin synthesize Vitamin D.",
            explanationSd = "سج جي روشني انساني چمڙي ۾ وٽامن D پيدا ڪرڻ ۾ مدد ڪري ٿي."
        ),
        PastPaperQuestion(
            id = 13,
            examLabel = "JEST 2021",
            section = PastPaperSection.GENERAL_SCIENCE,
            questionEn = "Which gas do green plants absorb during photosynthesis?",
            questionSd = "سائي ٻوٽن جي فوٽوسنٿيسس دوران ڪهڙي گيس جذب ٿيندي آهي؟",
            optionsEn = listOf("Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen"),
            optionsSd = listOf("آڪسيجن", "نائيٽروجن", "ڪاربان ڊاءِ آڪسائيڊ", "هائيڊروجن"),
            correctIndex = 2,
            explanationEn = "Plants absorb Carbon Dioxide (CO2) and release Oxygen during photosynthesis.",
            explanationSd = "ٻوٽا ڪاربان ڊاءِ آڪسائيڊ جذب ڪري آڪسيجن خارج ڪن ٿا."
        ),
        PastPaperQuestion(
            id = 14,
            examLabel = "PST 2021",
            section = PastPaperSection.GENERAL_SCIENCE,
            questionEn = "What is the SI unit of electric current?",
            questionSd = "برقي رو (Electric Current) جو SI يونٽ ڇا آهي؟",
            optionsEn = listOf("Volt", "Ohm", "Ampere", "Watt"),
            optionsSd = listOf("وولٽ", "اوهم", "ايمپيئر (Ampere)", "واٽ"),
            correctIndex = 2,
            explanationEn = "Ampere (A) is the SI base unit used to measure electric current.",
            explanationSd = "برقي رو ماپڻ جو يونٽ ايمپيئر آهي."
        ),
        PastPaperQuestion(
            id = 15,
            examLabel = "JEST 2021",
            section = PastPaperSection.GENERAL_SCIENCE,
            questionEn = "Which part of the human cell is called the 'powerhouse of the cell'?",
            questionSd = "انساني جيوگهرڙي جو ڪهڙو حصو 'پاور هائوس' سڏبو آهي؟",
            optionsEn = listOf("Nucleus", "Mitochondria", "Ribosome", "Cytoplasm"),
            optionsSd = listOf("نيوڪليس", "مائيٽوڪونڊريا", "رائبوسوم", "سائيٽوپلازم"),
            correctIndex = 1,
            explanationEn = "Mitochondria generate ATP energy needed by the cell.",
            explanationSd = "مائيٽوڪونڊريا جيوگهرڙي لاءِ ATP توانائي پيدا ڪن ٿا."
        ),

        // SINDHI / URDU MOTHER TONGUE
        PastPaperQuestion(
            id = 16,
            examLabel = "PST 2021",
            section = PastPaperSection.SINDHI_URDU,
            questionEn = "Who is the author of the classical Sindhi poetic collection 'Shah Jo Risalo'?",
            questionSd = "'شاهه جو رسالو' ڪنهن جي عظيم شاعري جو مجموعو آهي؟",
            optionsEn = listOf("Sachal Sarmast", "Shah Abdul Latif Bhittai", "Sami", "Shaikh Ayaz"),
            optionsSd = listOf("سچل سرمست", "شاهه عبداللطيف ڀٽائي", "سامي", "شيخ اياز"),
            correctIndex = 1,
            explanationEn = "Shah Abdul Latif Bhittai composed the immortal verses compiled in Shah Jo Risalo.",
            explanationSd = "شاهه جو رسالو حضرت شاهه عبداللطيف ڀٽائي رح جو عظيم ڪلام آهي."
        ),
        PastPaperQuestion(
            id = 17,
            examLabel = "JEST 2021",
            section = PastPaperSection.SINDHI_URDU,
            questionEn = "In Sindhi grammar, the word 'ڪتاب' (Book) is which part of speech?",
            questionSd = "سنڌي گرامر ۾ لفظ 'ڪتاب' ڇا آهي؟",
            optionsEn = listOf("Verb (فعل)", "Noun (اسم)", "Adjective (صفت)", "Pronoun (ضمير)"),
            optionsSd = listOf("فعل", "اسم", "صفت", "ضمير"),
            correctIndex = 1,
            explanationEn = "A word naming a person, place, or thing is called a Noun (اسم).",
            explanationSd = "ڪنهن شيءِ، شخص يا جاءِ جو نالو 'اسم' هوندو آهي."
        ),
        PastPaperQuestion(
            id = 18,
            examLabel = "PST 2021",
            section = PastPaperSection.SINDHI_URDU,
            questionEn = "Which poetic form is 'Shikwa' and 'Jawab-e-Shikwa' by Allama Iqbal written in?",
            questionSd = "علامہ اقبال کی نظم 'شکوہ' اور 'جوابِ شکوہ' اردو کی کس شعری صنف میں ہیں؟",
            optionsEn = listOf("Ghazal", "Musaddas", "Rubai", "Qasida"),
            optionsSd = listOf("غزل", "مسدس", "رباعي", "قصيدو"),
            correctIndex = 1,
            explanationEn = "Both poems follow the six-line stanza structure known as Musaddas.",
            explanationSd = "شکوہ ۽ جواب شکوہ ڇهن سٽن واري بند 'مسدس' ۾ لکيل آهن."
        ),
        PastPaperQuestion(
            id = 19,
            examLabel = "JEST 2021",
            section = PastPaperSection.SINDHI_URDU,
            questionEn = "How many letters are there in the standard Sindhi alphabet?",
            questionSd = "سنڌي ٻولي جي معياري الف-ب ۾ ڪل ڪيترا اکر آهن؟",
            optionsEn = listOf("38", "44", "52", "56"),
            optionsSd = listOf("38", "44", "52", "56"),
            correctIndex = 2,
            explanationEn = "The modern standard Sindhi alphabet has 52 letters.",
            explanationSd = "جديد معياري سنڌي الف-ب ۾ 52 اکر شامل آهن."
        ),
        PastPaperQuestion(
            id = 20,
            examLabel = "PST 2021",
            section = PastPaperSection.SINDHI_URDU,
            questionEn = "Choose the opposite (ضد) of the Sindhi word 'سچ' (Truth):",
            questionSd = "سنڌي لفظ 'سچ' جو صحيح ضد چونڊيو:",
            optionsEn = listOf("نيڪي", "ڪوڙ", "وفا", "محبت"),
            optionsSd = listOf("نيڪي", "ڪوڙ", "وفا", "محبت"),
            correctIndex = 1,
            explanationEn = "The direct opposite of Truth (سچ) is Falsehood (ڪوڙ).",
            explanationSd = "'سچ' جو ضد 'ڪوڙ' آهي."
        )
    )
}

/**
 * Syncs optional extra PST/JEST past paper questions from GitHub raw JSON URL
 * with offline SharedPreferences cache and built-in fallback.
 */
object PastPapersRepository {
    private const val PREFS_NAME = "smart_sindh_past_papers_cache"
    private const val KEY_JSON = "cached_past_papers_json"

    fun loadAll(context: Context): List<PastPaperQuestion> {
        val remote = loadCachedRemote(context)
        return mergeQuestions(remote, emptyList())
    }

    suspend fun loadAllWithAssets(context: Context): List<PastPaperQuestion> =
        withContext(Dispatchers.IO) {
            val remote = loadCachedRemote(context)
            val assets = JestSolvedMcqsLoader.loadPastPaperQuestionsFromAssets(context)
            mergeQuestions(remote, assets)
        }

    private fun loadCachedRemote(context: Context): List<PastPaperQuestion> = try {
        val raw = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_JSON, null)
        if (!raw.isNullOrBlank()) parseJson(raw) else emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    private fun mergeQuestions(
        remote: List<PastPaperQuestion>,
        assets: List<PastPaperQuestion>
    ): List<PastPaperQuestion> {
        val combined = remote + assets + PastPapersCatalog.builtInQuestions
        val seen = mutableSetOf<String>()
        return combined.filter { item ->
            val key = item.questionEn.ifBlank { item.questionSd }.trim().lowercase()
            key.isNotBlank() && seen.add(key)
        }
    }

    suspend fun syncFromGitHub(context: Context, urlOverride: String? = null): Pair<Boolean, List<PastPaperQuestion>> =
        withContext(Dispatchers.IO) {
            val assets = JestSolvedMcqsLoader.loadPastPaperQuestionsFromAssets(context)
            val targetUrl = (urlOverride ?: AdminConfigStorage.loadUrls(context).pastPapersRawUrl)
                .trim()
                .ifBlank { PastPapersConfig.GITHUB_PAST_PAPERS_RAW_URL }
            var conn: HttpURLConnection? = null
            try {
                if (!targetUrl.startsWith("https://")) {
                    return@withContext false to mergeQuestions(loadCachedRemote(context), assets)
                }
                conn = (URL(targetUrl).openConnection() as? HttpURLConnection)?.apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    useCaches = false
                    setRequestProperty("Accept", "application/json")
                } ?: return@withContext false to mergeQuestions(loadCachedRemote(context), assets)
                if (conn.responseCode in 200..299) {
                    val raw = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                    val parsed = parseJson(raw)
                    if (parsed.isNotEmpty()) {
                        try {
                            context.applicationContext
                                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                .edit()
                                .putString(KEY_JSON, raw)
                                .apply()
                        } catch (_: Exception) { }
                        return@withContext true to mergeQuestions(parsed, assets)
                    }
                }
                false to mergeQuestions(loadCachedRemote(context), assets)
            } catch (e: Exception) {
                Log.w("PastPapersRepo", "Sync skipped: ${e.message}")
                false to mergeQuestions(loadCachedRemote(context), assets)
            } finally {
                try {
                    conn?.disconnect()
                } catch (_: Exception) { }
            }
        }

    private fun parseJson(raw: String): List<PastPaperQuestion> {
        return try {
            val arr = when {
                raw.trimStart().startsWith("[") -> JSONArray(raw)
                raw.trimStart().startsWith("{") -> {
                    val obj = JSONObject(raw)
                    obj.optJSONArray("papers") ?: obj.optJSONArray("questions") ?: JSONArray()
                }
                else -> return emptyList()
            }
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val qEn = o.optString("questionEn", "").trim()
                    val qSd = o.optString("questionSd", "").trim()
                    if (qEn.isBlank() && qSd.isBlank()) continue
                    val section = runCatching {
                        PastPaperSection.valueOf(o.optString("section", "ENGLISH").uppercase())
                    }.getOrDefault(PastPaperSection.ENGLISH)
                    val optEnArr = o.optJSONArray("optionsEn")
                    val optSdArr = o.optJSONArray("optionsSd")
                    val optionsEn = List(4) { idx ->
                        optEnArr?.optString(idx).orEmpty().ifBlank { o.optString("option${'A' + idx}En", "") }
                    }
                    val optionsSd = List(4) { idx ->
                        optSdArr?.optString(idx).orEmpty().ifBlank { o.optString("option${'A' + idx}Sd", optionsEn[idx]) }
                    }
                    add(
                        PastPaperQuestion(
                            id = 500 + i,
                            examLabel = o.optString("examLabel", "PST / JEST"),
                            section = section,
                            passageEn = o.optString("passageEn", ""),
                            passageSd = o.optString("passageSd", ""),
                            questionEn = qEn.ifBlank { qSd },
                            questionSd = qSd.ifBlank { qEn },
                            optionsEn = optionsEn,
                            optionsSd = optionsSd,
                            correctIndex = o.optInt("correctIndex", 0).coerceIn(0, 3),
                            explanationEn = o.optString("explanationEn", ""),
                            explanationSd = o.optString("explanationSd", "")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
