package com.example.quran

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.QuranCatalog
import com.example.data.SurahBookmark
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

/**
 * Foreground MediaPlayer + Android TTS service supporting sequential dual-audio playback:
 *   1. Arabic Tilawat MP3 (Mishary Rashid Alafasy via Al-Quran Cloud)
 *   2. Translation Voice immediately after:
 *      - Urdu: verified public reciter (`ur.khan` / EveryAyah Shamshad Ali Khan), TTS fallback
 *      - Sindhi: Android TTS (`sd-PK` → `ur-PK` → `ar` → device default)
 *      - English: Android TTS (`Locale.US` / `Locale.ENGLISH`)
 *   3. Auto-advance seamlessly to the next Ayah and next Surah (114 → 1).
 *
 * Strictly enforces the configured PKT Live Broadcast window (`startTime`–`endTime`),
 * checking every 5 seconds even during TTS playback and auto-saving the exact bookmark
 * when the window closes.
 */
class QuranPlaybackService : Service(), TextToSpeech.OnInitListener {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false

    private var progressJob: Job? = null
    private var liveGuardJob: Job? = null
    private var loadJob: Job? = null
    private var ttsTimeoutJob: Job? = null

    private var currentAyahs: List<QuranRichAyah> = emptyList()
    private var currentSurahNumber: Int = 1
    private var currentAyahIndex: Int = 0
    private var isLiveMode: Boolean = false
    private var translationLang: QuranTranslationLang = QuranTranslationLang.SINDHI
    private var translationAudioEnabled: Boolean = true
    private var currentPhase: QuranPlaybackPhase = QuranPlaybackPhase.IDLE
    private var isPrepared: Boolean = false
    private var isUserPaused: Boolean = false
    private var activeUtteranceId: String? = null
    private var playbackGeneration: Long = 0L
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel(this)
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SmartSindh::QuranAudioWakeLock")
        initTts()
        QuranPlaybackManager.updateState { it.copy(activeServiceRunning = true) }
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(applicationContext, this).apply {
                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        serviceScope.launch {
                            if (utteranceId != activeUtteranceId) return@launch
                            QuranPlaybackManager.updateState {
                                it.copy(
                                    isPlaying = true,
                                    isBuffering = false,
                                    phase = QuranPlaybackPhase.TRANSLATION_TTS
                                )
                            }
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        serviceScope.launch {
                            if (utteranceId != activeUtteranceId) return@launch
                            ttsTimeoutJob?.cancel()
                            activeUtteranceId = null
                            if (!isUserPaused) onTranslationStageFinished()
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        serviceScope.launch {
                            if (utteranceId != activeUtteranceId) return@launch
                            ttsTimeoutJob?.cancel()
                            activeUtteranceId = null
                            if (!isUserPaused) onTranslationStageFinished()
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        serviceScope.launch {
                            if (utteranceId != activeUtteranceId) return@launch
                            ttsTimeoutJob?.cancel()
                            activeUtteranceId = null
                            if (!isUserPaused) onTranslationStageFinished()
                        }
                    }
                })
            }
        }
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) {
            runCatching {
                tts?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                tts?.setSpeechRate(0.92f)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_SURAH_AYAH -> {
                val surah = intent.getIntExtra(EXTRA_SURAH, 1).coerceIn(1, 114)
                val ayah = intent.getIntExtra(EXTRA_AYAH, 1).coerceAtLeast(1)
                isLiveMode = intent.getBooleanExtra(EXTRA_LIVE_MODE, false)
                isUserPaused = false
                translationLang = QuranTranslationLang.fromCode(intent.getStringExtra(EXTRA_LANG))
                translationAudioEnabled = intent.getBooleanExtra(EXTRA_TRANSLATION_AUDIO_ENABLED, true)
                startForegroundCompat(buildNotification("Loading Surah $surah...", false))
                if (isLiveMode) startLiveWindowGuard() else liveGuardJob?.cancel()
                loadAndPlay(surah, ayah)
            }
            ACTION_SET_LANG -> {
                val newLang = QuranTranslationLang.fromCode(intent.getStringExtra(EXTRA_LANG))
                translationLang = newLang
                QuranPlaybackManager.updateState { it.copy(translationLang = newLang) }
                if (isLiveMode) {
                    val b = QuranBroadcastState.loadLocal(applicationContext)
                    QuranBroadcastState.saveLocal(applicationContext, b.copy(translationLang = newLang.code))
                }
                if (currentPhase == QuranPlaybackPhase.TRANSLATION_AUDIO ||
                    currentPhase == QuranPlaybackPhase.TRANSLATION_TTS
                ) {
                    playTranslationStage(playbackGeneration)
                }
            }
            ACTION_SET_TRANSLATION_AUDIO -> {
                translationAudioEnabled = intent.getBooleanExtra(EXTRA_TRANSLATION_AUDIO_ENABLED, true)
                QuranPlaybackManager.updateState {
                    it.copy(translationAudioEnabled = translationAudioEnabled)
                }
                if (!translationAudioEnabled &&
                    (currentPhase == QuranPlaybackPhase.TRANSLATION_AUDIO ||
                        currentPhase == QuranPlaybackPhase.TRANSLATION_TTS)
                ) {
                    advanceToNextAyah()
                }
            }
            ACTION_TOGGLE_PLAY_PAUSE -> togglePlayPause()
            ACTION_NEXT_SURAH -> jumpSurah(1)
            ACTION_PREV_SURAH -> jumpSurah(-1)
            ACTION_NEXT_AYAH -> jumpAyah(1)
            ACTION_PREV_AYAH -> jumpAyah(-1)
            ACTION_SEEK -> {
                val targetMs = intent.getLongExtra(EXTRA_SEEK_MS, 0L)
                runCatching {
                    if (isPrepared && currentPhase != QuranPlaybackPhase.TRANSLATION_TTS) {
                        mediaPlayer?.seekTo(targetMs.toInt())
                        QuranPlaybackManager.updateState { it.copy(positionMs = targetMs) }
                    }
                }
            }
            ACTION_STOP -> {
                val shouldSave = intent.getBooleanExtra(EXTRA_SAVE_CHECKPOINT, true)
                if (shouldSave && isLiveMode) {
                    persistLiveCheckpoint()
                }
                stopEverything()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundCompat(notification: Notification) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }
    }

    private fun startLiveWindowGuard() {
        liveGuardJob?.cancel()
        liveGuardJob = serviceScope.launch {
            while (isActive && isLiveMode) {
                delay(5_000L)
                val bState = QuranBroadcastState.loadLocal(applicationContext)
                if (!PktTimeWindowHelper.isInBroadcastWindow(bState)) {
                    persistLiveCheckpoint()
                    stopEverything()
                    stopSelf()
                    return@launch
                }
            }
        }
    }

    private fun loadAndPlay(surahNumber: Int, ayahNumber: Int) {
        playbackGeneration++
        val gen = playbackGeneration
        loadJob?.cancel()
        stopAudioAndTts()
        isUserPaused = false

        val meta = QuranCatalog.allSurahs.firstOrNull { it.number == surahNumber }
            ?: QuranCatalog.allSurahs.first()

        currentSurahNumber = meta.number
        currentAyahIndex = (ayahNumber - 1).coerceIn(0, (meta.ayahCount - 1).coerceAtLeast(0))
        currentPhase = QuranPlaybackPhase.LOADING

        QuranPlaybackManager.updateState {
            it.copy(
                surahNumber = meta.number,
                surahNameEn = meta.englishName,
                surahNameAr = meta.arabicName,
                ayahNumber = currentAyahIndex + 1,
                totalAyahsInSurah = meta.ayahCount,
                isBuffering = true,
                isPlaying = false,
                isLiveMode = isLiveMode,
                phase = QuranPlaybackPhase.LOADING,
                positionMs = 0L,
                durationMs = 0L,
                translationLang = translationLang,
                translationAudioEnabled = translationAudioEnabled,
                errorMessage = null,
                activeServiceRunning = true
            )
        }
        updateNotification("Surah ${meta.englishName} • Ayah ${currentAyahIndex + 1}", false)

        loadJob = serviceScope.launch {
            val result = QuranApiRepository.fetchSurahRich(applicationContext, meta.number)
            if (gen != playbackGeneration) return@launch
            result.fold(
                onSuccess = { ayahs ->
                    currentAyahs = ayahs
                    currentAyahIndex = currentAyahIndex.coerceIn(0, (ayahs.size - 1).coerceAtLeast(0))
                    val selectedAyah = ayahs.getOrNull(currentAyahIndex)
                    val audioUrl = selectedAyah?.audioUrl.orEmpty()
                    if (audioUrl.isBlank()) {
                        playArabicOrFallback(
                            url = QuranApiRepository.fullSurahAudioUrl(meta.number),
                            isFullSurahFallback = true,
                            gen = gen
                        )
                    } else {
                        playArabicOrFallback(
                            url = audioUrl,
                            isFullSurahFallback = false,
                            gen = gen
                        )
                    }
                },
                onFailure = { e ->
                    currentPhase = QuranPlaybackPhase.IDLE
                    QuranPlaybackManager.updateState {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            phase = QuranPlaybackPhase.IDLE,
                            errorMessage = e.message ?: "Unable to stream Surah audio. Check internet connection."
                        )
                    }
                    updateNotification("Audio unavailable — check internet", false)
                }
            )
        }
    }

    private fun playArabicOrFallback(url: String, isFullSurahFallback: Boolean, gen: Long) {
        if (gen != playbackGeneration) return
        stopAudioAndTts()
        currentPhase = QuranPlaybackPhase.ARABIC_TILAWAT

        val meta = QuranCatalog.allSurahs.firstOrNull { it.number == currentSurahNumber }
        val ayahNum = (currentAyahIndex + 1).coerceAtLeast(1)

        QuranPlaybackManager.updateState {
            it.copy(
                ayahNumber = ayahNum,
                isBuffering = true,
                isPlaying = false,
                phase = QuranPlaybackPhase.ARABIC_TILAWAT,
                errorMessage = null,
                positionMs = 0L,
                durationMs = 0L
            )
        }
        persistReadingBookmark(currentSurahNumber, meta?.englishName ?: "Surah $currentSurahNumber", ayahNum)
        if (isLiveMode) persistLiveCheckpoint()

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    if (gen != playbackGeneration || isUserPaused) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    isPrepared = true
                    acquireWakeLock()
                    player.start()
                    val dur = player.duration.coerceAtLeast(0).toLong()
                    QuranPlaybackManager.updateState {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            phase = QuranPlaybackPhase.ARABIC_TILAWAT,
                            durationMs = dur,
                            positionMs = 0L,
                            errorMessage = null
                        )
                    }
                    val prefix = if (isLiveMode) "LIVE • " else ""
                    updateNotification("$prefix${meta?.englishName ?: "Quran"} • Ayah $ayahNum (Arabic)", true)
                    startProgressTicker()
                }
                setOnCompletionListener {
                    if (gen != playbackGeneration) return@setOnCompletionListener
                    isPrepared = false
                    progressJob?.cancel()
                    if (isLiveMode && !isWithinLiveWindow()) {
                        persistLiveCheckpoint()
                        stopEverything()
                        stopSelf()
                        return@setOnCompletionListener
                    }
                    if (!isFullSurahFallback && translationAudioEnabled) {
                        playTranslationStage(gen)
                    } else if (!isFullSurahFallback) {
                        advanceToNextAyah()
                    } else {
                        jumpSurah(1)
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (gen != playbackGeneration) return@setOnErrorListener true
                    isPrepared = false
                    progressJob?.cancel()
                    val ayah = currentAyahs.getOrNull(currentAyahIndex)
                    val fallbackUrl = if (!isFullSurahFallback && (ayah?.globalNumber ?: 0) > 0) {
                        QuranApiRepository.ayahAudioUrlFallback(ayah!!.globalNumber)
                    } else ""
                    if (fallbackUrl.isNotBlank() && fallbackUrl != url) {
                        playArabicOrFallback(fallbackUrl, isFullSurahFallback = false, gen = gen)
                    } else {
                        currentPhase = QuranPlaybackPhase.IDLE
                        QuranPlaybackManager.updateState {
                            it.copy(
                                isBuffering = false,
                                isPlaying = false,
                                phase = QuranPlaybackPhase.IDLE,
                                errorMessage = "Audio stream interrupted. Check your internet connection."
                            )
                        }
                        updateNotification("Stream paused — tap to retry", false)
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            currentPhase = QuranPlaybackPhase.IDLE
            QuranPlaybackManager.updateState {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    phase = QuranPlaybackPhase.IDLE,
                    errorMessage = e.message ?: "Failed to start Quran audio."
                )
            }
        }
    }

    private fun playTranslationStage(gen: Long) {
        if (gen != playbackGeneration || isUserPaused) return
        stopAudioAndTts()
        if (isLiveMode && !isWithinLiveWindow()) {
            persistLiveCheckpoint()
            stopEverything()
            stopSelf()
            return
        }
        val ayah = currentAyahs.getOrNull(currentAyahIndex)
        if (ayah == null) {
            advanceToNextAyah()
            return
        }

        when (translationLang) {
            QuranTranslationLang.URDU -> {
                val primaryUrl = ayah.translationAudioUrl.ifBlank {
                    QuranRichAyah.cdnUrduAyahUrl(ayah.globalNumber)
                }
                val everyAyahUrl = ayah.urduTranslationAudioFallback(currentSurahNumber)
                val first = primaryUrl.ifBlank { everyAyahUrl }
                if (first.isNotBlank()) {
                    playTranslationAudioUrl(
                        url = first,
                        secondaryFallbackUrl = if (first != everyAyahUrl) everyAyahUrl else null,
                        gen = gen
                    )
                } else {
                    speakTranslationTts(ayah.translationFor(QuranTranslationLang.URDU), QuranTranslationLang.URDU, gen)
                }
            }
            QuranTranslationLang.SINDHI -> {
                speakTranslationTts(ayah.translationFor(QuranTranslationLang.SINDHI), QuranTranslationLang.SINDHI, gen)
            }
            QuranTranslationLang.ENGLISH -> {
                speakTranslationTts(ayah.translationFor(QuranTranslationLang.ENGLISH), QuranTranslationLang.ENGLISH, gen)
            }
        }
    }

    private fun playTranslationAudioUrl(url: String, secondaryFallbackUrl: String?, gen: Long) {
        if (gen != playbackGeneration || isUserPaused) return
        currentPhase = QuranPlaybackPhase.TRANSLATION_AUDIO
        val meta = QuranCatalog.allSurahs.firstOrNull { it.number == currentSurahNumber }
        val ayahNum = (currentAyahIndex + 1).coerceAtLeast(1)

        QuranPlaybackManager.updateState {
            it.copy(
                phase = QuranPlaybackPhase.TRANSLATION_AUDIO,
                isBuffering = true,
                isPlaying = false,
                positionMs = 0L,
                durationMs = 0L,
                errorMessage = null
            )
        }
        val prefix = if (isLiveMode) "LIVE • " else ""
        updateNotification("$prefix${meta?.englishName ?: "Quran"} • Ayah $ayahNum (Urdu Audio)", true)

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    if (gen != playbackGeneration || isUserPaused) {
                        runCatching { player.release() }
                        return@setOnPreparedListener
                    }
                    isPrepared = true
                    acquireWakeLock()
                    player.start()
                    val dur = player.duration.coerceAtLeast(0).toLong()
                    QuranPlaybackManager.updateState {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            phase = QuranPlaybackPhase.TRANSLATION_AUDIO,
                            durationMs = dur,
                            positionMs = 0L
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    if (gen != playbackGeneration) return@setOnCompletionListener
                    isPrepared = false
                    progressJob?.cancel()
                    if (!isUserPaused) onTranslationStageFinished()
                }
                setOnErrorListener { _, _, _ ->
                    if (gen != playbackGeneration) return@setOnErrorListener true
                    isPrepared = false
                    progressJob?.cancel()
                    if (!secondaryFallbackUrl.isNullOrBlank()) {
                        playTranslationAudioUrl(secondaryFallbackUrl, secondaryFallbackUrl = null, gen = gen)
                    } else {
                        val ayahText = currentAyahs.getOrNull(currentAyahIndex)?.translationFor(translationLang).orEmpty()
                        speakTranslationTts(ayahText, translationLang, gen)
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            if (!secondaryFallbackUrl.isNullOrBlank()) {
                playTranslationAudioUrl(secondaryFallbackUrl, secondaryFallbackUrl = null, gen = gen)
            } else {
                val ayahText = currentAyahs.getOrNull(currentAyahIndex)?.translationFor(translationLang).orEmpty()
                speakTranslationTts(ayahText, translationLang, gen)
            }
        }
    }

    private fun speakTranslationTts(text: String, lang: QuranTranslationLang, gen: Long) {
        if (gen != playbackGeneration || isUserPaused) return
        val cleanText = text.trim()
        if (cleanText.isEmpty() || !ttsReady || tts == null) {
            onTranslationStageFinished()
            return
        }

        currentPhase = QuranPlaybackPhase.TRANSLATION_TTS
        val meta = QuranCatalog.allSurahs.firstOrNull { it.number == currentSurahNumber }
        val ayahNum = (currentAyahIndex + 1).coerceAtLeast(1)
        val utteranceId = UUID.randomUUID().toString()
        activeUtteranceId = utteranceId

        selectBestTtsLocale(lang)
        acquireWakeLock()

        QuranPlaybackManager.updateState {
            it.copy(
                phase = QuranPlaybackPhase.TRANSLATION_TTS,
                isBuffering = false,
                isPlaying = true,
                positionMs = 0L,
                durationMs = 0L,
                errorMessage = null
            )
        }
        val prefix = if (isLiveMode) "LIVE • " else ""
        updateNotification("$prefix${meta?.englishName ?: "Quran"} • Ayah $ayahNum (${lang.labelEn} Voice)", true)

        val speakResult = runCatching {
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)

        if (speakResult == TextToSpeech.ERROR) {
            activeUtteranceId = null
            onTranslationStageFinished()
            return
        }

        // Timeout safety guard so a missing TTS voice pack never hangs playback silently
        val estimatedMs = (cleanText.length * 95L).coerceIn(6_000L, 45_000L)
        ttsTimeoutJob?.cancel()
        ttsTimeoutJob = serviceScope.launch {
            delay(estimatedMs)
            if (gen == playbackGeneration && activeUtteranceId == utteranceId) {
                activeUtteranceId = null
                runCatching { tts?.stop() }
                if (!isUserPaused) onTranslationStageFinished()
            }
        }
    }

    private fun selectBestTtsLocale(lang: QuranTranslationLang) {
        val engine = tts ?: return
        val candidates = when (lang) {
            QuranTranslationLang.SINDHI -> listOf(
                Locale.forLanguageTag("sd-PK"),
                Locale.forLanguageTag("ur-PK"),
                Locale.forLanguageTag("ur-IN"),
                Locale.forLanguageTag("ar-SA"),
                Locale.forLanguageTag("ar"),
                Locale.getDefault()
            )
            QuranTranslationLang.URDU -> listOf(
                Locale.forLanguageTag("ur-PK"),
                Locale.forLanguageTag("ur-IN"),
                Locale.forLanguageTag("hi-IN"),
                Locale.getDefault()
            )
            QuranTranslationLang.ENGLISH -> listOf(
                Locale.US,
                Locale.UK,
                Locale.ENGLISH,
                Locale.getDefault()
            )
        }
        for (locale in candidates) {
            val res = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                return
            }
        }
    }

    private fun onTranslationStageFinished() {
        if (isLiveMode && !isWithinLiveWindow()) {
            persistLiveCheckpoint()
            stopEverything()
            stopSelf()
            return
        }
        advanceToNextAyah()
    }

    private fun advanceToNextAyah() {
        if (currentAyahIndex + 1 < currentAyahs.size) {
            playbackGeneration++
            val gen = playbackGeneration
            currentAyahIndex += 1
            val nextUrl = currentAyahs[currentAyahIndex].audioUrl
            if (nextUrl.isNotBlank()) {
                playArabicOrFallback(nextUrl, isFullSurahFallback = false, gen = gen)
            } else {
                jumpSurah(1)
            }
        } else {
            // Seamlessly advance to next Surah (wrapping 114 -> 1)
            jumpSurah(1)
        }
    }

    private fun isWithinLiveWindow(): Boolean {
        val bState = QuranBroadcastState.loadLocal(applicationContext)
        return PktTimeWindowHelper.isInBroadcastWindow(bState)
    }

    private fun togglePlayPause() {
        if (currentPhase == QuranPlaybackPhase.TRANSLATION_TTS && !isUserPaused) {
            isUserPaused = true
            activeUtteranceId = null
            ttsTimeoutJob?.cancel()
            runCatching { tts?.stop() }
            releaseWakeLock()
            QuranPlaybackManager.updateState { it.copy(isPlaying = false) }
            if (isLiveMode) persistLiveCheckpoint()
            updateNotification("Paused • ${QuranPlaybackManager.state.value.surahNameEn}", false)
            return
        }

        val mp = mediaPlayer
        if (mp != null && isPrepared && !isUserPaused && mp.isPlaying) {
            isUserPaused = true
            mp.pause()
            releaseWakeLock()
            QuranPlaybackManager.updateState { it.copy(isPlaying = false) }
            if (isLiveMode) persistLiveCheckpoint()
            updateNotification("Paused • ${QuranPlaybackManager.state.value.surahNameEn}", false)
        } else if (mp != null && isPrepared && isUserPaused) {
            isUserPaused = false
            acquireWakeLock()
            mp.start()
            QuranPlaybackManager.updateState { it.copy(isPlaying = true) }
            val s = QuranPlaybackManager.state.value
            val prefix = if (isLiveMode) "LIVE • " else ""
            updateNotification("$prefix${s.surahNameEn} • Ayah ${s.ayahNumber}", true)
            startProgressTicker()
        } else {
            isUserPaused = false
            loadAndPlay(currentSurahNumber, currentAyahIndex + 1)
        }
    }

    private fun jumpSurah(delta: Int) {
        val next = when {
            currentSurahNumber + delta > 114 -> 1
            currentSurahNumber + delta < 1 -> 114
            else -> currentSurahNumber + delta
        }
        loadAndPlay(next, 1)
    }

    private fun jumpAyah(delta: Int) {
        if (currentAyahs.isEmpty()) {
            jumpSurah(delta)
            return
        }
        val target = currentAyahIndex + delta
        when {
            target in currentAyahs.indices -> {
                playbackGeneration++
                val gen = playbackGeneration
                currentAyahIndex = target
                isUserPaused = false
                val url = currentAyahs[currentAyahIndex].audioUrl
                if (url.isNotBlank()) playArabicOrFallback(url, isFullSurahFallback = false, gen = gen)
                else jumpSurah(delta)
            }
            target >= currentAyahs.size -> jumpSurah(1)
            else -> jumpSurah(-1)
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = serviceScope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && isPrepared) {
                    val pos = runCatching { mp.currentPosition.toLong() }.getOrDefault(0L)
                    val dur = runCatching { mp.duration.toLong() }.getOrDefault(0L)
                    val playing = runCatching { mp.isPlaying }.getOrDefault(false)
                    QuranPlaybackManager.updateState {
                        it.copy(
                            positionMs = pos.coerceAtLeast(0L),
                            durationMs = dur.coerceAtLeast(0L),
                            isPlaying = playing
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    private fun persistReadingBookmark(surahNumber: Int, surahNameEn: String, ayahNumber: Int) {
        QuranCatalog.saveBookmark(
            applicationContext,
            SurahBookmark(
                surahNumber = surahNumber,
                surahNameEn = surahNameEn,
                ayahNumber = ayahNumber
            )
        )
    }

    private fun persistLiveCheckpoint() {
        val current = QuranBroadcastState.loadLocal(applicationContext)
        val updated = current.copy(
            currentSurah = currentSurahNumber.coerceIn(1, 114),
            currentAyah = (currentAyahIndex + 1).coerceAtLeast(1),
            translationLang = translationLang.code,
            lastTimestamp = System.currentTimeMillis()
        )
        QuranBroadcastState.saveLocal(applicationContext, updated)
        runCatching {
            QuranPlaybackManager.onCheckpointPersist?.invoke(
                updated.currentSurah,
                updated.currentAyah
            )
        }
    }

    private fun acquireWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(3 * 60 * 60 * 1000L)
            }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
    }

    private fun stopAudioAndTts() {
        isPrepared = false
        progressJob?.cancel()
        ttsTimeoutJob?.cancel()
        activeUtteranceId = null
        runCatching { tts?.stop() }
        runCatching { mediaPlayer?.stop() }
        runCatching {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun stopEverything() {
        playbackGeneration++
        loadJob?.cancel()
        liveGuardJob?.cancel()
        stopAudioAndTts()
        releaseWakeLock()
        currentPhase = QuranPlaybackPhase.IDLE
        QuranPlaybackManager.updateState {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                phase = QuranPlaybackPhase.IDLE,
                activeServiceRunning = false,
                positionMs = 0L
            )
        }
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
    }

    private fun updateNotification(contentText: String, isPlaying: Boolean) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching {
            nm.notify(NOTIFICATION_ID, buildNotification(contentText, isPlaying))
        }
    }

    private fun buildNotification(contentText: String, isPlaying: Boolean): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_LIVE_QURAN, true)
        }
        val contentPi = PendingIntent.getActivity(
            this,
            5100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPi = servicePendingIntent(ACTION_PREV_SURAH, 5101)
        val togglePi = servicePendingIntent(ACTION_TOGGLE_PLAY_PAUSE, 5102)
        val nextPi = servicePendingIntent(ACTION_NEXT_SURAH, 5103)
        val stopPi = servicePendingIntent(ACTION_STOP, 5104)

        val title = if (isLiveMode) "Live Quran Broadcast • قرآن لائيو" else "Holy Quran • تلاوت قرآن"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.app_icon_smart_sindh)
            .setContentTitle(title)
            .setContentText(contentText)
            .setContentIntent(contentPi)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(android.R.drawable.ic_media_previous, "Prev", prevPi)
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                togglePi
            )
            .addAction(android.R.drawable.ic_media_next, "Next", nextPi)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPi)
            .build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, QuranPlaybackService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onDestroy() {
        if (isLiveMode) persistLiveCheckpoint()
        stopEverything()
        runCatching { tts?.shutdown() }
        tts = null
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "quran_playback_channel"
        const val NOTIFICATION_ID = 4201

        const val ACTION_PLAY_SURAH_AYAH = "com.example.quran.ACTION_PLAY_SURAH_AYAH"
        const val ACTION_SET_LANG = "com.example.quran.ACTION_SET_LANG"
        const val ACTION_SET_TRANSLATION_AUDIO = "com.example.quran.ACTION_SET_TRANSLATION_AUDIO"
        const val ACTION_TOGGLE_PLAY_PAUSE = "com.example.quran.ACTION_TOGGLE_PLAY_PAUSE"
        const val ACTION_NEXT_SURAH = "com.example.quran.ACTION_NEXT_SURAH"
        const val ACTION_PREV_SURAH = "com.example.quran.ACTION_PREV_SURAH"
        const val ACTION_NEXT_AYAH = "com.example.quran.ACTION_NEXT_AYAH"
        const val ACTION_PREV_AYAH = "com.example.quran.ACTION_PREV_AYAH"
        const val ACTION_SEEK = "com.example.quran.ACTION_SEEK"
        const val ACTION_STOP = "com.example.quran.ACTION_STOP"

        const val EXTRA_SURAH = "extra_surah"
        const val EXTRA_AYAH = "extra_ayah"
        const val EXTRA_LIVE_MODE = "extra_live_mode"
        const val EXTRA_LANG = "extra_lang"
        const val EXTRA_TRANSLATION_AUDIO_ENABLED = "extra_translation_audio_enabled"
        const val EXTRA_SEEK_MS = "extra_seek_ms"
        const val EXTRA_SAVE_CHECKPOINT = "extra_save_checkpoint"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Quran Audio Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background playback controls for Holy Quran Tilawat & Translation Voice"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }
}
