package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.LibraryUserState
import com.example.data.LitLanguage
import com.example.data.NovelItem
import com.example.data.PoemItem
import com.example.data.PoetryCategory
import com.example.data.StoryCategory
import com.example.data.StoryItem
import com.example.data.VideoCategory
import com.example.data.VideoItem
import com.example.data.isValidHttpUrl
import com.example.ui.AppText
import com.example.ui.components.AdMobNativePlaceholderCard
import com.example.ui.components.AdMobPlaceholderBanner
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.components.OfflineRetryBanner
import com.example.ui.components.rememberIsOnline
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CharcoalMuted
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep

@Composable
fun LibraryWorldScreen(
    language: AppLanguage,
    initialTab: Int = 0,
    novels: List<NovelItem>,
    stories: List<StoryItem>,
    poems: List<PoemItem>,
    videos: List<VideoItem>,
    userState: LibraryUserState,
    scienceNotesCount: Int,
    lecturesCount: Int,
    bookmarkedMcqsCount: Int,
    onOpenNovel: (NovelItem) -> Unit,
    onOpenStory: (StoryItem) -> Unit,
    onToggleNovelBookmark: (String) -> Unit,
    onToggleStoryBookmark: (String) -> Unit,
    onToggleStoryLike: (String) -> Unit,
    onTogglePoemBookmark: (String) -> Unit,
    onCopyPoem: (PoemItem) -> Unit,
    onSharePoemWhatsApp: (PoemItem) -> Unit,
    onOpenScienceNotes: () -> Unit,
    onOpenGrammarNotes: () -> Unit,
    onOpenLectures: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenIslamicWeather: () -> Unit,
    onOpenAiTutor: () -> Unit
) {
    val isSd = language == AppLanguage.SINDHI
    val context = LocalContext.current

    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var showSavedOnly by remember { mutableStateOf(false) }

    var novelLangFilter by remember { mutableStateOf(LitLanguage.SINDHI) }
    var storyCategoryFilter by remember { mutableStateOf<StoryCategory?>(null) }
    var poetryCategoryFilter by remember { mutableStateOf<PoetryCategory?>(null) }
    var videoCategoryFilter by remember { mutableStateOf<VideoCategory?>(null) }
    var activeVideo by remember { mutableStateOf<VideoItem?>(null) }
    val isOnline by rememberIsOnline()

    val mainTabs = remember(isSd) {
        listOf(
            if (isSd) "ناول" else "Novels",
            if (isSd) "ڪهاڻيون" else "Stories",
            if (isSd) "شاعري" else "Poetry",
            if (isSd) "وڊيوز" else "Videos",
            if (isSd) "اسٽڊي نوٽس" else "Study Notes"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("library_world_screen")
    ) {
        EmeraldHeaderBar(
            title = if (isSd) "ادب ۽ لائبريري" else "Literature & Library"
        )

        // Primary Tabs Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(mainTabs.indices.toList()) { idx ->
                val selected = activeTab == idx
                FilterChip(
                    selected = selected,
                    onClick = { activeTab = idx },
                    label = {
                        Text(
                            text = mainTabs[idx],
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = CreamCard,
                        labelColor = CharcoalText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = CreamOutline,
                        selectedBorderColor = EmeraldPrimary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("library_tab_$idx")
                )
            }
            if (activeTab in 0..2) {
                item {
                    FilterChip(
                        selected = showSavedOnly,
                        onClick = { showSavedOnly = !showSavedOnly },
                        leadingIcon = {
                            Icon(
                                imageVector = if (showSavedOnly) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (isSd) "محفوظ" else "Saved",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAccent,
                            selectedLabelColor = EmeraldDark,
                            selectedLeadingIconColor = EmeraldDark,
                            containerColor = CreamCard,
                            labelColor = EmeraldDark
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("library_saved_filter")
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                // === 0: NOVELS ===
                0 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LitLanguage.entries.forEach { lang ->
                                val selected = novelLangFilter == lang
                                Surface(
                                    onClick = { novelLangFilter = lang },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) EmeraldDark else CreamCard,
                                    border = BorderStroke(1.dp, if (selected) GoldBright else CreamOutline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("novels_lang_${lang.code}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isSd) lang.labelSd else lang.labelEn,
                                            color = if (selected) GoldBright else CharcoalText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val filteredNovels = novels.filter {
                        it.language == novelLangFilter &&
                            (!showSavedOnly || it.id in userState.bookmarkedNovelIds)
                    }

                    if (filteredNovels.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                message = if (showSavedOnly) {
                                    if (isSd) "ڪو به ناول محفوظ ناهي." else "No bookmarked novels in this language yet."
                                } else {
                                    if (isSd) "هتي اڃا ڪو ناول موجود ناهي." else "No novels available yet."
                                }
                            )
                        }
                    } else {
                        filteredNovels.forEachIndexed { idx, novel ->
                            item(key = novel.id) {
                                val savedChapter = userState.resumeChapterByNovelId[novel.id]
                                val isBookmarked = novel.id in userState.bookmarkedNovelIds
                                NovelCatalogCard(
                                    novel = novel,
                                    isSd = isSd,
                                    isBookmarked = isBookmarked,
                                    resumeChapterIndex = savedChapter,
                                    onToggleBookmark = { onToggleNovelBookmark(novel.id) },
                                    onOpen = { onOpenNovel(novel) }
                                )
                            }
                            if ((idx + 1) % 3 == 0 && idx < filteredNovels.lastIndex) {
                                item(key = "novel_native_ad_$idx") {
                                    AdMobNativePlaceholderCard()
                                }
                            }
                        }
                        item(key = "novels_banner_ad") {
                            AdMobPlaceholderBanner()
                        }
                    }
                }

                // === 1: STORIES ===
                1 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = storyCategoryFilter == null,
                                    onClick = { storyCategoryFilter = null },
                                    label = { Text(if (isSd) "سڀ" else "All", fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                            items(StoryCategory.entries) { cat ->
                                val selected = storyCategoryFilter == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { storyCategoryFilter = if (selected) null else cat },
                                    label = { Text(if (isSd) cat.labelSd else cat.labelEn, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AjrakRed,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }

                    val filteredStories = stories.filter {
                        (storyCategoryFilter == null || it.category == storyCategoryFilter) &&
                            (!showSavedOnly || it.id in userState.bookmarkedStoryIds || it.id in userState.likedStoryIds)
                    }

                    if (filteredStories.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                message = if (isSd) "ڪا به ڪهاڻي نه ملي." else "No stories found for this filter."
                            )
                        }
                    } else {
                        filteredStories.forEachIndexed { idx, story ->
                            item(key = story.id) {
                                StoryCatalogCard(
                                    story = story,
                                    isSd = isSd,
                                    isLiked = story.id in userState.likedStoryIds,
                                    isBookmarked = story.id in userState.bookmarkedStoryIds,
                                    onToggleLike = { onToggleStoryLike(story.id) },
                                    onToggleBookmark = { onToggleStoryBookmark(story.id) },
                                    onOpen = { onOpenStory(story) }
                                )
                            }
                            if ((idx + 1) % 3 == 0 && idx < filteredStories.lastIndex) {
                                item(key = "story_native_ad_$idx") {
                                    AdMobNativePlaceholderCard()
                                }
                            }
                        }
                        item(key = "stories_banner_ad") {
                            AdMobPlaceholderBanner()
                        }
                    }
                }

                // === 2: POETRY (شاعري) ===
                2 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = poetryCategoryFilter == null,
                                    onClick = { poetryCategoryFilter = null },
                                    label = { Text(if (isSd) "سڀ" else "All", fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                            items(PoetryCategory.entries) { cat ->
                                val selected = poetryCategoryFilter == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { poetryCategoryFilter = if (selected) null else cat },
                                    label = { Text(if (isSd) cat.labelSd else cat.labelEn, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }

                    val filteredPoems = poems.filter {
                        (poetryCategoryFilter == null || it.category == poetryCategoryFilter) &&
                            (!showSavedOnly || it.id in userState.bookmarkedPoemIds)
                    }

                    if (filteredPoems.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                message = if (isSd) "ڪو به شعر نه مليو." else "No poems or quotes found for this filter."
                            )
                        }
                    } else {
                        items(filteredPoems, key = { it.id }) { poem ->
                            PoemCatalogCard(
                                poem = poem,
                                isSd = isSd,
                                isBookmarked = poem.id in userState.bookmarkedPoemIds,
                                onToggleBookmark = { onTogglePoemBookmark(poem.id) },
                                onCopy = { onCopyPoem(poem) },
                                onShareWhatsApp = { onSharePoemWhatsApp(poem) }
                            )
                        }
                    }
                }

                // === 3: VIDEOS ===
                3 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = videoCategoryFilter == null,
                                    onClick = { videoCategoryFilter = null },
                                    label = { Text(if (isSd) "سڀ" else "All", fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                            items(VideoCategory.entries) { cat ->
                                val selected = videoCategoryFilter == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { videoCategoryFilter = if (selected) null else cat },
                                    label = { Text(if (isSd) cat.labelSd else cat.labelEn, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldDark,
                                        selectedLabelColor = GoldBright
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }

                    if (!isOnline) {
                        item(key = "videos_offline_banner") {
                            OfflineRetryBanner(
                                language = language,
                                onRetry = {
                                    Toast.makeText(
                                        context,
                                        if (isOnline) "Connected!" else "Still offline — check internet connection.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    }

                    val filteredVideos = videos.filter {
                        videoCategoryFilter == null || it.category == videoCategoryFilter
                    }

                    if (filteredVideos.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                message = if (isSd) "ڪا به وڊيو نه ملي." else "No videos found for this filter."
                            )
                        }
                    } else {
                        filteredVideos.forEachIndexed { idx, video ->
                            item(key = video.id) {
                                VideoCatalogCard(
                                    video = video,
                                    isSd = isSd,
                                    onWatch = {
                                        val playable = video.effectivePlayableUrl()
                                        if (!isValidHttpUrl(playable)) {
                                            Toast.makeText(context, "Invalid video link.", Toast.LENGTH_SHORT).show()
                                        } else {
                                            activeVideo = video
                                        }
                                    }
                                )
                            }
                            if ((idx + 1) % 3 == 0 && idx < filteredVideos.lastIndex) {
                                item(key = "video_native_ad_$idx") {
                                    AdMobNativePlaceholderCard()
                                }
                            }
                        }
                        item(key = "videos_banner_ad") {
                            AdMobPlaceholderBanner()
                        }
                    }
                }

                // === 4: STUDY NOTES (Preserves all original LibraryHubScreen items) ===
                4 -> {
                    item {
                        StudyResourceRowCard(
                            title = if (isSd) "سنڌي-انگريزي گريمر" else "Sindhi-English Grammar",
                            subtitle = if (isSd) "باب 1 ۽ باب 2 (مڪمل جدولن سان)" else "Ch 1: Language • Ch 2: Noun (Bilingual Tables)",
                            icon = Icons.Rounded.Translate,
                            accent = GoldDeep,
                            onClick = onOpenGrammarNotes,
                            testTag = "library_grammar_notes_card"
                        )
                    }
                    item {
                        StudyResourceRowCard(
                            title = AppText.scienceNotesTitle(language),
                            subtitle = "$scienceNotesCount Chapters • STBB Class 6–10",
                            icon = Icons.Rounded.Science,
                            accent = EmeraldPrimary,
                            onClick = onOpenScienceNotes,
                            testTag = "library_science_notes_card"
                        )
                    }
                    item {
                        StudyResourceRowCard(
                            title = AppText.lecturesTitle(language),
                            subtitle = "${AppText.lecturesSubtitle(language)} • $lecturesCount",
                            icon = Icons.Rounded.PlayCircleOutline,
                            accent = EmeraldMid,
                            onClick = onOpenLectures,
                            testTag = "library_lectures_card"
                        )
                    }
                    item {
                        StudyResourceRowCard(
                            title = AppText.favoriteQuestionsMenu(language),
                            subtitle = "$bookmarkedMcqsCount ${if (isSd) "محفوظ سوال" else "Saved MCQs"}",
                            icon = Icons.Rounded.Bookmark,
                            accent = GoldDeep,
                            onClick = onOpenBookmarks,
                            testTag = "library_bookmarks_card"
                        )
                    }
                    item {
                        StudyResourceRowCard(
                            title = AppText.islamicWeatherTitle(language),
                            subtitle = AppText.islamicWeatherSubtitle(language),
                            icon = Icons.Rounded.Mosque,
                            accent = GoldAccent,
                            onClick = onOpenIslamicWeather,
                            testTag = "library_islamic_weather_card"
                        )
                    }
                    item {
                        StudyResourceRowCard(
                            title = AppText.aiTutorTitle(language),
                            subtitle = AppText.aiTutorSubtitle(language),
                            icon = Icons.Rounded.AutoAwesome,
                            accent = EmeraldPrimary,
                            onClick = onOpenAiTutor,
                            testTag = "library_ai_tutor_card"
                        )
                    }
                }
            }
        }
    }

    ActiveVideoOverlayHost(
        video = activeVideo,
        onDismiss = { activeVideo = null }
    )
}

@Composable
private fun NovelCatalogCard(
    novel: NovelItem,
    isSd: Boolean,
    isBookmarked: Boolean,
    resumeChapterIndex: Int?,
    onToggleBookmark: () -> Unit,
    onOpen: () -> Unit
) {
    val coverColor = Color(novel.coverColorHex)
    val contentDir = if (novel.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("novel_card_${novel.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cover Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(coverColor, coverColor.copy(alpha = 0.78f)))
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = GoldBright)
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides contentDir) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = novel.title,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${novel.author} • ${novel.genre}",
                                    color = GoldBright,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark novel",
                            tint = if (isBookmarked) GoldBright else Color.White
                        )
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides contentDir) {
                Text(
                    text = novel.summary,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = CharcoalMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${novel.chapters.size} ${if (isSd) "باب" else "Chapters"} • ${novel.language.labelEn}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldPrimary
                )
                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    val label = if (resumeChapterIndex != null && resumeChapterIndex > 0) {
                        if (isSd) "باب ${resumeChapterIndex + 1} جاري" else "Resume Ch. ${resumeChapterIndex + 1}"
                    } else {
                        if (isSd) "پڙهو" else "Read Now"
                    }
                    Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun StoryCatalogCard(
    story: StoryItem,
    isSd: Boolean,
    isLiked: Boolean,
    isBookmarked: Boolean,
    onToggleLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpen: () -> Unit
) {
    val contentDir = if (story.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("story_card_${story.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(100),
                    color = AjrakRed.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isSd) story.category.labelSd else story.category.labelEn,
                        color = AjrakRed,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CharcoalMuted, modifier = Modifier.size(14.dp))
                    Text(
                        text = "${story.readTimeMinutes} min read",
                        style = MaterialTheme.typography.labelSmall,
                        color = CharcoalMuted
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides contentDir) {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = EmeraldDark,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = story.content,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = CharcoalMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleLike) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Like story",
                            tint = if (isLiked) AjrakRed else CharcoalMuted
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save story",
                            tint = if (isBookmarked) EmeraldPrimary else CharcoalMuted
                        )
                    }
                }
                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSd) "پڙهو" else "Read", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun PoemCatalogCard(
    poem: PoemItem,
    isSd: Boolean,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    val contentDir = if (poem.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("poem_card_${poem.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isSd) poem.category.labelSd else poem.category.labelEn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldDeep
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save poem",
                        tint = if (isBookmarked) EmeraldPrimary else CharcoalMuted
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides contentDir) {
                Text(
                    text = poem.lines,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 29.sp
                    ),
                    color = EmeraldDark,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "— ${poem.poet}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = AjrakRed,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (poem.meaning.isNotBlank()) {
                Text(
                    text = poem.meaning,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = CharcoalMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSd) "ڪاپي" else "Copy", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = onShareWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSd) "واٽس ايپ شيئر" else "WhatsApp", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun VideoCatalogCard(
    video: VideoItem,
    isSd: Boolean,
    onWatch: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onWatch)
            .testTag("video_card_${video.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 86.dp, height = 60.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary))),
                contentAlignment = Alignment.Center
            ) {
                if (video.thumbnailUrl.isNotBlank() && isValidHttpUrl(video.thumbnailUrl)) {
                    AsyncImage(
                        model = video.thumbnailUrl,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Play video in app",
                        tint = GoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CharcoalText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (video.isDirectUpload) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EmeraldPrimary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (isSd) "اپ لوڊ" else "Uploaded",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = EmeraldDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${if (isSd) video.category.labelSd else video.category.labelEn}${if (video.durationLabel.isNotBlank()) " • ${video.durationLabel}" else ""}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldPrimary
                )
                if (video.description.isNotBlank()) {
                    Text(
                        text = video.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveVideoOverlayHost(
    video: VideoItem?,
    onDismiss: () -> Unit
) {
    if (video != null) {
        InAppVideoPlayerDialog(video = video, onDismiss = onDismiss)
    }
}

@Composable
private fun StudyResourceRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CharcoalText)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CharcoalMuted)
            }
        }
    }
}

@Composable
private fun EmptyLibraryCard(message: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(message, color = CharcoalMuted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
