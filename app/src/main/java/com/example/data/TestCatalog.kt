package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SyllabusSubjectItem(
    val subjectId: String,
    val nameSd: String,
    val nameEn: String,
    val weightagePercent: Int,
    val topicsSd: String,
    val topicsEn: String
) {
    fun name(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) nameSd.ifBlank { nameEn } else nameEn.ifBlank { nameSd }

    fun topics(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) topicsSd.ifBlank { topicsEn } else topicsEn.ifBlank { topicsSd }

    fun resolveSubjectId(): SubjectId? =
        SubjectId.entries.firstOrNull { it.name.equals(subjectId, ignoreCase = true) }
}

data class ExamNoteRef(
    val subjectId: String,
    val titleSd: String,
    val titleEn: String,
    val summarySd: String,
    val summaryEn: String
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }

    fun summary(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) summarySd.ifBlank { summaryEn } else summaryEn.ifBlank { summarySd }

    fun resolveSubjectId(): SubjectId? =
        SubjectId.entries.firstOrNull { it.name.equals(subjectId, ignoreCase = true) }
}

data class ExamPastPaperRef(
    val year: String,
    val titleSd: String,
    val titleEn: String,
    val questionCount: Int
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }
}

data class ExamSolvedMcq(
    val questionSd: String,
    val questionEn: String,
    val optionsSd: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationSd: String,
    val explanationEn: String
) {
    fun question(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) questionSd.ifBlank { questionEn } else questionEn.ifBlank { questionSd }

    fun options(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.SINDHI) optionsSd.ifEmpty { optionsEn } else optionsEn.ifEmpty { optionsSd }

    fun explanation(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) explanationSd.ifBlank { explanationEn } else explanationEn.ifBlank { explanationSd }
}

data class ExamTestItem(
    val id: String,
    val code: String,
    val categoryId: String,
    val badge: String,
    val titleSd: String,
    val titleEn: String,
    val subtitleSd: String,
    val subtitleEn: String,
    val durationMinutes: Int,
    val totalMarks: Int,
    val passingMarks: Int,
    val negativeMarkingSd: String,
    val negativeMarkingEn: String,
    val overviewSd: String,
    val overviewEn: String,
    val syllabus: List<SyllabusSubjectItem>,
    val subjectNotes: List<ExamNoteRef>,
    val pastPapers: List<ExamPastPaperRef>,
    val solvedMcqs: List<ExamSolvedMcq>,
    val tipsSd: List<String>,
    val tipsEn: List<String>
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }

    fun subtitle(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) subtitleSd.ifBlank { subtitleEn } else subtitleEn.ifBlank { subtitleSd }

    fun overview(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) overviewSd.ifBlank { overviewEn } else overviewEn.ifBlank { overviewSd }

    fun negativeMarking(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) negativeMarkingSd.ifBlank { negativeMarkingEn } else negativeMarkingEn.ifBlank { negativeMarkingSd }

    fun tips(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.SINDHI) tipsSd.ifEmpty { tipsEn } else tipsEn.ifEmpty { tipsSd }

    fun resolveCategoryId(): ExamCategoryId =
        ExamCategoryId.entries.firstOrNull { it.name.equals(categoryId, ignoreCase = true) }
            ?: ExamCategoryId.STS
}

data class ExamCategoryItem(
    val id: String,
    val badge: String,
    val titleSd: String,
    val titleEn: String,
    val subtitleSd: String,
    val subtitleEn: String,
    val defaultExpanded: Boolean,
    val tests: List<ExamTestItem>
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }

    fun subtitle(lang: AppLanguage): String =
        if (lang == AppLanguage.SINDHI) subtitleSd.ifBlank { subtitleEn } else subtitleEn.ifBlank { subtitleSd }

    fun resolveCategoryId(): ExamCategoryId =
        ExamCategoryId.entries.firstOrNull { it.name.equals(id, ignoreCase = true) }
            ?: ExamCategoryId.OTHER_GOVT
}

data class TestsCatalogBundle(
    val version: Int = 1,
    val updatedAt: String = "",
    val categories: List<ExamCategoryItem> = emptyList()
)

data class TestsCatalogUiState(
    val bundle: TestsCatalogBundle = TestsCatalogBundle(),
    val isSyncing: Boolean = false,
    val isSyncedRemote: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val errorMessage: String? = null
)

object TestCatalogParser {

    fun loadFromAssets(context: Context): TestsCatalogBundle {
        return runCatching {
            val raw = context.assets.open("tests.json").bufferedReader().use { it.readText() }
            parse(raw)
        }.getOrDefault(TestsCatalogBundle())
    }

