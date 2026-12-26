package com.example.data

import android.content.Context
import android.util.Log

/**
 * Stores admin-configurable GitHub raw JSON URLs and local App Update metadata.
 * Kept strictly inside the locked Admin Panel (never shown to regular users).
 */
data class AdminSyncUrls(
    val mcqsRawUrl: String = GitHubSyncConfig.GITHUB_MCQS_RAW_URL,
    val notesRawUrl: String = GitHubSyncConfig.GITHUB_NOTES_RAW_URL,
    val pastPapersRawUrl: String = PastPapersConfig.GITHUB_PAST_PAPERS_RAW_URL,
    val dailyWordsRawUrl: String = ""
)

data class AdminAppUpdateInfo(
    val latestVersionName: String = "2.0.26",
    val updateUrl: String = "",
    val releaseNotes: String = ""
)

object AdminConfigStorage {
    private const val PREFS_NAME = "smart_sindh_admin_config_prefs"
    private const val KEY_MCQS_URL = "url_mcqs_raw"
    private const val KEY_NOTES_URL = "url_notes_raw"
    private const val KEY_PAST_PAPERS_URL = "url_past_papers_raw"
    private const val KEY_DAILY_WORDS_URL = "url_daily_words_raw"
    private const val KEY_LATEST_VERSION = "app_update_latest_version"
    private const val KEY_UPDATE_URL = "app_update_download_url"
    private const val KEY_RELEASE_NOTES = "app_update_release_notes"

    fun loadUrls(context: Context): AdminSyncUrls {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            AdminSyncUrls(
                mcqsRawUrl = prefs.getString(KEY_MCQS_URL, GitHubSyncConfig.GITHUB_MCQS_RAW_URL)
                    .orEmpty().ifBlank { GitHubSyncConfig.GITHUB_MCQS_RAW_URL },
                notesRawUrl = prefs.getString(KEY_NOTES_URL, GitHubSyncConfig.GITHUB_NOTES_RAW_URL)
                    .orEmpty().ifBlank { GitHubSyncConfig.GITHUB_NOTES_RAW_URL },
                pastPapersRawUrl = prefs.getString(KEY_PAST_PAPERS_URL, PastPapersConfig.GITHUB_PAST_PAPERS_RAW_URL)
                    .orEmpty().ifBlank { PastPapersConfig.GITHUB_PAST_PAPERS_RAW_URL },
                dailyWordsRawUrl = prefs.getString(KEY_DAILY_WORDS_URL, "").orEmpty()
            )
        } catch (e: Exception) {
            Log.w("AdminConfigStorage", "Failed loading URLs: ${e.message}")
            AdminSyncUrls()
        }
    }

    fun saveUrls(context: Context, urls: AdminSyncUrls) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_MCQS_URL, urls.mcqsRawUrl.trim())
                .putString(KEY_NOTES_URL, urls.notesRawUrl.trim())
                .putString(KEY_PAST_PAPERS_URL, urls.pastPapersRawUrl.trim())
                .putString(KEY_DAILY_WORDS_URL, urls.dailyWordsRawUrl.trim())
                .apply()
        } catch (e: Exception) {
            Log.w("AdminConfigStorage", "Failed saving URLs: ${e.message}")
        }
    }

    fun loadUpdateInfo(context: Context): AdminAppUpdateInfo {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            AdminAppUpdateInfo(
                latestVersionName = prefs.getString(KEY_LATEST_VERSION, "2.0.26").orEmpty().ifBlank { "2.0.26" },
                updateUrl = prefs.getString(KEY_UPDATE_URL, "").orEmpty(),
                releaseNotes = prefs.getString(KEY_RELEASE_NOTES, "").orEmpty()
            )
        } catch (e: Exception) {
            Log.w("AdminConfigStorage", "Failed loading update info: ${e.message}")
            AdminAppUpdateInfo()
        }
    }

    fun saveUpdateInfo(context: Context, info: AdminAppUpdateInfo) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LATEST_VERSION, info.latestVersionName.trim())
                .putString(KEY_UPDATE_URL, info.updateUrl.trim())
                .putString(KEY_RELEASE_NOTES, info.releaseNotes.trim())
                .apply()
        } catch (e: Exception) {
            Log.w("AdminConfigStorage", "Failed saving update info: ${e.message}")
        }
    }
}
