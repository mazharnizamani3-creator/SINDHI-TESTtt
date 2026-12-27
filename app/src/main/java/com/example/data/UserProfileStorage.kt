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
    val isLoggedIn: Boolean,
    val phone: String = "",
    val signupDateMillis: Long = System.currentTimeMillis(),
    val role: String = "student"
)

data class RegisteredUserRecord(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val signupDateMillis: Long,
    val role: String = "student"
)

object UserProfileStorage {
    private const val PREFS_NAME = "smart_sindh_user_profile_prefs"
    private const val KEY_FULL_NAME = "full_name"
    private const val KEY_EMAIL = "email"
    private const val KEY_PHONE = "phone"
    private const val KEY_SIGNUP_DATE = "signup_date_millis"
    private const val KEY_ROLE = "role"
    private const val KEY_LOGGED_IN = "is_logged_in"
    private const val KEY_DIRECTORY_JSON = "registered_users_directory_json"

    fun saveProfile(
        context: Context,
        fullName: String,
        email: String,
        phone: String = "",
        signupDateMillis: Long = 0L,
        role: String = "student",
        recordInDirectory: Boolean = true
    ) {
        try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            val existingPhone = prefs.getString(KEY_PHONE, "").orEmpty().trim()
            val cleanPhone = phone.trim().ifBlank { existingPhone }
            val existingSignup = prefs.getLong(KEY_SIGNUP_DATE, 0L)
            val effectiveSignup = when {
                signupDateMillis > 0L -> signupDateMillis
                existingSignup > 0L -> existingSignup
                else -> System.currentTimeMillis()
            }
            val cleanRole = role.trim().ifBlank { "student" }

            prefs.edit()
                .putString(KEY_FULL_NAME, cleanName)
                .putString(KEY_EMAIL, cleanEmail)
                .putString(KEY_PHONE, cleanPhone)
                .putLong(KEY_SIGNUP_DATE, effectiveSignup)
                .putString(KEY_ROLE, cleanRole)
                .putBoolean(KEY_LOGGED_IN, cleanName.isNotBlank() || cleanEmail.isNotBlank())
                .apply()

            if (recordInDirectory && (cleanName.isNotBlank() || cleanEmail.isNotBlank())) {
                saveRegisteredUser(
                    context = context,
                    record = RegisteredUserRecord(
                        id = cleanEmail.lowercase().ifBlank { cleanPhone.ifBlank { cleanName.lowercase() } },
                        fullName = cleanName.ifBlank { "Smart Sindh User" },
                        email = cleanEmail,
                        phone = cleanPhone,
                        signupDateMillis = effectiveSignup,
                        role = cleanRole
                    )
                )
            }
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
            val phone = prefs.getString(KEY_PHONE, "").orEmpty().trim()
            val signupDate = prefs.getLong(KEY_SIGNUP_DATE, 0L)
            val role = prefs.getString(KEY_ROLE, "student").orEmpty().ifBlank { "student" }
            if (!loggedIn && fullName.isBlank() && email.isBlank()) null
            else SavedUserProfile(
                fullName = fullName,
                email = email,
                isLoggedIn = loggedIn,
                phone = phone,
                signupDateMillis = if (signupDate > 0L) signupDate else System.currentTimeMillis(),
                role = role
            )
        } catch (e: Exception) {
            Log.w("UserProfileStorage", "Failed loading user profile: ${e.message}")
            null
        }
    }

    fun saveRegisteredUser(context: Context, record: RegisteredUserRecord) {
        try {
            val current = loadAllRegisteredUsers(context).toMutableList()
            val keyEmail = record.email.trim().lowercase()
            val keyId = record.id.trim().lowercase()
            val existingIndex = current.indexOfFirst { item ->
                (keyEmail.isNotBlank() && item.email.trim().lowercase() == keyEmail) ||
                    (keyId.isNotBlank() && item.id.trim().lowercase() == keyId)
            }
            if (existingIndex >= 0) {
                val prev = current[existingIndex]
                current[existingIndex] = prev.copy(
                    id = record.id.ifBlank { prev.id },
                    fullName = record.fullName.ifBlank { prev.fullName },
                    email = record.email.ifBlank { prev.email },
                    phone = record.phone.ifBlank { prev.phone },
                    signupDateMillis = minOf(
                        if (prev.signupDateMillis > 0L) prev.signupDateMillis else Long.MAX_VALUE,
                        if (record.signupDateMillis > 0L) record.signupDateMillis else System.currentTimeMillis()
                    ),
                    role = record.role.ifBlank { prev.role }
                )
            } else {
                current.add(0, record)
            }
            val arr = org.json.JSONArray()
            current.forEach { item ->
                arr.put(
                    org.json.JSONObject().apply {
                        put("id", item.id)
                        put("fullName", item.fullName)
                        put("email", item.email)
                        put("phone", item.phone)
                        put("signupDateMillis", item.signupDateMillis)
                        put("role", item.role)
                    }
                )
            }
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_DIRECTORY_JSON, arr.toString())
                .apply()
        } catch (e: Exception) {
            Log.w("UserProfileStorage", "Failed saving directory entry: ${e.message}")
        }
    }

    fun loadAllRegisteredUsers(context: Context): List<RegisteredUserRecord> {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_DIRECTORY_JSON, "").orEmpty()
            val list = mutableListOf<RegisteredUserRecord>()
            if (raw.isNotBlank()) {
                val arr = org.json.JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    list.add(
                        RegisteredUserRecord(
                            id = obj.optString("id"),
                            fullName = obj.optString("fullName"),
                            email = obj.optString("email"),
                            phone = obj.optString("phone"),
                            signupDateMillis = obj.optLong("signupDateMillis", 0L),
                            role = obj.optString("role", "student").ifBlank { "student" }
                        )
                    )
                }
            }
            list.sortedByDescending { it.signupDateMillis }
        } catch (e: Exception) {
            Log.w("UserProfileStorage", "Failed loading user directory: ${e.message}")
            emptyList()
        }
    }

    /** Clears only the active session; preserves the registered users directory for Admin lookup. */
    fun clear(context: Context) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_FULL_NAME)
                .remove(KEY_EMAIL)
                .remove(KEY_PHONE)
                .remove(KEY_SIGNUP_DATE)
                .remove(KEY_ROLE)
                .putBoolean(KEY_LOGGED_IN, false)
                .apply()
        } catch (e: Exception) {
            Log.w("UserProfileStorage", "Failed clearing user profile: ${e.message}")
        }
    }
}
