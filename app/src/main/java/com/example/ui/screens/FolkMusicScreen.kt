package com.example.ui.screens

import android.media.MediaPlayer
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CultureDetailCatalog
import com.example.data.FolkMusicTrack
import com.example.ui.components.DeveloperSignatureFooter
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.RoyalEmerald
import kotlinx.coroutines.delay

/**
 * Full-screen Sindhi Folk Music (Lok Geet) library + dedicated Now Playing &
 * Lyrics/Background screen with crash-safe optional MediaPlayer playback.
 */
@Composable
fun FolkMusicScreen(
    onBack: () -> Unit
) {
    val tracks = CultureDetailCatalog.folkMusicTracks
    val context = LocalContext.current

    var activeIndex by remember { mutableStateOf<Int?>(null) }
    var playingTrackId by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val releasePlayer: () -> Unit = {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        isPlaying = false
        progress = 0f
    }

    DisposableEffect(Unit) {
        onDispose { releasePlayer() }
    }

    LaunchedEffect(isPlaying, playingTrackId) {
        while (isPlaying) {
            try {
                val mp = mediaPlayer
                if (mp != null && mp.duration > 0) {
                    progress = (mp.currentPosition.toFloat() / mp.duration.toFloat()).coerceIn(0f, 1f)
                }
            } catch (_: Exception) {
            }
            delay(500L)
        }
    }

    val toggleTrack: (FolkMusicTrack) -> Unit = { track ->
        val rawId = try {
            context.resources.getIdentifier(track.rawResName, "raw", context.packageName)
        } catch (_: Exception) {
            0
        }
        if (rawId == 0) {
            Toast.makeText(context, "Audio coming soon — enjoy the lyrics & story!", Toast.LENGTH_SHORT).show()
        } else {
            try {
                if (playingTrackId == track.id && mediaPlayer != null) {
                    if (isPlaying) {
                        mediaPlayer?.pause()
                        isPlaying = false
                    } else {
                        mediaPlayer?.start()
                        isPlaying = true
                    }
                } else {
                    releasePlayer()
                    val mp = MediaPlayer.create(context, rawId)
                    if (mp != null) {
                        mp.setOnCompletionListener {
                            isPlaying = false
                            progress = 0f
                        }
                        mediaPlayer = mp
                        playingTrackId = track.id
                        mp.start()
                        isPlaying = true
                    } else {
                        Toast.makeText(context, "Audio coming soon", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {
                releasePlayer()
                Toast.makeText(context, "Audio coming soon", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val selectedIdx = activeIndex
    if (selectedIdx != null && selectedIdx in tracks.indices) {
        val currentTrack = tracks[selectedIdx]
        FolkNowPlayingPage(
            track = currentTrack,
            isPlaying = isPlaying && playingTrackId == currentTrack.id,
            progress = if (playingTrackId == currentTrack.id) progress else 0f,
            onTogglePlay = { toggleTrack(currentTrack) },
            onPrevious = {
                val prev = (selectedIdx - 1 + tracks.size) % tracks.size
                activeIndex = prev
                if (isPlaying) toggleTrack(tracks[prev])
            },
            onNext = {
                val next = (selectedIdx + 1) % tracks.size
                activeIndex = next
                if (isPlaying) toggleTrack(tracks[next])
            },
            onBack = { activeIndex = null }
        )
        return
    }

    BackHandler { onBack() }
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("folk_music_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .padding(top = topInset + 8.dp, bottom = 16.dp, start = 8.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EnglishText(
                        text = "Folk Music (Lok Geet)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = "سنڌي لوڪ گيت، ڪافيون ۽ ساز",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = AjrakRed,
                    border = BorderStroke(1.dp, GoldBright),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = bottomInset + 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(tracks, key = { _, t -> t.id }) { idx, track ->
                val isThisPlaying = isPlaying && playingTrackId == track.id
                FolkTrackCard(
                    track = track,
                    isPlaying = isThisPlaying,
                    onTogglePlay = { toggleTrack(track) },
                    onOpenDetails = { activeIndex = idx }
                )
            }
            item {
                DeveloperSignatureFooter(modifier = Modifier.padding(top = 10.dp))
            }
        }
    }
}

@Composable
private fun FolkTrackCard(
    track: FolkMusicTrack,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val context = LocalContext.current
    val hasValid = remember(context, track.artworkDrawable) {
        try {
            ContextCompat.getDrawable(context, track.artworkDrawable) != null
        } catch (_: Exception) {
            false
        }
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isPlaying) 1.5.dp else 1.dp, if (isPlaying) GoldAccent else CreamOutline),
        shadowElevation = if (isPlaying) 5.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenDetails)
            .testTag("folk_track_card_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                if (hasValid) {
                    Image(
                        painter = painterResource(id = track.artworkDrawable),
                        contentDescription = track.titleEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(EmeraldDark, AjrakRed)))
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                EnglishText(
                    text = track.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SindhiText(
                    text = track.titleSd,
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldAccent.copy(alpha = 0.18f)
                    ) {
                        EnglishText(
                            text = track.categoryEn,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = GoldDeep,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    EnglishText(
                        text = track.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) AjrakRed else EmeraldPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = GoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FolkNowPlayingPage(
    track: FolkMusicTrack,
    isPlaying: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val context = LocalContext.current
    val hasValid = remember(context, track.artworkDrawable) {
        try {
            ContextCompat.getDrawable(context, track.artworkDrawable) != null
        } catch (_: Exception) {
            false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("folk_now_playing_page")
    ) {
        // Dark emerald header + artwork hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary)),
                    shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
                )
                .padding(top = topInset + 8.dp, bottom = 22.dp, start = 12.dp, end = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    EnglishText(
                        text = "Now Playing • Lyrics",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(2.dp, GoldAccent),
                    shadowElevation = 10.dp,
                    modifier = Modifier.size(188.dp)
                ) {
                    if (hasValid) {
                        Image(
                            painter = painterResource(id = track.artworkDrawable),
                            contentDescription = track.titleEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(AjrakRed, EmeraldDark)))
                        )
                    }
                }

                EnglishText(
                    text = track.titleEn,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                SindhiText(
                    text = track.titleSd,
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                EnglishText(
                    text = "${track.instrumentEn} • ${track.durationLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )

                // Progress bar + Transport controls
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = GoldBright,
                    trackColor = Color.White.copy(alpha = 0.24f),
                    strokeCap = StrokeCap.Round
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous Track", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Surface(
                        onClick = onTogglePlay,
                        shape = CircleShape,
                        color = GoldBright,
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = EmeraldDark,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next Track", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = bottomInset + 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Famous Sindhi Lines & English Meaning Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        EnglishText(
                            text = "FAMOUS LYRICS & MEANING",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldDeep,
                            fontWeight = FontWeight.ExtraBold
                        )
                        SindhiText(
                            text = track.lyricsSd,
                            style = MaterialTheme.typography.titleMedium.copy(lineHeight = 32.sp, fontSize = 18.sp),
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HorizontalDivider(color = CreamOutline)
                        EnglishText(
                            text = track.lyricsMeaningEn,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Story & Historical Background
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, CreamOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EnglishText(
                            text = "Background & Tradition",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        SindhiText(
                            text = track.backgroundSd,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HorizontalDivider(color = CreamOutline.copy(alpha = 0.7f))
                        EnglishText(
                            text = track.backgroundEn,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                DeveloperSignatureFooter(modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
