package com.example.quran

import android.content.Context
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Supported Quran translation editions on the Al-Quran Cloud public API.
 * Sindhi & Urdu render RTL; English renders LTR.
 */
enum class QuranTranslationLang(
    val code: String,
    val editionId: String,
    val labelNative: String,
    val labelEn: String,
    val isRtl: Boolean
) {
    SINDHI(
        code = "sd",
        editionId = "sd.amroti",
        labelNative = "سنڌي",
        labelEn = "Sindhi",
        isRtl = true
    ),
    URDU(
        code = "ur",
        editionId = "ur.jalandhry",
        labelNative = "اردو",
        labelEn = "Urdu",
        isRtl = true
    ),
    ENGLISH(
        code = "en",
        editionId = "en.sahih",
        labelNative = "English",
        labelEn = "English",
        isRtl = false
    );

    companion object {
        fun fromCode(code: String?): QuranTranslationLang =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: SINDHI
    }
}

enum class QuranPlaybackPhase(val labelEn: String, val labelSd: String) {
    IDLE("Ready", "تيار"),
    LOADING("Buffering…", "لوڊ ٿي رهيو آهي…"),
    ARABIC_TILAWAT("Arabic Tilawat", "عربي تلاوت"),
    TRANSLATION_AUDIO("Translation Audio", "ترجمو آڊيو"),
    TRANSLATION_TTS("Translation Voice", "ترجمو آواز")
}

/**
 * Enriched Ayah model carrying Arabic Uthmani script, multi-language translations,
 * per-ayah Mishary Rashid Alafasy Tilawat audio URL, and optional Urdu translation audio URL.
 */
data class QuranRichAyah(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabic: String,
    val audioUrl: String,
    val translationSd: String,
    val translationUr: String,
    val translationEn: String,
    val translationAudioUrl: String = ""
) {
    fun translationFor(lang: QuranTranslationLang): String = when (lang) {
        QuranTranslationLang.SINDHI -> translationSd.ifBlank { translationUr.ifBlank { translationEn } }
        QuranTranslationLang.URDU -> translationUr.ifBlank { translationEn.ifBlank { translationSd } }
        QuranTranslationLang.ENGLISH -> translationEn.ifBlank { translationUr.ifBlank { translationSd } }
    }

    fun urduTranslationAudioFallback(surahNumber: Int): String =
        everyAyahUrduUrl(surahNumber, numberInSurah)

    companion object {
        fun cdnUrduAyahUrl(globalAyahNumber: Int): String =
            if (globalAyahNumber > 0) {
                "https://cdn.islamic.network/quran/audio/64/ur.khan/$globalAyahNumber.mp3"
            } else ""

        fun everyAyahUrduUrl(surahNumber: Int, ayahInSurah: Int): String {
            val sss = surahNumber.coerceIn(1, 114).toString().padStart(3, '0')
            val aaa = ayahInSurah.coerceAtLeast(1).toString().padStart(3, '0')
            return "https://everyayah.com/data/translations/urdu_shamshad_ali_khan_46kbps/${sss}${aaa}.mp3"
        }
    }
}

/**
 * Mirrors Firestore document `quran_broadcast/state`.
 */
data class QuranBroadcastState(
    val currentSurah: Int = 1,
    val currentAyah: Int = 1,
    val lastTimestamp: Long = 0L,
    val isActive: Boolean = true,
    val startTime: String = DEFAULT_START_TIME,
    val endTime: String = DEFAULT_END_TIME,
    val translationLang: String = QuranTranslationLang.SINDHI.code,
    val updatedBy: String = ""
) {
    val translation: QuranTranslationLang
        get() = QuranTranslationLang.fromCode(translationLang)

    fun normalized(): QuranBroadcastState = copy(
        currentSurah = currentSurah.coerceIn(1, 114),
        currentAyah = currentAyah.coerceAtLeast(1),
        startTime = PktTimeWindowHelper.normalizeHhMm(startTime, DEFAULT_START_TIME),
        endTime = PktTimeWindowHelper.normalizeHhMm(endTime, DEFAULT_END_TIME),
        translationLang = QuranTranslationLang.fromCode(translationLang).code
    )

    companion object {
        const val DEFAULT_START_TIME = "05:00"
        const val DEFAULT_END_TIME = "07:00"
        const val COLLECTION = "quran_broadcast"
        const val DOCUMENT = "state"
        private const val PREFS_NAME = "smart_sindh_quran_broadcast_prefs"
        private const val KEY_STATE_JSON = "broadcast_state_json"

        fun loadLocal(context: Context): QuranBroadcastState = runCatching {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_STATE_JSON, null) ?: return@runCatching QuranBroadcastState()
            val o = JSONObject(raw)
            QuranBroadcastState(
                currentSurah = o.optInt("currentSurah", 1),
                currentAyah = o.optInt("currentAyah", 1),
                lastTimestamp = o.optLong("lastTimestamp", 0L),
                isActive = o.optBoolean("isActive", true),
                startTime = o.optString("startTime", DEFAULT_START_TIME),
                endTime = o.optString("endTime", DEFAULT_END_TIME),
                translationLang = o.optString("translationLang", QuranTranslationLang.SINDHI.code),
                updatedBy = o.optString("updatedBy", "")
            ).normalized()
        }.getOrDefault(QuranBroadcastState())

        fun saveLocal(context: Context, state: QuranBroadcastState) {
            val clean = state.normalized()
            runCatching {
                val o = JSONObject().apply {
                    put("currentSurah", clean.currentSurah)
                    put("currentAyah", clean.currentAyah)
                    put("lastTimestamp", clean.lastTimestamp)
                    put("isActive", clean.isActive)
                    put("startTime", clean.startTime)
                    put("endTime", clean.endTime)
                    put("translationLang", clean.translationLang)
                    put("updatedBy", clean.updatedBy)
                }
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_STATE_JSON, o.toString())
                    .apply()
            }
        }
    }
}

