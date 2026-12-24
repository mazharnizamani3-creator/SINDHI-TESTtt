package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PastPaperMeta(
    val id: String,
    val categoryId: String,
    val year: Int,
    val titleSd: String,
    val titleEn: String,
    val totalMcqs: Int
)

data class AppAnnouncementItem(
    val titleSd: String,
    val titleEn: String,
    val bodySd: String,
    val bodyEn: String
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) titleSd else titleEn
    fun body(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) bodySd else bodyEn
}

data class AppReleaseInfo(
    val version: String = "1.0.0",
    val releaseDate: String = "2026-12-22",
    val headlineSd: String = "سنڌ ٽيسٽ تياري v1.0.0",
    val headlineEn: String = "Sindh Test Preparation v1.0.0",
    val announcements: List<AppAnnouncementItem> = emptyList()
)

data class UpdateAnnouncement(
    val id: String,
    val badge: String,
    val titleSd: String,
    val titleEn: String,
    val bodySd: String,
    val bodyEn: String
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }
    fun body(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) bodySd.ifBlank { bodyEn } else bodyEn.ifBlank { bodySd }
}

data class TodaysExamFocus(
    val subjectId: String = SubjectId.SCIENCE.name,
    val subjectSd: String = "جنرل سائنس",
    val subjectEn: String = "General Science",
    val topicSd: String = "فوٽوسنٿيسس ۽ توانائي",
    val topicEn: String = "Photosynthesis & Energy",
    val tipSd: String = "اڄ گهٽ ۾ گهٽ 10 سائنس MCQs حل ڪريو.",
    val tipEn: String = "Solve 10 Science MCQs today.",
    val recommendedQuestions: Int = 10
) {
    fun subject(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) subjectSd.ifBlank { subjectEn } else subjectEn.ifBlank { subjectSd }
    fun topic(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) topicSd.ifBlank { topicEn } else topicEn.ifBlank { topicSd }
    fun tip(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) tipSd.ifBlank { tipEn } else tipEn.ifBlank { tipSd }
}

data class WordOfTheDay(
    val wordSd: String = "ڏاهپ",
    val wordEn: String = "Wisdom",
    val transliteration: String = "Dahap",
    val meaningSd: String = "علم ۽ سمجھه سان درست فيصلو ڪرڻ جي صلاحيت.",
    val meaningEn: String = "The ability to make sound decisions with knowledge and judgment.",
    val exampleSd: String = "استاد جي ڏاهپ شاگردن جي ڪاميابي جو رستو روشن ڪري ٿي.",
    val exampleEn: String = "A teacher's wisdom lights the path to student success."
)

data class DiscoverSindhHighlight(
    val titleSd: String = "موهن جو دڙو",
    val titleEn: String = "Moen jo Daro",
    val summarySd: String = "لاڙڪاڻي ويجهو 4,500 سال پراڻو سنڌو تهذيب جو شهر.",
    val summaryEn: String = "4,500-year-old Indus Valley Civilization city near Larkana.",
    val highlightFactSd: String = "UNESCO عالمي ورثي ۾ 1980ع ۾ شامل ڪيو ويو.",
    val highlightFactEn: String = "Inscribed as a UNESCO World Heritage Site in 1980."
)

data class CalendarEventItem(
    val id: String,
    val dateLabel: String,
    val month: Int = 0,
    val day: Int = 0,
    val type: String = "EXAM",
    val titleSd: String = "",
    val titleEn: String = "",
    val noteSd: String = "",
    val noteEn: String = ""
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }
    fun note(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) noteSd.ifBlank { noteEn } else noteEn.ifBlank { noteSd }
}

data class BrainChallengeItem(
    val id: String,
    val category: String = "LOGIC",
    val questionSd: String = "",
    val questionEn: String = "",
    val hintSd: String = "",
    val hintEn: String = "",
    val answerSd: String = "",
    val answerEn: String = ""
) {
    fun question(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) questionSd.ifBlank { questionEn } else questionEn.ifBlank { questionSd }
    fun hint(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) hintSd.ifBlank { hintEn } else hintEn.ifBlank { hintSd }
    fun answer(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) answerSd.ifBlank { answerEn } else answerEn.ifBlank { answerSd }
}

