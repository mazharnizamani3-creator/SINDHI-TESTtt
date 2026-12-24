package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.MockQuizItem
import com.example.data.QuizDifficulty
import com.example.data.QuizzesCatalogUiState
import com.example.data.SubjectId
import com.example.ui.AppText
import com.example.ui.components.AiTutorFab
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AccentComputer
import com.example.ui.theme.AccentGK
import com.example.ui.theme.AccentIslamiat
import com.example.ui.theme.AccentMath
import com.example.ui.theme.AccentScience
import com.example.ui.theme.AccentSindhi
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicsScreen(
    language: AppLanguage,
    questionCountsBySubject: Map<String, Int>,
    quizzesCatalogState: QuizzesCatalogUiState = QuizzesCatalogUiState(),
    mistakeCount: Int = 0,
    onRefreshQuizzes: () -> Unit = {},
    onStartMockQuiz: (MockQuizItem, Boolean) -> Unit = { _, _ -> },
    onStartMistakes: () -> Unit = {},
    onClearMistakes: () -> Unit = {},
    onBack: () -> Unit,
    onSelectSubject: (SubjectId, Boolean, Boolean, QuizDifficulty?) -> Unit,
    onStartRandomPractice: (Boolean, Boolean) -> Unit = { _, _ -> },
    onStartMockTest: () -> Unit,
    onOpenAiGenerator: () -> Unit,
    onOpenAiTutor: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDifficulty by remember { mutableStateOf<QuizDifficulty?>(null) }
    var perQuestionTimerEnabled by remember { mutableStateOf(false) }
    var negativeMarkingEnabled by remember { mutableStateOf(false) }
    var selectedQuizFilter by remember { mutableStateOf("All") }

    val mockFilters = remember {
        listOf("All", "PST", "JEST", "EST", "JST", "HST", "STS/SPSC", "Sindh Police")
    }

    val filteredQuizzes = remember(quizzesCatalogState.bundle.quizzes, selectedQuizFilter) {
        if (selectedQuizFilter == "All") {
            quizzesCatalogState.bundle.quizzes
        } else {
            quizzesCatalogState.bundle.quizzes.filter {
                it.categoryBadge.equals(selectedQuizFilter, ignoreCase = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("topics_screen")
        ) {
            EmeraldHeaderBar(
                title = if (language == AppLanguage.SINDHI) "مشق ۽ ماڪ ٽيسٽ" else "Practice & Mock Tests",
                onBackClick = onBack,
                roundedBottom = false,
                trailingContent = {
                    IconButton(
                        onClick = onRefreshQuizzes,
                        enabled = !quizzesCatalogState.isSyncing,
                        modifier = Modifier.testTag("topics_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Sync / Refresh Data",
                            tint = GoldBright
                        )
                    }
                }
            )

            // 2-Tab Selector: Subjects | Online Mock Tests
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = EmeraldPrimary,
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTab),
                        color = GoldAccent
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("practice_tab_subjects"),
                    text = {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "مضمون (8)" else "Subjects (8)",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("practice_tab_mock_tests"),
                    text = {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "آن لائين ماڪ ٽيسٽ" else "Online Mock Tests",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                )
            }

            if (selectedTab == 0) {
                // TAB 1: Subject-wise MCQ System (8 core subjects)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .align(Alignment.CenterHorizontally)
                ) {
                    PullToRefreshBox(
                        isRefreshing = quizzesCatalogState.isSyncing,
                        onRefresh = onRefreshQuizzes,
                        modifier = Modifier.weight(1f)
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!quizzesCatalogState.parseError.isNullOrBlank()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFFEE2E2),
                                        border = BorderStroke(1.dp, Color(0xFFDC2626)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = quizzesCatalogState.parseError,
                                            color = Color(0xFF991B1B),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                            // Mistake Notebook quick access
                        item {
                            MistakeNotebookCard(
                                language = language,
                                mistakeCount = mistakeCount,
                                onPracticeMistakes = onStartMistakes,
                                onClearMistakes = onClearMistakes
                            )
                        }

                        // Practice Controls Card (Difficulty + Random + 15s Timer + Negative Marking)
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = selectedDifficulty == null,
                                            onClick = { selectedDifficulty = null },
                                            label = { Text(if (language == AppLanguage.SINDHI) "سڀ" else "All") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldPrimary,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                        QuizDifficulty.entries.forEach { diff ->
                                            FilterChip(
                                                selected = selectedDifficulty == diff,
                                                onClick = { selectedDifficulty = diff },
                                                label = { Text(if (language == AppLanguage.SINDHI) diff.labelSd else diff.labelEn) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = EmeraldPrimary,
                                                    selectedLabelColor = Color.White
                                                )
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Filled.Timer, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = if (language == AppLanguage.SINDHI) "15 سيڪنڊ ٽائيمر" else "15s Timer",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                        Switch(
                                            checked = perQuestionTimerEnabled,
                                            onCheckedChange = { perQuestionTimerEnabled = it },
                                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary),
                                            modifier = Modifier.testTag("practice_15s_timer_toggle")
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (language == AppLanguage.SINDHI) "منفي مارڪنگ (-0.25)" else "Negative Marking (-0.25)",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        Switch(
                                            checked = negativeMarkingEnabled,
                                            onCheckedChange = { negativeMarkingEnabled = it },
                                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = WrongRed),
                                            modifier = Modifier.testTag("practice_negative_marking_toggle")
                                        )
                                    }

                                    Surface(
                                        onClick = { onStartRandomPractice(perQuestionTimerEnabled, negativeMarkingEnabled) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = GoldAccent.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, GoldAccent),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("random_practice_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Filled.Shuffle, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (language == AppLanguage.SINDHI) "مکس رينڊم مشق شروع ڪريو" else "Start Random Mixed Practice",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = EmeraldDark,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 8 Core Subjects
                        items(SubjectId.entries) { subject ->
                            val count = questionCountsBySubject[subject.name] ?: 0
                            SubjectRowCard(
                                subject = subject,
                                language = language,
                                questionCount = count,
                                onClick = {
                                    onSelectSubject(
                                        subject,
                                        perQuestionTimerEnabled,
                                        negativeMarkingEnabled,
                                        selectedDifficulty
                                    )
                                }
                            )
                        }

                            item { Spacer(modifier = Modifier.height(60.dp)) }
                        }
                    }

                    // Bottom action buttons: AI MCQ Generator + Full Mock Test
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenAiGenerator,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.3.dp, GoldAccent),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldDark,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("topics_ai_generator_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.SINDHI) "AI سوال" else "AI MCQs",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onStartMockTest,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1.25f)
                                .height(50.dp)
                                .testTag("boost_prep_button")
                        ) {
                            Text(
                                text = AppText.boostPrep(language),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            } else {
                // TAB 2: Online Mock Tests Hub (quizzes.json + Pull-to-refresh + Filter chips)
                PullToRefreshBox(
                    isRefreshing = quizzesCatalogState.isSyncing,
                    onRefresh = onRefreshQuizzes,
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .align(Alignment.TopCenter),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Filter chips
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                mockFilters.forEach { filter ->
                                    val selected = selectedQuizFilter == filter
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedQuizFilter = filter },
                                        label = {
                                            Text(
                                                text = filter,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldPrimary,
                                            selectedLabelColor = GoldBright
                                        ),
                                        modifier = Modifier.testTag("mock_filter_${filter.lowercase().replace("/", "_").replace(" ", "_")}")
                                    )
                                }
                            }
                        }

                        if (!quizzesCatalogState.parseError.isNullOrBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFFEE2E2),
                                    border = BorderStroke(1.dp, Color(0xFFDC2626)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = quizzesCatalogState.parseError,
                                        color = Color(0xFF991B1B),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (quizzesCatalogState.isSyncing && quizzesCatalogState.bundle.quizzes.isEmpty()) {
                            items(4) {
                                MockTestShimmerCard()
                            }
                        } else {
                            items(filteredQuizzes, key = { it.id }) { quiz ->
                                OnlineMockTestCard(
                                    quiz = quiz,
                                    language = language,
                                    onStart = { onStartMockQuiz(quiz, quiz.negativeMarking) }
                                )
                            }
                        }

                        if (!quizzesCatalogState.isSyncing && filteredQuizzes.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) {
                                            "هن فلٽر لاءِ ڪوبه ماڪ ٽيسٽ نه مليو"
                                        } else {
                                            "No mock tests available for $selectedQuizFilter"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(24.dp)
                                    )
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(76.dp)) }
                    }
                }
            }
        }

        AiTutorFab(
            label = AppText.aiTutorTitle(language),
            onClick = onOpenAiTutor,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 74.dp)
        )
    }
}

