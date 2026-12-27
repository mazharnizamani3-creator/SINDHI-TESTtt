package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Admin-controlled scheduled mock tests stored locally in SharedPreferences
 * and optionally synced to Firestore `scheduled_mocks` when available.
 */
data class ScheduledMockItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dateTimeLabel: String,
    val startEpochMs: Long,
    val subjectCategory: String,
    val questionCount: Int,
    val durationMinutes: Int,
    val active: Boolean = true
)

object ScheduledMockStorage {
    private const val PREFS_NAME = "smart_sindh_scheduled_mocks_prefs"
    private const val KEY_LIST_JSON = "scheduled_mocks_json"
    private const val COLLECTION = "scheduled_mocks"

    fun loadAll(context: Context): List<ScheduledMockItem> {
        return try {
            val raw = context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LIST_JSON, null)
                ?: return emptyList()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("title", "").trim()
                    if (title.isBlank()) continue
                    add(
                        ScheduledMockItem(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            title = title,
                            dateTimeLabel = o.optString("dateTimeLabel", ""),
                            startEpochMs = o.optLong("startEpochMs", 0L),
                            subjectCategory = o.optString("subjectCategory", "All Subjects"),
                            questionCount = o.optInt("questionCount", 50).coerceIn(5, 200),
                            durationMinutes = o.optInt("durationMinutes", 30).coerceIn(5, 180),
                            active = o.optBoolean("active", true)
                        )
                    )
                }
            }.sortedByDescending { it.startEpochMs }
        } catch (e: Exception) {
            Log.w("ScheduledMockStorage", "Failed loading scheduled mocks: ${e.message}")
            emptyList()
        }
    }

    fun saveItem(context: Context, item: ScheduledMockItem): List<ScheduledMockItem> {
        val current = loadAll(context).toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) current[idx] = item else current.add(0, item)
        persistLocal(context, current)
        trySyncFirestoreUpsert(context, item)
        return current.sortedByDescending { it.startEpochMs }
    }

    fun deleteItem(context: Context, id: String): List<ScheduledMockItem> {
        val updated = loadAll(context).filterNot { it.id == id }
        persistLocal(context, updated)
        try {
            SmartSindhFirestoreRepository.createConfiguredInstance(context)
                .collection(COLLECTION)
                .document(id)
                .delete()
        } catch (_: Exception) { }
        return updated
    }

    fun mergeRemoteAndSave(context: Context, remote: List<ScheduledMockItem>): List<ScheduledMockItem> {
        if (remote.isEmpty()) return loadAll(context)
        val merged = (remote + loadAll(context)).distinctBy { it.id }.sortedByDescending { it.startEpochMs }
        persistLocal(context, merged)
        return merged
    }

    fun fetchFromFirestoreSafe(context: Context, onResult: (List<ScheduledMockItem>) -> Unit) {
        try {
            SmartSindhFirestoreRepository.createConfiguredInstance(context)
                .collection(COLLECTION)
                .get()
                .addOnSuccessListener { snap ->
                    val items = snap.documents.mapNotNull { doc ->
                        val title = doc.getString("title").orEmpty().trim()
                        if (title.isBlank()) return@mapNotNull null
                        ScheduledMockItem(
                            id = doc.id,
                            title = title,
                            dateTimeLabel = doc.getString("dateTimeLabel").orEmpty(),
                            startEpochMs = doc.getLong("startEpochMs") ?: 0L,
                            subjectCategory = doc.getString("subjectCategory").orEmpty().ifBlank { "All Subjects" },
                            questionCount = (doc.getLong("questionCount") ?: 50L).toInt().coerceIn(5, 200),
                            durationMinutes = (doc.getLong("durationMinutes") ?: 30L).toInt().coerceIn(5, 180),
                            active = doc.getBoolean("active") ?: true
                        )
                    }
                    onResult(mergeRemoteAndSave(context, items))
                }
                .addOnFailureListener {
                    onResult(loadAll(context))
                }
        } catch (_: Exception) {
            onResult(loadAll(context))
        }
    }

    fun buildShareText(item: ScheduledMockItem): String {
        return buildString {
            appendLine("Smart Sindh — Scheduled Mock Test")
            appendLine("Title: ${item.title}")
            appendLine("Subject: ${item.subjectCategory}")
            appendLine("Date & Time: ${item.dateTimeLabel}")
            appendLine("Questions: ${item.questionCount} MCQs • Duration: ${item.durationMinutes} min")
            appendLine()
            append("Open Smart Sindh → Study & Tests to join!")
        }
    }

    private fun trySyncFirestoreUpsert(context: Context, item: ScheduledMockItem) {
        try {
            val map = mapOf(
                "title" to item.title,
                "dateTimeLabel" to item.dateTimeLabel,
                "startEpochMs" to item.startEpochMs,
                "subjectCategory" to item.subjectCategory,
                "questionCount" to item.questionCount,
                "durationMinutes" to item.durationMinutes,
                "active" to item.active,
                "updatedAt" to System.currentTimeMillis()
            )
            SmartSindhFirestoreRepository.createConfiguredInstance(context)
                .collection(COLLECTION)
                .document(item.id)
                .set(map, SetOptions.merge())
        } catch (_: Exception) { }
    }

    private fun persistLocal(context: Context, list: List<ScheduledMockItem>) {
        try {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("title", item.title)
                        put("dateTimeLabel", item.dateTimeLabel)
                        put("startEpochMs", item.startEpochMs)
                        put("subjectCategory", item.subjectCategory)
                        put("questionCount", item.questionCount)
                        put("durationMinutes", item.durationMinutes)
                        put("active", item.active)
                    }
                )
            }
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LIST_JSON, arr.toString())
                .apply()
        } catch (e: Exception) {
            Log.w("ScheduledMockStorage", "Failed saving scheduled mocks: ${e.message}")
        }
    }
}
