package com.example.data

import android.content.Context
import android.util.Log

/**
 * Tracks attempted MCQ identifiers in SharedPreferences so every normal mock test
 * serves unseen, freshly shuffled questions first. Resets automatically only when
 * the entire question pool has been exhausted.
 */
object AttemptedMcqsStorage {
    private const val PREFS_NAME = "smart_sindh_attempted_mcqs_prefs"
    private const val KEY_ATTEMPTED_IDS = "attempted_ids"

    fun keyFor(q: QuestionEntity): String {
        JestSolvedMcqsLoader.stringIdFor(q.id)?.let { return it }
        SubjectMcqsBankLoader.stringIdFor(q.id)?.let { return it }
        val textKey = (q.questionEn.ifBlank { q.questionSd })
            .trim()
            .lowercase()
            .take(80)
        return "${q.id}:$textKey"
    }

    fun getAttemptedIds(context: Context): Set<String> {
        return try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getStringSet(KEY_ATTEMPTED_IDS, emptySet())
                ?.toSet()
                ?: emptySet()
        } catch (e: Exception) {
            Log.w("AttemptedMcqsStorage", "Failed reading attempted IDs: ${e.message}")
            emptySet()
        }
    }

    /**
     * Returns questions ordered with unseen items shuffled first, followed by
     * previously attempted items shuffled — without mutating stored attempted_ids.
     */
    fun orderUnseenFirst(
        context: Context,
        pool: List<QuestionEntity>
    ): List<QuestionEntity> {
        if (pool.isEmpty()) return emptyList()
        return try {
            val attempted = getAttemptedIds(context)
            val unseen = pool.filter { keyFor(it) !in attempted }.shuffled()
            val seen = pool.filter { keyFor(it) in attempted }.shuffled()
            unseen + seen
        } catch (e: Exception) {
            Log.w("AttemptedMcqsStorage", "Unseen sort fallback: ${e.message}")
            pool.shuffled()
        }
    }

    /**
     * Persists only the selected quiz questions into attempted_ids. If the full
     * combined pool has now been exhausted, clears prior cycle entries first so
     * the next mock test begins a fresh zero-repeat cycle cleanly.
     */
    fun markAttempted(
        context: Context,
        selected: List<QuestionEntity>,
        fullPoolSize: Int = 0
    ) {
        if (selected.isEmpty()) return
        try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val attempted = prefs.getStringSet(KEY_ATTEMPTED_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
            if (fullPoolSize > 0 && attempted.size >= fullPoolSize) {
                attempted.clear()
            }
            selected.forEach { attempted.add(keyFor(it)) }
            prefs.edit().putStringSet(KEY_ATTEMPTED_IDS, attempted).apply()
        } catch (e: Exception) {
            Log.w("AttemptedMcqsStorage", "Failed marking attempted IDs: ${e.message}")
        }
    }

    fun pickUnseenShuffled(
        context: Context,
        pool: List<QuestionEntity>,
        count: Int
    ): List<QuestionEntity> {
        if (pool.isEmpty() || count <= 0) return emptyList()
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val attempted = prefs.getStringSet(KEY_ATTEMPTED_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()

            var unseen = pool.filter { keyFor(it) !in attempted }.shuffled()
            if (unseen.isEmpty()) {
                // Entire pool exhausted — reset automatically for a fresh cycle
                attempted.clear()
                unseen = pool.shuffled()
            }

            val picked = unseen.take(count).toMutableList()
            if (picked.size < count && pool.size > picked.size) {
                val pickedKeys = picked.map { keyFor(it) }.toSet()
                val remainder = pool.filter { keyFor(it) !in pickedKeys }.shuffled()
                picked.addAll(remainder.take(count - picked.size))
                // Pool wrapped around; mark only the new cycle's items
                attempted.clear()
            }

            picked.forEach { attempted.add(keyFor(it)) }
            prefs.edit().putStringSet(KEY_ATTEMPTED_IDS, attempted).apply()
            picked.shuffled()
        } catch (e: Exception) {
            Log.w("AttemptedMcqsStorage", "Zero-repeat fallback to shuffle: ${e.message}")
            pool.shuffled().take(count)
        }
    }

    fun reset(context: Context) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_ATTEMPTED_IDS)
                .apply()
        } catch (e: Exception) {
            Log.w("AttemptedMcqsStorage", "Failed resetting attempted IDs: ${e.message}")
        }
    }
}
