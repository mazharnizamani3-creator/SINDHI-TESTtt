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
    val questions: List<QuestionEntity>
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
    val isOfflineFallback: Boolean = false
)

data class QuizReviewItem(
    val question: QuestionEntity,
    val selectedOptionIndex: Int?,
    val isTimedOut: Boolean,
    val isCorrect: Boolean
)

object QuizCatalogParser {

    fun loadFromAssets(context: Context): QuizzesCatalogBundle {
        return runCatching {
            val raw = context.assets.open("quizzes.json").bufferedReader().use { it.readText() }
            parse(raw)
        }.getOrDefault(QuizzesCatalogBundle())
    }

    fun parse(rawJson: String): QuizzesCatalogBundle {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("quizzes") ?: JSONArray()
        val quizzes = buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val quizId = item.optString("id", "quiz_$i")
                val categoryBadge = item.optString("categoryBadge", "PST")
                val subj = item.optString("subjectId").takeIf { it.isNotBlank() && it != "null" }
                val qArr = item.optJSONArray("questions") ?: JSONArray()
                val questions = buildList {
                    for (j in 0 until qArr.length()) {
                        val q = qArr.optJSONObject(j) ?: continue
                        val optsSd = q.optJSONArray("optionsSd").toStrList(4)
                        val optsEn = q.optJSONArray("optionsEn").toStrList(4)
                        val stableId = (50000 + i * 100 + j)
                        add(
                            QuestionEntity(
                                id = stableId,
                                subjectId = subj ?: SubjectId.GENERAL_KNOWLEDGE.name,
                                categoryId = resolveCategoryFromBadge(categoryBadge).name,
                                questionSd = q.optString("questionSd"),
                                questionEn = q.optString("questionEn"),
                                optionASd = optsSd.getOrElse(0) { "" },
                                optionBSd = optsSd.getOrElse(1) { "" },
                                optionCSd = optsSd.getOrElse(2) { "" },
                                optionDSd = optsSd.getOrElse(3) { "" },
                                optionAEn = optsEn.getOrElse(0) { optsSd.getOrElse(0) { "" } },
                                optionBEn = optsEn.getOrElse(1) { optsSd.getOrElse(1) { "" } },
                                optionCEn = optsEn.getOrElse(2) { optsSd.getOrElse(2) { "" } },
                                optionDEn = optsEn.getOrElse(3) { optsSd.getOrElse(3) { "" } },
                                correctIndex = q.optInt("correctIndex", 0).coerceIn(0, 3),
                                explanationSd = q.optString("explanationSd"),
                                explanationEn = q.optString("explanationEn"),
                                isPastPaper = false
                            )
                        )
                    }
                }
                add(
                    MockQuizItem(
                        id = quizId,
                        titleSd = item.optString("titleSd"),
                        titleEn = item.optString("titleEn"),
                        categoryBadge = categoryBadge,
                        subjectId = subj,
                        difficulty = item.optString("difficulty", "MEDIUM"),
                        isLive = item.optBoolean("isLive", false),
                        isNew = item.optBoolean("isNew", false),
                        negativeMarking = item.optBoolean("negativeMarking", false),
                        totalQuestions = item.optInt("totalQuestions", questions.size).coerceAtLeast(questions.size),
                        questions = questions
                    )
                )
            }
        }
        return QuizzesCatalogBundle(
            version = root.optInt("version", 1),
            updatedAt = root.optString("updatedAt", ""),
            quizzes = quizzes
        )
    }

    private fun resolveCategoryFromBadge(badge: String): ExamCategoryId = when {
        badge.contains("PST", true) || badge.contains("JEST", true) ||
            badge.contains("EST", true) || badge.contains("JST", true) ||
            badge.contains("HST", true) -> ExamCategoryId.TEACHING
        badge.contains("SPSC", true) -> ExamCategoryId.SPSC
        badge.contains("Police", true) -> ExamCategoryId.SINDH_POLICE
        badge.contains("IBA", true) -> ExamCategoryId.IBA_SUKKUR
        else -> ExamCategoryId.STS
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
