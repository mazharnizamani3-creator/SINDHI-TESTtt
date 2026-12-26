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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CultureDetailCatalog
import com.example.data.OtaqStoryItem
import com.example.ui.components.DeveloperSignatureFooter
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.RoyalEmerald

/**
 * Full-screen Otaq Stories reader with atmospheric Sindhi storytelling,
 * narrator/region badges, Warm Gold moral card, Prev/Next navigation,
 * and a crash-safe optional ambient folk audio pill (res/raw/otaq_folk).
 */
@Composable
fun OtaqStoriesScreen(
    onBack: () -> Unit
) {
    val stories = CultureDetailCatalog.otaqStories
    var activeIndex by remember { mutableStateOf<Int?>(null) }

    val context = LocalContext.current
    var isAmbientPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    val rawId = remember(context) {
        try {
            context.resources.getIdentifier("otaq_folk", "raw", context.packageName)
        } catch (_: Exception) {
            0
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.stop()
            } catch (_: Exception) {
            }
            try {
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
        }
    }

    val toggleAmbient: () -> Unit = {
        if (rawId == 0) {
            Toast.makeText(context, "Audio coming soon", Toast.LENGTH_SHORT).show()
        } else {
            try {
                if (isAmbientPlaying) {
                    mediaPlayer?.pause()
                    isAmbientPlaying = false
                } else {
                    val mp = mediaPlayer ?: MediaPlayer.create(context, rawId)?.apply {
                        isLooping = true
                    }
                    if (mp != null) {
                        mediaPlayer = mp
                        mp.start()
                        isAmbientPlaying = true
                    } else {
                        Toast.makeText(context, "Audio coming soon", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {
                isAmbientPlaying = false
                Toast.makeText(context, "Audio coming soon", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val currentIdx = activeIndex
    if (currentIdx != null && currentIdx in stories.indices) {
        OtaqStoryReaderPage(
            story = stories[currentIdx],
            isAmbientPlaying = isAmbientPlaying,
            hasAmbientAudio = rawId != 0,
            onToggleAmbient = toggleAmbient,
            hasPrevious = currentIdx > 0,
            hasNext = currentIdx < stories.lastIndex,
            onPrevious = { activeIndex = (currentIdx - 1).coerceAtLeast(0) },
            onNext = { activeIndex = (currentIdx + 1).coerceAtMost(stories.lastIndex) },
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
            .testTag("otaq_stories_screen")
    ) {
        // Curved Emerald Header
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
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EnglishText(
                        text = "Otaq Stories",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = "اوطاق جون ڪچهريون ۽ قصا",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                AmbientAudioPill(
                    isPlaying = isAmbientPlaying,
                    hasAudio = rawId != 0,
                    onClick = toggleAmbient
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = bottomInset + 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(stories, key = { _, s -> s.id }) { idx, story ->
                OtaqStoryListCard(
                    story = story,
                    onClick = { activeIndex = idx }
                )
            }
            item {
                DeveloperSignatureFooter(modifier = Modifier.padding(top = 10.dp))
            }
        }
    }
}

@Composable
private fun OtaqStoryListCard(
    story: OtaqStoryItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val hasValid = remember(context, story.bannerDrawable) {
        try {
            ContextCompat.getDrawable(context, story.bannerDrawable) != null
        } catch (_: Exception) {
            false
        }
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("otaq_story_card_${story.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                if (hasValid) {
                    Image(
                        painter = painterResource(id = story.bannerDrawable),
                        contentDescription = story.titleEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary)))
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, EmeraldDark.copy(alpha = 0.85f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldBright,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(13.dp))
                        EnglishText(
                            text = "${story.readingMinutes} min read",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    EnglishText(
                        text = story.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = story.titleSd,
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    EnglishText(
                        text = story.narratorEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    EnglishText(
                        text = story.regionEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
                        EnglishText(
                            text = "Read",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OtaqStoryReaderPage(
    story: OtaqStoryItem,
    isAmbientPlaying: Boolean,
    hasAmbientAudio: Boolean,
    onToggleAmbient: () -> Unit,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var langFilter by remember { mutableIntStateOf(0) } // 0=All, 1=Sindhi, 2=English
    val showSindhi = langFilter == 0 || langFilter == 1
    val showEnglish = langFilter == 0 || langFilter == 2

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("otaq_story_reader_page")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary)),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .padding(top = topInset + 8.dp, bottom = 14.dp, start = 8.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    EnglishText(
                        text = story.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    SindhiText(
                        text = story.titleSd,
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AmbientAudioPill(
                    isPlaying = isAmbientPlaying,
                    hasAudio = hasAmbientAudio,
                    onClick = onToggleAmbient
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = bottomInset + 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Narrator & Region Info Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldPrimary.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                            EnglishText(story.narratorEn, style = MaterialTheme.typography.labelSmall, color = EmeraldDark, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldAccent.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(14.dp))
                            EnglishText(story.regionEn, style = MaterialTheme.typography.labelSmall, color = EmeraldDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                CultureLanguageToggle(selected = langFilter, onSelect = { langFilter = it })
            }

            // Story Body Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, CreamOutline),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (showSindhi) {
                            story.paragraphsSd.forEach { para ->
                                SindhiText(
                                    text = para,
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 30.sp, fontSize = 17.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        if (showSindhi && showEnglish) {
                            HorizontalDivider(color = GoldAccent.copy(alpha = 0.4f))
                        }
                        if (showEnglish) {
                            story.paragraphsEn.forEach { para ->
                                EnglishText(
                                    text = para,
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 25.sp, fontSize = 15.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Warm Gold Moral / Lesson Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoldAccent.copy(alpha = 0.20f),
                    border = BorderStroke(1.4.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(19.dp))
                            EnglishText(
                                text = "Moral / Lesson",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            SindhiText(
                                text = "سبق",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (showSindhi) {
                            SindhiText(
                                text = story.moralSd,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 25.sp),
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (showEnglish) {
                            EnglishText(
                                text = story.moralEn,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Prev / Next Story Navigation
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { if (hasPrevious) onPrevious() },
                        enabled = hasPrevious,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (hasPrevious) EmeraldPrimary.copy(alpha = 0.4f) else CreamOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous", tint = if (hasPrevious) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            EnglishText("Previous Story", color = if (hasPrevious) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = { if (hasNext) onNext() },
                        enabled = hasNext,
                        shape = RoundedCornerShape(16.dp),
                        color = if (hasNext) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, if (hasNext) GoldAccent else CreamOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            EnglishText("Next Story", color = if (hasNext) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next", tint = if (hasNext) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            item {
                DeveloperSignatureFooter(modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun AmbientAudioPill(
    isPlaying: Boolean,
    hasAudio: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (isPlaying) GoldBright else Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.8f)),
        modifier = Modifier
            .height(40.dp)
            .testTag("otaq_ambient_audio_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else if (hasAudio) Icons.Rounded.PlayArrow else Icons.Rounded.GraphicEq,
                contentDescription = "Ambient Folk Audio",
                tint = if (isPlaying) EmeraldDark else GoldBright,
                modifier = Modifier.size(17.dp)
            )
            EnglishText(
                text = if (isPlaying) "Pause" else "Folk",
                style = MaterialTheme.typography.labelSmall,
                color = if (isPlaying) EmeraldDark else Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
