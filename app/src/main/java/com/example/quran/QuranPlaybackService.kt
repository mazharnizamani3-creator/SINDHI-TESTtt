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

/**
 * Lightweight foreground MediaPlayer service supporting continuous Tilawat audio
 * across background/lock screen with Play/Pause, Previous/Next Surah, progress updates,
 * and automatic 7:00 AM PKT stop + bookmark persistence for Live Broadcast mode.
 */
class QuranPlaybackService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var loadJob: Job? = null
    private var currentAyahs: List<QuranRichAyah> = emptyList()
    private var currentSurahNumber: Int = 1
    private var currentAyahIndex: Int = 0
    private var isLiveMode: Boolean = false
    private var translationLang: QuranTranslationLang = QuranTranslationLang.SINDHI
    private var isPrepared: Boolean = false
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel(this)
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SmartSindh::QuranAudioWakeLock")
        QuranPlaybackManager.updateState { it.copy(activeServiceRunning = true) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_SURAH_AYAH -> {
                val surah = intent.getIntExtra(EXTRA_SURAH, 1).coerceIn(1, 114)
                val ayah = intent.getIntExtra(EXTRA_AYAH, 1).coerceAtLeast(1)
                isLiveMode = intent.getBooleanExtra(EXTRA_LIVE_MODE, false)
                translationLang = QuranTranslationLang.fromCode(intent.getStringExtra(EXTRA_LANG))
                startForegroundCompat(buildNotification("Loading Surah $surah...", false))
                loadAndPlay(surah, ayah)
            }
            ACTION_TOGGLE_PLAY_PAUSE -> togglePlayPause()
            ACTION_NEXT_SURAH -> jumpSurah(1)
            ACTION_PREV_SURAH -> jumpSurah(-1)
            ACTION_NEXT_AYAH -> jumpAyah(1)
            ACTION_PREV_AYAH -> jumpAyah(-1)
            ACTION_SEEK -> {
                val targetMs = intent.getLongExtra(EXTRA_SEEK_MS, 0L)
                runCatching {
                    if (isPrepared) {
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

    private fun loadAndPlay(surahNumber: Int, ayahNumber: Int) {
        loadJob?.cancel()
        releasePlayer()
        val meta = QuranCatalog.allSurahs.firstOrNull { it.number == surahNumber }
            ?: QuranCatalog.allSurahs.first()

        currentSurahNumber = meta.number
        currentAyahIndex = (ayahNumber - 1).coerceIn(0, (meta.ayahCount - 1).coerceAtLeast(0))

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
                positionMs = 0L,
                durationMs = 0L,
                translationLang = translationLang,
                errorMessage = null,
                activeServiceRunning = true
            )
        }
        updateNotification("Surah ${meta.englishName} • Ayah ${currentAyahIndex + 1}", false)

        loadJob = serviceScope.launch {
            val result = QuranApiRepository.fetchSurahRich(applicationContext, meta.number)
            result.fold(
                onSuccess = { ayahs ->
                    currentAyahs = ayahs
                    currentAyahIndex = currentAyahIndex.coerceIn(0, (ayahs.size - 1).coerceAtLeast(0))
                    val selectedAyah = ayahs.getOrNull(currentAyahIndex)
                    val audioUrl = selectedAyah?.audioUrl.orEmpty()
                    if (audioUrl.isBlank()) {
                        // Try full-surah stream if per-ayah URL was unavailable offline
                        playUrl(QuranApiRepository.fullSurahAudioUrl(meta.number), isFullSurahFallback = true)
                    } else {
                        playUrl(audioUrl, isFullSurahFallback = false)
                    }
                },
                onFailure = { e ->
                    QuranPlaybackManager.updateState {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = e.message ?: "Unable to stream Surah audio. Check internet connection."
                        )
                    }
                    updateNotification("Audio unavailable — check internet", false)
                }
            )
        }
    }

    private fun playUrl(url: String, isFullSurahFallback: Boolean) {
        releasePlayer()
        val meta = QuranCatalog.allSurahs.firstOrNull { it.number == currentSurahNumber }
        val ayahNum = (currentAyahIndex + 1).coerceAtLeast(1)

        QuranPlaybackManager.updateState {
            it.copy(
                ayahNumber = ayahNum,
                isBuffering = true,
                isPlaying = false,
                errorMessage = null,
                positionMs = 0L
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
                    isPrepared = true
                    acquireWakeLock()
                    player.start()
                    val dur = player.duration.coerceAtLeast(0).toLong()
                    QuranPlaybackManager.updateState {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = dur,
                            positionMs = 0L,
                            errorMessage = null
                        )
                    }
                    val prefix = if (isLiveMode) "LIVE • " else ""
                    updateNotification("$prefix${meta?.englishName ?: "Quran"} • Ayah $ayahNum", true)
                    startProgressTicker()
                }
                setOnCompletionListener {
                    isPrepared = false
                    if (isLiveMode) {
                        val bState = QuranBroadcastState.loadLocal(applicationContext)
                        if (!PktTimeWindowHelper.isInBroadcastWindow(bState)) {
                            persistLiveCheckpoint()
                            stopEverything()
                            stopSelf()
                            return@setOnCompletionListener
                        }
                    }
                    if (!isFullSurahFallback && currentAyahIndex + 1 < currentAyahs.size) {
                        currentAyahIndex += 1
                        val nextUrl = currentAyahs[currentAyahIndex].audioUrl
                        if (nextUrl.isNotBlank()) {
                            playUrl(nextUrl, isFullSurahFallback = false)
                        } else {
                            jumpSurah(1)
                        }
                    } else {
                        // Advance seamlessly to next Surah (wrapping 114 -> 1 in continuous mode)
                        jumpSurah(1)
                    }
                }
                setOnErrorListener { _, _, _ ->
                    isPrepared = false
                    QuranPlaybackManager.updateState {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "Audio stream interrupted. Check your internet connection."
                        )
                    }
                    updateNotification("Stream paused — tap to retry", false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            QuranPlaybackManager.updateState {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = e.message ?: "Failed to start Quran audio."
                )
            }
        }
    }

    private fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp != null && isPrepared) {
            if (mp.isPlaying) {
                mp.pause()
                releaseWakeLock()
                QuranPlaybackManager.updateState { it.copy(isPlaying = false) }
                if (isLiveMode) persistLiveCheckpoint()
                updateNotification("Paused • ${QuranPlaybackManager.state.value.surahNameEn}", false)
            } else {
                acquireWakeLock()
                mp.start()
                QuranPlaybackManager.updateState { it.copy(isPlaying = true) }
                val s = QuranPlaybackManager.state.value
                val prefix = if (isLiveMode) "LIVE • " else ""
                updateNotification("$prefix${s.surahNameEn} • Ayah ${s.ayahNumber}", true)
                startProgressTicker()
            }
        } else {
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
                currentAyahIndex = target
                val url = currentAyahs[currentAyahIndex].audioUrl
                if (url.isNotBlank()) playUrl(url, isFullSurahFallback = false)
                else jumpSurah(delta)
            }
            target >= currentAyahs.size -> jumpSurah(1)
            else -> jumpSurah(-1)
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = serviceScope.launch {
            var ticks = 0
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
                    // Every ~15 seconds in Live mode, enforce the PKT end window (7:00 AM) and checkpoint.
                    ticks++
                    if (isLiveMode && ticks % 30 == 0) {
                        val bState = QuranBroadcastState.loadLocal(applicationContext)
                        if (!PktTimeWindowHelper.isInBroadcastWindow(bState)) {
                            persistLiveCheckpoint()
                            stopEverything()
                            stopSelf()
                            return@launch
                        }
                        persistLiveCheckpoint()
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
                wakeLock?.acquire(3 * 60 * 60 * 1000L) // Max 3 hours safety cap
            }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
    }

    private fun releasePlayer() {
        isPrepared = false
        progressJob?.cancel()
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun stopEverything() {
        loadJob?.cancel()
        releasePlayer()
        releaseWakeLock()
        QuranPlaybackManager.updateState {
            it.copy(
                isPlaying = false,
                isBuffering = false,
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
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "quran_playback_channel"
        const val NOTIFICATION_ID = 4201

        const val ACTION_PLAY_SURAH_AYAH = "com.example.quran.ACTION_PLAY_SURAH_AYAH"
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
                description = "Background playback controls for Holy Quran Tilawat"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }
}