    fun parse(rawJson: String): TestsCatalogBundle {
        val root = JSONObject(rawJson)
        val categoriesArr = root.optJSONArray("categories") ?: JSONArray()
        val categories = buildList {
            for (i in 0 until categoriesArr.length()) {
                val c = categoriesArr.optJSONObject(i) ?: continue
                val catId = c.optString("id", "OTHER_GOVT")
                val testsArr = c.optJSONArray("tests") ?: JSONArray()
                val tests = buildList {
                    for (j in 0 until testsArr.length()) {
                        val t = testsArr.optJSONObject(j) ?: continue
                        add(parseTestItem(t, catId))
                    }
                }
                add(
                    ExamCategoryItem(
                        id = catId,
                        badge = c.optString("badge", "${tests.size}"),
                        titleSd = c.optString("titleSd"),
                        titleEn = c.optString("titleEn"),
                        subtitleSd = c.optString("subtitleSd"),
                        subtitleEn = c.optString("subtitleEn"),
                        defaultExpanded = c.optBoolean("defaultExpanded", i == 0),
                        tests = tests
                    )
                )
            }
        }
        return TestsCatalogBundle(
            version = root.optInt("version", 1),
            updatedAt = root.optString("updatedAt", ""),
            categories = categories
        )
    }

    private fun parseTestItem(t: JSONObject, fallbackCatId: String): ExamTestItem {
        val syllabusArr = t.optJSONArray("syllabus") ?: JSONArray()
        val syllabus = buildList {
            for (k in 0 until syllabusArr.length()) {
                val s = syllabusArr.optJSONObject(k) ?: continue
                add(
                    SyllabusSubjectItem(
                        subjectId = s.optString("subjectId", "GENERAL_KNOWLEDGE"),
                        nameSd = s.optString("nameSd"),
                        nameEn = s.optString("nameEn"),
                        weightagePercent = s.optInt("weightagePercent", 0),
                        topicsSd = s.optString("topicsSd"),
                        topicsEn = s.optString("topicsEn")
                    )
                )
            }
        }

        val notesArr = t.optJSONArray("subjectNotes") ?: JSONArray()
        val notes = buildList {
            for (k in 0 until notesArr.length()) {
                val n = notesArr.optJSONObject(k) ?: continue
                add(
                    ExamNoteRef(
                        subjectId = n.optString("subjectId", "SCIENCE"),
                        titleSd = n.optString("titleSd"),
                        titleEn = n.optString("titleEn"),
                        summarySd = n.optString("summarySd"),
                        summaryEn = n.optString("summaryEn")
                    )
                )
            }
        }

        val papersArr = t.optJSONArray("pastPapers") ?: JSONArray()
        val papers = buildList {
            for (k in 0 until papersArr.length()) {
                val p = papersArr.optJSONObject(k) ?: continue
                add(
                    ExamPastPaperRef(
                        year = p.optString("year", ""),
                        titleSd = p.optString("titleSd"),
                        titleEn = p.optString("titleEn"),
                        questionCount = p.optInt("questionCount", 100)
                    )
                )
            }
        }

        val mcqsArr = t.optJSONArray("solvedMcqs") ?: JSONArray()
        val mcqs = buildList {
            for (k in 0 until mcqsArr.length()) {
                val m = mcqsArr.optJSONObject(k) ?: continue
                add(
                    ExamSolvedMcq(
                        questionSd = m.optString("questionSd"),
                        questionEn = m.optString("questionEn"),
                        optionsSd = m.optJSONArray("optionsSd").toStringList(),
                        optionsEn = m.optJSONArray("optionsEn").toStringList(),
                        correctIndex = m.optInt("correctIndex", 0).coerceIn(0, 3),
                        explanationSd = m.optString("explanationSd"),
                        explanationEn = m.optString("explanationEn")
                    )
                )
            }
        }

        return ExamTestItem(
            id = t.optString("id"),
            code = t.optString("code", "TEST"),
            categoryId = t.optString("categoryId", fallbackCatId),
            badge = t.optString("badge", ""),
            titleSd = t.optString("titleSd"),
            titleEn = t.optString("titleEn"),
            subtitleSd = t.optString("subtitleSd"),
            subtitleEn = t.optString("subtitleEn"),
            durationMinutes = t.optInt("durationMinutes", 90),
            totalMarks = t.optInt("totalMarks", 100),
            passingMarks = t.optInt("passingMarks", 50),
            negativeMarkingSd = t.optString("negativeMarkingSd"),
            negativeMarkingEn = t.optString("negativeMarkingEn"),
            overviewSd = t.optString("overviewSd"),
            overviewEn = t.optString("overviewEn"),
            syllabus = syllabus,
            subjectNotes = notes,
            pastPapers = papers,
            solvedMcqs = mcqs,
            tipsSd = t.optJSONArray("tipsSd").toStringList(),
            tipsEn = t.optJSONArray("tipsEn").toStringList()
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val v = optString(i).trim()
                if (v.isNotEmpty()) add(v)
            }
        }
    }
}
