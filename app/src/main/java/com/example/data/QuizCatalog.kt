package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class MockQuizItem(
    val id: String,
    val titleSd: String,
    val titleEn: String,
    val categoryBadge: String,
    val subjectId: String?,
    val difficulty: String,
    val isLive: Boolean,
    val isNew: Boolean,
    val negativeMarking: Boolean,
    val totalQuestions: Int,
    val questions: List<QuestionEntity>,
    val category: String = categoryBadge,
    val badge: String = categoryBadge,
    val timePerQuestionSeconds: Int = 15
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }

    fun difficultyLabel(lang: AppLanguage): String = when (difficulty.uppercase()) {
        "EASY" -> if (lang == AppLanguage.SINDHI) "آسان" else "Easy"
        "HARD" -> if (lang == AppLanguage.SINDHI) "مشڪل" else "Hard"
        else -> if (lang == AppLanguage.SINDHI) "وچولو" else "Medium"
    }
}

data class QuizzesCatalogBundle(
    val version: Int = 1,
    val updatedAt: String = "",
    val quizzes: List<MockQuizItem> = emptyList()
)

data class QuizzesCatalogUiState(
    val bundle: QuizzesCatalogBundle = QuizzesCatalogBundle(),
    val isSyncing: Boolean = false,
    val isSyncedRemote: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val parseError: String? = null
)

data class QuizReviewItem(
    val question: QuestionEntity,
    val selectedOptionIndex: Int?,
    val isTimedOut: Boolean,
    val isCorrect: Boolean
)

object QuizCatalogParser {

    /**
     * Strictly loads and parses bundled `assets/quizzes.json` returning Result
     * so exact JSON parsing errors are surfaced instead of falling back to mock data.
     */
    fun loadFromAssetsStrict(context: Context): Result<QuizzesCatalogBundle> = runCatching {
        val raw = context.assets.open("quizzes.json").bufferedReader().use { it.readText() }
        parse(raw)
    }

    fun loadFromAssets(context: Context): QuizzesCatalogBundle =
        loadFromAssetsStrict(context).getOrDefault(QuizzesCatalogBundle())

    /**
     * Parses quizzes.json supporting BOTH:
     * 1. Exact schema: { id, title, category, subject, difficulty, badge, timePerQuestionSeconds,
     *    questions: [{ question, options, correctIndex, explanation }] }
     * 2. Bilingual schema: { id, titleSd, titleEn, categoryBadge, subjectId, difficulty,
     *    questions: [{ questionSd, questionEn, optionsSd, optionsEn, correctIndex, explanationSd, explanationEn }] }
     * Also accepts either a root JSONObject `{ "quizzes": [...] }` or a root JSONArray `[...]`.
     */
    fun parse(rawJson: String): QuizzesCatalogBundle {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) error("quizzes.json is empty")

        val rootObj: JSONObject?
        val arr: JSONArray = if (trimmed.startsWith("[")) {
            rootObj = null
            JSONArray(trimmed)
        } else {
            rootObj = JSONObject(trimmed)
            rootObj.optJSONArray("quizzes")
                ?: throw IllegalArgumentException("Missing 'quizzes' array in quizzes.json")
        }

