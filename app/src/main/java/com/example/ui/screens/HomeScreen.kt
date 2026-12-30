package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import android.speech.tts.TextToSpeech
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ActiveWeatherAlert
import com.example.data.AnnouncementEntity
import com.example.data.AppLanguage
import com.example.data.DailyWordCatalog
import com.example.data.DailyWordItem
import com.example.data.LocationPlace
import com.example.data.MockScheduleDoc
import com.example.data.NoticeDoc
import com.example.data.OpportunityCatalog
import com.example.data.OpportunityDoc
import com.example.data.ScheduledExamSubmission
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.PoemItem
import com.example.data.SindhiDateHelper
import com.example.data.StudySummary
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.QuranBroadcastState
import com.example.quran.QuranPlaybackManager
import com.example.ui.IslamicWeatherUiState
import com.example.ui.components.CandidateExamStatusCard
import com.example.ui.components.DeveloperSignatureFooter
import com.example.ui.components.EnglishText
import com.example.ui.components.ScheduledTestTopBanner
import com.example.ui.components.SindhLandmarksSilhouette
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedDark
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoBlueDark
import com.example.ui.theme.BentoGold
import com.example.ui.theme.CharcoalMuted
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.RoyalEmerald
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    language: AppLanguage,
    studySummary: StudySummary,
    bookmarkedCount: Int,
    lecturesCount: Int,
    scienceNotesCount: Int,
    activeAnnouncements: List<AnnouncementEntity> = emptyList(),
    liveNotices: List<NoticeDoc> = emptyList(),
    opportunities: List<OpportunityDoc> = OpportunityCatalog.defaultOpportunities,
    dailyWord: DailyWordItem = DailyWordCatalog.getActiveWord(null),
    mockSchedule: MockScheduleDoc = MockScheduleDoc(),
    islamicWeatherState: IslamicWeatherUiState = IslamicWeatherUiState(),
    selectedLocation: LocationPlace? = null,
    isAdminUser: Boolean = false,
    userName: String? = null,
    isGuest: Boolean = false,
    grammarChaptersCount: Int = 4,
    totalMcqsCount: Int = 0,
    activeWeatherAlert: ActiveWeatherAlert? = null,
    isGitHubSyncing: Boolean = false,
    showTestAnnouncementBanner: Boolean = false,
    myExamSubmissions: List<ScheduledExamSubmission> = emptyList(),
    onOpenScheduledTest: () -> Unit = {},
    onOpenCertificate: (String) -> Unit = {},
    onSyncGitHub: () -> Unit = {},
    onOpenWeatherPrecautions: () -> Unit = {},
    onOpenLocationPicker: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onOpenMcqs: () -> Unit,
    onOpenQuickQuiz: () -> Unit,
    onOpenMockTest: () -> Unit,
    onOpenPastPapers: () -> Unit,
    onOpenTestsHub: () -> Unit,
    onOpenJobsScholarships: (Int) -> Unit = {},
    onOpenHeritage: () -> Unit = {},
    onOpenGrammarNotes: () -> Unit,
    onOpenAgriculture: () -> Unit,
    onOpenCropScanner: () -> Unit,
    onOpenIslamicWeather: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenBloodDonation: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdmin: () -> Unit,
    onToggleLanguage: () -> Unit,
    dailyPoem: PoemItem? = null,
    isDailyPoemBookmarked: Boolean = false,
    onToggleDailyPoemBookmark: (String) -> Unit = {},
    onCopyPoem: (PoemItem) -> Unit = {},
    onSharePoem: (PoemItem) -> Unit = {},
    onOpenPoetryTab: () -> Unit = {},
    quranBroadcastState: QuranBroadcastState = QuranBroadcastState(),
    onOpenLiveQuran: () -> Unit = {},
    onOpenTeachersStudio: () -> Unit = {},
    userDistrict: String = "Hyderabad",
    userProfession: String = "CITIZEN",
    onOpenProvincialPlatform: (String) -> Unit = {}
) {
    val cal = remember { Calendar.getInstance() }
    val hijriInfo = remember(cal) { SindhiDateHelper.computeHijriDate(cal, language) }
    val desiPairSd = remember(cal) { SindhiDateHelper.currentSindhiDesi(cal, AppLanguage.SINDHI) }
    val desiPairEn = remember(cal) { SindhiDateHelper.currentSindhiDesi(cal, AppLanguage.ENGLISH) }
    val gregorianShort = remember(cal) { SindhiDateHelper.formatGregorian(cal) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val isMockUnlocked = !mockSchedule.enabled || mockSchedule.scheduledStartEpochMs <= 0L || nowMs >= mockSchedule.scheduledStartEpochMs
    val mockRemainingMs = (mockSchedule.scheduledStartEpochMs - nowMs).coerceAtLeast(0L)

    val activeOpportunities = remember(opportunities) { opportunities.filter { it.active } }
    val alertCount = remember(liveNotices, activeOpportunities) {
        liveNotices.count { it.active } + activeOpportunities.count { it.featured }
    }
    val tickerSd = remember(liveNotices, activeOpportunities) {
        val parts = buildList {
            liveNotices.filter { it.active }.take(2).forEach { n ->
                if (n.titleSd.isNotBlank()) add(n.titleSd)
            }
            activeOpportunities.filter { it.featured }.take(3).forEach { o ->
                if (o.titleSd.isNotBlank()) add(o.titleSd)
            }
            if (isEmpty()) {
                add("سمارٽ سنڌ ۾ ڀليڪار — نئين نوڪرين ۽ اسڪالرشپس لاءِ هتي ٽيپ ڪريو")
            }
        }
        parts.joinToString("   •   ")
    }

    val wordsList = DailyWordCatalog.allWords
    val todayIdx = remember(wordsList.size) { DailyWordCatalog.dailyIndex(wordsList.size) }
    var wordIndex by remember(dailyWord.word, todayIdx) { mutableIntStateOf(todayIdx) }
    val displayedWord = remember(wordIndex, dailyWord, todayIdx) {
        if (wordIndex == todayIdx && dailyWord.isLiveFromAdmin) dailyWord
        else wordsList[wordIndex.mod(wordsList.size)]
    }

    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val displayFirstName = remember(userName, isGuest) {
        when {
            userName.isNullOrBlank() || userName.equals("Guest", ignoreCase = true) -> "Welcome"
            else -> userName.trim().substringBefore(" ")
        }
    }
    val previewAvatar = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sindhi_welcome_1798216167651)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. CURVED EMERALD GRADIENT HEADER
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp),
            color = EmeraldPrimary,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)
                        )
                    )
                    .padding(top = statusTopPadding + 4.dp, start = 8.dp, end = 8.dp, bottom = 18.dp)
            ) {
                // Top Bar: Menu Drawer (☰), Brand Centered, Sync, Search, Bell w/ Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("home_menu_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open Menu",
                            tint = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        EnglishText(
                            text = "Smart Sindh",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        SindhiText(
                            text = "سمارٽ سنڌ",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onSyncGitHub,
                        enabled = !isGitHubSyncing,
                        modifier = Modifier.testTag("home_sync_button")
                    ) {
                        if (isGitHubSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = GoldBright,
                                strokeWidth = 2.2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = "Sync Latest Notes and MCQs",
                                tint = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenTestsHub,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search Exams",
                            tint = Color.White
                        )
                    }

                    Box(contentAlignment = Alignment.Center) {
                        IconButton(
                            onClick = { onOpenJobsScholarships(0) },
                            modifier = Modifier.testTag("home_bell_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Job Notifications",
                                tint = Color.White
                            )
                        }
                        if (alertCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-7).dp, y = 7.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(AjrakRed)
                                    .border(1.2.dp, EmeraldDark, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                EnglishText(
                                    text = alertCount.coerceAtMost(9).toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Greeting Row: Avatar + Separated Sindhi/English Greeting
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, GoldBright, CircleShape)
                            .clickable(onClick = onOpenSettings)
                            .padding(2.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_sindhi_welcome_1798216167651,
                            contentDescription = "User avatar",
                            placeholder = previewAvatar,
                            error = previewAvatar,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        SindhiText(
                            text = "السلام عليڪم!",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        EnglishText(
                            text = displayFirstName,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        EnglishText(
                            text = "Learn. Grow. Succeed.",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 2. MAIN SCROLLABLE DASHBOARD BODY
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 118.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (activeWeatherAlert != null) {
                item {
                    WeatherWarningTopBanner(
                        alert = activeWeatherAlert,
                        onClick = onOpenWeatherPrecautions
                    )
                }
            }

            if (showTestAnnouncementBanner) {
                item {
                    ScheduledTestTopBanner(
                        schedule = mockSchedule,
                        onOpenScheduledTest = onOpenScheduledTest
                    )
                }
            }

            if (myExamSubmissions.isNotEmpty()) {
                item {
                    CandidateExamStatusCard(
                        submission = myExamSubmissions.first(),
                        language = language,
                        onViewCertificate = onOpenCertificate
                    )
                }
            }

            // Ajrak Red Live Scrolling Ticker Bar
            item {
                AjrakRedTickerBar(
                    textSd = tickerSd,
                    onClick = { onOpenJobsScholarships(0) }
                )
            }

            // 2x2 Vibrant Bento Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FlagshipBentoCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_study_tests"),
                            icon = Icons.Rounded.School,
                            titleEn = "Study & Tests",
                            subtitleEn = "PST • JEST",
                            gradientColors = listOf(BentoBlue, BentoBlueDark),
                            onClick = onOpenTestsHub
                        )
                        FlagshipBentoCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_digital_library"),
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            titleEn = "Digital Library",
                            subtitleEn = "Notes • MCQs",
                            gradientColors = listOf(RoyalEmerald, EmeraldDark),
                            onClick = onOpenGrammarNotes
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FlagshipBentoCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_smart_kisan"),
                            icon = Icons.Rounded.Eco,
                            titleEn = "Smart Kisan",
                            subtitleEn = "Agriculture Guide",
                            gradientColors = listOf(Color(0xFFD2A432), BentoGold, Color(0xFF9C7210)),
                            onClick = onOpenAgriculture
                        )
                        FlagshipBentoCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_community"),
                            icon = Icons.Rounded.Favorite,
                            titleEn = "Community",
                            subtitleEn = "Blood • Help",
                            gradientColors = listOf(Color(0xFFC25145), AjrakRed, AjrakRedDark),
                            onClick = onOpenBloodDonation
                        )
                    }
                }
            }

            // Personalized Provincial Quick-Actions Strip (Dynamic by Profession)
            item {
                val quickActions: List<Pair<String, () -> Unit>> = when (userProfession.uppercase()) {
                    "FARMER" -> listOf(
                        "Kisan Zone" to onOpenAgriculture,
                        "Livestock" to { onOpenProvincialPlatform("LIVESTOCK") },
                        "My District" to { onOpenProvincialPlatform("MY_DISTRICT") }
                    )
                    "STUDENT" -> listOf(
                        "Student Zone" to { onOpenProvincialPlatform("STUDENT_ZONE") },
                        "Jobs & CV" to { onOpenProvincialPlatform("JOBS_PORTAL") },
                        "Sindh AI" to { onOpenProvincialPlatform("SINDH_AI") }
                    )
                    "TEACHER" -> listOf(
                        "Teachers Studio" to onOpenTeachersStudio,
                        "Student Zone" to { onOpenProvincialPlatform("STUDENT_ZONE") },
                        "Sindh AI" to { onOpenProvincialPlatform("SINDH_AI") }
                    )
                    "BUSINESS_OWNER", "WOMAN_ENTREPRENEUR" -> listOf(
                        "Business Hub" to { onOpenProvincialPlatform("BUSINESS_HUB") },
                        "Women Zone" to { onOpenProvincialPlatform("WOMEN_ZONE") },
                        "Govt Services" to { onOpenProvincialPlatform("CITIZEN_SERVICES") }
                    )
                    "LABOURER" -> listOf(
                        "Labour Zone" to { onOpenProvincialPlatform("LABOUR_ZONE") },
                        "Health & Blood" to { onOpenProvincialPlatform("HEALTH_BLOOD") },
                        "My District" to { onOpenProvincialPlatform("MY_DISTRICT") }
                    )
                    else -> listOf(
                        "Explore Services" to { onOpenProvincialPlatform("EXPLORE_HUB") },
                        "Govt Services" to { onOpenProvincialPlatform("CITIZEN_SERVICES") },
                        "Sindh AI" to { onOpenProvincialPlatform("SINDH_AI") }
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFFCF5),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth().testTag("home_provincial_strip")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EnglishText(
                                text = "$userDistrict • My Sindh Hub",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldPrimary.copy(alpha = 0.1f),
                                onClick = { onOpenProvincialPlatform("EXPLORE_HUB") },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    EnglishText(
                                        text = "All Services →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            quickActions.forEach { (label, action) ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldPrimary,
                                    onClick = action,
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                        EnglishText(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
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
            }

            // Highlighted Smart Sindh Mock Test Banner
            item {
                FlagshipMockTestBanner(
                    schedule = mockSchedule,
                    isUnlocked = isMockUnlocked,
                    remainingMs = mockRemainingMs,
                    onStart = onOpenMockTest
                )
            }

            // Word of the Day Cream Card with < and > arrow controls
            item {
                FlagshipWordOfTheDayCard(
                    word = displayedWord,
                    onPrev = { wordIndex = (wordIndex - 1 + wordsList.size) % wordsList.size },
                    onNext = { wordIndex = (wordIndex + 1) % wordsList.size }
                )
            }

            // Live Quran Broadcast Banner (5:00 AM – 7:00 AM PKT)
            item {
                val quranPlayerState by QuranPlaybackManager.state.collectAsStateWithLifecycle()
                QuranLiveBroadcastBannerCard(
                    language = language,
                    broadcastState = quranBroadcastState,
                    playerState = quranPlayerState,
                    onListenLive = onOpenLiveQuran,
                    modifier = Modifier.testTag("home_live_quran_banner")
                )
            }

            // Quote / Verse of the Day Card (اڄ جو بيت / شعر)
            if (dailyPoem != null) {
                item {
                    FlagshipVerseOfTheDayCard(
                        poem = dailyPoem,
                        isSindhiUi = language == AppLanguage.SINDHI,
                        isBookmarked = isDailyPoemBookmarked,
                        onToggleBookmark = { onToggleDailyPoemBookmark(dailyPoem.id) },
                        onCopy = { onCopyPoem(dailyPoem) },
                        onShare = { onSharePoem(dailyPoem) },
                        onOpenPoetry = onOpenPoetryTab
                    )
                }
            }

            // Quick Links Row: Jobs & Scholarships + Heritage Explorer + Quick Quiz
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactQuickChip(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_jobs_chip"),
                        icon = Icons.Rounded.Work,
                        labelEn = "Jobs",
                        tint = EmeraldPrimary,
                        onClick = { onOpenJobsScholarships(0) }
                    )
                    CompactQuickChip(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_quiz_chip"),
                        icon = Icons.Rounded.AutoAwesome,
                        labelEn = "Quick Quiz",
                        tint = BentoBlue,
                        onClick = onOpenQuickQuiz
                    )
                    CompactQuickChip(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_ai_tutor_chip"),
                        icon = Icons.Rounded.Language,
                        labelEn = if (language == AppLanguage.SINDHI) "EN / سنڌي" else "سنڌي / EN",
                        tint = AjrakRed,
                        onClick = onToggleLanguage
                    )
                }
            }

            // Sindh Heritage Explorer Teaser Card
            item {
                HeritageTeaserCard(onClick = onOpenHeritage)
            }

            // Compact Weather, Location, Prayer & 3-Calendar Card
            item {
                CompactInfoAndWeatherCard(
                    location = selectedLocation,
                    islamicWeatherState = islamicWeatherState,
                    hijriDateEn = "${hijriInfo.day} ${hijriInfo.monthNameEn}",
                    gregorianDate = gregorianShort,
                    sindhiDateSd = "${desiPairSd.second} ${desiPairSd.first.substringBefore(" (")}",
                    sindhiDateEn = "${desiPairEn.second} ${desiPairEn.first}",
                    onOpenIslamicWeather = onOpenIslamicWeather,
                    onOpenCalendar = onOpenCalendar,
                    onChangeLocation = onOpenLocationPicker
                )
            }

            // AI Teachers Studio Featured Banner Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldDark,
                    border = BorderStroke(1.dp, GoldAccent),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenTeachersStudio)
                        .testTag("home_teachers_studio_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldAccent.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = "AI Teachers Studio",
                                tint = GoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            EnglishText(
                                text = "AI Teachers Studio",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            EnglishText(
                                text = "Papers, Lessons, Answer Checker, Slides & Class Manager",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open AI Teachers Studio",
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Extra Quick Row (Past Papers, AI Tutor, Settings)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactQuickChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        labelEn = "Past Papers",
                        tint = Color(0xFF6B3FA0),
                        onClick = onOpenPastPapers
                    )
                    CompactQuickChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.AutoAwesome,
                        labelEn = "AI Tutor",
                        tint = GoldDeep,
                        onClick = onOpenAiTutor
                    )
                    CompactQuickChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Settings,
                        labelEn = "Settings",
                        tint = CharcoalMuted,
                        onClick = onOpenSettings
                    )
                }
            }

            // Brand Developer Signature Footer
            item {
                DeveloperSignatureFooter(modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AjrakRedTickerBar(
    textSd: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(100))
            .clickable(onClick = onClick)
            .testTag("home_live_ticker_bar"),
        shape = RoundedCornerShape(100),
        color = AjrakRed,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = "Live Alert",
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            SindhiText(
                text = textSd,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(iterations = Int.MAX_VALUE)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open Jobs and Scholarships",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun FlagshipBentoCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    titleEn: String,
    subtitleEn: String,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradientColors))
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = Color.White,
                    modifier = Modifier.size(27.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            EnglishText(
                text = titleEn,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            EnglishText(
                text = subtitleEn,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FlagshipMockTestBanner(
    schedule: MockScheduleDoc,
    isUnlocked: Boolean,
    remainingMs: Long,
    onStart: () -> Unit
) {
    val totalSec = (remainingMs / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600
    val mins = (totalSec % 3600) / 60
    val secs = totalSec % 60
    val countdownLabel = remember(hrs, mins, secs) {
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(enabled = isUnlocked, onClick = onStart)
            .testTag("home_mock_test_card"),
        shape = RoundedCornerShape(24.dp),
        color = EmeraldDark,
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                EnglishText(
                    text = "Smart Sindh",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                EnglishText(
                    text = "Mock Test",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                EnglishText(
                    text = "${schedule.totalQuestions} MCQs • ${schedule.durationPerQuestionSec}s/Q",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD6EDE4),
                    fontWeight = FontWeight.Medium
                )
                if (!isUnlocked) {
                    Spacer(modifier = Modifier.height(2.dp))
                    EnglishText(
                        text = "Starts in $countdownLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onStart,
                    enabled = isUnlocked,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldAccent,
                        contentColor = EmeraldDark
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_mock_start_button")
                ) {
                    EnglishText(
                        text = if (isUnlocked) "Start Test" else "Scheduled",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (isUnlocked) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = EmeraldDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right Checklist Graphic Tile
            Surface(
                modifier = Modifier.size(92.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.6f)),
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AssignmentTurnedIn,
                        contentDescription = "Mock Test Checklist",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(52.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FlagshipWordOfTheDayCard(
    word: DailyWordItem,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    var isTtsReady by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    try {
                        val res = engine?.setLanguage(Locale.US)
                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            engine?.setLanguage(Locale.UK)
                        }
                        engine?.setSpeechRate(0.9f)
                        isTtsReady = true
                    } catch (_: Exception) {
                        isTtsReady = false
                    }
                }
            }
            ttsEngine = engine
        } catch (_: Exception) {
            isTtsReady = false
        }
        onDispose {
            try {
                engine?.stop()
                engine?.shutdown()
            } catch (_: Exception) { }
            ttsEngine = null
        }
    }

    fun speakWord(text: String) {
        try {
            val engine = ttsEngine
            if (isTtsReady && engine != null) {
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wotd_${text.hashCode()}")
            }
        } catch (_: Exception) { }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_word_of_the_day_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top bar: label, part of speech, prev/next, speaker button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = "Word of the Day",
                        tint = GoldDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    EnglishText(
                        text = "Word of the Day",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    EnglishText(
                        text = "${word.partOfSpeech} • ${word.pronunciation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { speakWord(word.word) },
                    modifier = Modifier.testTag("wotd_speak_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Pronounce word",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onPrev,
                    modifier = Modifier.testTag("wotd_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous word",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("wotd_next_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next word",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Word (LTR) + Sindhi Meaning (RTL)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldPrimary.copy(alpha = 0.06f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                EnglishText(
                    text = word.word,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp),
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                SindhiText(
                    text = word.meaningSd,
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldDark,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }

            EnglishText(
                text = word.meaningEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            if (word.exampleEn.isNotBlank()) {
                EnglishText(
                    text = "Example: ${word.exampleEn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun HeritageTeaserCard(onClick: () -> Unit) {
    val context = LocalContext.current
    val hasMohenjoDrawable = remember(context) {
        try {
            ContextCompat.getDrawable(context, R.drawable.mohenjodaro_hero) != null
        } catch (_: Exception) {
            false
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_heritage_card"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.8.dp, GoldAccent),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)
                    )
                )
        ) {
            if (hasMohenjoDrawable) {
                Image(
                    painter = painterResource(id = R.drawable.mohenjodaro_hero),
                    contentDescription = "Mohenjo-daro Heritage Hero Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                SindhLandmarksSilhouette(
                    modifier = Modifier.fillMaxSize(),
                    silhouetteColor = Color(0xFF3A220F),
                    bridgeHighlightColor = GoldBright,
                    riverTopColor = Color(0xFF0E5C45),
                    riverBottomColor = EmeraldDark,
                    horizonGlowColor = GoldBright,
                    horizonGlowAlpha = 0.35f,
                    goldRimAlpha = 0.7f,
                    compactMode = true
                )
            }
            // Dark-emerald gradient overlay for crisp text legibility and cultural harmony
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                EmeraldDark.copy(alpha = 0.90f),
                                EmeraldDark.copy(alpha = 0.62f),
                                EmeraldPrimary.copy(alpha = 0.18f)
                            )
                        )
                    )
            )
            // Subtle bottom emerald vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                EmeraldDark.copy(alpha = 0.55f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldAccent.copy(alpha = 0.24f),
                        border = BorderStroke(0.8.dp, GoldBright.copy(alpha = 0.8f))
                    ) {
                        EnglishText(
                            text = "Mohenjo-daro • 2500 BCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    EnglishText(
                        text = "Sindh Heritage Explorer",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = "سنڌي ورثو ۽ موئن جو دڙو",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(100),
                    color = GoldAccent,
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EnglishText(
                            text = "Explore",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Sindh Heritage Explorer",
                            tint = EmeraldDark,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactInfoAndWeatherCard(
    location: LocationPlace?,
    islamicWeatherState: IslamicWeatherUiState,
    hijriDateEn: String,
    gregorianDate: String,
    sindhiDateSd: String,
    sindhiDateEn: String,
    onOpenIslamicWeather: () -> Unit,
    onOpenCalendar: () -> Unit,
    onChangeLocation: () -> Unit = {}
) {
    val weather = islamicWeatherState.weather
    val prayers = islamicWeatherState.prayers
    val areaEn = location?.nameEn ?: "Jamshoro, Sindh"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenIslamicWeather),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (weather?.isDayTime != false) Icons.Rounded.WbSunny else Icons.Rounded.WbTwilight,
                        contentDescription = "Weather",
                        tint = GoldDeep,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(onClick = onChangeLocation)
                        ) {
                            EnglishText(
                                text = "${weather?.temperatureC?.roundToInt() ?: 29}°C • $areaEn",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Change Location",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Air, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                EnglishText(
                                    text = "${weather?.windSpeedKmh?.roundToInt() ?: 12} km/h",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = BentoBlue, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                EnglishText(
                                    text = "${weather?.humidityPercent ?: 44}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldPrimary.copy(alpha = 0.10f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Mosque, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        EnglishText(
                            text = prayers?.maghrib ?: "18:05",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenCalendar),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniCalendarPill(Modifier.weight(1f), "Hijri", hijriDateEn, EmeraldPrimary)
                MiniCalendarPill(Modifier.weight(1f), "English", gregorianDate, BentoBlue)
                MiniCalendarPill(Modifier.weight(1f), sindhiDateSd, sindhiDateEn, GoldDeep)
            }
        }
    }
}

@Composable
private fun MiniCalendarPill(
    modifier: Modifier,
    topLabel: String,
    bottomValue: String,
    accent: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.24f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (topLabel.any { it in '\u0600'..'\u06FF' }) {
                SindhiText(
                    text = topLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                EnglishText(
                    text = topLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            EnglishText(
                text = bottomValue,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactQuickChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    labelEn: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = labelEn,
                tint = tint,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            EnglishText(
                text = labelEn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FlagshipVerseOfTheDayCard(
    poem: PoemItem,
    isSindhiUi: Boolean,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onOpenPoetry: () -> Unit
) {
    val contentDirection = if (poem.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val contentAlign = if (poem.language.isRtl) TextAlign.End else TextAlign.Start

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_verse_of_the_day_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Emerald & Gold Header Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary)))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FormatQuote,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    if (isSindhiUi) {
                        SindhiText(
                            text = "اڄ جو بيت / شعر",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        EnglishText(
                            text = "Verse of the Day",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldBright.copy(alpha = 0.22f)
                ) {
                    if (isSindhiUi) {
                        SindhiText(
                            text = poem.category.labelSd,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    } else {
                        EnglishText(
                            text = poem.category.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Content respects the poem's own script direction
                CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (poem.language.isRtl) {
                            SindhiText(
                                text = poem.lines,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = contentAlign,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            EnglishText(
                                text = poem.lines,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = contentAlign,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (poem.meaning.isNotBlank()) {
                            EnglishText(
                                text = poem.meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = CharcoalMuted,
                                textAlign = contentAlign,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        EnglishText(
                            text = "— ${poem.poet}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldDeep,
                            fontWeight = FontWeight.Bold,
                            textAlign = contentAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("home_verse_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove verse bookmark" else "Bookmark verse",
                                tint = if (isBookmarked) GoldDeep else CharcoalMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.testTag("home_verse_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy verse",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("home_verse_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share verse on WhatsApp",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldPrimary.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenPoetry)
                            .testTag("home_open_poetry_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EnglishText(
                                text = if (isSindhiUi) "سڄي شاعري" else "All Poetry",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Poetry",
                                tint = EmeraldDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

