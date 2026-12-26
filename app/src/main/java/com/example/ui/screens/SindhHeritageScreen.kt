package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.core.content.ContextCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.HeritageCatalog
import com.example.data.HeritageItemDoc
import com.example.data.HeritageSection
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep

@Composable
fun SindhHeritageScreen(
    language: AppLanguage,
    items: List<HeritageItemDoc> = HeritageCatalog.defaultItems,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val activeItems = remember(items) {
        if (items.isEmpty()) HeritageCatalog.defaultItems else items.filter { it.active }
    }
    val risaloItems = remember(activeItems) {
        activeItems.filter { it.section.equals(HeritageSection.RISALO, ignoreCase = true) }
    }
    val artisanItems = remember(activeItems) {
        activeItems.filter { it.section.equals(HeritageSection.ARTISAN, ignoreCase = true) }
    }
    val traditionItems = remember(activeItems) {
        activeItems.filter { it.section.equals(HeritageSection.TRADITION, ignoreCase = true) }
    }

    var selectedPhoto by remember { mutableStateOf<HeritageItemDoc?>(null) }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("sindh_heritage_screen")
    ) {
        // Curved Emerald Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary)),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .padding(top = topInset + 8.dp, bottom = 14.dp, start = 8.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("heritage_back_button")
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
                        text = "Sindh Heritage",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    SindhiText(
                        text = "سنڌي ورثو ۽ ثقافت",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = AjrakRed,
                    border = BorderStroke(1.2.dp, GoldBright),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp, bottom = bottomInset + 116.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Real Mohenjo-daro Hero Banner
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MohenjoHeroBanner()
                }
            }

            // Real Historical Places Showcase Card (Makli Tombs)
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    HistoricalPlacesBanner(
                        onClick = {
                            selectedPhoto = HeritageItemDoc(
                                id = "makli_necropolis",
                                section = HeritageSection.TRADITION,
                                titleEn = "Makli Historical Tombs",
                                titleSd = "مڪلي جا تاريخي مقبرا",
                                subtitleEn = "UNESCO World Heritage Site • Thatta",
                                subtitleSd = "ٺٽي جو عالمي ثقافتي ورثو",
                                meaningEn = "One of the largest historic funerary sites in the world, showcasing masterfully carved sandstone domes, arches, and blue tilework from the Samma, Arghun, and Mughal eras.",
                                meaningSd = "ٺٽي ۾ واقع مڪلي دنيا جي وڏن تاريخي قبرستانن مان هڪ آهي، جتي سمن، ارغونن ۽ مغلن جي دور جي نفيس سنگتراشي ۽ گنبذ محفوظ آهن.",
                                imageUrl = ""
                            )
                        }
                    )
                }
            }

            // 1. SHAH JO RISALO — Horizontal swipeable editorial quote cards with real green gold frame
            if (risaloItems.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HeritageSectionHeader(
                            titleEn = "Shah Jo Risalo",
                            titleSd = "شاهه جو رسالو",
                            accent = GoldDeep,
                            badgeEn = "${risaloItems.size} Surs"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(risaloItems, key = { it.id }) { item ->
                                RisaloQuoteCard(item = item)
                            }
                        }
                    }
                }
            }

            // 2. RILLI & WOMEN ARTISANS — 2-column photo grid with real uploaded photos
            if (artisanItems.isNotEmpty()) {
                item {
                    HeritageSectionHeader(
                        titleEn = "Rilli & Women Artisans",
                        titleSd = "رلي ۽ سنڌي دستڪاري",
                        accent = AjrakRed,
                        badgeEn = "Gallery"
                    )
                }

                val rows = artisanItems.chunked(2)
                items(rows.size) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { item ->
                            ArtisanPhotoTile(
                                item = item,
                                isWide = pair.size == 1,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (pair.size == 1) 186.dp else 196.dp),
                                onClick = { selectedPhoto = item }
                            )
                        }
                    }
                }
            }

            // 3. OLD SINDHI TRADITIONS — Horizontal story-style photo carousel
            if (traditionItems.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HeritageSectionHeader(
                            titleEn = "Old Sindhi Traditions",
                            titleSd = "قديم سنڌي روايتون",
                            accent = EmeraldPrimary,
                            badgeEn = "Stories"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(traditionItems, key = { it.id }) { item ->
                                TraditionStoryCard(
                                    item = item,
                                    onClick = { selectedPhoto = item }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedPhoto?.let { item ->
        HeritageLightboxDialog(
            item = item,
            onDismiss = { selectedPhoto = null }
        )
    }
}

@DrawableRes
private fun resolveHeritageDrawable(item: HeritageItemDoc): Int {
    val key = item.id.lowercase()
    return when {
        key.contains("risalo") -> R.drawable.shah_jo_risalo_bg
        key.contains("mohenjo") -> R.drawable.mohenjodaro_hero
        key.contains("makli") || key.contains("historical") || key.contains("otaq") -> R.drawable.historical_places
        key.contains("ajrak") || key.contains("mehmani") -> R.drawable.ajrak_pattern
        key.contains("rilli") || key.contains("wedding") -> R.drawable.rilli_craft
        key.contains("rural_women") || key.contains("women") || key.contains("embroidery") -> R.drawable.women_artisans
        key.contains("folk") || key.contains("music") || key.contains("khes") || key.contains("culture") -> R.drawable.sindhi_culture
        else -> R.drawable.sindhi_culture
    }
}

@Composable
private fun SafeHeritageDrawableImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isValidDrawable = remember(context, drawableRes) {
        try {
            ContextCompat.getDrawable(context, drawableRes) != null
        } catch (_: Exception) {
            false
        }
    }
    if (isValidDrawable) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary, GoldDeep))
            )
        )
    }
}