data class MotivationItem(
    val id: String,
    val quoteSd: String = "",
    val quoteEn: String = "",
    val authorSd: String = "",
    val authorEn: String = "",
    val storySd: String = "",
    val storyEn: String = ""
) {
    fun quote(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) quoteSd.ifBlank { quoteEn } else quoteEn.ifBlank { quoteSd }
    fun author(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) authorSd.ifBlank { authorEn } else authorEn.ifBlank { authorSd }
    fun story(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) storySd.ifBlank { storyEn } else storyEn.ifBlank { storySd }
}

data class DiscoverSindhCardItem(
    val id: String,
    val category: String = "HERITAGE",
    val titleSd: String = "",
    val titleEn: String = "",
    val summarySd: String = "",
    val summaryEn: String = "",
    val factSd: String = "",
    val factEn: String = ""
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }
    fun summary(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) summarySd.ifBlank { summaryEn } else summaryEn.ifBlank { summarySd }
    fun fact(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) factSd.ifBlank { factEn } else factEn.ifBlank { factSd }
}

data class CareerHubItem(
    val id: String,
    val type: String = "JOB",
    val titleSd: String = "",
    val titleEn: String = "",
    val sourceName: String = "",
    val sourceUrl: String = "",
    val deadline: String = "",
    val summarySd: String = "",
    val summaryEn: String = ""
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) titleSd.ifBlank { titleEn } else titleEn.ifBlank { titleSd }
    fun summary(lang: AppLanguage) = if (lang == AppLanguage.SINDHI) summarySd.ifBlank { summaryEn } else summaryEn.ifBlank { summarySd }
}

data class AppUpdatesBundle(
    val announcements: List<UpdateAnnouncement> = emptyList(),
    val todaysFocus: TodaysExamFocus = TodaysExamFocus(),
    val wordOfTheDay: WordOfTheDay = WordOfTheDay(),
    val discoverSindh: DiscoverSindhHighlight = DiscoverSindhHighlight(),
    val calendarEvents: List<CalendarEventItem> = emptyList(),
    val brainChallenges: List<BrainChallengeItem> = emptyList(),
    val dailyMotivation: List<MotivationItem> = emptyList(),
    val discoverSindhItems: List<DiscoverSindhCardItem> = emptyList(),
    val careerHub: List<CareerHubItem> = emptyList(),
    val dailyHadiths: List<DailyHadithItem> = emptyList()
)

object AssetContentLoader {

    fun loadUpdatesFromAssets(context: Context): AppUpdatesBundle {
        return runCatching {
            val raw = context.assets.open("updates.json").bufferedReader().use { it.readText() }
            parseUpdatesJson(raw)
        }.getOrDefault(AppUpdatesBundle())
    }

