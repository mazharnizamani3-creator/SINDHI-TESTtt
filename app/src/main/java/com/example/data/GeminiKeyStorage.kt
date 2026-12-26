package com.example.data

import android.content.Context
import android.util.Log

/**
 * Crash-safe SharedPreferences storage for the user's Gemini API key.
 * Always synced alongside UserPreferences so AI Tutor and Crop Scanner
 * immediately read the saved key without restarting the app.
 */
object GeminiKeyStorage {
    private const val PREFS_NAME = "smart_sindh_gemini_key_prefs"
    private const val KEY_API = "gemini_api_key"

    fun saveApiKey(context: Context, rawKey: String) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_API, rawKey.trim())
                .apply()
        } catch (e: Exception) {
            Log.w("GeminiKeyStorage", "Failed saving API key: ${e.message}")
        }
    }

    fun loadApiKey(context: Context): String {
        return try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_API, "")
                .orEmpty()
                .trim()
        } catch (e: Exception) {
            Log.w("GeminiKeyStorage", "Failed loading API key: ${e.message}")
            ""
        }
    }
}
