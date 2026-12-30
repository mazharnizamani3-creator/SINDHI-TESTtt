package com.example.quran

import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class QuranPlayerState(
    val surahNumber: Int = 1,
    val surahNameEn: String = "Al-Fatihah",
    val surahNameAr: String = "الفاتحة",
    val ayahNumber: Int = 1,
    val totalAyahsInSurah: Int = 7,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isLiveMode: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val translationLang: QuranTranslationLang = QuranTranslationLang.SINDHI,
    val phase: QuranPlaybackPhase = QuranPlaybackPhase.IDLE,
    val translationAudioEnabled: Boolean = true,
    val errorMessage: String? = null,
    val activeServiceRunning: Boolean = false
)

/**
 * Shared singleton bridge between [QuranPlaybackService] and Jetpack Compose UI.
 */
object QuranPlaybackManager {

    private val _state = MutableStateFlow(QuranPlayerState())
    val state: StateFlow<QuranPlayerState> = _state.asStateFlow()

    /**
     * Optional hook set by MainActivity / App to mirror auto-saved bookmark
     * back to Firestore (`quran_broadcast/state`) when available.
     */
    var onCheckpointPersist: ((surahNumber: Int, ayahNumber: Int) -> Unit)? = null

    fun updateState(transform: (QuranPlayerState) -> QuranPlayerState) {
        _state.update(transform)
    }

    fun setTranslationLang(lang: QuranTranslationLang) {
        _state.update { it.copy(translationLang = lang) }
    }

    fun setTranslationLangAndNotifyService(context: Context, lang: QuranTranslationLang) {
        _state.update { it.copy(translationLang = lang) }
        if (_state.value.activeServiceRunning) {
            val intent = Intent(context, QuranPlaybackService::class.java).apply {
                action = QuranPlaybackService.ACTION_SET_LANG
                putExtra(QuranPlaybackService.EXTRA_LANG, lang.code)
            }
            runCatching { context.startService(intent) }
        }
    }

    fun setTranslationAudioEnabled(context: Context, enabled: Boolean) {
        _state.update { it.copy(translationAudioEnabled = enabled) }
        if (_state.value.activeServiceRunning) {
            val intent = Intent(context, QuranPlaybackService::class.java).apply {
                action = QuranPlaybackService.ACTION_SET_TRANSLATION_AUDIO
                putExtra(QuranPlaybackService.EXTRA_TRANSLATION_AUDIO_ENABLED, enabled)
            }
            runCatching { context.startService(intent) }
        }
    }

    fun startPlayback(
        context: Context,
        surahNumber: Int,
        ayahNumber: Int = 1,
        isLiveMode: Boolean = false,
        translationLang: QuranTranslationLang = _state.value.translationLang,
        translationAudioEnabled: Boolean = _state.value.translationAudioEnabled
    ) {
        val intent = Intent(context, QuranPlaybackService::class.java).apply {
            action = QuranPlaybackService.ACTION_PLAY_SURAH_AYAH
            putExtra(QuranPlaybackService.EXTRA_SURAH, surahNumber.coerceIn(1, 114))
            putExtra(QuranPlaybackService.EXTRA_AYAH, ayahNumber.coerceAtLeast(1))
            putExtra(QuranPlaybackService.EXTRA_LIVE_MODE, isLiveMode)
            putExtra(QuranPlaybackService.EXTRA_LANG, translationLang.code)
            putExtra(QuranPlaybackService.EXTRA_TRANSLATION_AUDIO_ENABLED, translationAudioEnabled)
        }
        startServiceCompat(context, intent)
    }

    fun togglePlayPause(context: Context) {
        val s = _state.value
        if (!s.activeServiceRunning) {
            startPlayback(
                context = context,
                surahNumber = s.surahNumber,
                ayahNumber = s.ayahNumber,
                isLiveMode = s.isLiveMode,
                translationLang = s.translationLang
            )
            return
        }
        sendAction(context, QuranPlaybackService.ACTION_TOGGLE_PLAY_PAUSE)
    }

    fun nextSurah(context: Context) {
        sendAction(context, QuranPlaybackService.ACTION_NEXT_SURAH)
    }

    fun previousSurah(context: Context) {
        sendAction(context, QuranPlaybackService.ACTION_PREV_SURAH)
    }

    fun nextAyah(context: Context) {
        sendAction(context, QuranPlaybackService.ACTION_NEXT_AYAH)
    }

    fun previousAyah(context: Context) {
        sendAction(context, QuranPlaybackService.ACTION_PREV_AYAH)
    }

    fun seekTo(context: Context, positionMs: Long) {
        val intent = Intent(context, QuranPlaybackService::class.java).apply {
            action = QuranPlaybackService.ACTION_SEEK
            putExtra(QuranPlaybackService.EXTRA_SEEK_MS, positionMs.coerceAtLeast(0L))
        }
        runCatching { context.startService(intent) }
    }

    fun stopPlayback(context: Context, saveCheckpoint: Boolean = true) {
        if (!_state.value.activeServiceRunning) return
        val intent = Intent(context, QuranPlaybackService::class.java).apply {
            action = QuranPlaybackService.ACTION_STOP
            putExtra(QuranPlaybackService.EXTRA_SAVE_CHECKPOINT, saveCheckpoint)
        }
        runCatching { context.startService(intent) }
    }

    private fun sendAction(context: Context, action: String) {
        val intent = Intent(context, QuranPlaybackService::class.java).apply {
            this.action = action
        }
        runCatching { context.startService(intent) }
    }

    private fun startServiceCompat(context: Context, intent: Intent) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
