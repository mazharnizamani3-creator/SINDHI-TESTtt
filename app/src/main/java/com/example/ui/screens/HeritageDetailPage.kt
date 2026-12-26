package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.CultureDetailCatalog
import com.example.data.HeritageItemDoc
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

/**
 * Full-screen editorial reader for any Sindh Heritage item.
 * Replaces cramped popup dialogs with an immersive scrollable page,
 * strict LTR/RTL bilingual toggle (All / سنڌي / English), and Prev/Next traversal.
 */
@Composable
fun HeritageDetailPage(
    item: HeritageItemDoc,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val detail = remember(item.id) { CultureDetailCatalog.findHeritageDetail(item) }
    var langFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Sindhi, 2 = English
    val showSindhi = langFilter == 0 || langFilter == 1
    val showEnglish = langFilter == 0 || langFilter == 2

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val context = LocalContext.current
    val hasValidFallback = remember(context, detail.fallbackDrawable) {
        try {
            ContextCompat.getDrawable(context, detail.fallbackDrawable) != null
        } catch (_: Exception) {
            false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("heritage_detail_page")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomInset + 32.dp)
        ) {
            // Full-bleed Hero Header with Dark-Emerald Scrim
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) {
                    if (hasValidFallback) {
                        Image(
                            painter = painterResource(id = detail.fallbackDrawable),
                            contentDescription = item.titleEn.ifBlank { detail.titleEn },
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
                    if (item.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.titleEn.ifBlank { detail.titleEn },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // Dark emerald gradient scrim for crisp legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        EmeraldDark.copy(alpha = 0.65f),
                                        Color.Transparent,
                                        EmeraldDark.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )

                    // Floating Back Button
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(top = topInset + 8.dp, start = 10.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.42f))
                            .testTag("heritage_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    // Bottom Hero Titles
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldBright.copy(alpha = 0.94f)
                        ) {
                            EnglishText(
                                text = detail.categoryEn.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = EmeraldDark,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (showEnglish) {
                            EnglishText(
                                text = item.titleEn.ifBlank { detail.titleEn },
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (showSindhi) {
                            SindhiText(
                                text = item.titleSd.ifBlank { detail.titleSd },
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Quick Info Pills: Location • Era • Category
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeritageInfoPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.LocationOn,
                        label = "Location",
                        value = if (langFilter == 1) detail.locationSd else detail.locationEn,
                        isSindhi = langFilter == 1,
                        accent = EmeraldPrimary
                    )
                    HeritageInfoPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Schedule,
                        label = "Era",
                        value = if (langFilter == 1) detail.eraSd else detail.eraEn,
                        isSindhi = langFilter == 1,
                        accent = GoldDeep
                    )
                    HeritageInfoPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Category,
                        label = "Heritage",
                        value = if (langFilter == 1) detail.categorySd else detail.categoryEn,
                        isSindhi = langFilter == 1,
                        accent = AjrakRed
                    )
                }
            }

            // All / سنڌي / English Toggle
            item {
                CultureLanguageToggle(
                    selected = langFilter,
                    onSelect = { langFilter = it },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Poetry quote card when item is Shah Jo Risalo
            if (item.poetrySd.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldDark,
                        border = BorderStroke(1.3.dp, GoldAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            EnglishText(
                                text = "SHAH ABDUL LATIF BHITTAI (RA)",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold
                            )
                            SindhiText(
                                text = item.poetrySd,
                                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 32.sp, fontSize = 19.sp),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // Long-form sections
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EditorialSectionCard(
                        icon = Icons.Rounded.AutoAwesome,
                        titleEn = "Overview",
                        titleSd = "تعارف",
                        bodyEn = if (item.meaningEn.length > 140) item.meaningEn else detail.overviewEn,
                        bodySd = if (item.meaningSd.length > 120) item.meaningSd else detail.overviewSd,
                        showEnglish = showEnglish,
                        showSindhi = showSindhi,
                        accent = EmeraldPrimary
                    )
                    EditorialSectionCard(
                        icon = Icons.Rounded.HistoryEdu,
                        titleEn = "History & Origin",
                        titleSd = "تاريخ ۽ پسمنظر",
                        bodyEn = detail.historyEn,
                        bodySd = detail.historySd,
                        showEnglish = showEnglish,
                        showSindhi = showSindhi,
                        accent = GoldDeep
                    )
                    EditorialSectionCard(
                        icon = Icons.Rounded.Category,
                        titleEn = "Craftsmanship & Architecture",
                        titleSd = "فن، اڏاوت ۽ مهارت",
                        bodyEn = detail.craftsmanshipEn,
                        bodySd = detail.craftsmanshipSd,
                        showEnglish = showEnglish,
                        showSindhi = showSindhi,
                        accent = AjrakRed
                    )
                    EditorialSectionCard(
                        icon = Icons.Rounded.LocationOn,
                        titleEn = "Cultural Significance",
                        titleSd = "ثقافتي اهميت",
                        bodyEn = detail.significanceEn,
                        bodySd = detail.significanceSd,
                        showEnglish = showEnglish,
                        showSindhi = showSindhi,
                        accent = EmeraldDark
                    )

                    // Did You Know? card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GoldAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.1.dp, GoldAccent.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = GoldDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                                if (showEnglish) {
                                    EnglishText(
                                        text = "Did You Know?",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                if (showSindhi) {
                                    SindhiText(
                                        text = "ڇا توهان کي خبر آهي؟",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GoldDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (showEnglish) {
                                detail.didYouKnowEn.forEach { fact ->
                                    EnglishText(
                                        text = "• $fact",
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            if (showEnglish && showSindhi) {
                                HorizontalDivider(color = GoldAccent.copy(alpha = 0.35f))
                            }
                            if (showSindhi) {
                                detail.didYouKnowSd.forEach { fact ->
                                    SindhiText(
                                        text = "• $fact",
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 23.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Previous / Next Heritage Traversal Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { if (hasPrevious) onPrevious() },
                            enabled = hasPrevious,
                            shape = RoundedCornerShape(16.dp),
                            color = if (hasPrevious) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (hasPrevious) EmeraldPrimary.copy(alpha = 0.4f) else CreamOutline),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("heritage_prev_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Previous Heritage",
                                    tint = if (hasPrevious) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                EnglishText(
                                    text = "Previous",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasPrevious) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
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
                                .height(50.dp)
                                .testTag("heritage_next_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                EnglishText(
                                    text = "Next Heritage",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasNext) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Next Heritage",
                                    tint = if (hasNext) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    DeveloperSignatureFooter(modifier = Modifier.padding(top = 12.dp))
                }
            }
        }
    }
}

@Composable
fun CultureLanguageToggle(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf("All", "سنڌي", "English")
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(100),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, CreamOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = selected == index
                Surface(
                    shape = RoundedCornerShape(100),
                    color = if (isSelected) EmeraldPrimary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(100))
                        .clickable { onSelect(index) }
                        .testTag("culture_lang_toggle_$index")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (index == 1) {
                            SindhiText(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) GoldBright else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            EnglishText(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeritageInfoPill(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    isSindhi: Boolean,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            EnglishText(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
            if (isSindhi) {
                SindhiText(
                    text = value,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                EnglishText(
                    text = value,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EditorialSectionCard(
    icon: ImageVector,
    titleEn: String,
    titleSd: String,
    bodyEn: String,
    bodySd: String,
    showEnglish: Boolean,
    showSindhi: Boolean,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    if (showEnglish) {
                        EnglishText(
                            text = titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (showSindhi) {
                        SindhiText(
                            text = titleSd,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (showSindhi && bodySd.isNotBlank()) {
                SindhiText(
                    text = bodySd,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 27.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (showSindhi && showEnglish && bodySd.isNotBlank() && bodyEn.isNotBlank()) {
                HorizontalDivider(color = CreamOutline.copy(alpha = 0.7f))
            }
            if (showEnglish && bodyEn.isNotBlank()) {
                EnglishText(
                    text = bodyEn,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