        val quizzes = buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i)
                    ?: throw IllegalArgumentException("Invalid quiz entry at index $i")
                val quizId = item.optString("id", "quiz_$i").ifBlank { "quiz_$i" }
                val rawTitle = item.optString("title").trim()
                val titleSd = item.optString("titleSd").trim().ifBlank { rawTitle }
                val titleEn = item.optString("titleEn").trim().ifBlank { rawTitle }
                val categoryRaw = item.optString("category").trim()
                    .ifBlank { item.optString("categoryBadge").trim() }
                    .ifBlank { "GENERAL" }
                val badgeRaw = item.optString("badge").trim()
                    .ifBlank { item.optString("categoryBadge").trim() }
                    .ifBlank { categoryRaw }
                val subjectRaw = item.optString("subject").trim()
                    .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                    ?: item.optString("subjectId").trim()
                        .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                val difficulty = item.optString("difficulty", "MEDIUM").trim().ifBlank { "MEDIUM" }
                val timePerQ = item.optInt("timePerQuestionSeconds", 15).coerceIn(5, 180)
                val qArr = item.optJSONArray("questions")
                    ?: throw IllegalArgumentException("Missing 'questions' array in quiz '$quizId'")

                val normalizedCategory = resolveCategoryFromBadge("$categoryRaw $badgeRaw").name
                val normalizedQuizSubject = mapSubjectName(subjectRaw)

                val questions = buildList {
                    for (j in 0 until qArr.length()) {
                        val q = qArr.optJSONObject(j)
                            ?: throw IllegalArgumentException("Invalid question at $quizId[$j]")
                        val qPlain = q.optString("question").trim()
                        val qSd = q.optString("questionSd").trim().ifBlank { qPlain }
                        val qEn = q.optString("questionEn").trim().ifBlank { qPlain }
                        if (qSd.isBlank() && qEn.isBlank()) {
                            throw IllegalArgumentException("Empty question text at $quizId[$j]")
                        }
                        val optsPlain = q.optJSONArray("options").toStrList(4)
                        val optsSdRaw = q.optJSONArray("optionsSd").toStrList(4)
                        val optsEnRaw = q.optJSONArray("optionsEn").toStrList(4)
                        val optsSd = if (optsSdRaw.any { it.isNotBlank() }) optsSdRaw else optsPlain
                        val optsEn = if (optsEnRaw.any { it.isNotBlank() }) optsEnRaw else optsPlain

                        val expPlain = q.optString("explanation").trim()
                        val expSd = q.optString("explanationSd").trim().ifBlank { expPlain }
                        val expEn = q.optString("explanationEn").trim().ifBlank { expPlain }

                        val qSubjOverride = q.optString("subject").trim()
                            .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                            ?: q.optString("subjectId").trim()
                                .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                        val resolvedSubj = mapSubjectName(qSubjOverride)
                            ?: normalizedQuizSubject
                            ?: inferSubjectFromText("$qEn $qSd")

                        val stableId = 50000 + (quizId.hashCode() and 0x0FFF) * 10 + j
                        add(
                            QuestionEntity(
                                id = stableId,
                                subjectId = resolvedSubj,
                                categoryId = normalizedCategory,
                                questionSd = qSd,
                                questionEn = qEn,
                                optionASd = optsSd.getOrElse(0) { "" },
                                optionBSd = optsSd.getOrElse(1) { "" },
                                optionCSd = optsSd.getOrElse(2) { "" },
                                optionDSd = optsSd.getOrElse(3) { "" },
                                optionAEn = optsEn.getOrElse(0) { optsSd.getOrElse(0) { "" } },
                                optionBEn = optsEn.getOrElse(1) { optsSd.getOrElse(1) { "" } },
                                optionCEn = optsEn.getOrElse(2) { optsSd.getOrElse(2) { "" } },
                                optionDEn = optsEn.getOrElse(3) { optsSd.getOrElse(3) { "" } },
                                correctIndex = q.optInt("correctIndex", 0).coerceIn(0, 3),
                                explanationSd = expSd,
                                explanationEn = expEn,
                                isPastPaper = badgeRaw.contains("past", true) || titleEn.contains("past", true)
                            )
                        )
                    }
                }
                add(
                    MockQuizItem(
                        id = quizId,
                        titleSd = titleSd,
                        titleEn = titleEn,
                        categoryBadge = badgeRaw,
                        subjectId = normalizedQuizSubject ?: subjectRaw,
                        difficulty = difficulty,
                        isLive = item.optBoolean("isLive", false),
                        isNew = item.optBoolean("isNew", false),
                        negativeMarking = item.optBoolean("negativeMarking", false),
                        totalQuestions = item.optInt("totalQuestions", questions.size).coerceAtLeast(questions.size),
                        questions = questions,
                        category = categoryRaw,
                        badge = badgeRaw,
                        timePerQuestionSeconds = timePerQ
                    )
                )
            }
        }
        return QuizzesCatalogBundle(
            version = rootObj?.optInt("version", 1) ?: 1,
            updatedAt = rootObj?.optString("updatedAt", "").orEmpty(),
            quizzes = quizzes
        )
    }

    private fun resolveCategoryFromBadge(raw: String): ExamCategoryId = when {
        raw.contains("TEACHING", true) || raw.contains("PST", true) ||
            raw.contains("JEST", true) || raw.contains("EST", true) ||
            raw.contains("JST", true) || raw.contains("HST", true) -> ExamCategoryId.TEACHING
        raw.contains("SPSC", true) -> ExamCategoryId.SPSC
        raw.contains("Police", true) -> ExamCategoryId.SINDH_POLICE
        raw.contains("IBA", true) -> ExamCategoryId.IBA_SUKKUR
        raw.contains("OTHER", true) -> ExamCategoryId.OTHER_GOVT
        else -> ExamCategoryId.STS
    }

    private fun mapSubjectName(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val s = raw.trim().lowercase()
        return when {
            s == "sindhi" || s.contains("sindhi") || s.contains("mother") || s.contains("urdu") || s.contains("سنڌي") -> SubjectId.SINDHI.name
            s == "english" || s.contains("english") || s.contains("grammar") || s.contains("synonym") -> SubjectId.ENGLISH.name
            s == "mathematics" || s.contains("math") || s.contains("iq") || s.contains("reason") || s.contains("رياضي") -> SubjectId.MATHEMATICS.name
            s == "science" || s.contains("science") || s.contains("bio") || s.contains("chem") || s.contains("phys") || s.contains("سائنس") -> SubjectId.SCIENCE.name
            s == "computer" || s.contains("computer") || s.contains("it") || s.contains("excel") || s.contains("ڪمپيوٽر") -> SubjectId.COMPUTER.name
            s == "pakistan_studies" || s.contains("pak") || s.contains("constitution") -> SubjectId.PAKISTAN_STUDIES.name
            s == "islamiat" || s.contains("islam") || s.contains("ethics") || s.contains("quran") || s.contains("اسلام") -> SubjectId.ISLAMIAT.name
            s == "general_knowledge" || s.contains("gk") || s.contains("general") || s.contains("pedagog") || s.contains("current") -> SubjectId.GENERAL_KNOWLEDGE.name
            else -> SubjectId.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }?.name
        }
    }

    private fun inferSubjectFromText(text: String): String {
        val t = text.lowercase()
        return when {
            t.contains("preposition") || t.contains("synonym") || t.contains("antonym") || t.contains("grammar") || t.contains("fond ") -> SubjectId.ENGLISH.name
            t.contains("excel") || t.contains("cpu") || t.contains("ram") || t.contains("computer") || t.contains("software") -> SubjectId.COMPUTER.name
            t.contains("sin(") || t.contains("triangle") || t.contains("angle") || t.contains("series:") || t.contains("20% of") || t.contains("4x -") -> SubjectId.MATHEMATICS.name
            t.contains("quran") || t.contains("surah") || t.contains("battle of") || t.contains("islam") || t.contains("غزوو") || t.contains("قرآن") -> SubjectId.ISLAMIAT.name
            t.contains("constitution") || t.contains("resolution") || t.contains("national flower") || t.contains("national animal") || t.contains("قرارداد") || t.contains("آئين") -> SubjectId.PAKISTAN_STUDIES.name
            t.contains("shah jo risalo") || t.contains("sindhi") || t.contains("روشني") || t.contains("سنڌي") -> SubjectId.SINDHI.name
            t.contains("plant") || t.contains("cell") || t.contains("force") || t.contains("ph value") || t.contains("vitamin") || t.contains("ohm") || t.contains("newton") || t.contains("dna") || t.contains("sound") || t.contains("sodium") || t.contains("skin") -> SubjectId.SCIENCE.name
            else -> SubjectId.GENERAL_KNOWLEDGE.name
        }
    }

    private fun JSONArray?.toStrList(size: Int): List<String> {
        if (this == null) return List(size) { "" }
        return List(size) { idx -> optString(idx, "") }
    }
}

