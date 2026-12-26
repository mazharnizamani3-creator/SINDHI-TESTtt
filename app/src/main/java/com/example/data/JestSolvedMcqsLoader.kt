package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap

data class JestSolvedMcq(
    val id: String,
    val subject: String,
    val topic: String,
    val question: String,
    val options: List<String>,
    val answer: String
)

/**
 * Loads the 256 offline-first solved JEST/PST MCQs from
 * app/src/main/assets/jest_solved_mcqs.json safely on Dispatchers.IO.
 *
 * Deterministic numeric IDs (100_001..100_256) are registered against their
 * exact string IDs ("sindhi_001".."sci_256") so AttemptedMcqsStorage tracks
 * zero-repeat progress using the canonical asset IDs.
 */
object JestSolvedMcqsLoader {
    private const val ASSET_FILE = "jest_solved_mcqs.json"
    private const val QUESTION_ID_BASE = 100_000
    private const val PAST_PAPER_ID_BASE = 10_000 // PastPaperQuestion.toQuestionEntity() adds 90_000 -> 100_000

    @Volatile
    private var cachedMcqs: List<JestSolvedMcq>? = null

    private val intToStringId = ConcurrentHashMap<Int, String>()

    fun stringIdFor(questionId: Int): String? = intToStringId[questionId]

    suspend fun loadFromAssets(context: Context): List<JestSolvedMcq> = withContext(Dispatchers.IO) {
        cachedMcqs?.let { return@withContext it }
        try {
            val raw = context.applicationContext.assets.open(ASSET_FILE).use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
            }
            val arr = JSONArray(raw)
            val parsed = buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val subject = obj.optString("subject", "").trim()
                    val topic = obj.optString("topic", "").trim()
                    val question = obj.optString("question", "").trim()
                    val answer = obj.optString("answer", "A").trim().uppercase()
                    val optsArr = obj.optJSONArray("options")
                    if (id.isBlank() || question.isBlank() || optsArr == null || optsArr.length() < 4) continue
                    val options = List(4) { idx -> optsArr.optString(idx, "").trim() }
                    val item = JestSolvedMcq(
                        id = id,
                        subject = subject,
                        topic = topic,
                        question = question,
                        options = options,
                        answer = answer
                    )
                    add(item)
                    intToStringId[QUESTION_ID_BASE + size] = id
                }
            }
            cachedMcqs = parsed
            parsed
        } catch (e: Exception) {
            Log.w("JestSolvedMcqsLoader", "Failed loading $ASSET_FILE: ${e.message}")
            emptyList()
        }
    }

    suspend fun loadQuestionsFromAssets(context: Context): List<QuestionEntity> {
        val items = loadFromAssets(context)
        return items.mapIndexed { index, item -> toQuestionEntity(item, index + 1) }
    }

    suspend fun loadPastPaperQuestionsFromAssets(context: Context): List<PastPaperQuestion> {
        val items = loadFromAssets(context)
        return items.mapIndexed { index, item -> toPastPaperQuestion(item, index + 1) }
    }

    fun toQuestionEntity(item: JestSolvedMcq, oneBasedIndex: Int): QuestionEntity {
        val numericId = QUESTION_ID_BASE + oneBasedIndex
        intToStringId[numericId] = item.id
        val correctIndex = when (item.answer.uppercase()) {
            "B" -> 1
            "C" -> 2
            "D" -> 3
            else -> 0
        }
        val subjectId = mapSubjectId(item.subject)
        val explanation = if (item.topic.isNotBlank()) {
            "Topic: ${item.topic} • Correct Answer: ${item.answer}) ${item.options.getOrElse(correctIndex) { "" }}"
        } else {
            "Correct Answer: ${item.answer}) ${item.options.getOrElse(correctIndex) { "" }}"
        }
        return QuestionEntity(
            id = numericId,
            subjectId = subjectId.name,
            categoryId = ExamCategoryId.TEACHING.name,
            questionSd = item.question,
            questionEn = item.question,
            optionASd = item.options.getOrElse(0) { "" },
            optionBSd = item.options.getOrElse(1) { "" },
            optionCSd = item.options.getOrElse(2) { "" },
            optionDSd = item.options.getOrElse(3) { "" },
            optionAEn = item.options.getOrElse(0) { "" },
            optionBEn = item.options.getOrElse(1) { "" },
            optionCEn = item.options.getOrElse(2) { "" },
            optionDEn = item.options.getOrElse(3) { "" },
            correctIndex = correctIndex,
            explanationSd = explanation,
            explanationEn = explanation,
            isPastPaper = true,
            pastPaperYear = 2025
        )
    }

    fun toPastPaperQuestion(item: JestSolvedMcq, oneBasedIndex: Int): PastPaperQuestion {
        val numericQuestionId = QUESTION_ID_BASE + oneBasedIndex
        intToStringId[numericQuestionId] = item.id
        val correctIndex = when (item.answer.uppercase()) {
            "B" -> 1
            "C" -> 2
            "D" -> 3
            else -> 0
        }
        val section = mapPastPaperSection(item.subject)
        val examLabel = if (item.topic.isNotBlank()) "Solved • ${item.topic}" else "Solved MCQ"
        val explanation = "Answer: ${item.answer}) ${item.options.getOrElse(correctIndex) { "" }}"
        return PastPaperQuestion(
            id = PAST_PAPER_ID_BASE + oneBasedIndex,
            examLabel = examLabel,
            section = section,
            questionEn = item.question,
            questionSd = item.question,
            optionsEn = item.options,
            optionsSd = item.options,
            correctIndex = correctIndex,
            explanationEn = explanation,
            explanationSd = explanation
        )
    }

    fun mergeWithRemote(
        assetItems: List<QuestionEntity>,
        remoteMcqs: List<QuestionEntity>
    ): List<QuestionEntity> {
        val seen = mutableSetOf<String>()
        return (remoteMcqs + assetItems).filter { q ->
            val key = (q.questionEn.ifBlank { q.questionSd }).trim().lowercase()
            key.isNotBlank() && seen.add(key)
        }
    }

    private fun mapSubjectId(subject: String): SubjectId = when {
        subject.contains("Sindhi", ignoreCase = true) -> SubjectId.SINDHI
        subject.contains("English", ignoreCase = true) -> SubjectId.ENGLISH
        subject.contains("Math", ignoreCase = true) -> SubjectId.MATHEMATICS
        subject.contains("Science", ignoreCase = true) -> SubjectId.SCIENCE
        else -> SubjectId.GENERAL_KNOWLEDGE
    }

    private fun mapPastPaperSection(subject: String): PastPaperSection = when {
        subject.contains("Sindhi", ignoreCase = true) -> PastPaperSection.SINDHI_URDU
        subject.contains("English", ignoreCase = true) -> PastPaperSection.ENGLISH
        subject.contains("Math", ignoreCase = true) -> PastPaperSection.MATHEMATICS
        subject.contains("Science", ignoreCase = true) -> PastPaperSection.GENERAL_SCIENCE
        else -> PastPaperSection.ALL
    }
}
