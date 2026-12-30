package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.QuranCatalog
import com.example.quran.PktTimeWindowHelper
import com.example.quran.QuranBroadcastState
import com.example.quran.QuranPlayerState
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.LtrText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun QuranLiveBroadcastBannerCard(
    language: AppLanguage,
    broadcastState: QuranBroadcastState,
    playerState: QuranPlayerState,
    onListenLive: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val isLiveWindow = remember(broadcastState, nowMs) {
        PktTimeWindowHelper.isInBroadcastWindow(broadcastState, nowMs)
    }
    val activeSurahMeta = remember(broadcastState.currentSurah) {
        QuranCatalog.allSurahs.firstOrNull { it.number == broadcastState.currentSurah }
            ?: QuranCatalog.allSurahs.first()
    }
    val countdownLabel = remember(broadcastState, nowMs, isLiveWindow) {
        if (!broadcastState.isActive) {
            "Paused by Admin"
        } else if (isLiveWindow) {
            val left = PktTimeWindowHelper.remainingUntilEndMillis(broadcastState, nowMs)
            "Ends in ${PktTimeWindowHelper.formatCountdown(left)}"
        } else {
            val nextStart = PktTimeWindowHelper.nextOccurrenceMillisPkt(broadcastState.startTime, nowMs)
            "Starts in ${PktTimeWindowHelper.formatCountdown((nextStart - nowMs).coerceAtLeast(0L))}"
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    val isCurrentlyLivePlaying = playerState.isLiveMode && playerState.isPlaying

    Surface(
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        border = BorderStroke(1.4.dp, GoldAccent),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onListenLive)
            .testTag("live_quran_banner_card")
    ) {
        Column(
            modifier = Modifier.background(
                Brush.linearGradient(
                    listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)
                )
            )
        ) {
            AjrakAccentStrip(height = 3.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Status pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isLiveWindow) AjrakRed else Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(
                            0.8.dp,
                            if (isLiveWindow) Color.White.copy(alpha = 0.55f) else GoldBright.copy(alpha = 0.6f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .alpha(if (isLiveWindow) pulseAlpha else 1f)
                                    .clip(CircleShape)
                                    .background(if (isLiveWindow) Color.White else GoldBright)
                            )
                            Text(
                                text = when {
                                    isLiveWindow -> if (language == AppLanguage.SINDHI) "لائيو هاڻي جاري" else "LIVE NOW"
                                    !broadcastState.isActive -> if (language == AppLanguage.SINDHI) "بند آهي" else "OFF AIR"
                                    else -> if (language == AppLanguage.SINDHI) "روزانو نشريات" else "DAILY BROADCAST"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                )
                            )
                        }
                    }

                    LtrText(
                        text = PktTimeWindowHelper.windowLabel12h(broadcastState),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = GoldBright.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f)),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isCurrentlyLivePlaying) Icons.Rounded.GraphicEq else Icons.Rounded.Radio,
                                contentDescription = "Live Quran Broadcast",
                                tint = GoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) {
                                "لائيو قرآن براڊڪاسٽ (تلاوت + ترجمو)"
                            } else {
                                "Live Quran Broadcast"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LtrText(
                            text = "Surah ${activeSurahMeta.number}. ${activeSurahMeta.englishName} (${activeSurahMeta.arabicName}) • Ayah ${broadcastState.currentAyah}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LtrText(
                            text = "${broadcastState.translation.labelEn} translation • $countdownLabel",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright.copy(alpha = 0.95f)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onListenLive,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = EmeraldDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("live_quran_listen_button")
                    ) {
                        Icon(
                            imageVector = if (isCurrentlyLivePlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isCurrentlyLivePlaying -> if (language == AppLanguage.SINDHI) "ٻڌڻ جاري آهي" else "Playing Live"
                                isLiveWindow -> if (language == AppLanguage.SINDHI) "هاڻي لائيو ٻڌو" else "Join Live Stream"
                                else -> if (language == AppLanguage.SINDHI) "قرآن کوليو ۽ ٻڌو" else "Open Quran & Listen"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuranAudioPlayerBar(
    playerState: QuranPlayerState,
    language: AppLanguage,
    onTogglePlayPause: () -> Unit,
    onPrevSurah: () -> Unit,
    onNextSurah: () -> Unit,
    onSeek: (Long) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
        color = EmeraldDark,
        modifier = modifier
            .fillMaxWidth()
            .testTag("quran_audio_player_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AjrakAccentStrip(height = 2.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (playerState.isLiveMode) Icons.Rounded.Radio else Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LtrText(
                                text = "${playerState.surahNumber}. ${playerState.surahNameEn}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (playerState.isLiveMode) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = AjrakRed
                                ) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        LtrText(
                            text = when {
                                playerState.isBuffering -> if (playerState.phase == com.example.quran.QuranPlaybackPhase.TRANSLATION_AUDIO) {
                                    "Buffering ${playerState.translationLang.labelEn} translation audio…"
                                } else {
                                    "Buffering Arabic Tilawat…"
                                }
                                !playerState.errorMessage.isNullOrBlank() -> playerState.errorMessage
                                else -> "Ayah ${playerState.ayahNumber}/${playerState.totalAyahsInSurah} • ${playerState.phase.labelEn} • ${playerState.translationLang.labelEn}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (!playerState.errorMessage.isNullOrBlank()) Color(0xFFFCA5A5) else GoldBright.copy(alpha = 0.92f)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier.testTag("quran_player_stop_button")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = if (language == AppLanguage.SINDHI) "بند ڪريو" else "Stop playback",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // Progress bar + timestamps
                val dur = playerState.durationMs.coerceAtLeast(1L)
                val pos = playerState.positionMs.coerceIn(0L, dur)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LtrText(
                        text = formatMs(playerState.positionMs),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.78f))
                    )
                    Slider(
                        value = pos.toFloat() / dur.toFloat(),
                        onValueChange = { frac ->
                            if (playerState.durationMs > 0L) {
                                onSeek((frac * playerState.durationMs).toLong())
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = GoldBright,
                            activeTrackColor = GoldAccent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(24.dp)
                    )
                    LtrText(
                        text = formatMs(playerState.durationMs),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.78f))
                    )
                }

                // Transport controls (all >= 48.dp touch target)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPrevSurah,
                        modifier = Modifier.testTag("quran_player_prev_surah")
                    ) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous Surah",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Surface(
                        onClick = onTogglePlayPause,
                        shape = CircleShape,
                        color = GoldAccent,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_player_play_pause")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (playerState.isBuffering) {
                                CircularProgressIndicator(
                                    color = EmeraldDark,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playerState.isPlaying) "Pause Tilawat" else "Play Tilawat",
                                    tint = EmeraldDark,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onNextSurah,
                        modifier = Modifier.testTag("quran_player_next_surah")
                    ) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            contentDescription = "Next Surah",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", min, sec)
}
