package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Automatic GitHub Raw JSON Content Sync configuration.
 * Paste your exact GitHub raw links below — whenever you push new JSON
 * MCQs or Notes to your repository, Smart Sindh automatically downloads
 * and caches them on app launch or manual refresh (zero APK rebuild needed).
 */
object GitHubSyncConfig {
    const val GITHUB_MCQS_RAW_URL =
        "https://raw.githubusercontent.com/mazharnizamani3-creator/SINDHI-TESTtt/main/app/src/main/assets/mcqs_remote.json"
    const val GITHUB_NOTES_RAW_URL =
        "https://raw.githubusercontent.com/mazharnizamani3-creator/SINDHI-TESTtt/main/app/src/main/assets/notes.json"
}

data class RemoteStudyNote(
    val id: String,
    val titleEn: String,
    val titleSd: String,
    val bodyEn: String,
    val bodySd: String,
    val category: String = "General",
    val updatedAt: String = ""
)

data class GitHubSyncState(
    val isSyncing: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val remoteMcqs: List<QuestionEntity> = emptyList(),
    val remoteNotes: List<RemoteStudyNote> = emptyList(),
    val statusMessage: String? = null,
    val isOfflineFallback: Boolean = false
)

/**
 * Crash-safe GitHub remote sync helper using HttpURLConnection on Dispatchers.IO
 * with SharedPreferences offline caching. Never crashes when offline or URLs are empty.
 */
class GitHubContentSyncRepository(context: Context) {

    private val prefs = try {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    } catch (_: Exception) {
        null
    }

    private val _state = MutableStateFlow(loadCachedState())
    val state: StateFlow<GitHubSyncState> = _state.asStateFlow()

    suspend fun syncNow(userInitiated: Boolean = false): GitHubSyncState = withContext(Dispatchers.IO) {
        _state.value = _state.value.copy(
            isSyncing = true,
            statusMessage = if (userInitiated) "Syncing latest study material..." else null
        )

        var fetchedMcqs: List<QuestionEntity>? = null
        var fetchedNotes: List<RemoteStudyNote>? = null
        var anyError = false

        // Fetch MCQs JSON if URL configured
        val mcqsUrl = GitHubSyncConfig.GITHUB_MCQS_RAW_URL.trim()
        if (mcqsUrl.startsWith("https://")) {
            val raw = safeHttpGet(mcqsUrl)
            if (raw != null) {
                fetchedMcqs = parseMcqsJson(raw)
                try {
                    prefs?.edit()?.putString(KEY_MCQS_JSON, raw)?.apply()
                } catch (_: Exception) { }
            } else {
                anyError = true
            }
        }

        // Fetch Notes JSON if URL configured
        val notesUrl = GitHubSyncConfig.GITHUB_NOTES_RAW_URL.trim()
        if (notesUrl.startsWith("https://")) {
            val raw = safeHttpGet(notesUrl)
            if (raw != null) {
                fetchedNotes = parseNotesJson(raw)
                try {
                    prefs?.edit()?.putString(KEY_NOTES_JSON, raw)?.apply()
                } catch (_: Exception) { }
            } else {
                anyError = true
            }
        }

        val now = System.currentTimeMillis()
        val finalMcqs = fetchedMcqs ?: _state.value.remoteMcqs
        val finalNotes = fetchedNotes ?: _state.value.remoteNotes
        val updatedSyncTime = if (fetchedMcqs != null || fetchedNotes != null) {
            try {
                prefs?.edit()?.putLong(KEY_LAST_SYNC_MS, now)?.apply()
            } catch (_: Exception) { }
            now
        } else {
            _state.value.lastSyncedEpochMs
        }

        val next = GitHubSyncState(
            isSyncing = false,
            lastSyncedEpochMs = updatedSyncTime,
            remoteMcqs = finalMcqs,
            remoteNotes = finalNotes,
            isOfflineFallback = anyError && fetchedMcqs == null && fetchedNotes == null,
            statusMessage = when {
                fetchedMcqs != null || fetchedNotes != null -> {
                    val mCount = fetchedMcqs?.size ?: 0
                    val nCount = fetchedNotes?.size ?: 0
                    if (userInitiated) "Synced $mCount MCQs & $nCount Notes" else null
                }
                userInitiated -> "Offline — showing cached content"
                else -> null
            }
        )
        _state.value = next
        next
    }

    fun clearStatusMessage() {
        _state.value = _state.value.copy(statusMessage = null)
    }

