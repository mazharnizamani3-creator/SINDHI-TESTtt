package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.IslamicWeatherApiClient
import com.example.data.LocationStorage
import com.example.data.WeatherAlertEngine
import java.util.concurrent.TimeUnit

/**
 * Background periodic weather checker (every 3 hours) that evaluates all 4
 * Smart Sindh weather & crop alerts and sends deduplicated notifications
 * on severe_weather_channel (High) or weather_advisory_channel (Default).
 */
class WeatherAlertWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val savedLoc = LocationStorage.loadSavedLocation(applicationContext)
                ?: return Result.success()
            val api = IslamicWeatherApiClient()
            val weather = api.fetchWeatherByCoords(
                lat = savedLoc.lat,
                lon = savedLoc.lon,
                placeLabel = savedLoc.nameEn
            ).getOrNull() ?: return Result.retry()

            val alert = WeatherAlertEngine.evaluate(weather, savedLoc.nameEn)
                ?: return Result.success()

            val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val lastType = prefs.getString(KEY_LAST_TYPE, null)
            val lastTs = prefs.getLong(KEY_LAST_TS, 0L)
            val now = System.currentTimeMillis()
            val cooldownMs = 6L * 60L * 60L * 1000L // 6 hours cooldown per alert type
            if (lastType == alert.type.name && (now - lastTs) < cooldownMs) {
                return Result.success()
            }

            ensureChannels(applicationContext)
            if (canPostNotifications(applicationContext)) {
                val channelId = if (alert.isHighPriority) CHANNEL_SEVERE else CHANNEL_ADVISORY
                val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    applicationContext,
                    alert.type.ordinal + 200,
                    launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notification = NotificationCompat.Builder(applicationContext, channelId)
                    .setSmallIcon(R.drawable.app_icon_smart_sindh)
                    .setContentTitle(alert.headlineEn)
                    .setContentText(alert.summaryEn)
                    .setStyle(
                        NotificationCompat.BigTextStyle()
                            .bigText("${alert.summaryEn}\n${alert.summarySd}")
                    )
                    .setPriority(
                        if (alert.isHighPriority) NotificationCompat.PRIORITY_HIGH
                        else NotificationCompat.PRIORITY_DEFAULT
                    )
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()

                NotificationManagerCompat.from(applicationContext)
                    .notify(alert.type.ordinal + 700, notification)

                prefs.edit()
                    .putString(KEY_LAST_TYPE, alert.type.name)
                    .putLong(KEY_LAST_TS, now)
                    .apply()
            }
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Background weather check skipped safely: ${e.message}")
            Result.success()
        }
    }

    companion object {
        private const val TAG = "WeatherAlertWorker"
        private const val WORK_NAME = "smart_sindh_weather_alert_work"
        private const val PREFS_NAME = "smart_sindh_weather_alert_prefs"
        private const val KEY_LAST_TYPE = "last_alert_type"
        private const val KEY_LAST_TS = "last_alert_ts"

        const val CHANNEL_SEVERE = "severe_weather_channel"
        const val CHANNEL_ADVISORY = "weather_advisory_channel"

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            try {
                val nm = context.getSystemService(NotificationManager::class.java) ?: return
                val severe = NotificationChannel(
                    CHANNEL_SEVERE,
                    "Severe Weather Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "High-priority alerts for severe frost (≤5°C) and extreme heatwave (≥40°C)."
                }
                val advisory = NotificationChannel(
                    CHANNEL_ADVISORY,
                    "Weather & Rain Advisories",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Cold weather (≤10°C) and approaching rain/thunderstorm warnings."
                }
                nm.createNotificationChannel(severe)
                nm.createNotificationChannel(advisory)
            } catch (e: Exception) {
                Log.w(TAG, "Notification channel setup skipped: ${e.message}")
            }
        }

        fun schedulePeriodicCheck(context: Context) {
            try {
                ensureChannels(context)
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
                val req = PeriodicWorkRequestBuilder<WeatherAlertWorker>(3, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .build()
                WorkManager.getInstance(context.applicationContext)
                    .enqueueUniquePeriodicWork(
                        WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        req
                    )
            } catch (e: Exception) {
                Log.w(TAG, "WorkManager scheduling skipped safely: ${e.message}")
            }
        }

        private fun canPostNotifications(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }
    }
}
