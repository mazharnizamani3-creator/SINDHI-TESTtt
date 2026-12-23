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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnnouncementEntity
import com.example.data.AppLanguage
import com.example.data.EcosystemService
import com.example.data.ExamCategoryId
import com.example.data.SindhiDateHelper
import com.example.data.StudySummary
import com.example.ui.AppText
import com.example.ui.components.AiTutorFab
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.ComingSoonBottomSheet
import com.example.ui.components.ComingSoonEcosystemSection
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.components.SindhLandmarksSilhouette
import com.example.ui.theme.AccentEnglish
import com.example.ui.theme.AccentNavy
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import java.util.Calendar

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
    onToggleEcosystemNotify: (EcosystemService) -> Unit = {}
) {
    var showStudyTips by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var selectedComingSoon by remember { mutableStateOf<EcosystemService?>(null) }

    val tripleDate = remember(language, hijriDate) {
        SindhiDateHelper.fallbackTripleDate(language, hijriDate)
    }
    val isDayTime = remember(weatherIsDay, sunrise, maghrib) {
        resolveIsDayTime(weatherIsDay, sunrise, maghrib)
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
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Settings menu",
                            tint = Color.White
                        )
                    }
                },
                trailingContent = {
                    IconButton(
                        onClick = onOpenSupport,
                        modifier = Modifier.testTag("home_help_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = AppText.supportCenterTitle(language),
                            tint = GoldBright
                        )
                    }
                    IconButton(
                        onClick = { showAlertsDialog = true },
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Study reminders",
                            tint = Color.White
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cultural Heritage Hero Banner with Sindh silhouettes, Triple Date, Day/Night & Slogan
                item {
                    SindhCulturalHeroCard(
                        language = language,
                        isDayTime = isDayTime,
                        gregorian = tripleDate.gregorian,
                        hijri = tripleDate.hijri,
                        sindhiDesi = "${tripleDate.sindhiDesiDay} ${tripleDate.sindhiDesiMonth}",
                        onHeroClick = onOpenIslamicWeather,
                        onToggleLanguage = onToggleLanguage
                    )
                }

                // 2x2 Quick Action Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HomeActionTile(
                                title = AppText.mcqsTitle(language),
                                subtitle = AppText.mcqsSubtitle(language),
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                accentColor = EmeraldPrimary,
                                onClick = onOpenMcqs,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("card_mcqs")
                            )
                            HomeActionTile(
                                title = AppText.mockTestsTitle(language),
                                subtitle = AppText.mockTestsSubtitle(language),
                                icon = Icons.Filled.Assignment,
                                accentColor = EmeraldBright,
                                onClick = onOpenMockTest,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("card_mock_tests")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HomeActionTile(
                                title = AppText.pastPapersTitle(language),
                                subtitle = AppText.pastPapersSubtitle(language),
                                icon = Icons.Filled.Description,
                                accentColor = EmeraldPrimary,
                                onClick = onOpenPastPapers,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("card_past_papers")
                            )
                            HomeActionTile(
                                title = AppText.myProgressTitle(language),
                                subtitle = if (studySummary.completedTests > 0) {
                                    "${studySummary.averagePercentage}% • ${studySummary.completedTests}"
                                } else {
                                    AppText.myProgressSubtitle(language)
                                },
                                icon = Icons.Filled.TrendingUp,
                                accentColor = EmeraldBright,
                                onClick = onOpenProgress,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("card_my_progress")
                            )
                        }
                    }
                }

                // Active Announcement Banner (Admin-published / Remote synced)
                activeAnnouncements.firstOrNull()?.let { banner ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = GoldAccent.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_announcement_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldPrimary
                                ) {
                                    Text(
                                        text = banner.badgeText,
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
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Dedicated Module Row: Science Notes (6-10) & Islamic Corner / Weather
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeActionTile(
                            title = AppText.scienceNotesTitle(language),
                            subtitle = "$scienceNotesCount Chapters • 6–10",
                            icon = Icons.Filled.Science,
                            accentColor = EmeraldPrimary,
                            onClick = onOpenScienceNotes,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_science_notes")
                        )
                        HomeActionTile(
                            title = AppText.islamicWeatherTitle(language),
                            subtitle = if (language == AppLanguage.SINDHI) "نماز، قبلو، موسم" else "Prayer & Weather",
                            icon = Icons.Filled.Mosque,
                            accentColor = GoldDeep,
                            onClick = onOpenIslamicWeather,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_islamic_weather")
                        )
                    }
                }

                // Video Lectures (ليڪچرز) Featured Card with subtle Ajrak gold top strip
                item {
                    Card(
                        onClick = onOpenLectures,
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_video_lectures")
                    ) {
                        Column {
                            AjrakAccentStrip(height = 4.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(EmeraldPrimary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayCircleOutline,
                                        contentDescription = AppText.lecturesTitle(language),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = AppText.lecturesTitle(language),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = "${AppText.lecturesSubtitle(language)} • $lecturesCount",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GoldAccent
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "نئون" else "NEW",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = EmeraldDark,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Gold-trimmed AI MCQ Generator Banner Card with Ajrak strip
                item {
                    Surface(
                        onClick = onOpenAiGenerator,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.4.dp, GoldAccent),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_ai_generator_card")
                    ) {
                        Column(
                            modifier = Modifier.background(
                                Brush.horizontalGradient(
                                    colors = listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)
                                )
                            )
                        ) {
                            AjrakAccentStrip(height = 3.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent.copy(alpha = 0.24f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = AppText.aiGeneratorTitle(language),
                                        tint = GoldBright,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = AppText.aiGeneratorTitle(language),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = AppText.aiGeneratorSubtitle(language),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = Color.White.copy(alpha = 0.92f)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = GoldBright
                                )
                            }
                        }
                    }
                }

                // Gold-trimmed Study Tips Banner
                item {
                    Surface(
                        onClick = { showStudyTips = true },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_study_guide")
                    ) {
                        Column {
                            AjrakAccentStrip(height = 3.dp)
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = "Study guide",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = AppText.studyPackTitle(language),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = AppText.studyPackSubtitle(language),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Exam Categories Header
                item {
                    Text(
                        text = AppText.examCategories(language),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 2.dp),
                        textAlign = TextAlign.Center
                    )
                }

                // Exam Categories Grouped Card with Ajrak accent strip
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            AjrakAccentStrip(height = 4.dp)
                            ExamCategoryId.entries.forEachIndexed { index, category ->
                                val (icon, tint) = categoryVisual(category)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenCategory(category) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                        .testTag("category_${category.name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(tint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = category.title(language),
                                            tint = tint,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = category.title(language),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                        Text(
                                            text = category.subtitle(language),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (index < ExamCategoryId.entries.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // "Coming Soon" Future Ecosystem Hub (8 locked services)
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

    if (showStudyTips) {
        AlertDialog(
            onDismissRequest = { showStudyTips = false },
            title = { Text(AppText.studyPackTitle(language)) },
            text = {
                Text(
                    if (language == AppLanguage.SINDHI) {
                        "• روزانو گهٽ ۾ گهٽ 1 مڪمل Mock Test ڏيو.\n" +
                            "• ڏکين سوالن کي علامت (Bookmark) لڳايو ۽ ٻيهر پڙهو.\n" +
                            "• سنڌي، انگلش، جنرل نالج ۽ رياضي تي خاص ڌيان ڏيو.\n" +
                            "• گذريل پيپرز (2021–2024) حل ڪرڻ سان ڪاميابي يقيني ٿئي ٿي.\n" +
                            "• محفوظ سوال: $bookmarkedCount"
                    } else {
                        "• Take at least 1 timed Mock Test daily.\n" +
                            "• Bookmark tricky MCQs and revisit them before exam day.\n" +
                            "• Balance Sindhi, English, General Knowledge, and Math.\n" +
                            "• Review solved Past Papers (2021–2024) for repeating patterns.\n" +
                            "• Saved questions: $bookmarkedCount"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showStudyTips = false }) {
                    Text(if (language == AppLanguage.SINDHI) "ٺيڪ آهي" else "Got It")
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
                        "سمورا 48 اهم سوال آف لائين تيار آهن. پنهنجي اڄوڪي STS ۽ SPSC مشق شروع ڪريو!"
                    } else {
                        "All 48 verified bilingual MCQs are ready offline. Start your daily STS & SPSC practice session!"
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
}

@Composable
private fun SindhCulturalHeroCard(
    language: AppLanguage,
    isDayTime: Boolean,
    gregorian: String,
    hijri: String,
    sindhiDesi: String,
    onHeroClick: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val bgBrush = if (isDayTime) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to EmeraldDark,
                0.58f to EmeraldPrimary,
                1.0f to Color(0xFF0A4929)
            )
        )
    } else {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF031F10),
                0.56f to EmeraldDark,
                1.0f to Color(0xFF0A3D22)
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.72f)),
        shadowElevation = 3.dp,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onHeroClick)
            .testTag("home_hero_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
        ) {
            // Soft translucent silhouette of Moen jo Daro, Sukkur Bridge & Indus River
            SindhLandmarksSilhouette(
                modifier = Modifier
                    .matchParentSize()
                    .align(Alignment.BottomCenter),
                silhouetteColor = Color(0xFF021C0E),
                bridgeHighlightColor = GoldBright,
                riverTopColor = Color(0xFF073A1F).copy(alpha = 0.55f),
                riverBottomColor = Color(0xFF021C0E).copy(alpha = 0.72f),
                horizonGlowColor = GoldAccent,
                horizonGlowAlpha = if (isDayTime) 0.22f else 0.14f,
                goldRimAlpha = 0.40f,
                compactMode = true
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                // Thin Ajrak-inspired gold accent strip across top border
                AjrakAccentStrip(
                    height = 4.dp,
                    backgroundColor = EmeraldDark,
                    goldColor = GoldBright
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp)
                ) {
                    // Row 1: Greeting + Day/Night status & Language toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            // Day / Night status pill
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = Color.Black.copy(alpha = 0.28f),
                                border = BorderStroke(0.8.dp, GoldBright.copy(alpha = 0.42f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDayTime) Icons.Filled.WbSunny else Icons.Filled.NightsStay,
                                        contentDescription = if (isDayTime) "Daytime" else "Nighttime",
                                        tint = GoldBright,
                                        modifier = Modifier.size(13.dp)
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
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.5.sp
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = AppText.heroTitle(language),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 27.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        // Accessible language switch chip
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleLanguage)
                                .testTag("hero_language_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldAccent
                            ) {
                                Text(
                                    text = if (language == AppLanguage.SINDHI) "English" else "سنڌي",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Row 2: Compact Triple Date bar (English | Hijri | Sindhi Desi month)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = "Today's date",
                                tint = GoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = gregorian,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "•",
                                color = GoldAccent.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = hijri,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldBright.copy(alpha = 0.95f),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "•",
                                color = GoldAccent.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = sindhiDesi,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    // Footer row with subtle golden Sindhi tagline
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "سنڌو درياھه • موهن جو دڙو • سکر پل" else "Indus • Moen jo Daro • Sukkur",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "سنڌ ھڪ آهي ۽ ھڪ رھندي",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = modifier.height(118.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AjrakAccentStrip(height = 3.5.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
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

private fun categoryVisual(category: ExamCategoryId): Pair<ImageVector, Color> = when (category) {
    ExamCategoryId.STS -> Icons.Filled.Star to GoldAccent
    ExamCategoryId.SPSC -> Icons.Filled.Security to AccentEnglish
    ExamCategoryId.SINDH_POLICE -> Icons.Filled.LocalPolice to AccentNavy
    ExamCategoryId.TEACHING -> Icons.Filled.School to EmeraldPrimary
    ExamCategoryId.IBA_SUKKUR -> Icons.Filled.AccountBalance to AccentEnglish
    ExamCategoryId.OTHER_GOVT -> Icons.Filled.Groups to AccentOrange
}