@Composable
private fun HeritagePhoto(
    item: HeritageItemDoc,
    modifier: Modifier = Modifier
) {
    val drawableRes = remember(item.id) { resolveHeritageDrawable(item) }
    Box(modifier = modifier) {
        SafeHeritageDrawableImage(
            drawableRes = drawableRes,
            contentDescription = item.titleEn,
            modifier = Modifier.fillMaxSize()
        )
        if (item.imageUrl.isNotBlank()) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MohenjoHeroBanner() {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.78f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SafeHeritageDrawableImage(
                drawableRes = R.drawable.mohenjodaro_hero,
                contentDescription = "Mohenjo-daro Ancient Civilization",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.20f),
                                Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldBright.copy(alpha = 0.94f)
                ) {
                    EnglishText(
                        text = "INDUS CIVILIZATION • 2500 BCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldDark,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                EnglishText(
                    text = "Mohenjo-daro",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                SindhiText(
                    text = "موئن جو دڙو — سنڌو تهذيب جي شاندار سڃاڻپ",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFDE68A),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HistoricalPlacesBanner(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.62f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("historical_places_banner")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SafeHeritageDrawableImage(
                drawableRes = R.drawable.historical_places,
                contentDescription = "Makli Historical Tombs",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    EnglishText(
                        text = "Historical Places • Makli Tombs",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = "مڪلي جا تاريخي مقبرا — ٺٽو، سنڌ",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.48f),
                    border = BorderStroke(0.8.dp, GoldBright.copy(alpha = 0.8f))
                ) {
                    EnglishText(
                        text = "Explore",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeritageSectionHeader(
    titleEn: String,
    titleSd: String,
    accent: Color,
    badgeEn: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            EnglishText(
                text = titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            SindhiText(
                text = titleSd,
                style = MaterialTheme.typography.bodySmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = accent.copy(alpha = 0.14f),
            border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f))
        ) {
            EnglishText(
                text = badgeEn,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun RisaloQuoteCard(item: HeritageItemDoc) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.3.dp, GoldAccent.copy(alpha = 0.82f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .width(312.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { expanded = !expanded }
            .testTag("risalo_card_${item.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Real emerald-and-gold Shah Jo Risalo frame image background
            SafeHeritageDrawableImage(
                drawableRes = R.drawable.shah_jo_risalo_bg,
                contentDescription = item.titleEn,
                modifier = Modifier.matchParentSize()
            )
            if (item.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0xFF042218).copy(alpha = 0.48f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldBright.copy(alpha = 0.24f),
                        border = BorderStroke(0.9.dp, GoldBright.copy(alpha = 0.78f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                            EnglishText(
                                text = item.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    if (item.titleSd.isNotBlank()) {
                        SindhiText(
                            text = item.titleSd,
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Short 1–2 lines of Sindhi calligraphy poetry (strict RTL)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.34f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    SindhiText(
                        text = item.poetrySd.ifBlank { item.meaningSd },
                        style = MaterialTheme.typography.titleMedium.copy(
                            lineHeight = 32.sp,
                            fontSize = 18.sp
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Tap for Meaning toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.32f),
                    border = BorderStroke(0.8.dp, GoldBright.copy(alpha = 0.58f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EnglishText(
                            text = if (expanded) "Hide Meaning" else "Tap for Meaning",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle Meaning",
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (item.meaningSd.isNotBlank()) {
                            SindhiText(
                                text = item.meaningSd,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 22.sp),
                                color = Color(0xFFFDE68A),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (item.meaningEn.isNotBlank()) {
                            EnglishText(
                                text = item.meaningEn,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = Color.White.copy(alpha = 0.96f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtisanPhotoTile(
    item: HeritageItemDoc,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("artisan_tile_${item.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HeritagePhoto(item = item, modifier = Modifier.fillMaxSize())

            // Minimal glassmorphic bottom overlay title
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.42f),
                                Color.Black.copy(alpha = 0.80f)
                            )
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = if (isWide) 12.dp else 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.40f),
                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.34f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        SindhiText(
                            text = item.titleSd,
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        EnglishText(
                            text = item.titleEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TraditionStoryCard(
    item: HeritageItemDoc,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.68f)),
        shadowElevation = 5.dp,
        modifier = Modifier
            .width(176.dp)
            .height(242.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("tradition_story_${item.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HeritagePhoto(item = item, modifier = Modifier.fillMaxSize())

            // Story-style top gold indicator bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.46f), Color.Transparent)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(GoldBright.copy(alpha = 0.94f))
                )
                Box(
                    modifier = Modifier
                        .weight(0.55f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.42f))
                )
            }

            // Bottom glassmorphic story caption
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.84f))
                        )
                    )
                    .padding(11.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SindhiText(
                        text = item.titleSd,
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    EnglishText(
                        text = item.titleEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.subtitleEn.isNotBlank()) {
                        EnglishText(
                            text = item.subtitleEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeritageLightboxDialog(
    item: HeritageItemDoc,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.78f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    HeritagePhoto(item = item, modifier = Modifier.fillMaxSize())
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.54f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EnglishText(
                        text = item.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldPrimary
                    )
                    SindhiText(
                        text = item.titleSd,
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldDeep,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    if (item.meaningSd.isNotBlank()) {
                        SindhiText(
                            text = item.meaningSd,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (item.meaningEn.isNotBlank()) {
                        EnglishText(
                            text = item.meaningEn,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.height(48.dp)
                        ) {
                            EnglishText(
                                text = "Close",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
