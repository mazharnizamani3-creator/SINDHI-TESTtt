package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads the 6 offline-first 500-MCQ subject banks (3,000 total MCQs) from
 * app/src/main/assets/ safely on Dispatchers.IO.
 *
 * Non-overlapping deterministic numeric ID ranges (200_001..205_500) are mapped
 * to canonical asset string IDs ("sg_001".."cs_500") so AttemptedMcqsStorage
 * tracks zero-repeat progress cleanly across Mock Test, Daily Quiz, and Practice.
 */
object SubjectMcqsBankLoader {

    data class BankSpec(
        val assetFile: String,
        val subjectId: SubjectId,
        val idBase: Int
    )

    val BANKS: List<BankSpec> = listOf(
        BankSpec("sindhi_grammar_500.json", SubjectId.SINDHI, 200_000),
        BankSpec("english_grammar_500.json", SubjectId.ENGLISH, 201_000),
        BankSpec("general_science_500.json", SubjectId.SCIENCE, 202_000),
        BankSpec("gk_500.json", SubjectId.GENERAL_KNOWLEDGE, 203_000),
        BankSpec("pakistan_studies_500.json", SubjectId.PAKISTAN_STUDIES, 204_000),
        BankSpec("computer_science_500.json", SubjectId.COMPUTER, 205_000)
    )

    private val whitespaceRegex = Regex("\\s+")

    @Volatile
    private var cachedBySubject: Map<SubjectId, List<QuestionEntity>>? = null

    @Volatile
    private var cachedAll: List<QuestionEntity>? = null

    private val intToStringId = ConcurrentHashMap<Int, String>()

    fun stringIdFor(questionId: Int): String? = intToStringId[questionId]

    fun normalizedQuestionKey(q: QuestionEntity): String {
        return q.questionEn.ifBlank { q.questionSd }
            .replace(whitespaceRegex, " ")
            .trim()
            .lowercase()
    }

    fun deduplicate(questions: List<QuestionEntity>): List<QuestionEntity> {
        val seen = HashSet<String>(questions.size)
        return questions.filter { q ->
            val key = normalizedQuestionKey(q)
            key.isNotBlank() && seen.add(key)
        }
    }

    suspend fun loadAllQuestions(context: Context): List<QuestionEntity> =
        withContext(Dispatchers.IO) {
            cachedAll?.let { return@withContext it }
            val bySubject = loadAllGrouped(context)
            val all = BANKS.flatMap { bySubject[it.subjectId].orEmpty() }
            cachedAll = all
            all
        }

    suspend fun loadBySubject(context: Context, subjectId: SubjectId): List<QuestionEntity> =
        withContext(Dispatchers.IO) {
            val bySubject = loadAllGrouped(context)
            bySubject[subjectId].orEmpty()
        }

    private fun loadAllGrouped(context: Context): Map<SubjectId, List<QuestionEntity>> {
        cachedBySubject?.let { return it }
        synchronized(this) {
            cachedBySubject?.let { return it }
            val appCtx = context.applicationContext
            val map = LinkedHashMap<SubjectId, List<QuestionEntity>>(BANKS.size)
            for (spec in BANKS) {
                map[spec.subjectId] = loadSingleBank(appCtx, spec)
            }
            cachedBySubject = map
            return map
        }
    }

    private fun loadSingleBank(context: Context, spec: BankSpec): List<QuestionEntity> {
        return try {
            val raw = context.assets.open(spec.assetFile).use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
            }
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val question = obj.optString("question", "").trim()
                    val answer = obj.optString("answer", "A").trim().uppercase()
                    val explanation = obj.optString("explanation", "").trim()
                    val optsArr = obj.optJSONArray("options")
                    if (id.isBlank() || question.isBlank() || optsArr == null || optsArr.length() < 4) {
                        continue
                    }
                    val options = List(4) { idx -> optsArr.optString(idx, "").trim() }
                    val correctIndex = when (answer) {
                        "B" -> 1
                        "C" -> 2
                        "D" -> 3
                        else -> 0
                    }
                    val numericId = spec.idBase + size + 1
                    intToStringId[numericId] = id
                    add(
                        QuestionEntity(
                            id = numericId,
                            subjectId = spec.subjectId.name,
                            categoryId = ExamCategoryId.TEACHING.name,
                            questionSd = question,
                            questionEn = question,
                            optionASd = options[0],
                            optionBSd = options[1],
                            optionCSd = options[2],
                            optionDSd = options[3],
                            optionAEn = options[0],
                            optionBEn = options[1],
                            optionCEn = options[2],
                            optionDEn = options[3],
                            correctIndex = correctIndex,
                            explanationSd = explanation,
                            explanationEn = explanation,
                            isPastPaper = false,
                            pastPaperYear = null
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w("SubjectMcqsBankLoader", "Failed loading ${spec.assetFile}: ${e.message}")
            emptyList()
        }
    }
}