@Composable
private fun MistakeNotebookCard(
    language: AppLanguage,
    mistakeCount: Int,
    onPracticeMistakes: () -> Unit,
    onClearMistakes: () -> Unit
) {
    Surface(
        onClick = onPracticeMistakes,
        shape = RoundedCornerShape(16.dp),
        color = if (mistakeCount > 0) WrongRed.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, if (mistakeCount > 0) WrongRed.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mistake_notebook_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (mistakeCount > 0) WrongRed.copy(alpha = 0.16f) else EmeraldPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = if (mistakeCount > 0) WrongRed else EmeraldPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (language == AppLanguage.SINDHI) "غلطين جي نوٽ بڪ ($mistakeCount)" else "Mistake Notebook ($mistakeCount)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (language == AppLanguage.SINDHI) {
                        if (mistakeCount > 0) "غلط ۽ ٽائيم آئوٽ سوال ٻيهر حل ڪريو" else "غلط سوال پاڻمرادو هتي محفوظ ٿيندا"
                    } else {
                        if (mistakeCount > 0) "Tap to revise wrong & timed-out MCQs" else "Wrong answers auto-save here for review"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            if (mistakeCount > 0) {
                IconButton(onClick = onClearMistakes) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Clear mistakes",
                        tint = WrongRed
                    )
                }
            }
        }
    }
}