    private fun loadCachedState(): GitHubSyncState {
        return try {
            val cachedMcqs = prefs?.getString(KEY_MCQS_JSON, null)?.let { parseMcqsJson(it) } ?: emptyList()
            val cachedNotes = prefs?.getString(KEY_NOTES_JSON, null)?.let { parseNotesJson(it) } ?: emptyList()
            val lastMs = prefs?.getLong(KEY_LAST_SYNC_MS, 0L) ?: 0L
            GitHubSyncState(
                isSyncing = false,
                lastSyncedEpochMs = lastMs,
                remoteMcqs = cachedMcqs,
                remoteNotes = cachedNotes,
                isOfflineFallback = cachedMcqs.isNotEmpty() || cachedNotes.isNotEmpty()
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read cached GitHub content: ${e.message}")
            GitHubSyncState()
        }
    }

    private fun safeHttpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            conn = (url.openConnection() as? HttpURLConnection)?.apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 10_000
                useCaches = false
                setRequestProperty("Accept", "application/json")
            } ?: return null
            val code = conn.responseCode
            if (code in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            } else {
                Log.w(TAG, "GitHub sync HTTP $code for $urlStr")
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "GitHub sync skipped ($urlStr): ${e.message}")
            null
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Exception) { }
        }
    }

    private fun parseMcqsJson(raw: String): List<QuestionEntity> {
        return try {
            val arr = when {
                raw.trimStart().startsWith("[") -> JSONArray(raw)
                raw.trimStart().startsWith("{") -> {
                    val obj = JSONObject(raw)
                    obj.optJSONArray("mcqs") ?: obj.optJSONArray("questions") ?: JSONArray()
                }
                else -> return emptyList()
            }
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val qEn = o.optString("questionEn", o.optString("question", "")).trim()
                    val qSd = o.optString("questionSd", "").trim()
                    if (qEn.isBlank() && qSd.isBlank()) continue
                    val optionsArr = o.optJSONArray("options")
                    val optAEn = o.optString("optionAEn", optionsArr?.optString(0).orEmpty()).trim()
                    val optBEn = o.optString("optionBEn", optionsArr?.optString(1).orEmpty()).trim()
                    val optCEn = o.optString("optionCEn", optionsArr?.optString(2).orEmpty()).trim()
                    val optDEn = o.optString("optionDEn", optionsArr?.optString(3).orEmpty()).trim()
                    add(
                        QuestionEntity(
                            id = 80_000 + i,
                            subjectId = o.optString("subjectId", "GENERAL_KNOWLEDGE").ifBlank { "GENERAL_KNOWLEDGE" },
                            categoryId = o.optString("categoryId", "TEACHING").ifBlank { "TEACHING" },
                            questionSd = qSd,
                            questionEn = qEn,
                            optionASd = o.optString("optionASd", "").trim(),
                            optionBSd = o.optString("optionBSd", "").trim(),
                            optionCSd = o.optString("optionCSd", "").trim(),
                            optionDSd = o.optString("optionDSd", "").trim(),
                            optionAEn = optAEn,
                            optionBEn = optBEn,
                            optionCEn = optCEn,
                            optionDEn = optDEn,
                            correctIndex = o.optInt("correctIndex", 0).coerceIn(0, 3),
                            explanationSd = o.optString("explanationSd", "").trim(),
                            explanationEn = o.optString("explanationEn", o.optString("explanation", "")).trim(),
                            isPastPaper = o.optBoolean("isPastPaper", false),
                            pastPaperYear = if (o.has("pastPaperYear") && !o.isNull("pastPaperYear")) o.optInt("pastPaperYear") else null
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "MCQs JSON parse failed: ${e.message}")
            emptyList()
        }
    }

    private fun parseNotesJson(raw: String): List<RemoteStudyNote> {
        return try {
            val arr = when {
                raw.trimStart().startsWith("[") -> JSONArray(raw)
                raw.trimStart().startsWith("{") -> {
                    val obj = JSONObject(raw)
                    obj.optJSONArray("notes") ?: obj.optJSONArray("items") ?: JSONArray()
                }
                else -> return emptyList()
            }
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val titleEn = o.optString("titleEn", o.optString("title", "")).trim()
                    val titleSd = o.optString("titleSd", "").trim()
                    if (titleEn.isBlank() && titleSd.isBlank()) continue
                    add(
                        RemoteStudyNote(
                            id = o.optString("id", "gh_note_$i"),
                            titleEn = titleEn,
                            titleSd = titleSd,
                            bodyEn = o.optString("bodyEn", o.optString("body", o.optString("content", ""))).trim(),
                            bodySd = o.optString("bodySd", "").trim(),
                            category = o.optString("category", "General").ifBlank { "General" },
                            updatedAt = o.optString("updatedAt", "")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Notes JSON parse failed: ${e.message}")
            emptyList()
        }
    }

    private companion object {
        const val TAG = "GitHubContentSync"
        const val PREFS_NAME = "smart_sindh_github_sync"
        const val KEY_MCQS_JSON = "cached_mcqs_json"
        const val KEY_NOTES_JSON = "cached_notes_json"
        const val KEY_LAST_SYNC_MS = "last_sync_epoch_ms"
    }
}