/**
 * Timezone-safe helper pinned to Pakistan Standard Time (`Asia/Karachi`, UTC+5).
 */
object PktTimeWindowHelper {
    val PKT_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Karachi")
    private val HH_MM_REGEX = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

    fun isValidHhMm(value: String): Boolean = HH_MM_REGEX.matches(value.trim())

    fun normalizeHhMm(value: String, fallback: String): String {
        val trimmed = value.trim()
        return if (isValidHhMm(trimmed)) trimmed else fallback
    }

    fun parseMinutes(hhmm: String, fallbackMinutes: Int): Int {
        val parts = hhmm.trim().split(":")
        if (parts.size != 2) return fallbackMinutes
        val h = parts[0].toIntOrNull() ?: return fallbackMinutes
        val m = parts[1].toIntOrNull() ?: return fallbackMinutes
        if (h !in 0..23 || m !in 0..59) return fallbackMinutes
        return h * 60 + m
    }

    fun currentPktMinutes(nowMs: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance(PKT_ZONE).apply { timeInMillis = nowMs }
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun pktDateKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = PKT_ZONE }
        return sdf.format(nowMs)
    }

    fun formatPktClock(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US).apply { timeZone = PKT_ZONE }
        return sdf.format(nowMs)
    }

    fun format12Hour(hhmm: String): String {
        val total = parseMinutes(hhmm, 300)
        val h24 = total / 60
        val m = total % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }

    fun isInBroadcastWindow(
        state: QuranBroadcastState,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (!state.isActive) return false
        val nowMin = currentPktMinutes(nowMs)
        val startMin = parseMinutes(state.startTime, 5 * 60)
        val endMin = parseMinutes(state.endTime, 7 * 60)
        return if (startMin < endMin) {
            nowMin in startMin until endMin
        } else if (startMin > endMin) {
            nowMin >= startMin || nowMin < endMin
        } else {
            false
        }
    }

    fun nextOccurrenceMillisPkt(
        hhmm: String,
        nowMs: Long = System.currentTimeMillis(),
        allowCurrentMinute: Boolean = false
    ): Long {
        val totalMin = parseMinutes(hhmm, 5 * 60)
        val targetH = totalMin / 60
        val targetM = totalMin % 60
        val cal = Calendar.getInstance(PKT_ZONE).apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, targetH)
            set(Calendar.MINUTE, targetM)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val threshold = if (allowCurrentMinute) nowMs - 60_000L else nowMs
        if (cal.timeInMillis <= threshold) {
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.timeInMillis
    }

    fun remainingUntilEndMillis(
        state: QuranBroadcastState,
        nowMs: Long = System.currentTimeMillis()
    ): Long {
        val endMs = nextOccurrenceMillisPkt(state.endTime, nowMs, allowCurrentMinute = false)
        return (endMs - nowMs).coerceAtLeast(0L)
    }

    fun formatCountdown(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return if (h > 0) {
            String.format(Locale.US, "%dh %02dm %02ds", h, m, s)
        } else {
            String.format(Locale.US, "%02dm %02ds", m, s)
        }
    }

    fun windowLabel12h(state: QuranBroadcastState): String =
        "${format12Hour(state.startTime)} – ${format12Hour(state.endTime)} PKT"
}