    fun parseUpdatesJson(raw: String): AppUpdatesBundle {
        val obj = JSONObject(raw)
        val arr = obj.optJSONArray("announcements") ?: JSONArray()
        val anns = buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                add(
                    UpdateAnnouncement(
                        id = item.optString("id", "ann_$i"),
                        badge = item.optString("badge", "NEW"),
                        titleSd = item.optString("titleSd"),
                        titleEn = item.optString("titleEn"),
                        bodySd = item.optString("bodySd"),
                        bodyEn = item.optString("bodyEn")
                    )
                )
            }
        }
        val focusObj = obj.optJSONObject("todaysFocus")
        val focus = if (focusObj != null) {
            TodaysExamFocus(
                subjectId = focusObj.optString("subjectId", SubjectId.SCIENCE.name),
                subjectSd = focusObj.optString("subjectSd", "جنرل سائنس"),
                subjectEn = focusObj.optString("subjectEn", "General Science"),
                topicSd = focusObj.optString("topicSd"),
                topicEn = focusObj.optString("topicEn"),
                tipSd = focusObj.optString("tipSd"),
                tipEn = focusObj.optString("tipEn"),
                recommendedQuestions = focusObj.optInt("recommendedQuestions", 10)
            )
        } else TodaysExamFocus()

        val wordObj = obj.optJSONObject("wordOfTheDay")
        val word = if (wordObj != null) {
            WordOfTheDay(
                wordSd = wordObj.optString("wordSd", "ڏاهپ"),
                wordEn = wordObj.optString("wordEn", "Wisdom"),
                transliteration = wordObj.optString("transliteration", "Dahap"),
                meaningSd = wordObj.optString("meaningSd"),
                meaningEn = wordObj.optString("meaningEn"),
                exampleSd = wordObj.optString("exampleSd"),
                exampleEn = wordObj.optString("exampleEn")
            )
        } else WordOfTheDay()

        val discoverObj = obj.optJSONObject("discoverSindh")
        val discover = if (discoverObj != null) {
            DiscoverSindhHighlight(
                titleSd = discoverObj.optString("titleSd"),
                titleEn = discoverObj.optString("titleEn"),
                summarySd = discoverObj.optString("summarySd"),
                summaryEn = discoverObj.optString("summaryEn"),
                highlightFactSd = discoverObj.optString("highlightFactSd"),
                highlightFactEn = discoverObj.optString("highlightFactEn")
            )
        } else DiscoverSindhHighlight()

        val eventsArr = obj.optJSONArray("calendarEvents") ?: JSONArray()
        val events = buildList {
            for (i in 0 until eventsArr.length()) {
                val e = eventsArr.optJSONObject(i) ?: continue
                add(
                    CalendarEventItem(
                        id = e.optString("id", "ev_$i"),
                        dateLabel = e.optString("dateLabel"),
                        month = e.optInt("month", 0),
                        day = e.optInt("day", 0),
                        type = e.optString("type", "EXAM"),
                        titleSd = e.optString("titleSd"),
                        titleEn = e.optString("titleEn"),
                        noteSd = e.optString("noteSd"),
                        noteEn = e.optString("noteEn")
                    )
                )
            }
        }

        val challengesArr = obj.optJSONArray("brainChallenges") ?: JSONArray()
        val challenges = buildList {
            for (i in 0 until challengesArr.length()) {
                val c = challengesArr.optJSONObject(i) ?: continue
                add(
                    BrainChallengeItem(
                        id = c.optString("id", "bc_$i"),
                        category = c.optString("category", "LOGIC"),
                        questionSd = c.optString("questionSd"),
                        questionEn = c.optString("questionEn"),
                        hintSd = c.optString("hintSd"),
                        hintEn = c.optString("hintEn"),
                        answerSd = c.optString("answerSd"),
                        answerEn = c.optString("answerEn")
                    )
                )
            }
        }

        val motArr = obj.optJSONArray("dailyMotivation") ?: JSONArray()
        val motivations = buildList {
            for (i in 0 until motArr.length()) {
                val m = motArr.optJSONObject(i) ?: continue
                add(
                    MotivationItem(
                        id = m.optString("id", "mot_$i"),
                        quoteSd = m.optString("quoteSd"),
                        quoteEn = m.optString("quoteEn"),
                        authorSd = m.optString("authorSd"),
                        authorEn = m.optString("authorEn"),
                        storySd = m.optString("storySd"),
                        storyEn = m.optString("storyEn")
                    )
                )
            }
        }

        val dsArr = obj.optJSONArray("discoverSindhItems") ?: JSONArray()
        val discoverItems = buildList {
            for (i in 0 until dsArr.length()) {
                val d = dsArr.optJSONObject(i) ?: continue
                add(
                    DiscoverSindhCardItem(
                        id = d.optString("id", "ds_$i"),
                        category = d.optString("category", "HERITAGE"),
                        titleSd = d.optString("titleSd"),
                        titleEn = d.optString("titleEn"),
                        summarySd = d.optString("summarySd"),
                        summaryEn = d.optString("summaryEn"),
                        factSd = d.optString("factSd"),
                        factEn = d.optString("factEn")
                    )
                )
            }
        }

        val careerArr = obj.optJSONArray("careerHub") ?: JSONArray()
        val careerItems = buildList {
            for (i in 0 until careerArr.length()) {
                val ch = careerArr.optJSONObject(i) ?: continue
                add(
                    CareerHubItem(
                        id = ch.optString("id", "car_$i"),
                        type = ch.optString("type", "JOB"),
                        titleSd = ch.optString("titleSd"),
                        titleEn = ch.optString("titleEn"),
                        sourceName = ch.optString("sourceName"),
                        sourceUrl = ch.optString("sourceUrl"),
                        deadline = ch.optString("deadline"),
                        summarySd = ch.optString("summarySd"),
                        summaryEn = ch.optString("summaryEn")
                    )
                )
            }
        }

        val hadithArr = obj.optJSONArray("dailyHadiths") ?: JSONArray()
        val hadiths = buildList {
            for (i in 0 until hadithArr.length()) {
                val h = hadithArr.optJSONObject(i) ?: continue
                add(
                    DailyHadithItem(
                        id = h.optString("id", "hadith_$i"),
                        arabic = h.optString("arabic"),
                        translationSd = h.optString("translationSd"),
                        translationEn = h.optString("translationEn"),
                        reference = h.optString("reference")
                    )
                )
            }
        }

        return AppUpdatesBundle(
            announcements = anns,
            todaysFocus = focus,
            wordOfTheDay = word,
            discoverSindh = discover,
            calendarEvents = events,
            brainChallenges = challenges,
            dailyMotivation = motivations,
            discoverSindhItems = discoverItems,
            careerHub = careerItems,
            dailyHadiths = hadiths
        )
    }

    fun loadLecturesFromAssets(context: Context): List<LectureEntity> {
        return runCatching {
            val raw = context.assets.open("data/lectures.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        LectureEntity(
                            id = obj.optInt("id", 0),
                            subjectId = obj.optString("subjectId", SubjectId.GENERAL_KNOWLEDGE.name),
                            titleSd = obj.optString("titleSd"),
                            titleEn = obj.optString("titleEn"),
                            teacherName = obj.optString("teacherName", "Sindh Education"),
                            duration = obj.optString("duration", "15:00"),
                            youtubeUrl = obj.optString("youtubeUrl"),
                            descriptionSd = obj.optString("descriptionSd"),
                            descriptionEn = obj.optString("descriptionEn"),
                            isWatched = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun loadExtraQuestionsFromAssets(context: Context): List<QuestionEntity> {
        return runCatching {
            val raw = context.assets.open("data/questions.json").bufferedReader().use { it.readText() }
            parseQuestionsJson(raw)
        }.getOrDefault(emptyList())
    }

    fun parseQuestionsJson(raw: String): List<QuestionEntity> {
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                add(
                    QuestionEntity(
                        id = obj.optInt("id", 1000 + i),
                        subjectId = obj.optString("subjectId", SubjectId.GENERAL_KNOWLEDGE.name),
                        categoryId = obj.optString("categoryId", ExamCategoryId.STS.name),
                        questionSd = obj.optString("questionSd"),
                        questionEn = obj.optString("questionEn"),
                        optionASd = obj.optString("optionASd"),
                        optionBSd = obj.optString("optionBSd"),
                        optionCSd = obj.optString("optionCSd"),
                        optionDSd = obj.optString("optionDSd"),
                        optionAEn = obj.optString("optionAEn"),
                        optionBEn = obj.optString("optionBEn"),
                        optionCEn = obj.optString("optionCEn"),
                        optionDEn = obj.optString("optionDEn"),
                        correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                        explanationSd = obj.optString("explanationSd"),
                        explanationEn = obj.optString("explanationEn"),
                        isPastPaper = obj.optBoolean("isPastPaper", false),
                        pastPaperYear = if (obj.has("pastPaperYear") && !obj.isNull("pastPaperYear")) {
                            obj.optInt("pastPaperYear")
                        } else {
                            null
                        }
                    )
                )
            }
        }
    }

    fun loadScienceNotesFromAssets(context: Context): List<ScienceNoteEntity> {
        return runCatching {
            val raw = context.assets.open("notes.json").bufferedReader().use { it.readText() }
            parseScienceNotesJson(raw)
        }.getOrDefault(emptyList())
    }

    fun parseScienceNotesJson(raw: String): List<ScienceNoteEntity> {
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val categoryStr = obj.optString("categoryId").ifBlank { obj.optString("category") }
                val categoryId = mapCategoryId(categoryStr)
                val grade = obj.optString("grade", "Class 6").ifBlank { "Class 6" }
                val chapterNumber = when {
                    obj.has("chapterNumber") -> obj.optInt("chapterNumber", i + 1)
                    obj.has("chapter") -> obj.optInt("chapter", i + 1)
                    else -> i + 1
                }
                val section = obj.optString("section").trim()

                val titleEn = obj.optString("titleEn").ifBlank { obj.optString("title") }.trim()
                val titleSd = obj.optString("titleSd").ifBlank { titleEn }.trim()
                if (titleEn.isBlank() && titleSd.isBlank()) continue

                val summaryEn = obj.optString("summaryEn").ifBlank { obj.optString("summary") }.trim()
                val summarySd = obj.optString("summarySd").ifBlank { summaryEn }.trim()

                val coreIdeasEn = parseStringOrArray(obj, "coreIdeasEn")
                    .ifBlank { parseStringOrArray(obj, "coreIdeas") }
                val coreIdeasSd = parseStringOrArray(obj, "coreIdeasSd")
                    .ifBlank { coreIdeasEn }

                val rawModelEn = obj.optString("labelledModelTitleEn")
                    .ifBlank { obj.optString("model") }
                    .trim()
                val rawModelSd = obj.optString("labelledModelTitleSd")
                    .ifBlank { rawModelEn }
                    .trim()
                val modelLabelsEn = obj.optString("labelledModelLabelsEn")
                    .ifBlank { splitModelLabels(rawModelEn) }
                val modelLabelsSd = obj.optString("labelledModelLabelsSd")
                    .ifBlank { splitModelLabels(rawModelSd).ifBlank { modelLabelsEn } }
                val modelHeadingEn = if (obj.has("labelledModelTitleEn")) {
                    obj.optString("labelledModelTitleEn")
                } else {
                    if (section.isNotBlank()) "$section Flow" else titleEn
                }
                val modelHeadingSd = obj.optString("labelledModelTitleSd").ifBlank { modelHeadingEn }

                val activityEn = obj.optString("activityEn").ifBlank { obj.optString("activity") }.trim()
                val activitySd = obj.optString("activitySd").ifBlank { activityEn }.trim()

                val selfCheckEn = parseStringOrArray(obj, "selfCheckEn")
                    .ifBlank { parseStringOrArray(obj, "selfCheck") }
                val selfCheckSd = parseStringOrArray(obj, "selfCheckSd")
                    .ifBlank { selfCheckEn }

                add(
                    ScienceNoteEntity(
                        id = obj.optInt("id", i + 1),
                        categoryId = categoryId,
                        grade = grade,
                        chapterNumber = chapterNumber,
                        titleSd = titleSd,
                        titleEn = titleEn,
                        summarySd = summarySd,
                        summaryEn = summaryEn,
                        coreIdeasSd = coreIdeasSd,
                        coreIdeasEn = coreIdeasEn,
                        labelledModelTitleSd = modelHeadingSd,
                        labelledModelTitleEn = modelHeadingEn,
                        labelledModelLabelsSd = modelLabelsSd,
                        labelledModelLabelsEn = modelLabelsEn,
                        activitySd = activitySd,
                        activityEn = activityEn,
                        selfCheckSd = selfCheckSd,
                        selfCheckEn = selfCheckEn
                    )
                )
            }
        }
    }

    private fun mapCategoryId(raw: String): String {
        val norm = raw.trim().lowercase()
        return when {
            norm.contains("bio") -> ScienceNoteCategory.BIOLOGY.name
            norm.contains("chem") -> ScienceNoteCategory.CHEMISTRY.name
            norm.contains("phys") -> ScienceNoteCategory.PHYSICS.name
            else -> ScienceNoteCategory.GENERAL_SCIENCE.name
        }
    }

    private fun parseStringOrArray(obj: JSONObject, key: String): String {
        if (!obj.has(key) || obj.isNull(key)) return ""
        val arr = obj.optJSONArray(key)
        if (arr != null) {
            return buildList {
                for (j in 0 until arr.length()) {
                    val line = arr.optString(j).trim()
                    if (line.isNotEmpty()) add(line)
                }
            }.joinToString("\n")
        }
        return obj.optString(key).trim()
    }

    private fun splitModelLabels(model: String): String {
        if (model.isBlank()) return ""
        val parts = model
            .split("->", "|", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return if (parts.size > 1) parts.joinToString("\n") else model
    }

    fun exportScienceNotesJson(notes: List<ScienceNoteEntity>): String {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("categoryId", n.categoryId)
                    put("grade", n.grade)
                    put("chapterNumber", n.chapterNumber)
                    put("titleSd", n.titleSd)
                    put("titleEn", n.titleEn)
                    put("summarySd", n.summarySd)
                    put("summaryEn", n.summaryEn)
                    put("coreIdeasSd", n.coreIdeasSd)
                    put("coreIdeasEn", n.coreIdeasEn)
                    put("labelledModelTitleSd", n.labelledModelTitleSd)
                    put("labelledModelTitleEn", n.labelledModelTitleEn)
                    put("labelledModelLabelsSd", n.labelledModelLabelsSd)
                    put("labelledModelLabelsEn", n.labelledModelLabelsEn)
                    put("activitySd", n.activitySd)
                    put("activityEn", n.activityEn)
                    put("selfCheckSd", n.selfCheckSd)
                    put("selfCheckEn", n.selfCheckEn)
                }
            )
        }
        return arr.toString(2)
    }

    fun loadPastPapersFromAssets(context: Context): List<PastPaperMeta> {
        return runCatching {
            val raw = context.assets.open("data/past_papers.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        PastPaperMeta(
                            id = obj.optString("id"),
                            categoryId = obj.optString("categoryId"),
                            year = obj.optInt("year", 2024),
                            titleSd = obj.optString("titleSd"),
                            titleEn = obj.optString("titleEn"),
                            totalMcqs = obj.optInt("totalMcqs", 50)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun loadReleaseInfo(context: Context): AppReleaseInfo {
        return runCatching {
            val raw = context.assets.open("data/announcements.json").bufferedReader().use { it.readText() }
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("announcements") ?: JSONArray()
            val items = buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    add(
                        AppAnnouncementItem(
                            titleSd = item.optString("titleSd"),
                            titleEn = item.optString("titleEn"),
                            bodySd = item.optString("bodySd"),
                            bodyEn = item.optString("bodyEn")
                        )
                    )
                }
            }
            AppReleaseInfo(
                version = obj.optString("version", "1.0.0"),
                releaseDate = obj.optString("releaseDate", "2026-12-22"),
                headlineSd = obj.optString("headlineSd"),
                headlineEn = obj.optString("headlineEn"),
                announcements = items
            )
        }.getOrDefault(AppReleaseInfo())
    }

    fun exportLecturesJson(lectures: List<LectureEntity>): String {
        val arr = JSONArray()
        lectures.forEach { l ->
            arr.put(
                JSONObject().apply {
                    put("id", l.id)
                    put("subjectId", l.subjectId)
                    put("titleSd", l.titleSd)
                    put("titleEn", l.titleEn)
                    put("teacherName", l.teacherName)
                    put("duration", l.duration)
                    put("youtubeUrl", l.youtubeUrl)
                    put("descriptionSd", l.descriptionSd)
                    put("descriptionEn", l.descriptionEn)
                }
            )
        }
        return arr.toString(2)
    }

    fun exportQuestionsJson(questions: List<QuestionEntity>): String {
        val arr = JSONArray()
        questions.forEach { q ->
            arr.put(
                JSONObject().apply {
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
                    put("isPastPaper", q.isPastPaper)
                    put("pastPaperYear", q.pastPaperYear ?: JSONObject.NULL)
                }
            )
        }
        return arr.toString(2)
    }

    private val YOUTUBE_ID_REGEX = Regex(
        """(?:youtu\.be/|youtube\.com/(?:embed/|v/|watch\?v=|shorts/))([A-Za-z0-9_-]{11})"""
    )

    fun extractYouTubeId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.matches(Regex("^[A-Za-z0-9_-]{11}$"))) return trimmed
        return YOUTUBE_ID_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
    }

    fun isSafeYouTubeUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        return trimmed.startsWith("https://") && extractYouTubeId(trimmed) != null
    }

    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        return trimmed.startsWith("https://") && trimmed.length > 10
    }
}
