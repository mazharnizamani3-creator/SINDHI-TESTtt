package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Runtime AdMob readiness configuration mirrored locally in SharedPreferences
 * and remotely in Firestore (`app_config/ads_config`).
 * Defaults to `false` so ad slots remain collapsed until enabled by an Admin.
 */
data class AdsConfig(
    val adsEnabled: Boolean = false,
    val bannerEnabled: Boolean = true,
    val nativeEnabled: Boolean = true,
    val bannerAdUnitId: String = "",
    val nativeAdUnitId: String = "",
    val updatedAt: Long = 0L
) {
    companion object {
        const val COLLECTION = "app_config"
        const val DOCUMENT = "ads_config"
        private const val PREFS = "smart_sindh_ads_config"
        private const val KEY_ADS_ENABLED = "ads_enabled"
        private const val KEY_BANNER_ENABLED = "banner_enabled"
        private const val KEY_NATIVE_ENABLED = "native_enabled"
        private const val KEY_BANNER_ID = "banner_ad_unit_id"
        private const val KEY_NATIVE_ID = "native_ad_unit_id"
        private const val KEY_UPDATED_AT = "updated_at"

        fun loadLocal(context: Context): AdsConfig {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            return AdsConfig(
                adsEnabled = p.getBoolean(KEY_ADS_ENABLED, false),
                bannerEnabled = p.getBoolean(KEY_BANNER_ENABLED, true),
                nativeEnabled = p.getBoolean(KEY_NATIVE_ENABLED, true),
                bannerAdUnitId = p.getString(KEY_BANNER_ID, "").orEmpty(),
                nativeAdUnitId = p.getString(KEY_NATIVE_ID, "").orEmpty(),
                updatedAt = p.getLong(KEY_UPDATED_AT, 0L)
            )
        }

        fun saveLocal(context: Context, config: AdsConfig) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ADS_ENABLED, config.adsEnabled)
                .putBoolean(KEY_BANNER_ENABLED, config.bannerEnabled)
                .putBoolean(KEY_NATIVE_ENABLED, config.nativeEnabled)
                .putString(KEY_BANNER_ID, config.bannerAdUnitId.trim())
                .putString(KEY_NATIVE_ID, config.nativeAdUnitId.trim())
                .putLong(KEY_UPDATED_AT, config.updatedAt)
                .apply()
            AdsConfigHolder.update(config)
        }
    }
}

object AdsConfigHolder {
    private val _config = MutableStateFlow(AdsConfig())
    val config: StateFlow<AdsConfig> = _config.asStateFlow()

    fun init(context: Context) {
        _config.value = AdsConfig.loadLocal(context)
    }

    fun update(newConfig: AdsConfig) {
        _config.value = newConfig
    }
}
