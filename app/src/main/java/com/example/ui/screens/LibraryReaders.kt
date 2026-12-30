package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.NovelItem
import com.example.data.StoryItem
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CharcoalMuted
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright

@Composable
fun NovelReaderScreen(
    novel: NovelItem,
    uiLanguage: AppLanguage,
    initialChapterIndex: Int,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onChapterChanged: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val safeChapters = novel.chapters.ifEmpty {
        listOf(com.example.data.NovelChapter("Chapter 1", novel.summary))
    }
    var chapterIndex by remember(novel.id) {
        mutableIntStateOf(initialChapterIndex.coerceIn(0, safeChapters.lastIndex))
    }
    var fontSizeSp by remember { mutableFloatStateOf(18f) }
    var nightMode by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(chapterIndex) {
        onChapterChanged(chapterIndex)
        scrollState.scrollTo(0)
    }

    val bg = if (nightMode) Color(0xFF0E1D17) else CreamBackground
    val cardBg = if (nightMode) Color(0xFF152A22) else CreamCard
    val textColor = if (nightMode) Color(0xFFF3ECE0) else CharcoalText
    val mutedColor = if (nightMode) Color(0xFFACC2B8) else CharcoalMuted
    val barBg = if (nightMode) Color(0xFF091410) else EmeraldDark
    val borderColor = if (nightMode) Color(0xFF28473B) else CreamOutline
    val chapter = safeChapters[chapterIndex]
    val contentDir = if (novel.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val isSd = uiLanguage == AppLanguage.SINDHI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .testTag("novel_reader_screen")
    ) {
        // Top distraction-free bar
        Surface(
            color = barBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("novel_reader_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = novel.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isSd) {
                                "${novel.author} • باب ${chapterIndex + 1} / ${safeChapters.size}"
                            } else {
                                "${novel.author} • Chapter ${chapterIndex + 1} of ${safeChapters.size}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(14f) },
                        modifier = Modifier.testTag("novel_font_minus")
                    ) {
                        Text("A-", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    IconButton(
                        onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtLeast(14f).coerceAtMost(28f) },
                        modifier = Modifier.testTag("novel_font_plus")
                    ) {
                        Text("A+", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    IconButton(
                        onClick = { nightMode = !nightMode },
                        modifier = Modifier.testTag("novel_night_toggle")
                    ) {
                        Icon(
                            imageVector = if (nightMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (nightMode) "Day Mode" else "Night Mode",
                            tint = if (nightMode) GoldBright else Color.White
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("novel_bookmark_toggle")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove Bookmark" else "Bookmark Novel",
                            tint = if (isBookmarked) GoldBright else Color.White
                        )
                    }
                }

                // Chapter selector pills
                if (safeChapters.size > 1) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(safeChapters) { idx, _ ->
                            val selected = idx == chapterIndex
                            FilterChip(
                                selected = selected,
                                onClick = { chapterIndex = idx },
                                label = {
                                    Text(
                                        text = if (isSd) "باب ${idx + 1}" else "Ch ${idx + 1}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent,
                                    selectedLabelColor = EmeraldDark,
                                    containerColor = Color.White.copy(alpha = 0.12f),
                                    labelColor = Color.White
                                ),
                                border = null,
                                modifier = Modifier.testTag("novel_chapter_chip_$idx")
                            )
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { (chapterIndex + 1).toFloat() / safeChapters.size.coerceAtLeast(1) },
                    color = GoldBright,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }
        }

        // Scrollable reading area with content-level RTL/LTR
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides contentDir) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 32.sp
                            ),
                            color = if (nightMode) GoldBright else EmeraldDark
                        )
                        HorizontalDivider(color = borderColor)
                        Text(
                            text = chapter.content,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.72f).sp
                            ),
                            color = textColor
                        )
                    }
                }
            }

            // Progress saved hint
            Text(
                text = if (isSd) {
                    "توهان جو پڙهڻ جو مقام پاڻمرادو محفوظ ٿي ويو آهي."
                } else {
                    "Reading position saved automatically for Resume Reading."
                },
                style = MaterialTheme.typography.labelSmall,
                color = mutedColor,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Bottom Prev / Next Chapter Bar
        Surface(
            color = cardBg,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (chapterIndex > 0) chapterIndex-- },
                    enabled = chapterIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("novel_prev_chapter")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSd) "اڳيون باب" else "Previous", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        if (chapterIndex < safeChapters.lastIndex) chapterIndex++ else onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("novel_next_chapter")
                ) {
                    Text(
                        if (chapterIndex < safeChapters.lastIndex) {
                            if (isSd) "اڳلو باب" else "Next Chapter"
                        } else {
                            if (isSd) "ختم ڪريو" else "Finish"
                        },
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun StoryReaderScreen(
    story: StoryItem,
    uiLanguage: AppLanguage,
    initialPageIndex: Int = 0,
    isLiked: Boolean,
    isBookmarked: Boolean,
    onToggleLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPageChanged: (Int) -> Unit = {},
    onShare: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val pages = remember(story.id, story.pages, story.content) {
        story.resolvedPages().ifEmpty {
            listOf(com.example.data.NovelChapter(title = story.title, content = story.content))
        }
    }
    var pageIndex by remember(story.id) {
        mutableIntStateOf(initialPageIndex.coerceIn(0, pages.lastIndex))
    }
    var fontSizeSp by remember { mutableFloatStateOf(18f) }
    var nightMode by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(pageIndex) {
        onPageChanged(pageIndex)
        scrollState.scrollTo(0)
    }

    val bg = if (nightMode) Color(0xFF0E1D17) else CreamBackground
    val cardBg = if (nightMode) Color(0xFF152A22) else CreamCard
    val textColor = if (nightMode) Color(0xFFF3ECE0) else CharcoalText
    val mutedColor = if (nightMode) Color(0xFFACC2B8) else CharcoalMuted
    val barBg = if (nightMode) Color(0xFF091410) else EmeraldDark
    val borderColor = if (nightMode) Color(0xFF28473B) else CreamOutline
    val contentDir = if (story.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val isSd = uiLanguage == AppLanguage.SINDHI
    val activePage = pages[pageIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .testTag("story_reader_screen")
    ) {
        Surface(color = barBg, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("story_reader_back")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSd) story.category.labelSd else story.category.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isSd) {
                                "${story.author} • صفحو ${pageIndex + 1} / ${pages.size}"
                            } else {
                                "${story.author} • Page ${pageIndex + 1} of ${pages.size}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(14f) }) {
                        Text("A-", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(28f) }) {
                        Text("A+", color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { nightMode = !nightMode }) {
                        Icon(
                            imageVector = if (nightMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (nightMode) "Day Mode" else "Night Mode",
                            tint = if (nightMode) GoldBright else Color.White
                        )
                    }
                }

                if (pages.size > 1) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(pages) { idx, _ ->
                            val selected = idx == pageIndex
                            FilterChip(
                                selected = selected,
                                onClick = { pageIndex = idx },
                                label = {
                                    Text(
                                        text = if (isSd) "صفحو ${idx + 1}" else "Pg ${idx + 1}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent,
                                    selectedLabelColor = EmeraldDark,
                                    containerColor = Color.White.copy(alpha = 0.12f),
                                    labelColor = Color.White
                                ),
                                border = null,
                                modifier = Modifier.testTag("story_page_chip_$idx")
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { (pageIndex + 1).toFloat() / pages.size.coerceAtLeast(1) },
                    color = GoldBright,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides contentDir) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = if (nightMode) GoldBright else EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${story.readTimeMinutes} min read • ${if (isSd) "صفحو ${pageIndex + 1}/${pages.size}" else "Page ${pageIndex + 1}/${pages.size}"}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = mutedColor
                            )
                        }
                        if (pageIndex == 0) {
                            Text(
                                text = story.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 34.sp
                                ),
                                color = if (nightMode) GoldBright else EmeraldDark
                            )
                        }
                        if (activePage.title.isNotBlank() && activePage.title != story.title) {
                            Text(
                                text = activePage.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 28.sp
                                ),
                                color = if (nightMode) GoldBright.copy(alpha = 0.9f) else EmeraldPrimary
                            )
                        }
                        HorizontalDivider(color = borderColor)
                        Text(
                            text = activePage.content,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.75f).sp
                            ),
                            color = textColor
                        )
                    }
                }
            }

            if (pages.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (pageIndex > 0) pageIndex-- },
                        enabled = pageIndex > 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("story_prev_page")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isSd) "پوئتي صفحو" else "Previous Page", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { if (pageIndex < pages.lastIndex) pageIndex++ else onBack() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("story_next_page")
                    ) {
                        Text(
                            if (pageIndex < pages.lastIndex) {
                                if (isSd) "اڳيون صفحو" else "Next Page"
                            } else {
                                if (isSd) "ختم ڪريو" else "Finish"
                            },
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = if (isSd) {
                        "توهان جو پڙهڻ جو صفحو پاڻمرادو محفوظ ٿي ويو آهي."
                    } else {
                        "Reading page saved automatically for Resume Reading."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = mutedColor,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        Surface(
            color = cardBg,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onToggleLike() }
                        .padding(horizontal = 16.dp)
                        .testTag("story_like_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Like story",
                            tint = if (isLiked) AjrakRed else mutedColor
                        )
                        Text(
                            text = if (isLiked) (if (isSd) "پسند ڪيل" else "Liked") else (if (isSd) "پسند" else "Like"),
                            color = if (isLiked) AjrakRed else textColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onToggleBookmark() }
                        .padding(horizontal = 16.dp)
                        .testTag("story_save_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save story",
                            tint = if (isBookmarked) EmeraldPrimary else mutedColor
                        )
                        Text(
                            text = if (isBookmarked) (if (isSd) "محفوظ" else "Saved") else (if (isSd) "محفوظ ڪريو" else "Save"),
                            color = if (isBookmarked) EmeraldPrimary else textColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onShare() }
                        .padding(horizontal = 16.dp)
                        .testTag("story_share_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share story",
                            tint = EmeraldPrimary
                        )
                        Text(
                            text = if (isSd) "شيئر" else "Share",
                            color = textColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
