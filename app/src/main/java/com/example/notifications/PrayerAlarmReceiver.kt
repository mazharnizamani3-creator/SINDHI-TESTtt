package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.PrayerTimingsData
import org.json.JSONObject
import java.io.File
import java.util.Calendar

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "Prayer"
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME).orEmpty()
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            prayerName.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("$prayerName Time • نماز جو وقت")
            .setContentText(if (prayerTime.isNotBlank()) "It is time for $prayerName ($prayerTime)." else "It is time for $prayerName prayer.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(prayerName.hashCode(), notification)
        }
    }

    companion object {
        const val CHANNEL_ID = "prayer_alerts_channel"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Prayer Time Notifications",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Daily notifications for Fajr, Dhuhr, Asr, Maghrib, and Isha"
                }
                nm.createNotificationChannel(channel)
            }
        }
    }
}

data class PrayerNotificationPrefs(
    val masterEnabled: Boolean = false,
    val fajr: Boolean = true,
    val dhuhr: Boolean = true,
    val asr: Boolean = true,
    val maghrib: Boolean = true,
    val isha: Boolean = true
) {
    fun isEnabledFor(name: String): Boolean = masterEnabled && when (name) {
        "Fajr" -> fajr
        "Dhuhr" -> dhuhr
        "Asr" -> asr
        "Maghrib" -> maghrib
        "Isha" -> isha
        else -> false
    }
}

object PrayerScheduler {
    private val prayerNames = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

    private fun prefsFile(context: Context): File = File(context.filesDir, "prayer_notif_prefs.json")

    fun loadPrefs(context: Context): PrayerNotificationPrefs = runCatching {
        val f = prefsFile(context)
        if (!f.exists()) return@runCatching PrayerNotificationPrefs()
        val o = JSONObject(f.readText())
        PrayerNotificationPrefs(
            masterEnabled = o.optBoolean("masterEnabled", false),
            fajr = o.optBoolean("fajr", true),
            dhuhr = o.optBoolean("dhuhr", true),
            asr = o.optBoolean("asr", true),
            maghrib = o.optBoolean("maghrib", true),
            isha = o.optBoolean("isha", true)
        )
    }.getOrDefault(PrayerNotificationPrefs())

    fun saveAndSchedule(context: Context, prefs: PrayerNotificationPrefs, timings: PrayerTimingsData?) {
        runCatching {
            val o = JSONObject().apply {
                put("masterEnabled", prefs.masterEnabled)
                put("fajr", prefs.fajr)
                put("dhuhr", prefs.dhuhr)
                put("asr", prefs.asr)
                put("maghrib", prefs.maghrib)
                put("isha", prefs.isha)
            }
            prefsFile(context).writeText(o.toString())
        }
        PrayerAlarmReceiver.ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val timeMap = mapOf(
            "Fajr" to timings?.fajr,
            "Dhuhr" to timings?.dhuhr,
            "Asr" to timings?.asr,
            "Maghrib" to timings?.maghrib,
            "Isha" to timings?.isha
        )

        prayerNames.forEachIndexed { idx, name ->
            val requestCode = 9100 + idx
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_NAME, name)
                putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_TIME, timeMap[name].orEmpty())
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
            if (prefs.isEnabledFor(name)) {
                val timeStr = timeMap[name]
                val triggerAt = nextTriggerMillis(timeStr)
                if (triggerAt != null) {
                    runCatching {
                        alarmManager.setInexactRepeating(
                            AlarmManager.RTC_WAKEUP,
                            triggerAt,
                            AlarmManager.INTERVAL_DAY,
                            pi
                        )
                    }
                }
            }
        }
    }

    private fun nextTriggerMillis(hhmm: String?): Long? {
        if (hhmm.isNullOrBlank()) return null
        val parts = hhmm.trim().split(":")
        if (parts.size < 2) return null
        val h = parts[0].filter(Char::isDigit).toIntOrNull() ?: return null
        val m = parts[1].filter(Char::isDigit).toIntOrNull() ?: return null
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.timeInMillis
    }
}
