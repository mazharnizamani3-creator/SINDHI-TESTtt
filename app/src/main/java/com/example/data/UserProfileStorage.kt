package com.example.data

import android.content.Context
import android.util.Log

/**
 * Crash-safe local user profile store backed by SharedPreferences.
 * Always keeps the real logged-in/registered user's full name & email
 * so the Home header and Profile never show a hardcoded developer name.
 */
data class SavedUserProfile(
    val fullName: String,
    val email: String,
    val isLoggedIn: Boolean
)

object UserProfileStorage {
    private const val PREFS_NAME = "smart_sindh_user_profile_prefs"
    private const val KEY_FULL_NAME = "full_name"
    private const val KEY_EMAIL = "email"
    private const val KEY_LOGGED_IN = "is_logged_in"

    fun saveProfile(context: Context, fullName: String, email: String) {
        try {
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_FULL_NAME, cleanName)
                .putString(KEY_EMAIL, cleanEmail)
                .putBoolean(KEY_LOGGED_IN, cleanName.isNotBlank() || cleanEmail.isNotBlank())
                .apply()
        } catch (e: Exception) {
            Log.w("UserProfileStorage", "Failed saving user profile: ${e.message}")
        }
    }

    fun loadProfile(context: Context): SavedUserProfile? {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val loggedIn = prefs.getBoolean(KEY_LOGGED_IN, false)
            val fullName = prefs.getString(KEY_FULL_NAME, "").orEmpty().trim()
            val email = prefs.getString(KEY_EMAIL, "").orEmpty().trim()
            if (!loggedIn && fullName.isBlank() && email.isBlank()) null
            else SavedUserProfile(fullName = fullName, email = email, isLoggedIn = loggedIn)
        } catch (e: Exception) {
            Log.w("UserProfileStorage", "Failed loading user profile: ${e.message}")
            null
        }
    }

    fun clear(context: Context) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()
        } catch (e: Exception) {
            Log.w("UserProfileStorage", "Failed clearing user profile: ${e.message}")
        }
    }
}
