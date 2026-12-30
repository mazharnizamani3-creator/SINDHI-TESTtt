package com.example.ui.screens

import android.annotation.SuppressLint
import android.media.MediaPlayer
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.VideoItem
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import kotlinx.coroutines.delay

/**
 * Built-in in-app video player dialog with zero external app handoff:
 *  - Plays direct Firebase Storage / HTTPS MP4/MOV/WEBM streams with native VideoView + custom controls.
 *  - Plays YouTube watch / youtu.be links inside an embedded iframe WebView.
 *  - Supports Play/Pause, Seek bar, Elapsed/Duration, Mute, Buffer spinner, Fullscreen toggle & Retry.
 */
@Composable
fun InAppVideoPlayerDialog(
    video: VideoItem,
    onDismiss: () -> Unit
) {
    val playableUrl = remember(video) { video.effectivePlayableUrl() }
    val youtubeId = remember(playableUrl) { extractYouTubeVideoId(playableUrl) }
    var isFullscreen by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = if (isFullscreen) Color.Black else Color(0xFF0E1A16),
            shape = if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(20.dp),
            modifier = if (isFullscreen) {
                Modifier
                    .fillMaxSize()
                    .testTag("in_app_video_player_dialog")
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .testTag("in_app_video_player_dialog")
            }
        ) {
            Column(modifier = if (isFullscreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldDark)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = video.title.ifBlank { "Video" },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (video.creator.isNotBlank()) {
                            Text(
                                text = video.creator,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = { isFullscreen = !isFullscreen },
                        modifier = Modifier.testTag("video_player_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            contentDescription = if (isFullscreen) "Exit Fullscreen" else "Fullscreen",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("video_player_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Video",
                            tint = Color.White
                        )
                    }
                }

                // Player Surface
                val playerModifier = if (isFullscreen) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.Black)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black)
                }

                if (youtubeId != null && !video.isDirectUpload && video.videoUrl.isBlank()) {
                    YouTubeEmbedPlayer(
                        videoId = youtubeId,
                        modifier = playerModifier
                    )
                } else if (playableUrl.isNotBlank()) {
                    NativeStreamVideoPlayer(
                        url = playableUrl,
                        modifier = playerModifier
                    )
                } else {
                    Box(modifier = playerModifier, contentAlignment = Alignment.Center) {
                        Text(
                            text = "No playable video URL available.",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (!isFullscreen && video.description.isNotBlank()) {
                    Text(
                        text = video.description,
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeStreamVideoPlayer(
    url: String,
    modifier: Modifier = Modifier
) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var isBuffering by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var errorDetail by remember { mutableStateOf("") }
    var durationMs by remember { mutableIntStateOf(0) }
    var positionMs by remember { mutableIntStateOf(0) }
    var isSeeking by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var retryNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(isPlaying, videoViewRef, isSeeking) {
        while (true) {
            val vv = videoViewRef
            if (vv != null && !isSeeking && !hasError) {
                try {
                    val d = vv.duration
                    if (d > 0) durationMs = d
                    positionMs = vv.currentPosition.coerceAtLeast(0)
                    isPlaying = vv.isPlaying
                } catch (_: Exception) {
                }
            }
            delay(400L)
        }
    }

    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000L)
            showControls = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (_: Exception) {
            }
            mediaPlayerRef = null
            videoViewRef = null
        }
    }

    Box(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) { showControls = !showControls },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                VideoView(ctx).apply {
                    videoViewRef = this
                }
            },
            update = { vv ->
                val tagKey = "$url#$retryNonce"
                if (vv.tag != tagKey) {
                    vv.tag = tagKey
                    isBuffering = true
                    hasError = false
                    errorDetail = ""
                    vv.setOnPreparedListener { mp ->
                        mediaPlayerRef = mp
                        isBuffering = false
                        durationMs = mp.duration.coerceAtLeast(0)
                        mp.setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
                        mp.setOnInfoListener { _, what, _ ->
                            when (what) {
                                MediaPlayer.MEDIA_INFO_BUFFERING_START -> isBuffering = true
                                MediaPlayer.MEDIA_INFO_BUFFERING_END -> isBuffering = false
                            }
                            false
                        }
                        vv.start()
                        isPlaying = true
                    }
                    vv.setOnCompletionListener {
                        isPlaying = false
                        showControls = true
                    }
                    vv.setOnErrorListener { _, what, extra ->
                        isBuffering = false
                        isPlaying = false
                        hasError = true
                        errorDetail = "Playback error ($what/$extra). Check your internet connection or video format."
                        true
                    }
                    try {
                        vv.setVideoURI(Uri.parse(url))
                    } catch (e: Exception) {
                        isBuffering = false
                        hasError = true
                        errorDetail = e.localizedMessage ?: "Invalid video stream URL."
                    }
                }
            }
        )

        if (isBuffering && !hasError) {
            CircularProgressIndicator(
                color = GoldBright,
                strokeWidth = 3.dp,
                modifier = Modifier.size(44.dp)
            )
        }

        if (hasError) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(20.dp)
            ) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = errorDetail.ifBlank { "Unable to play video." },
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = { retryNonce++ },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
            }
        } else if (showControls && !isBuffering) {
            // Center play/pause circle
            Surface(
                onClick = {
                    val vv = videoViewRef ?: return@Surface
                    if (vv.isPlaying) {
                        vv.pause()
                        isPlaying = false
                    } else {
                        vv.start()
                        isPlaying = true
                    }
                },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier
                    .size(64.dp)
                    .testTag("video_player_play_pause_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Bottom seek bar + mute
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                val safeMax = durationMs.coerceAtLeast(1).toFloat()
                Slider(
                    value = positionMs.coerceIn(0, durationMs.coerceAtLeast(1)).toFloat(),
                    onValueChange = { next ->
                        isSeeking = true
                        positionMs = next.toInt()
                    },
                    onValueChangeFinished = {
                        videoViewRef?.seekTo(positionMs)
                        isSeeking = false
                    },
                    valueRange = 0f..safeMax,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldBright,
                        activeTrackColor = GoldBright,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${formatDurationMs(positionMs)} / ${formatDurationMs(durationMs)}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                    IconButton(
                        onClick = {
                            isMuted = !isMuted
                            try {
                                val vol = if (isMuted) 0f else 1f
                                mediaPlayerRef?.setVolume(vol, vol)
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.testTag("video_player_mute_button")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (isMuted) "Unmute" else "Mute",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeEmbedPlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val embedHtml = remember(videoId) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
          <style>
            html, body { margin:0; padding:0; width:100%; height:100%; background:#000; overflow:hidden; }
            iframe { position:absolute; top:0; left:0; width:100%; height:100%; border:0; }
          </style>
        </head>
        <body>
          <iframe src="https://www.youtube-nocookie.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
            allowfullscreen></iframe>
        </body>
        </html>
        """.trimIndent()
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            try {
                webViewRef?.stopLoading()
                webViewRef?.destroy()
            } catch (_: Exception) {
            }
            webViewRef = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                webViewRef = this
                setBackgroundColor(android.graphics.Color.BLACK)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                loadDataWithBaseURL("https://www.youtube-nocookie.com", embedHtml, "text/html", "UTF-8", null)
            }
        }
    )
}

fun extractYouTubeVideoId(rawUrl: String): String? {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return null
    val patterns = listOf(
        Regex("(?:youtube\\.com/watch\\?.*v=|youtu\\.be/|youtube\\.com/embed/|youtube\\.com/shorts/)([A-Za-z0-9_-]{11})")
    )
    for (p in patterns) {
        val m = p.find(trimmed)
        if (m != null) return m.groupValues[1]
    }
    return null
}

private fun formatDurationMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
