package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.QuestionEntity
import com.example.ui.ActiveQuizState
import com.example.ui.AiExplanationUiState
import com.example.ui.AppText
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedDark
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.DarkExplanationBorder
import com.example.ui.theme.DarkExplanationSurface
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExplanationBorder
import com.example.ui.theme.ExplanationTextDark
import com.example.ui.theme.ExplanationYellow
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.WrongRed
import kotlin.math.roundToInt

@Composable
fun McqPracticeScreen(
    language: AppLanguage,
    darkTheme: Boolean,
    quizState: ActiveQuizState,
    aiExplanationState: AiExplanationUiState,
    onSelectOption: (Int) -> Unit,
    onPreviousQuestion: () -> Unit = {},
    onSkipQuestion: () -> Unit = {},
    onNextQuestion: () -> Unit,
    onToggleBookmark: () -> Unit,
    onExplainWithAi: (QuestionEntity, Int?) -> Unit,
    onOpenSettings: () -> Unit,
    onExitConfirmed: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler { showExitDialog = true }

    val question = quizState.currentQuestion
    val total = quizState.questions.size.coerceAtLeast(1)
    val qNumber = (quizState.currentIndex + 1).coerceIn(1, total)
    val progress = qNumber.toFloat() / total.toFloat()
    val selectedIndex = question?.let { quizState.selectedAnswers[it.id] }
    val answered = selectedIndex != null

    val maxPerQ = if (quizState.perQuestionTimerEnabled) {
        quizState.perQuestionDurationSeconds.coerceAtLeast(10)
    } else 30
    val secsLeft = if (quizState.perQuestionTimerEnabled) {
        quizState.perQuestionSecondsLeft.coerceIn(0, maxPerQ)
    } else quizState.remainingSeconds.coerceAtLeast(0)
    val isUrgent = quizState.perQuestionTimerEnabled && secsLeft <= 5 && !answered

    val pulseTransition = rememberInfiniteTransition(label = "mcq_timer_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isUrgent) 0.55f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mcq_pulse_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("mcq_practice_screen")
    ) {
        // Modern Flagship Emerald Gradient Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
                .padding(top = topInset + 8.dp, bottom = 14.dp, start = 8.dp, end = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { showExitDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mcq_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Exit Quiz",
                            tint = Color.White
                        )
                    }

                    // Question Counter
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, GoldBright.copy(alpha = 0.55f))
                    ) {
                        EnglishText(
                            text = "Q $qNumber/$total",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Animated Countdown Timer Pill (turns Ajrak Red in last 5s)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isUrgent) AjrakRed else Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(
                            1.dp,
                            if (isUrgent) GoldBright else GoldBright.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .graphicsLayer { alpha = pulseAlpha }
                            .testTag("per_question_timer_bar")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "Countdown Timer",
                                tint = if (isUrgent) Color.White else GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            EnglishText(
                                text = if (quizState.perQuestionTimerEnabled) "${secsLeft}s" else formatTimer(secsLeft),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isUrgent) Color.White else GoldBright,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Bookmark Icon Button
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bookmark_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (question?.isBookmarked == true) GoldBright.copy(alpha = 0.24f)
                                    else Color.White.copy(alpha = 0.14f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (question?.isBookmarked == true) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark Question",
                                tint = if (question?.isBookmarked == true) GoldBright else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Horizontal Progress Bar inside header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = GoldBright,
                        trackColor = Color.White.copy(alpha = 0.22f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EnglishText(
                            text = quizState.config?.titleEn?.ifBlank { "Smart Sindh Mock Exam" } ?: "Smart Sindh Quiz",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (quizState.negativeMarkingEnabled) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AjrakRed
                            ) {
                                EnglishText(
                                    text = "-0.25 Neg",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (quizState.isLoading || question == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
        } else {
            val letters = listOf("A", "B", "C", "D")
            val shakeX = remember(question.id) { Animatable(0f) }
            LaunchedEffect(selectedIndex) {
                if (selectedIndex != null && selectedIndex != question.correctIndex) {
                    listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f).forEach { target ->
                        shakeX.animateTo(target, animationSpec = tween(40))
                    }
                }
            }

            // Scrollable Question + Options + Explanation Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Elevated Cream / White Question Card (Strict RTL/LTR Separation)
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color(0xFFFFFDF8)
                    ),
                    border = BorderStroke(1.2.dp, if (darkTheme) GoldAccent.copy(alpha = 0.45f) else CreamOutline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (question.isPastPaper && question.pastPaperYear != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldPrimary.copy(alpha = 0.12f),
                                border = BorderStroke(0.8.dp, EmeraldPrimary.copy(alpha = 0.35f))
                            ) {
                                EnglishText(
                                    text = "Past Paper ${question.pastPaperYear}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (question.questionSd.isNotBlank()) {
                            SindhiText(
                                text = question.questionSd,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 32.sp,
                                    fontSize = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (question.questionSd.isNotBlank() && question.questionEn.isNotBlank()) {
                            HorizontalDivider(color = CreamOutline.copy(alpha = 0.55f))
                        }
                        if (question.questionEn.isNotBlank()) {
                            EnglishText(
                                text = question.questionEn,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 25.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 4 Large Rounded Option Cards (A, B, C, D)
                val sdOptions = listOf(question.optionASd, question.optionBSd, question.optionCSd, question.optionDSd)
                val enOptions = listOf(question.optionAEn, question.optionBEn, question.optionCEn, question.optionDEn)
                for (idx in 0 until 4) {
                    val optSd = sdOptions.getOrElse(idx) { "" }.trim()
                    val optEn = enOptions.getOrElse(idx) { "" }.trim()
                    val isCorrectOption = idx == question.correctIndex
                    val isSelected = selectedIndex == idx

                    val popScale by animateFloatAsState(
                        targetValue = if (answered && isCorrectOption) 1.02f else 1f,
                        animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f),
                        label = "option_pop_$idx"
                    )
                    val offsetX = if (answered && isSelected && !isCorrectOption) shakeX.value else 0f

                    val borderColor = when {
                        !answered -> if (darkTheme) MaterialTheme.colorScheme.outline.copy(alpha = 0.55f) else CreamOutline
                        isCorrectOption -> EmeraldPrimary
                        isSelected && !isCorrectOption -> AjrakRed
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    }

                    val bgColor = when {
                        !answered -> MaterialTheme.colorScheme.surface
                        isCorrectOption -> if (darkTheme) EmeraldPrimary.copy(alpha = 0.30f) else EmeraldLightContainer.copy(alpha = 0.65f)
                        isSelected && !isCorrectOption -> if (darkTheme) AjrakRedDark.copy(alpha = 0.45f) else AjrakRed.copy(alpha = 0.12f)
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                    }

                    val badgeBg = when {
                        answered && isCorrectOption -> EmeraldPrimary
                        answered && isSelected && !isCorrectOption -> AjrakRed
                        else -> if (darkTheme) Color(0xFF2B3A35) else Color(0xFF1F2B27)
                    }

                    Surface(
                        onClick = {
                            if (!answered) {
                                haptics.performHapticFeedback(
                                    if (idx == question.correctIndex) HapticFeedbackType.TextHandleMove
                                    else HapticFeedbackType.LongPress
                                )
                                onSelectOption(idx)
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = bgColor,
                        shadowElevation = if (answered && isCorrectOption) 4.dp else 1.dp,
                        border = BorderStroke(
                            width = if (answered && (isCorrectOption || isSelected)) 2.dp else 1.dp,
                            color = borderColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(offsetX.roundToInt(), 0) }
                            .graphicsLayer {
                                scaleX = popScale
                                scaleY = popScale
                            }
                            .testTag("option_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(badgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    answered && isCorrectOption -> Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Correct",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    answered && isSelected && !isCorrectOption -> Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Wrong",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    else -> EnglishText(
                                        text = letters.getOrElse(idx) { "" },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (language == AppLanguage.SINDHI && optSd.isNotBlank()) {
                                    SindhiText(
                                        text = optSd,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (answered && (isCorrectOption || isSelected)) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (optEn.isNotBlank() && optEn != optSd) {
                                        EnglishText(
                                            text = optEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else {
                                    EnglishText(
                                        text = optEn.ifBlank { optSd },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (answered && (isCorrectOption || isSelected)) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (optSd.isNotBlank() && optSd != optEn) {
                                        SindhiText(
                                            text = optSd,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Clean Explanation Reveal Box after answering (Strict RTL / LTR separation)
                AnimatedVisibility(
                    visible = answered,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (darkTheme) DarkExplanationSurface else ExplanationYellow,
                            border = BorderStroke(
                                1.2.dp,
                                if (darkTheme) DarkExplanationBorder else ExplanationBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explanation_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = "Explanation",
                                    tint = GoldDeep,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    EnglishText(
                                        text = if (selectedIndex == question.correctIndex) "Correct Answer!" else "Explanation",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selectedIndex == question.correctIndex) EmeraldPrimary else AjrakRed,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    if (question.explanationSd.isNotBlank()) {
                                        SindhiText(
                                            text = question.explanationSd,
                                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                                            color = if (darkTheme) Color(0xFFFFE590) else ExplanationTextDark,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (question.explanationSd.isNotBlank() && question.explanationEn.isNotBlank()) {
                                        HorizontalDivider(
                                            color = (if (darkTheme) DarkExplanationBorder else ExplanationBorder).copy(alpha = 0.45f)
                                        )
                                    }
                                    if (question.explanationEn.isNotBlank()) {
                                        EnglishText(
                                            text = question.explanationEn,
                                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                            color = if (darkTheme) Color(0xFFFFE590) else ExplanationTextDark,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        // Explain with AI (100% Free)
                        val aiText = aiExplanationState.explanations[question.id]
                        val isAiLoading = aiExplanationState.loadingQuestionId == question.id
                        val aiError = aiExplanationState.errors[question.id]

                        if (aiText == null) {
                            Surface(
                                onClick = { if (!isAiLoading) onExplainWithAi(question, selectedIndex) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (darkTheme) EmeraldDark else EmeraldPrimary,
                                border = BorderStroke(1.2.dp, GoldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("explain_with_ai_button")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (isAiLoading) {
                                        CircularProgressIndicator(
                                            color = GoldBright,
                                            strokeWidth = 2.2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = AppText.explainingWithAi(language),
                                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = GoldBright,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = AppText.explainWithAi(language),
                                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }

                        if (aiError != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                border = BorderStroke(1.dp, WrongRed.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = WrongRed, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = aiError, style = MaterialTheme.typography.bodyMedium.copy(color = WrongRed))
                                    }
                                    if (aiError.contains("Settings", ignoreCase = true) || aiError.contains("سيٽنگز")) {
                                        TextButton(onClick = onOpenSettings, modifier = Modifier.align(Alignment.End)) {
                                            Text(AppText.openSettingsAction(language))
                                        }
                                    }
                                }
                            }
                        }

                        if (aiText != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.3.dp, GoldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_explanation_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        EnglishText(
                                            text = AppText.aiTutorTitle(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = EmeraldPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = aiText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 23.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Modern Fixed Bottom Action Bar: Previous | Skip | Next / Submit
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 14.dp,
                            end = 14.dp,
                            top = 10.dp,
                            bottom = bottomInset + 10.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPreviousQuestion,
                        enabled = quizState.currentIndex > 0,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        border = BorderStroke(
                            1.dp,
                            if (quizState.currentIndex > 0) EmeraldPrimary.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("previous_question_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        EnglishText(
                            text = "Prev",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (quizState.currentIndex > 0) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onSkipQuestion,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("skip_question_button")
                    ) {
                        EnglishText(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("next_question_button")
                    ) {
                        EnglishText(
                            text = if (qNumber == total) "Submit" else "Next",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(if (language == AppLanguage.SINDHI) "ٽيسٽ بند ڪريو؟" else "Exit Practice?")
            },
            text = {
                Text(
                    if (language == AppLanguage.SINDHI) {
                        "ڇا توهان واقعي هي ٽيسٽ ڇڏي واپس وڃڻ چاهيو ٿا؟"
                    } else {
                        "Are you sure you want to leave this test session?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onExitConfirmed()
                    }
                ) {
                    Text(if (language == AppLanguage.SINDHI) "ها، واپس وڃو" else "Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(if (language == AppLanguage.SINDHI) "جاري رکو" else "Continue")
                }
            }
        )
    }
}

private fun formatTimer(seconds: Int): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) "%02d:%02d:%02d".format(hrs, mins, secs)
    else "%02d:%02d".format(mins, secs)
}
