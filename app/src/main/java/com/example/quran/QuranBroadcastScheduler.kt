package com.example.quran

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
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
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import java.util.concurrent.TimeUnit

/**
 * Handles daily 5:00 AM PKT notification trigger, 7:00 AM PKT stop & bookmark save,
 * and boot rescheduling for the Live Quran Broadcast.
 */
class QuranBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_START_NOTIFY -> {
                if (QuranBroadcastScheduler.isNotifEnabled(context)) {
                    QuranBroadcastScheduler.tryPostDailyNotification(context)
                    // Queue a connected-network WorkManager check so if user connects later inside 5–7 AM PKT, they receive it.
                    QuranBroadcastScheduler.enqueueNetworkWindowCheck(context)
                }
                QuranBroadcastScheduler.scheduleAll(context)
            }
            ACTION_END_CHECKPOINT -> {
                // At end of broadcast window (default 7:00 AM PKT), stop Live audio & save exact Surah/Ayah.
                val state = QuranPlaybackManager.state.value
                if (state.isLiveMode && state.activeServiceRunning) {
                    QuranPlaybackManager.stopPlayback(context, saveCheckpoint = true)
                } else {
                    val saved = QuranBroadcastState.loadLocal(context)
                    val updated = saved.copy(
                        currentSurah = state.surahNumber.takeIf { state.isLiveMode } ?: saved.currentSurah,
                        currentAyah = state.ayahNumber.takeIf { state.isLiveMode } ?: saved.currentAyah,
                        lastTimestamp = System.currentTimeMillis()
                    )
                    QuranBroadcastState.saveLocal(context, updated)
                }
                QuranBroadcastScheduler.scheduleAll(context)
            }
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_TIME_CHANGED -> {
                QuranBroadcastScheduler.scheduleAll(context)
            }
        }
    }

    companion object {
        const val ACTION_START_NOTIFY = "com.example.quran.ACTION_START_NOTIFY"
        const val ACTION_END_CHECKPOINT = "com.example.quran.ACTION_END_CHECKPOINT"
    }
}

/**
 * Network-constrained WorkManager task that delivers the daily Live Quran alert
 * as soon as the device connects to mobile data/Wi-Fi within the 5:00–7:00 AM PKT window.
 */
class QuranBroadcastWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            if (QuranBroadcastScheduler.isNotifEnabled(applicationContext)) {
                QuranBroadcastScheduler.tryPostDailyNotification(applicationContext)
            }
            Result.success()
        } catch (e: Exception) {
            Log.w("QuranBroadcastWorker", "Daily Quran notification check skipped: ${e.message}")
            Result.success()
        }
    }
}

object QuranBroadcastScheduler {
    private const val TAG = "QuranBroadcastScheduler"
    const val CHANNEL_ID = "quran_live_broadcast_channel"
    private const val NOTIFICATION_ID = 4202
    private const val REQUEST_START = 9301
    private const val REQUEST_END = 9302
    private const val PREFS_NAME = "smart_sindh_quran_notif_prefs"
    private const val KEY_ENABLED = "daily_quran_notif_enabled"
    private const val KEY_LAST_NOTIFIED_PKT_DATE = "last_notified_pkt_date"
    private const val PERIODIC_WORK_NAME = "smart_sindh_quran_live_periodic"
    private const val ONETIME_WORK_NAME = "smart_sindh_quran_live_onetime"

    const val NOTIFICATION_TITLE = "Quran Suno"
    const val NOTIFICATION_BODY = "Quran Suno — Live Quran with Translation abhi jari hai. Sunne ke liye tap karein."

    fun isNotifEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun setNotifEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
        scheduleAll(context)
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Live Quran Broadcast (5–7 AM PKT)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily high-priority notification when the Live Quran Broadcast is active"
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)
    }

    fun scheduleAll(context: Context) {
        ensureChannel(context)
        val state = QuranBroadcastState.loadLocal(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

        // Cancel existing start/end alarms before re-scheduling.
        val startPi = PendingIntent.getBroadcast(
            context,
            REQUEST_START,
            Intent(context, QuranBroadcastReceiver::class.java).apply {
                action = QuranBroadcastReceiver.ACTION_START_NOTIFY
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val endPi = PendingIntent.getBroadcast(
            context,
            REQUEST_END,
            Intent(context, QuranBroadcastReceiver::class.java).apply {
                action = QuranBroadcastReceiver.ACTION_END_CHECKPOINT
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager?.cancel(startPi)
        alarmManager?.cancel(endPi)

        if (state.isActive) {
            val endTriggerMs = PktTimeWindowHelper.nextOccurrenceMillisPkt(state.endTime)
            scheduleInexactAlarm(alarmManager, endTriggerMs, endPi)

            if (isNotifEnabled(context)) {
                val startTriggerMs = PktTimeWindowHelper.nextOccurrenceMillisPkt(state.startTime)
                scheduleInexactAlarm(alarmManager, startTriggerMs, startPi)
                schedulePeriodicNetworkCheck(context)
            } else {
                cancelWork(context)
            }
        } else {
            cancelWork(context)
        }
    }

    private fun scheduleInexactAlarm(
        alarmManager: AlarmManager?,
        triggerAtMs: Long,
        pi: PendingIntent
    ) {
        if (alarmManager == null) return
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }.onFailure {
            runCatching { alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi) }
        }
    }

    private fun schedulePeriodicNetworkCheck(context: Context) {
        runCatching {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val req = PeriodicWorkRequestBuilder<QuranBroadcastWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    req
                )
        }.onFailure { e ->
            Log.w(TAG, "Periodic Quran work skipped: ${e.message}")
        }
    }

    fun enqueueNetworkWindowCheck(context: Context) {
        runCatching {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val req = OneTimeWorkRequestBuilder<QuranBroadcastWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(ONETIME_WORK_NAME, ExistingWorkPolicy.REPLACE, req)
        }
    }

    private fun cancelWork(context: Context) {
        runCatching {
            val wm = WorkManager.getInstance(context.applicationContext)
            wm.cancelUniqueWork(PERIODIC_WORK_NAME)
            wm.cancelUniqueWork(ONETIME_WORK_NAME)
        }
    }

    fun tryPostDailyNotification(context: Context, forceIgnoreWindow: Boolean = false) {
        if (!isNotifEnabled(context)) return
        val state = QuranBroadcastState.loadLocal(context)
        if (!state.isActive) return
        if (!forceIgnoreWindow && !PktTimeWindowHelper.isInBroadcastWindow(state)) return

        val todayKey = PktTimeWindowHelper.pktDateKey()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!forceIgnoreWindow && prefs.getString(KEY_LAST_NOTIFIED_PKT_DATE, null) == todayKey) {
            return
        }

        if (!canPostNotifications(context)) return
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_LIVE_QURAN, true)
        }
        val pi = PendingIntent.getActivity(
            context,
            9305,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.app_icon_smart_sindh)
            .setContentTitle(NOTIFICATION_TITLE)
            .setContentText(NOTIFICATION_BODY)
            .setStyle(NotificationCompat.BigTextStyle().bigText(NOTIFICATION_BODY))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            prefs.edit().putString(KEY_LAST_NOTIFIED_PKT_DATE, todayKey).apply()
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
