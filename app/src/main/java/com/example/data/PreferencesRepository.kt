package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sindh_test_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode_enabled")
        val LOGGED_IN_USER_ID = intPreferencesKey("logged_in_user_id")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val REMOTE_NOTES_URL = stringPreferencesKey("remote_notes_url")
        val REMOTE_MCQS_URL = stringPreferencesKey("remote_mcqs_url")
        val REMOTE_CONFIG_URL = stringPreferencesKey("remote_config_url")
        val SUPABASE_URL = stringPreferencesKey("supabase_url")
        val SUPABASE_ANON_KEY = stringPreferencesKey("supabase_anon_key")
        val ADMIN_EMAIL = stringPreferencesKey("admin_email")
        val LATEST_VERSION_CODE = intPreferencesKey("latest_version_code")
        val LATEST_VERSION_NAME = stringPreferencesKey("latest_version_name")
        val FORCE_UPDATE = booleanPreferencesKey("force_update")
        val MAINTENANCE_MODE = booleanPreferencesKey("maintenance_mode")
        val MAINTENANCE_MESSAGE = stringPreferencesKey("maintenance_message")
        val UPDATE_DOWNLOAD_URL = stringPreferencesKey("update_download_url")
        val SUPPORT_EMAIL = stringPreferencesKey("support_email")
        val SUPPORT_WHATSAPP = stringPreferencesKey("support_whatsapp")
        val NOTIFIED_ECOSYSTEM_IDS = stringSetPreferencesKey("notified_ecosystem_ids")
        val SUPPORT_REPORTS_JSON = stringPreferencesKey("support_reports_json")
        val NOTES_LAST_SYNC_AT = longPreferencesKey("notes_last_sync_at")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val cityName = prefs[Keys.SELECTED_CITY] ?: SindhCity.JAMSHORO.name
        val city = SindhCity.entries.firstOrNull { it.name == cityName } ?: SindhCity.JAMSHORO
        val savedNotesUrl = prefs[Keys.REMOTE_NOTES_URL]?.trim().orEmpty()
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code),
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            offlineModeEnabled = prefs[Keys.OFFLINE_MODE] ?: true,
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID],
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            geminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: "",
            selectedCity = city,
            remoteNotesUrl = savedNotesUrl.ifBlank { DEFAULT_REMOTE_NOTES_URL },
            remoteMcqsUrl = prefs[Keys.REMOTE_MCQS_URL] ?: "",
            remoteConfigUrl = prefs[Keys.REMOTE_CONFIG_URL] ?: "",
            supabaseUrl = prefs[Keys.SUPABASE_URL] ?: "",
            supabaseAnonKey = prefs[Keys.SUPABASE_ANON_KEY] ?: "",
            adminEmail = prefs[Keys.ADMIN_EMAIL] ?: "mazharnizamani903@gmail.com",
            latestVersionCode = prefs[Keys.LATEST_VERSION_CODE] ?: 1,
            latestVersionName = prefs[Keys.LATEST_VERSION_NAME] ?: "1.0.0",
            forceUpdate = prefs[Keys.FORCE_UPDATE] ?: false,
            maintenanceMode = prefs[Keys.MAINTENANCE_MODE] ?: false,
            maintenanceMessage = prefs[Keys.MAINTENANCE_MESSAGE] ?: "",
            updateDownloadUrl = prefs[Keys.UPDATE_DOWNLOAD_URL] ?: "",
            supportEmail = prefs[Keys.SUPPORT_EMAIL] ?: "support@sindhtesttayari.edu.pk",
            supportWhatsapp = prefs[Keys.SUPPORT_WHATSAPP] ?: "+923000000000",
            notifiedEcosystemIds = prefs[Keys.NOTIFIED_ECOSYSTEM_IDS] ?: emptySet(),
            supportReportsJson = prefs[Keys.SUPPORT_REPORTS_JSON] ?: "[]",
            notesLastSyncAt = prefs[Keys.NOTES_LAST_SYNC_AT] ?: 0L
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setOfflineModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    }

    suspend fun setGeminiApiKey(apiKey: String) {
        context.dataStore.edit { it[Keys.GEMINI_API_KEY] = apiKey.trim() }
    }

    suspend fun setSelectedCity(city: SindhCity) {
        context.dataStore.edit { it[Keys.SELECTED_CITY] = city.name }
    }

    suspend fun updateRemoteConfig(
        remoteNotesUrl: String,
        remoteMcqsUrl: String,
        remoteConfigUrl: String,
        supabaseUrl: String,
        supabaseAnonKey: String,
        adminEmail: String,
        latestVersionCode: Int,
        latestVersionName: String,
        forceUpdate: Boolean,
        maintenanceMode: Boolean,
        maintenanceMessage: String,
        updateDownloadUrl: String
    ) {
        context.dataStore.edit {
            it[Keys.REMOTE_NOTES_URL] = remoteNotesUrl.trim()
            it[Keys.REMOTE_MCQS_URL] = remoteMcqsUrl.trim()
            it[Keys.REMOTE_CONFIG_URL] = remoteConfigUrl.trim()
            it[Keys.SUPABASE_URL] = supabaseUrl.trim()
            it[Keys.SUPABASE_ANON_KEY] = supabaseAnonKey.trim()
            it[Keys.ADMIN_EMAIL] = adminEmail.trim().ifBlank { "mazharnizamani903@gmail.com" }
            it[Keys.LATEST_VERSION_CODE] = latestVersionCode.coerceAtLeast(1)
            it[Keys.LATEST_VERSION_NAME] = latestVersionName.trim().ifBlank { "1.0.0" }
            it[Keys.FORCE_UPDATE] = forceUpdate
            it[Keys.MAINTENANCE_MODE] = maintenanceMode
            it[Keys.MAINTENANCE_MESSAGE] = maintenanceMessage.trim()
            it[Keys.UPDATE_DOWNLOAD_URL] = updateDownloadUrl.trim()
        }
    }

    suspend fun setLoggedInUser(userId: Int) {
        context.dataStore.edit {
            it[Keys.LOGGED_IN_USER_ID] = userId
            it[Keys.IS_LOGGED_IN] = true
        }
    }

    suspend fun logout() {
        context.dataStore.edit {
            it.remove(Keys.LOGGED_IN_USER_ID)
            it[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun toggleEcosystemNotify(serviceId: String): Boolean {
        var nowEnabled = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.NOTIFIED_ECOSYSTEM_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(serviceId)) {
                current.remove(serviceId)
                nowEnabled = false
            } else {
                current.add(serviceId)
                nowEnabled = true
            }
            prefs[Keys.NOTIFIED_ECOSYSTEM_IDS] = current
        }
        return nowEnabled
    }

    suspend fun saveSupportReportsJson(json: String) {
        context.dataStore.edit { it[Keys.SUPPORT_REPORTS_JSON] = json }
    }

    suspend fun setNotesLastSyncAt(timestamp: Long) {
        context.dataStore.edit { it[Keys.NOTES_LAST_SYNC_AT] = timestamp }
    }
}
