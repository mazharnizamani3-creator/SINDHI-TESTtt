package com.example.ui.screens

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnnouncementEntity
import com.example.data.AppLanguage
import com.example.data.AppUpdatesBundle
import com.example.data.EcosystemService
import com.example.data.ExamCategoryId
import com.example.data.FeatureAccessLevel
import com.example.data.LectureEntity
import com.example.data.PricingFeatureItem
import com.example.data.ScienceNoteEntity
import com.example.data.SindhiDateHelper
import com.example.data.StudySummary
import com.example.data.SubjectId
import com.example.data.TestAttemptEntity
import com.example.data.UpdateAnnouncement
import com.example.ui.AppText
import com.example.ui.components.AiTutorFab
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.AjrakGoldDivider
import com.example.ui.components.ComingSoonBottomSheet
import com.example.ui.components.ComingSoonEcosystemSection
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.components.SindhLandmarksSilhouette
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Composable
fun HomeScreen(
    language: AppLanguage,
    studySummary: StudySummary,
    bookmarkedCount: Int,
    lecturesCount: Int,
    scienceNotesCount: Int,
    activeAnnouncements: List<AnnouncementEntity>,
    onOpenMcqs: () -> Unit,
    onOpenMockTest: () -> Unit,
    onOpenPastPapers: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenLectures: () -> Unit,
    onOpenScienceNotes: () -> Unit,
    onOpenIslamicWeather: () -> Unit,
    onOpenCategory: (ExamCategoryId) -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenAiGenerator: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleLanguage: () -> Unit,
    hijriDate: String? = null,
    sunrise: String? = null,
    maghrib: String? = null,
    weatherIsDay: Boolean? = null,
    onOpenSupport: () -> Unit = {},
    notifiedEcosystemIds: Set<String> = emptySet(),
    onToggleEcosystemNotify: (EcosystemService) -> Unit = {},
    userName: String? = null,
    updatesBundle: AppUpdatesBundle = AppUpdatesBundle(),
    allAttempts: List<TestAttemptEntity> = emptyList(),
    allScienceNotes: List<ScienceNoteEntity> = emptyList(),
    allLectures: List<LectureEntity> = emptyList(),
    onStartDailyQuiz: () -> Unit = onOpenMockTest,
    onOpenTestsHub: () -> Unit = onOpenMockTest,
    onOpenSubject: (SubjectId) -> Unit = { onOpenMcqs() },
    onOpenScienceNote: (ScienceNoteEntity) -> Unit = { onOpenScienceNotes() },
    onOpenCalendar: () -> Unit = onOpenIslamicWeather,
    onOpenDiscoverHub: () -> Unit = {},
    onOpenCareerHub: () -> Unit = {},
    onOpenVeterinary: () -> Unit = {},
    onOpenPricingPlans: () -> Unit = {},
    onOpenAgriculture: () -> Unit = onOpenPricingPlans,
    agricultureFeature: PricingFeatureItem? = null,
    novelFeature: PricingFeatureItem? = null,
    isSyncingData: Boolean = false,
    onSyncData: () -> Unit = {},
    onOpenAdmin: () -> Unit = {}
) {
    val onLogoTap = rememberAdminFiveTapHandler(onOpenAdmin)
    var searchQuery by remember { mutableStateOf("") }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showWordDialog by remember { mutableStateOf(false) }
    var showDiscoverSindhDialog by remember { mutableStateOf(false) }
    var showNovelLockedDialog by remember { mutableStateOf(false) }
    var selectedComingSoon by remember { mutableStateOf<EcosystemService?>(null) }

    val tripleDate = remember(language, hijriDate) {
        SindhiDateHelper.fallbackTripleDate(language, hijriDate)
    }
    val isDayTime = remember(weatherIsDay, sunrise, maghrib) {
        resolveIsDayTime(weatherIsDay, sunrise, maghrib)
    }
    val mcqsAttempted = remember(allAttempts) { allAttempts.sumOf { it.totalQuestions } }
    val streakDays = remember(allAttempts) { computeStudyStreakDays(allAttempts) }

    // Combine updates.json announcements with any active admin-published Room banners
    val carouselItems = remember(updatesBundle.announcements, activeAnnouncements) {
        val fromRoom = activeAnnouncements.map {
            UpdateAnnouncement(
                id = "room_${it.id}",
                badge = it.badgeText,
                titleSd = it.titleSd,
                titleEn = it.titleEn,
                bodySd = it.bodySd,
                bodyEn = it.bodyEn
            )
        }
        (fromRoom + updatesBundle.announcements).ifEmpty {
            listOf(
                UpdateAnnouncement(
                    id = "fallback",
                    badge = "NEW",
                    titleSd = "سنڌ ٽيسٽ تياري ۾ ڀليڪار",
                    titleEn = "Welcome to Sindh Test Preparation",
                    bodySd = "روزانو مشق ڪريو ۽ ڪاميابي حاصل ڪريو.",
                    bodyEn = "Learn • Practice • Succeed"
                )
            )
        }
    }

    // Universal search filtering across Subjects, Science Notes chapters, and Lectures
    val trimmedQuery = searchQuery.trim().lowercase()
    val matchingSubjects = remember(trimmedQuery) {
        if (trimmedQuery.length < 2) emptyList()
        else SubjectId.entries.filter {
            it.titleEn.lowercase().contains(trimmedQuery) ||
                it.titleSd.contains(trimmedQuery) ||
                it.subtitleEn.lowercase().contains(trimmedQuery)
        }.take(4)
    }
    val matchingNotes = remember(trimmedQuery, allScienceNotes) {
        if (trimmedQuery.length < 2) emptyList()
        else allScienceNotes.filter {
            it.titleEn.lowercase().contains(trimmedQuery) ||
                it.titleSd.contains(trimmedQuery) ||
                it.summaryEn.lowercase().contains(trimmedQuery)
        }.take(4)
    }
    val matchingLectures = remember(trimmedQuery, allLectures) {
        if (trimmedQuery.length < 2) emptyList()
        else allLectures.filter {
            it.titleEn.lowercase().contains(trimmedQuery) ||
                it.titleSd.contains(trimmedQuery)
        }.take(3)
    }

    // Continue Learning target (latest attempted subject OR Class 6 Science Note Ch 1)
    val lastAttempt = allAttempts.firstOrNull()
    val focusSubject = remember(updatesBundle.todaysFocus.subjectId) {
        SubjectId.entries.firstOrNull { it.name == updatesBundle.todaysFocus.subjectId } ?: SubjectId.SCIENCE
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("home_screen")
        ) {
            EmeraldHeaderBar(
                title = AppText.appName(language),
                leadingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onLogoTap,
                            modifier = Modifier.testTag("home_app_logo_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = AppText.appName(language),
                                    tint = GoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                },
                trailingContent = {
                    IconButton(
                        onClick = onSyncData,
                        enabled = !isSyncingData,
                        modifier = Modifier.testTag("home_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Sync,
                            contentDescription = "Sync / Refresh Data",
                            tint = GoldBright
                        )
                    }
                    IconButton(
                        onClick = onOpenSupport,
                        modifier = Modifier.testTag("home_help_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = AppText.supportCenterTitle(language),
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_menu_button")
                    ) {
                        Icon(Icons.Filled.Menu, contentDescription = "Settings menu", tint = Color.White)
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Compact Greeting Header with Sindh Cultural Silhouette & Triple Date
                item {
                    CompactGreetingHero(
                        language = language,
                        userName = userName,
                        isDayTime = isDayTime,
                        gregorian = tripleDate.gregorian,
                        hijri = tripleDate.hijri,
                        sindhiDesi = "${tripleDate.sindhiDesiDay} ${tripleDate.sindhiDesiMonth}",
                        onHeroClick = onOpenIslamicWeather,
                        onDateStripClick = onOpenCalendar,
                        onToggleLanguage = onToggleLanguage
                    )
                }

                // 2. Universal Search Bar
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = AppText.searchPlaceholder(language),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_universal_search")
                        )

                        if (trimmedQuery.length >= 2) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (matchingSubjects.isEmpty() && matchingNotes.isEmpty() && matchingLectures.isEmpty()) {
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "ڪو به نتيجو نه مليو" else "No matching results found",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.padding(14.dp)
                                    )
                                } else {
                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        matchingSubjects.forEach { subj ->
                                            SearchResultRow(
                                                label = subj.title(language),
                                                meta = if (language == AppLanguage.SINDHI) "مضمون • MCQs" else "Subject • MCQs",
                                                icon = Icons.Filled.Quiz,
                                                onClick = {
                                                    searchQuery = ""
                                                    onOpenSubject(subj)
                                                }
                                            )
                                        }
                                        matchingNotes.forEach { note ->
                                            SearchResultRow(
                                                label = "Ch ${note.chapterNumber}: ${note.title(language)}",
                                                meta = note.grade,
                                                icon = Icons.Filled.Science,
                                                onClick = {
                                                    searchQuery = ""
                                                    onOpenScienceNote(note)
                                                }
                                            )
                                        }
                                        matchingLectures.forEach { lec ->
                                            SearchResultRow(
                                                label = lec.title(language),
                                                meta = if (language == AppLanguage.SINDHI) "وڊيو ليڪچر" else "Video Lecture",
                                                icon = Icons.Filled.PlayCircleOutline,
                                                onClick = {
                                                    searchQuery = ""
                                                    onOpenLectures()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Auto-Scrolling Announcement Banner (from updates.json + active Room banners)
                item {
                    AutoScrollingAnnouncementCarousel(
                        items = carouselItems,
                        language = language
                    )
                }

                // 4. Compact Student Stats Row (MCQs Attempted, Accuracy %, Streak)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_stats_row"),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactStatPill(
                            value = "$mcqsAttempted",
                            label = AppText.mcqsAttemptedLabel(language),
                            icon = Icons.Filled.CheckCircleOutline,
                            accent = EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        CompactStatPill(
                            value = "${studySummary.averagePercentage}%",
                            label = AppText.accuracyLabel(language),
                            icon = Icons.Filled.TrackChanges,
                            accent = EmeraldBright,
                            modifier = Modifier.weight(1f)
                        )
                        CompactStatPill(
                            value = "$streakDays ${if (language == AppLanguage.SINDHI) "ڏينهن" else "d"}",
                            label = AppText.streakLabel(language),
                            icon = Icons.Filled.LocalFireDepartment,
                            accent = GoldDeep,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 5. Compact "Today's Exam Focus" Card (from updates.json)
                item {
                    val focus = updatesBundle.todaysFocus
                    Surface(
                        onClick = { onOpenSubject(focusSubject) },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.72f)),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_todays_focus_card")
                    ) {
                        Column {
                            AjrakAccentStrip(height = 3.5.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GoldAccent.copy(alpha = 0.20f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.TrackChanges,
                                        contentDescription = AppText.todaysFocusTitle(language),
                                        tint = GoldDeep,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${AppText.todaysFocusTitle(language)} • ${focus.subject(language)}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = focus.topic(language),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = focus.tip(language),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // 6. "Continue Learning" Card
                item {
                    val resumeNote = allScienceNotes.firstOrNull()
                    Surface(
                        onClick = {
                            if (lastAttempt != null) {
                                onOpenMcqs()
                            } else if (resumeNote != null) {
                                onOpenScienceNote(resumeNote)
                            } else {
                                onOpenScienceNotes()
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_continue_learning_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldMid))
                                )
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppText.continueLearningTitle(language),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = when {
                                        lastAttempt != null -> if (language == AppLanguage.SINDHI) {
                                            "${lastAttempt.titleSd.ifBlank { lastAttempt.titleEn }} • ${lastAttempt.percentage}%"
                                        } else {
                                            "${lastAttempt.titleEn.ifBlank { lastAttempt.titleSd }} • ${lastAttempt.percentage}%"
                                        }
                                        resumeNote != null -> "Class 6 Science • Ch ${resumeNote.chapterNumber}: ${resumeNote.title(language)}"
                                        else -> AppText.scienceNotesTitle(language)
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GoldAccent
                            ) {
                                Text(
                                    text = if (language == AppLanguage.SINDHI) "شروع" else "Go",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 7. Quick-Access 2x2 Cards: Exam Categories, Daily Quiz, Word of the Day, Discover Sindh
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickAccessCard(
                                title = AppText.examCategories(language),
                                subtitle = if (language == AppLanguage.SINDHI) "STS، SPSC، IBA" else "STS, SPSC, IBA",
                                icon = Icons.Filled.Category,
                                accent = EmeraldPrimary,
                                onClick = onOpenTestsHub,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_quick_categories")
                            )
                            QuickAccessCard(
                                title = AppText.dailyQuizTitle(language),
                                subtitle = AppText.dailyQuizSubtitle(language),
                                icon = Icons.Filled.Quiz,
                                accent = EmeraldBright,
                                onClick = onStartDailyQuiz,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_quick_daily_quiz")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickAccessCard(
                                title = AppText.wordOfDayTitle(language),
                                subtitle = if (language == AppLanguage.SINDHI) {
                                    "${updatesBundle.wordOfTheDay.wordSd} (${updatesBundle.wordOfTheDay.wordEn})"
                                } else {
                                    "${updatesBundle.wordOfTheDay.wordEn} • ${updatesBundle.wordOfTheDay.wordSd}"
                                },
                                icon = Icons.Filled.Spellcheck,
                                accent = GoldDeep,
                                onClick = { showWordDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_quick_word_of_day")
                            )
                            QuickAccessCard(
                                title = AppText.discoverSindhTitle(language),
                                subtitle = AppText.discoverSindhSubtitle(language),
                                icon = Icons.Filled.Explore,
                                accent = EmeraldPrimary,
                                onClick = onOpenDiscoverHub,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_quick_discover_sindh")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickAccessCard(
                                title = if (language == AppLanguage.SINDHI) "ڪيريئر هب" else "Career Hub",
                                subtitle = if (language == AppLanguage.SINDHI) "پورٽل ۽ اسڪالرشپ" else "Portals & Tips",
                                icon = Icons.Filled.Work,
                                accent = EmeraldBright,
                                onClick = onOpenCareerHub,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_quick_career_hub")
                            )
                            QuickAccessCard(
                                title = if (language == AppLanguage.SINDHI) "وٽرنري ۽ پلانز" else "Vet & Plans",
                                subtitle = if (language == AppLanguage.SINDHI) "جانورن جي ڄاڻ • فيس" else "Livestock & Access",
                                icon = Icons.Filled.MedicalServices,
                                accent = GoldDeep,
                                onClick = onOpenPricingPlans,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_quick_pricing_vet")
                            )
                        }
                    }
                }

                // 8. Compact row for existing dedicated modules (Science Notes & Islamic Corner / Weather)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessCard(
                            title = AppText.scienceNotesTitle(language),
                            subtitle = "$scienceNotesCount Chapters • 6–10",
                            icon = Icons.Filled.Science,
                            accent = EmeraldPrimary,
                            onClick = onOpenScienceNotes,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_science_notes")
                        )
                        QuickAccessCard(
                            title = AppText.islamicWeatherTitle(language),
                            subtitle = if (language == AppLanguage.SINDHI) "نماز، قرآن، حديث، موسم" else "Prayer, Quran & Weather",
                            icon = Icons.Filled.Mosque,
                            accent = GoldDeep,
                            onClick = onOpenIslamicWeather,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_islamic_weather")
                        )
                    }
                }

                // 8b. Featured Modules: Agriculture Hub (UPGRADE) & Novel Reader (LOCKED)
                item {
                    val agriAccess = agricultureFeature?.access ?: FeatureAccessLevel.UPGRADE
                    val agriBadge = when (agriAccess) {
                        FeatureAccessLevel.FREE -> if (language == AppLanguage.SINDHI) "مفت" else "FREE"
                        FeatureAccessLevel.LOCKED -> if (language == AppLanguage.SINDHI) "بند" else "LOCKED"
                        FeatureAccessLevel.UPGRADE -> "UPGRADE • ${agricultureFeature?.resolvedPriceText() ?: "$5 / month"}"
                    }
                    val novelAccess = novelFeature?.access ?: FeatureAccessLevel.LOCKED
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessCard(
                            title = if (language == AppLanguage.SINDHI) "زراعت هب" else "Agriculture Hub",
                            subtitle = agriBadge,
                            icon = Icons.Filled.Agriculture,
                            accent = GoldDeep,
                            onClick = {
                                if (agriAccess == FeatureAccessLevel.LOCKED) {
                                    showNovelLockedDialog = true
                                } else {
                                    onOpenAgriculture()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_agriculture_hub")
                        )
                        Surface(
                            onClick = {
                                if (novelAccess == FeatureAccessLevel.LOCKED) {
                                    showNovelLockedDialog = true
                                } else {
                                    onOpenPricingPlans()
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_novel_reader")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "ناول ريڊر" else "Novel Reader",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "جلد اچي رهيو آهي • بند" else "Coming Soon • Locked",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 9. Compact AI MCQ Generator shortcut
                item {
                    Surface(
                        onClick = onOpenAiGenerator,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.72f)),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_ai_generator_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = AppText.aiGeneratorTitle(language),
                                    tint = GoldDeep,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppText.aiGeneratorTitle(language),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${AppText.aiGeneratorSubtitle(language)} • $lecturesCount Lectures",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // 10. Coming Soon Future Ecosystem Hub (8 locked services preserved)
                item {
                    ComingSoonEcosystemSection(
                        language = language,
                        notifiedIds = notifiedEcosystemIds,
                        onServiceClick = { selectedComingSoon = it }
                    )
                }

                item { Spacer(modifier = Modifier.height(74.dp)) }
            }
        }

        AiTutorFab(
            label = AppText.aiTutorTitle(language),
            onClick = onOpenAiTutor,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 14.dp)
        )
    }

    selectedComingSoon?.let { service ->
        ComingSoonBottomSheet(
            service = service,
            language = language,
            isNotified = notifiedEcosystemIds.contains(service.id),
            onToggleNotify = { onToggleEcosystemNotify(service) },
            onDismiss = { selectedComingSoon = null }
        )
    }

    if (showWordDialog) {
        val word = updatesBundle.wordOfTheDay
        AlertDialog(
            onDismissRequest = { showWordDialog = false },
            title = { Text(AppText.wordOfDayTitle(language)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${word.wordSd}  •  ${word.wordEn}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "(${word.transliteration})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = GoldDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    AjrakGoldDivider(height = 12.dp)
                    Text(
                        text = if (language == AppLanguage.SINDHI) word.meaningSd else word.meaningEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (language == AppLanguage.SINDHI) "مثال: ${word.exampleSd}" else "Example: ${word.exampleEn}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showWordDialog = false }) {
                    Text(if (language == AppLanguage.SINDHI) "ٺيڪ آهي" else "Got It")
                }
            }
        )
    }

    if (showDiscoverSindhDialog) {
        val ds = updatesBundle.discoverSindh
        AlertDialog(
            onDismissRequest = { showDiscoverSindhDialog = false },
            title = { Text(if (language == AppLanguage.SINDHI) ds.titleSd else ds.titleEn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) ds.summarySd else ds.summaryEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, GoldAccent)
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) ds.highlightFactSd else ds.highlightFactEn,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDiscoverSindhDialog = false }) {
                    Text(if (language == AppLanguage.SINDHI) "بند ڪريو" else "Close")
                }
            }
        )
    }

    if (showAlertsDialog) {
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            title = { Text(AppText.notifications(language)) },
            text = {
                Text(
                    if (language == AppLanguage.SINDHI) {
                        "توهان جا سڀ سائنس نوٽس (6–10) ۽ MCQs آف لائين محفوظ آهن. روزانو 10 سوال حل ڪري پنهنجي اسٽريڪ وڌايو!"
                    } else {
                        "Your Science Notes (6–10) and MCQs are cached offline. Complete your daily 10-question quiz to keep your streak going!"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showAlertsDialog = false }) {
                    Text(if (language == AppLanguage.SINDHI) "بند ڪريو" else "Close")
                }
            }
        )
    }

    if (showNovelLockedDialog) {
        AlertDialog(
            onDismissRequest = { showNovelLockedDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = GoldDeep
                )
            },
            title = {
                Text(
                    if (language == AppLanguage.SINDHI) "ايڊمن طرفان بند (Coming Soon)" else "Locked by Admin"
                )
            },
            text = {
                Text(
                    if (language == AppLanguage.SINDHI) {
                        "هي سيڪشن هن وقت ايڊمن طرفان بند ڪيو ويو آهي ۽ جلد لانچ ڪيو ويندو."
                    } else {
                        "This module is currently locked by the administrator and marked Coming Soon. It will unlock once officially launched."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showNovelLockedDialog = false }) {
                    Text(if (language == AppLanguage.SINDHI) "ٺيڪ آهي" else "OK")
                }
            }
        )
    }
}

@Composable
private fun CompactGreetingHero(
    language: AppLanguage,
    userName: String?,
    isDayTime: Boolean,
    gregorian: String,
    hijri: String,
    sindhiDesi: String,
    onHeroClick: () -> Unit,
    onDateStripClick: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val greeting = if (language == AppLanguage.SINDHI) {
        if (!userName.isNullOrBlank()) "ڀليڪار، $userName!" else "ڀليڪار شاگرد!"
    } else {
        if (!userName.isNullOrBlank()) "Welcome, $userName!" else "Welcome Learner!"
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.7f)),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onHeroClick)
            .testTag("home_hero_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary)))
        ) {
            SindhLandmarksSilhouette(
                modifier = Modifier
                    .matchParentSize()
                    .align(Alignment.BottomCenter),
                silhouetteColor = Color(0xFF021F17),
                bridgeHighlightColor = GoldBright,
                riverTopColor = EmeraldDark.copy(alpha = 0.55f),
                riverBottomColor = Color(0xFF021B14).copy(alpha = 0.72f),
                horizonGlowColor = GoldAccent,
                horizonGlowAlpha = if (isDayTime) 0.20f else 0.12f,
                goldRimAlpha = 0.36f,
                compactMode = true
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                AjrakAccentStrip(height = 3.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = Color.Black.copy(alpha = 0.28f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            if (isDayTime) Icons.Filled.WbSunny else Icons.Filled.NightsStay,
                                            contentDescription = null,
                                            tint = GoldBright,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = when {
                                                isDayTime && language == AppLanguage.SINDHI -> "ڏينهن"
                                                isDayTime -> "Day"
                                                language == AppLanguage.SINDHI -> "رات"
                                                else -> "Night"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = GoldBright,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = AppText.tagline(language),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onToggleLanguage)
                                .testTag("hero_language_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GoldAccent
                            ) {
                                Text(
                                    text = if (language == AppLanguage.SINDHI) "EN" else "سنڌي",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Clickable 3-in-1 Triple Date strip -> Opens Interactive Calendar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable(onClick = onDateStripClick)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("home_triple_date_strip"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = "Open 3-in-1 Calendar", tint = GoldBright, modifier = Modifier.size(13.dp))
                        Text(
                            text = gregorian,
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 10.5.sp),
                            maxLines = 1
                        )
                        Text("•", color = GoldAccent, style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = hijri,
                            style = MaterialTheme.typography.labelSmall.copy(color = GoldBright, fontSize = 10.5.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text("•", color = GoldAccent, style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = sindhiDesi,
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 10.5.sp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoScrollingAnnouncementCarousel(
    items: List<UpdateAnnouncement>,
    language: AppLanguage
) {
    val pagerState = rememberPagerState(pageCount = { items.size })

    LaunchedEffect(items.size) {
        if (items.size > 1) {
            while (true) {
                delay(4200)
                val next = (pagerState.currentPage + 1) % items.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_announcement_carousel")
        ) { page ->
            val banner = items[page]
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GoldAccent.copy(alpha = 0.17f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.72f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldPrimary
                    ) {
                        Text(
                            text = banner.badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = banner.title(language),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = banner.body(language),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (items.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(5.dp)
                            .width(if (active) 16.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (active) GoldDeep else MaterialTheme.colorScheme.outline)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStatPill(
    value: String,
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QuickAccessCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.62f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.height(98.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AjrakAccentStrip(height = 3.dp)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(21.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    label: String,
    meta: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
}

private fun computeStudyStreakDays(attempts: List<TestAttemptEntity>): Int {
    if (attempts.isEmpty()) return 0
    val dayKeys = attempts
        .map { TimeUnit.MILLISECONDS.toDays(it.timestamp) }
        .toSortedSet(compareByDescending { it })
    var streak = 0
    var expected = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
    if (dayKeys.first() < expected - 1) return 0
    if (dayKeys.first() == expected - 1) expected -= 1
    for (day in dayKeys) {
        if (day == expected) {
            streak++
            expected--
        } else if (day < expected) {
            break
        }
    }
    return streak
}

private fun resolveIsDayTime(
    weatherIsDay: Boolean?,
    sunrise: String?,
    maghrib: String?
): Boolean {
    if (weatherIsDay != null) return weatherIsDay
    val nowCal = Calendar.getInstance()
    val nowMin = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
    val sr = parseMinutes(sunrise)
    val mg = parseMinutes(maghrib)
    if (sr != null && mg != null) {
        return nowMin in sr until mg
    }
    return nowCal.get(Calendar.HOUR_OF_DAY) in 6..17
}

private fun parseMinutes(raw: String?): Int? {
    if (raw.isNullOrBlank()) return null
    val clean = raw.trim().substringBefore(" ")
    val parts = clean.split(":")
    if (parts.size < 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    return h * 60 + m
}
