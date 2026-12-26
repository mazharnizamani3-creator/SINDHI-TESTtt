package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.ExamCategoryId
import com.example.data.ExamCategoryItem
import com.example.data.ExamTestItem
import com.example.data.TestsCatalogUiState
import com.example.ui.AppText
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AccentEnglish
import com.example.ui.theme.AccentNavy
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoBlueDark
import com.example.ui.theme.BentoGold
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.RoyalEmerald

@Composable
fun TestsHubScreen(
    language: AppLanguage,
    pastPapersCount: Int,
    catalogState: TestsCatalogUiState,
    scheduledMocks: List<com.example.data.ScheduledMockItem> = emptyList(),
    onJoinScheduledMock: (com.example.data.ScheduledMockItem) -> Unit = {},
    onRefreshCatalog: () -> Unit,
    onOpenTestDetail: (ExamTestItem) -> Unit,
    onStartDailyQuiz: () -> Unit,
    onOpenMockTest: () -> Unit,
    onOpenPastPapers: () -> Unit,
    onOpenAiGenerator: () -> Unit,
    onOpenCategory: (ExamCategoryId) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val expandedMap = remember(catalogState.bundle.categories) {
        mutableStateMapOf<String, Boolean>().apply {
            catalogState.bundle.categories.forEach { cat ->
                put(cat.id, cat.defaultExpanded)
            }
        }
    }

    val filteredCategories = remember(catalogState.bundle.categories, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            catalogState.bundle.categories
        } else {
            catalogState.bundle.categories.mapNotNull { cat ->
                val catMatches = cat.titleEn.lowercase().contains(q) ||
                    cat.titleSd.contains(q) ||
                    cat.subtitleEn.lowercase().contains(q) ||
                    cat.subtitleSd.contains(q)
                val matchingTests = cat.tests.filter { t ->
                    t.code.lowercase().contains(q) ||
                        t.titleEn.lowercase().contains(q) ||
                        t.titleSd.contains(q) ||
                        t.subtitleEn.lowercase().contains(q)
                }
                when {
                    catMatches -> cat
                    matchingTests.isNotEmpty() -> cat.copy(tests = matchingTests)
                    else -> null
                }
            }
        }
    }

    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("tests_hub_screen")
    ) {
        // Curved Emerald Header with Overlapping Elevated Rounded Search Bar
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                color = EmeraldPrimary,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)
                            )
                        )
                        .padding(top = statusTopPadding + 10.dp, bottom = 34.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            EnglishText(
                                text = "Test Center",
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            SindhiText(
                                text = "امتحانن ۽ ٽيسٽن جو مرڪز",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(
                            onClick = onRefreshCatalog,
                            enabled = !catalogState.isSyncing,
                            modifier = Modifier.testTag("tests_sync_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Sync Tests",
                                tint = GoldBright
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Elevated Rounded Search Bar Overlapping Curved Header Bottom Edge
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .offset(y = 24.dp)
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, CreamOutline)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tests_search_input"),
                    placeholder = {
                        EnglishText(
                            text = "Search Exams...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search tests",
                            tint = EmeraldPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(26.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sync status chip
            item {
                SyncStatusStrip(
                    language = language,
                    isSyncing = catalogState.isSyncing,
                    isSyncedRemote = catalogState.isSyncedRemote,
                    updatedAt = catalogState.bundle.updatedAt
                )
            }

            // Upcoming / Live Scheduled Mock Test Card (Admin-controlled)
            val activeScheduled = scheduledMocks.filter { it.active }
            if (activeScheduled.isNotEmpty()) {
                val upcoming = activeScheduled.first()
                item {
                    val isLive = upcoming.startEpochMs <= 0L || System.currentTimeMillis() >= upcoming.startEpochMs
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldDark,
                        border = BorderStroke(1.4.dp, GoldBright),
                        shadowElevation = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tests_scheduled_mock_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(100),
                                    color = if (isLive) GoldBright else Color.White.copy(alpha = 0.16f)
                                ) {
                                    EnglishText(
                                        text = if (isLive) "LIVE SCHEDULED MOCK" else "UPCOMING MOCK TEST",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isLive) EmeraldDark else GoldBright,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                EnglishText(
                                    text = "${upcoming.questionCount} MCQs • ${upcoming.durationMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            EnglishText(
                                text = upcoming.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            EnglishText(
                                text = "${upcoming.subjectCategory} • ${upcoming.dateTimeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldBright,
                                fontWeight = FontWeight.Medium
                            )
                            Button(
                                onClick = { onJoinScheduledMock(upcoming) },
                                enabled = isLive,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    disabledContainerColor = Color.White.copy(alpha = 0.18f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tests_join_scheduled_mock_button")
                            ) {
                                EnglishText(
                                    text = if (isLive) "Join Test Now" else "Starts on ${upcoming.dateTimeLabel}",
                                    color = if (isLive) EmeraldDark else Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // 4 Vibrant Vertical Quick-Action Cards (Mock Tests | Daily Quiz | AI Generator | Past Papers)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VerticalQuickActionCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tests_mock_card"),
                        icon = Icons.Filled.EmojiEvents,
                        label = "Mock\nTests",
                        gradientColors = listOf(RoyalEmerald, EmeraldPrimary),
                        onClick = onOpenMockTest
                    )
                    VerticalQuickActionCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tests_daily_quiz_card"),
                        icon = Icons.Filled.Quiz,
                        label = "Daily\nQuiz",
                        gradientColors = listOf(BentoBlue, BentoBlueDark),
                        onClick = onStartDailyQuiz
                    )
                    VerticalQuickActionCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tests_ai_generator_card"),
                        icon = Icons.Filled.AutoAwesome,
                        label = "AI Question\nGenerator",
                        gradientColors = listOf(Color(0xFFD5A937), BentoGold),
                        onClick = onOpenAiGenerator
                    )
                    VerticalQuickActionCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tests_past_papers_card"),
                        icon = Icons.Filled.Description,
                        label = "Past\nPapers",
                        gradientColors = listOf(Color(0xFF7E52B5), BentoPurple),
                        onClick = onOpenPastPapers
                    )
                }
            }

            // Flagship Teaching Tests Featured List (PST, JEST, EST)
            val featuredTeachingTests = catalogState.bundle.categories
                .firstOrNull { it.id.equals("TEACHING", ignoreCase = true) }
                ?.tests
                ?.filter { test ->
                    searchQuery.isBlank() ||
                        test.code.contains(searchQuery.trim(), ignoreCase = true) ||
                        test.titleEn.contains(searchQuery.trim(), ignoreCase = true) ||
                        test.titleSd.contains(searchQuery.trim())
                }
                ?.take(3)
                .orEmpty()

            if (featuredTeachingTests.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EnglishText(
                            text = "Teaching Tests",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenCategory(ExamCategoryId.TEACHING) }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            EnglishText(
                                text = "View All",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "View all teaching tests",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                items(featuredTeachingTests, key = { "featured_${it.id}" }) { test ->
                    FlagshipTeachingRowCard(
                        test = test,
                        onClick = { onOpenTestDetail(test) }
                    )
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) {
                            "مکيه امتحانن جون ڪيٽيگريون (6)"
                        } else {
                            "Main Examination Categories (6)"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = GoldAccent.copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "تفصيل لاءِ ٽيپ ڪريو" else "Tap for syllabus",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Shimmer skeleton while actively syncing remote JSON
            if (catalogState.isSyncing && catalogState.bundle.categories.isEmpty()) {
                items(3) {
                    ShimmerCategorySkeletonCard()
                }
            } else if (catalogState.isSyncing) {
                item {
                    ShimmerSyncBar()
                }
            }

            // 6 Main Expandable Categories
            items(
                items = filteredCategories,
                key = { it.id }
            ) { category ->
                val isExpanded = if (searchQuery.isNotBlank()) true else (expandedMap[category.id] ?: category.defaultExpanded)
                ExpandableExamCategoryCard(
                    category = category,
                    language = language,
                    isExpanded = isExpanded,
                    onToggleExpand = {
                        expandedMap[category.id] = !(expandedMap[category.id] ?: category.defaultExpanded)
                    },
                    onOpenTestDetail = onOpenTestDetail,
                    onQuickPractice = {
                        onOpenCategory(category.resolveCategoryId())
                    }
                )
            }

            if (!catalogState.isSyncing && filteredCategories.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (language == AppLanguage.SINDHI) {
                                    "ڪو به امتحان يا ٽيسٽ نه مليو"
                                } else {
                                    "No matching exams or tests found"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SyncStatusStrip(
    language: AppLanguage,
    isSyncing: Boolean,
    isSyncedRemote: Boolean,
    updatedAt: String
) {
    val bgColor = when {
        isSyncing -> GoldAccent.copy(alpha = 0.16f)
        isSyncedRemote -> EmeraldBright.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }
    val fgColor = when {
        isSyncing -> GoldDeep
        isSyncedRemote -> EmeraldPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when {
        isSyncing -> Icons.Filled.Refresh
        isSyncedRemote -> Icons.Filled.CloudDone
        else -> Icons.Filled.CloudOff
    }
    val label = when {
        isSyncing -> if (language == AppLanguage.SINDHI) "GitHub تان اپڊيٽ چيڪ ٿي رهيو آهي..." else "Syncing latest tests from GitHub..."
        isSyncedRemote -> if (language == AppLanguage.SINDHI) "آن لائين سنڪ ٿيل • $updatedAt" else "Live synced • Updated $updatedAt"
        else -> if (language == AppLanguage.SINDHI) "آف لائين ريڊي (لوڪل tests.json)" else "Offline ready • Local tests.json"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(0.8.dp, fgColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = fgColor,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandableExamCategoryCard(
    category: ExamCategoryItem,
    language: AppLanguage,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenTestDetail: (ExamTestItem) -> Unit,
    onQuickPractice: () -> Unit
) {
    val categoryEnum = category.resolveCategoryId()
    val (icon, tint) = hubCategoryVisual(categoryEnum)
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "expand_arrow"
    )
    val isTeachingCategory = category.id.equals("TEACHING", ignoreCase = true)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isExpanded) 1.3.dp else 1.dp,
            color = if (isExpanded) GoldAccent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_category_card_${category.id.lowercase()}")
    ) {
        Column {
            if (isExpanded) {
                AjrakAccentStrip(height = 3.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
            }
            // Category Header Row
            val headerInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = headerInteraction,
                        indication = ripple(bounded = true),
                        onClick = onToggleExpand
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("exam_category_toggle_${category.id.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isTeachingCategory) {
                                Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary))
                            } else {
                                Brush.linearGradient(listOf(tint.copy(alpha = 0.16f), tint.copy(alpha = 0.08f)))
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.title(language),
                        tint = if (isTeachingCategory) GoldBright else tint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EnglishText(
                            text = category.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (category.badge.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isTeachingCategory) GoldAccent.copy(alpha = 0.25f) else tint.copy(alpha = 0.14f)
                            ) {
                                EnglishText(
                                    text = category.badge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = if (isTeachingCategory) EmeraldDark else tint,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    if (category.titleSd.isNotBlank()) {
                        SindhiText(
                            text = category.titleSd,
                            style = MaterialTheme.typography.labelLarge,
                            color = tint,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    EnglishText(
                        text = category.subtitleEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = EmeraldPrimary,
                    modifier = Modifier
                        .size(26.dp)
                        .rotate(arrowRotation)
                )
            }

            // Expandable Body
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isTeachingCategory && category.tests.size > 1) {
                        // Clean 2-column grid of the 5 Teaching Test cards (PST, JEST, EST, JST, HST)
                        val rows = category.tests.chunked(2)
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { test ->
                                    TeachingTestGridCard(
                                        test = test,
                                        language = language,
                                        onClick = { onOpenTestDetail(test) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    // Balanced partner card on the 5th test (HST) -> Quick Teaching Quiz
                                    QuickPracticeGridCard(
                                        language = language,
                                        onClick = onQuickPractice,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    } else {
                        // Sub-test rows for STS, SPSC, Sindh Police, IBA Sukkur, Other Govt Jobs
                        category.tests.forEach { test ->
                            ExamSubTestCard(
                                test = test,
                                language = language,
                                onOpenDetail = { onOpenTestDetail(test) },
                                onQuickPractice = onQuickPractice
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeachingTestGridCard(
    test: ExamTestItem,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "press_scale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = EmeraldPrimary.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.30f)),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("teaching_test_card_${test.code.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldPrimary
                ) {
                    Text(
                        text = test.code,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (test.badge.isNotBlank()) {
                    Text(
                        text = test.badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldDeep,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                }
            }
            if (test.titleSd.isNotBlank()) {
                SindhiText(
                    text = test.titleSd,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            EnglishText(
                text = test.titleEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(100),
                    color = GoldAccent.copy(alpha = 0.20f)
                ) {
                    EnglishText(
                        text = "${test.totalMarks} Marks • ${test.durationMinutes}m",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = EmeraldDark,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickPracticeGridCard(
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "press_scale_quick"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.1.dp, GoldAccent),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("teaching_quick_practice_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(GoldAccent.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = if (language == AppLanguage.SINDHI) "فوري تدريسي ڪوئز" else "Teaching Practice Quiz",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2,
                minLines = 2
            )
            Text(
                text = if (language == AppLanguage.SINDHI) "مکس MCQs شروع ڪريو" else "Start mixed MCQs →",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 10.5.sp
                )
            )
        }
    }
}

@Composable
private fun ExamSubTestCard(
    test: ExamTestItem,
    language: AppLanguage,
    onOpenDetail: () -> Unit,
    onQuickPractice: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "press_scale_sub"
    )

    Surface(
        onClick = onOpenDetail,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("exam_test_item_${test.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldPrimary
                ) {
                    Text(
                        text = test.code,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (test.titleSd.isNotBlank()) {
                        SindhiText(
                            text = test.titleSd,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    EnglishText(
                        text = test.titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = EmeraldPrimary.copy(alpha = 0.12f)
                        ) {
                            EnglishText(
                                text = "${test.totalMarks} Marks • ${test.durationMinutes}m",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = GoldAccent.copy(alpha = 0.22f)
                        ) {
                            EnglishText(
                                text = "Pass ${test.passingMarks}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = GoldDeep,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = EmeraldPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenDetail,
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) "نصاب ۽ تفصيل" else "Syllabus & Guide",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = onQuickPractice,
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, GoldAccent),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) "مشق شروع ڪريو" else "Practice MCQs",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = EmeraldDark,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ShimmerSyncBar() {
    val brush = rememberShimmerBrush()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(brush)
    )
}

@Composable
private fun ShimmerCategorySkeletonCard() {
    val brush = rememberShimmerBrush()
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(brush)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(11.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(brush)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(78.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(brush)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(78.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(brush)
                )
            }
        }
    }
}

@Composable
private fun rememberShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    return Brush.linearGradient(
        colors = listOf(base.copy(alpha = 0.55f), highlight, base.copy(alpha = 0.55f)),
        start = Offset(translate - 240f, 0f),
        end = Offset(translate, 120f)
    )
}

@Composable
fun LibraryHubScreen(
    language: AppLanguage,
    scienceNotesCount: Int,
    lecturesCount: Int,
    bookmarkedCount: Int,
    onOpenScienceNotes: () -> Unit,
    onOpenGrammarNotes: () -> Unit = {},
    onOpenLectures: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenIslamicWeather: () -> Unit,
    onOpenAiTutor: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("library_hub_screen")
    ) {
        EmeraldHeaderBar(
            title = if (language == AppLanguage.SINDHI) "نوٽس ۽ لائبريري" else "Notes & Library"
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) "مضمون وار نوٽس" else "Subject-Wise Notes",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = GoldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "وڌيڪ مضمون جلد" else "Expandable Hub",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldDeep,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            item {
                HubListBanner(
                    title = if (language == AppLanguage.SINDHI) "سنڌي-انگريزي گريمر" else "Sindhi-English Grammar",
                    subtitle = if (language == AppLanguage.SINDHI) {
                        "باب 1: ٻولي ۽ گريمر • باب 2: اسم (مڪمل جدولن سان)"
                    } else {
                        "Ch 1: Language & Grammar • Ch 2: Noun (Bilingual Tables)"
                    },
                    icon = Icons.Filled.Translate,
                    accent = GoldDeep,
                    onClick = onOpenGrammarNotes,
                    testTag = "library_grammar_notes_card"
                )
            }
            item {
                HubListBanner(
                    title = AppText.scienceNotesTitle(language),
                    subtitle = "$scienceNotesCount Chapters • STBB Class 6–10",
                    icon = Icons.Filled.Science,
                    accent = EmeraldPrimary,
                    onClick = onOpenScienceNotes,
                    testTag = "library_science_notes_card"
                )
            }
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldPrimary.copy(alpha = 0.06f),
                    border = BorderStroke(0.8.dp, EmeraldPrimary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) {
                            "ايندڙ نوٽس: گريمر باب 3+ (Pronoun, Verb)، سنڌي ادب، رياضي ۽ جنرل نالج جلد شامل ڪيا ويندا."
                        } else {
                            "Upcoming expandable subjects: Grammar Ch 3+ (Pronoun, Verb), Sindhi, Mathematics & General Knowledge."
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 17.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
            item {
                Text(
                    text = if (language == AppLanguage.SINDHI) "وڌيڪ وسيلا" else "More Resources",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            item {
                HubListBanner(
                    title = AppText.lecturesTitle(language),
                    subtitle = "${AppText.lecturesSubtitle(language)} • $lecturesCount",
                    icon = Icons.Filled.PlayCircleOutline,
                    accent = EmeraldMid,
                    onClick = onOpenLectures,
                    testTag = "library_lectures_card"
                )
            }
            item {
                HubListBanner(
                    title = AppText.favoriteQuestionsMenu(language),
                    subtitle = "$bookmarkedCount ${if (language == AppLanguage.SINDHI) "محفوظ سوال" else "Saved MCQs"}",
                    icon = Icons.Filled.Bookmark,
                    accent = GoldDeep,
                    onClick = onOpenBookmarks,
                    testTag = "library_bookmarks_card"
                )
            }
            item {
                HubListBanner(
                    title = AppText.islamicWeatherTitle(language),
                    subtitle = AppText.islamicWeatherSubtitle(language),
                    icon = Icons.Filled.Mosque,
                    accent = GoldAccent,
                    onClick = onOpenIslamicWeather,
                    testTag = "library_islamic_weather_card"
                )
            }
            item {
                HubListBanner(
                    title = AppText.aiTutorTitle(language),
                    subtitle = AppText.aiTutorSubtitle(language),
                    icon = Icons.Filled.AutoAwesome,
                    accent = EmeraldPrimary,
                    onClick = onOpenAiTutor,
                    testTag = "library_ai_tutor_card"
                )
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun CompactQuickBanner(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    isHighlight: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isHighlight) EmeraldDark else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isHighlight) 1.2.dp else 1.dp,
            color = if (isHighlight) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        modifier = modifier.heightIn(min = 76.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isHighlight) GoldAccent.copy(alpha = 0.24f) else accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isHighlight) GoldBright else accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (isHighlight) GoldBright else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 18.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isHighlight) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 14.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HubActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "tile_press"
    )
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .heightIn(min = 128.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AjrakAccentStrip(height = 3.5.dp, backgroundColor = accent, goldColor = GoldBright)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = GoldBright, modifier = Modifier.size(23.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        lineHeight = 18.sp
                    ),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    ),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HubListBanner(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column {
            AjrakAccentStrip(height = 3.5.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (accent == GoldAccent) GoldDeep else accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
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

private fun hubCategoryVisual(category: ExamCategoryId): Pair<ImageVector, Color> = when (category) {
    ExamCategoryId.TEACHING -> Icons.Filled.School to EmeraldPrimary
    ExamCategoryId.STS -> Icons.Filled.Star to GoldDeep
    ExamCategoryId.SPSC -> Icons.Filled.Security to AccentEnglish
    ExamCategoryId.SINDH_POLICE -> Icons.Filled.LocalPolice to AccentNavy
    ExamCategoryId.IBA_SUKKUR -> Icons.Filled.AccountBalance to AccentEnglish
    ExamCategoryId.OTHER_GOVT -> Icons.Filled.Groups to AccentOrange
}

@Composable
private fun VerticalQuickActionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradientColors))
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.White.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label.replace("\n", " "),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            EnglishText(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 13.5.sp
                ),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun FlagshipTeachingRowCard(
    test: ExamTestItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("flagship_teaching_${test.code.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BentoBlue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = test.code,
                    tint = BentoBlue,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                EnglishText(
                    text = test.code,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
                EnglishText(
                    text = "Education Dept.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExamMetaBadge(
                        text = test.badge.ifBlank { "BPS-14" },
                        bg = EmeraldPrimary.copy(alpha = 0.12f),
                        fg = EmeraldPrimary
                    )
                    ExamMetaBadge(
                        text = "${test.totalMarks} Marks",
                        bg = BentoBlue.copy(alpha = 0.12f),
                        fg = BentoBlue
                    )
                    ExamMetaBadge(
                        text = "${test.durationMinutes} Min",
                        bg = Color(0xFFD97706).copy(alpha = 0.14f),
                        fg = Color(0xFFB45309)
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open ${test.code}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ExamMetaBadge(
    text: String,
    bg: Color,
    fg: Color
) {
    Surface(
        shape = RoundedCornerShape(100),
        color = bg
    ) {
        EnglishText(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = fg,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