object MistakeNotebookCodec {
    fun encode(items: List<QuestionEntity>): String {
        val arr = JSONArray()
        items.forEach { q ->
            val obj = JSONObject().apply {
                put("id", q.id)
                put("subjectId", q.subjectId)
                put("categoryId", q.categoryId)
                put("questionSd", q.questionSd)
                put("questionEn", q.questionEn)
                put("optionASd", q.optionASd)
                put("optionBSd", q.optionBSd)
                put("optionCSd", q.optionCSd)
                put("optionDSd", q.optionDSd)
                put("optionAEn", q.optionAEn)
                put("optionBEn", q.optionBEn)
                put("optionCEn", q.optionCEn)
                put("optionDEn", q.optionDEn)
                put("correctIndex", q.correctIndex)
                put("explanationSd", q.explanationSd)
                put("explanationEn", q.explanationEn)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decode(rawJson: String): List<QuestionEntity> {
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        QuestionEntity(
                            id = o.optInt("id", 90000 + i),
                            subjectId = o.optString("subjectId", SubjectId.GENERAL_KNOWLEDGE.name),
                            categoryId = o.optString("categoryId", ExamCategoryId.STS.name),
                            questionSd = o.optString("questionSd"),
                            questionEn = o.optString("questionEn"),
                            optionASd = o.optString("optionASd"),
                            optionBSd = o.optString("optionBSd"),
                            optionCSd = o.optString("optionCSd"),
                            optionDSd = o.optString("optionDSd"),
                            optionAEn = o.optString("optionAEn"),
                            optionBEn = o.optString("optionBEn"),
                            optionCEn = o.optString("optionCEn"),
                            optionDEn = o.optString("optionDEn"),
                            correctIndex = o.optInt("correctIndex", 0).coerceIn(0, 3),
                            explanationSd = o.optString("explanationSd"),
                            explanationEn = o.optString("explanationEn"),
                            isPastPaper = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