@Composable
private fun OnlineMockTestCard(
    quiz: MockQuizItem,
    language: AppLanguage,
    onStart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, if (quiz.isLive) GoldAccent else EmeraldPrimary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("online_mock_card_${quiz.id}")
    ) {
        Column {
            AjrakAccentStrip(
                height = 3.5.dp,
                backgroundColor = EmeraldDark,
                goldColor = if (quiz.isLive) GoldBright else GoldAccent
            )
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmeraldPrimary
                    ) {
                        Text(
                            text = quiz.categoryBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GoldAccent.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = quiz.difficultyLabel(language),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (quiz.isLive) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = WrongRed
                        ) {
                            Text(
                                text = "● LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else if (quiz.isNew) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = EmeraldBright
                        ) {
                            Text(
                                text = "NEW",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Text(
                    text = quiz.title(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = buildString {
                            append("${quiz.questions.size} ${if (language == AppLanguage.SINDHI) "سوال" else "MCQs"} • 15s/Q")
                            if (quiz.negativeMarking) append(" • -0.25")
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Button(
                        onClick = onStart,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_mock_btn_${quiz.id}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (language == AppLanguage.SINDHI) "ٽيسٽ شروع" else "Start Test",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MockTestShimmerCard() {
    val transition = rememberInfiniteTransition(label = "mock_shimmer")
    val x by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "mock_shimmer_x"
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val brush = Brush.linearGradient(
        colors = listOf(base.copy(alpha = 0.5f), MaterialTheme.colorScheme.surface, base.copy(alpha = 0.5f)),
        start = Offset(x - 240f, 0f),
        end = Offset(x, 120f)
    )
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(modifier = Modifier.fillMaxWidth(0.45f).height(16.dp).clip(RoundedCornerShape(6.dp)).background(brush))
            Box(modifier = Modifier.fillMaxWidth(0.85f).height(18.dp).clip(RoundedCornerShape(6.dp)).background(brush))
            Box(modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(10.dp)).background(brush))
        }
    }
}

@Composable
private fun SubjectRowCard(
    subject: SubjectId,
    language: AppLanguage,
    questionCount: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SubjectIconBadge(subject = subject)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.title(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = "${subject.subtitle(language)} • $questionCount MCQs",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open ${subject.titleEn}",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SubjectIconBadge(subject: SubjectId) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        when (subject) {
            SubjectId.ENGLISH -> Image(
                painter = painterResource(id = R.drawable.ic_flag_uk),
                contentDescription = "English flag",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 36.dp, height = 26.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            SubjectId.PAKISTAN_STUDIES -> Image(
                painter = painterResource(id = R.drawable.ic_flag_pakistan),
                contentDescription = "Pakistan flag",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 36.dp, height = 26.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            SubjectId.SINDHI -> Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = "Sindhi",
                tint = AccentSindhi,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.GENERAL_KNOWLEDGE -> Icon(
                imageVector = Icons.Filled.Public,
                contentDescription = "General Knowledge",
                tint = AccentGK,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.MATHEMATICS -> Icon(
                imageVector = Icons.Filled.Calculate,
                contentDescription = "Mathematics",
                tint = AccentMath,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.SCIENCE -> Icon(
                imageVector = Icons.Filled.Science,
                contentDescription = "Science",
                tint = AccentScience,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.COMPUTER -> Icon(
                imageVector = Icons.Filled.Computer,
                contentDescription = "Computer",
                tint = AccentComputer,
                modifier = Modifier.size(30.dp)
            )

            SubjectId.ISLAMIAT -> Icon(
                imageVector = Icons.Filled.Mosque,
                contentDescription = "Islamiat",
                tint = AccentIslamiat,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
