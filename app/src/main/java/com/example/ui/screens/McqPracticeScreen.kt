package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
    val progress by animateFloatAsState(
        targetValue = qNumber.toFloat() / total.toFloat(),
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "quiz_progress"
    )
    val isExamMode = quizState.isScheduledExamMode
    val selectedIndex = question?.let { quizState.selectedAnswers[it.id] }
    val answered = selectedIndex != null

    // Session streak tracking (counts consecutive correct answers up to current question, never double counts)
    val currentStreak = remember(quizState.selectedAnswers, quizState.questions) {
        var streak = 0
        for (q in quizState.questions) {
            val ans = quizState.selectedAnswers[q.id] ?: continue
            if (ans == q.correctIndex) streak++ else streak = 0
        }
        streak
    }
    var bestStreak by remember { mutableIntStateOf(0) }
    LaunchedEffect(currentStreak) {
        if (currentStreak > bestStreak) bestStreak = currentStreak
    }

    val maxPerQ = if (quizState.perQuestionTimerEnabled) {
        quizState.perQuestionDurationSeconds.coerceAtLeast(10)
    } else 30
    val secsLeft = if (quizState.perQuestionTimerEnabled) {
        quizState.perQuestionSecondsLeft.coerceIn(0, maxPerQ)
    } else quizState.remainingSeconds.coerceAtLeast(0)
    val isUrgent = quizState.perQuestionTimerEnabled && secsLeft <= 5 && !answered
    val ringTargetFraction = if (quizState.perQuestionTimerEnabled) {
        (secsLeft.toFloat() / maxPerQ.toFloat()).coerceIn(0f, 1f)
    } else {
        val totalLimit = (quizState.config?.durationSeconds ?: 1200).coerceAtLeast(1)
        (secsLeft.toFloat() / totalLimit.toFloat()).coerceIn(0f, 1f)
    }

    val pulseTransition = rememberInfiniteTransition(label = "mcq_timer_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isUrgent) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mcq_pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("mcq_practice_screen")
    ) {
        // Curved Flagship Emerald Gradient Header with subtle Ajrak watermark, Circular Ring Timer & Streak Chip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val step = 36.dp.toPx()
                val r = 10.dp.toPx()
                val stroke = Stroke(width = 1.dp.toPx())
                var y = 0f
                var row = 0
                while (y < size.height + step) {
                    var x = if (row % 2 == 0) 0f else step / 2f
                    while (x < size.width + step) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(x, y - r)
                            lineTo(x + r, y)
                            lineTo(x, y + r)
                            lineTo(x - r, y)
                            close()
                        }
                        drawPath(path, color = Color(0xFFD4AF37).copy(alpha = 0.08f), style = stroke)
                        drawCircle(color = Color(0xFFD4AF37).copy(alpha = 0.06f), radius = 2.dp.toPx(), center = Offset(x, y))
                        x += step
                    }
                    y += step * 0.72f
                    row++
                }
            }
            Column(
                modifier = Modifier.padding(top = topInset + 8.dp, bottom = 16.dp, start = 8.dp, end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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

                    // Question Counter Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(0.9.dp, GoldBright.copy(alpha = 0.55f))
                    ) {
                        EnglishText(
                            text = "Q $qNumber/$total",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    // Live Streak Chip (hidden in Scheduled Exam Mode to prevent revealing right/wrong answers)
                    if (isExamMode) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldAccent.copy(alpha = 0.22f),
                            border = BorderStroke(0.9.dp, GoldBright),
                            modifier = Modifier.testTag("quiz_exam_mode_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Exam Mode",
                                    tint = GoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                EnglishText(
                                    text = "Exam Mode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (currentStreak > 0) GoldAccent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.10f),
                            border = BorderStroke(
                                0.9.dp,
                                if (currentStreak > 0) GoldBright else Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.testTag("quiz_streak_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = "Answer Streak",
                                    tint = if (currentStreak > 0) GoldBright else Color.White.copy(alpha = 0.65f),
                                    modifier = Modifier.size(15.dp)
                                )
                                EnglishText(
                                    text = "$currentStreak Streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentStreak > 0) GoldBright else Color.White.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Animated Circular Ring Countdown Timer
                    CircularRingTimer(
                        fraction = ringTargetFraction,
                        label = if (quizState.perQuestionTimerEnabled) "${secsLeft}s" else formatShortTimer(secsLeft),
                        isUrgent = isUrgent,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                            .testTag("per_question_timer_bar")
                    )

                    // Bookmark Button (48.dp touch target)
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
                    verticalArrangement = Arrangement.spacedBy(5.dp)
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
                            color = Color.White.copy(alpha = 0.88f),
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
                if (!isExamMode && selectedIndex != null && selectedIndex != question.correctIndex) {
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
                // Elevated Gold-Accent Cream / White Question Card (Strict RTL/LTR & Zero Duplication)
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color(0xFFFFFDF8)
                    ),
                    border = BorderStroke(
                        1.6.dp,
                        if (darkTheme) GoldAccent.copy(alpha = 0.65f) else GoldAccent.copy(alpha = 0.85f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Subtle Warm Gold accent strip at top of question card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(GoldDeep, GoldBright, GoldAccent, GoldDeep)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GoldAccent.copy(alpha = 0.16f),
                                    border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.5f))
                                ) {
                                    EnglishText(
                                        text = "Question $qNumber",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (darkTheme) GoldBright else GoldDeep,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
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
                            }

                            StrictBilingualStack(
                                firstText = question.questionSd,
                                secondText = question.questionEn,
                                preferSindhiFirst = language == AppLanguage.SINDHI,
                                sindhiStyle = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 32.sp,
                                    fontSize = 20.sp
                                ),
                                englishStyle = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 25.sp
                                ),
                                primaryColor = MaterialTheme.colorScheme.onSurface,
                                secondaryColor = MaterialTheme.colorScheme.onSurface,
                                showDivider = true,
                                dividerColor = CreamOutline.copy(alpha = 0.55f)
                            )
                        }
                    }
                }

                // 4 Animated Rounded Option Cards (A, B, C, D)
                val sdOptions = listOf(question.optionASd, question.optionBSd, question.optionCSd, question.optionDSd)
                val enOptions = listOf(question.optionAEn, question.optionBEn, question.optionCEn, question.optionDEn)
                for (idx in 0 until 4) {
                    val optSd = sdOptions.getOrElse(idx) { "" }.trim()
                    val optEn = enOptions.getOrElse(idx) { "" }.trim()
                    val isCorrectOption = idx == question.correctIndex
                    val isSelected = selectedIndex == idx

                    val popScale by animateFloatAsState(
                        targetValue = when {
                            isExamMode -> if (isSelected) 1.015f else 1f
                            answered && isCorrectOption -> 1.025f
                            answered && isSelected && !isCorrectOption -> 0.985f
                            else -> 1f
                        },
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
                        label = "option_pop_$idx"
                    )
                    val offsetX = if (!isExamMode && answered && isSelected && !isCorrectOption) shakeX.value else 0f

                    val targetBorderColor = when {
                        isExamMode -> if (isSelected) EmeraldPrimary else if (darkTheme) MaterialTheme.colorScheme.outline.copy(alpha = 0.55f) else CreamOutline
                        !answered -> if (darkTheme) MaterialTheme.colorScheme.outline.copy(alpha = 0.55f) else CreamOutline
                        isCorrectOption -> EmeraldPrimary
                        isSelected && !isCorrectOption -> AjrakRed
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    }
                    val borderColor by animateColorAsState(
                        targetValue = targetBorderColor,
                        animationSpec = tween(220),
                        label = "option_border_$idx"
                    )

                    val targetBgColor = when {
                        isExamMode -> if (isSelected) EmeraldPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
                        !answered -> MaterialTheme.colorScheme.surface
                        isCorrectOption -> if (darkTheme) EmeraldPrimary.copy(alpha = 0.32f) else EmeraldLightContainer.copy(alpha = 0.72f)
                        isSelected && !isCorrectOption -> if (darkTheme) AjrakRedDark.copy(alpha = 0.45f) else AjrakRed.copy(alpha = 0.13f)
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                    }
                    val bgColor by animateColorAsState(
                        targetValue = targetBgColor,
                        animationSpec = tween(220),
                        label = "option_bg_$idx"
                    )

                    val targetBadgeBg = when {
                        isExamMode -> if (isSelected) EmeraldPrimary else if (darkTheme) Color(0xFF2B3A35) else Color(0xFF1F2B27)
                        answered && isCorrectOption -> EmeraldPrimary
                        answered && isSelected && !isCorrectOption -> AjrakRed
                        else -> if (darkTheme) Color(0xFF2B3A35) else Color(0xFF1F2B27)
                    }
                    val badgeBg by animateColorAsState(
                        targetValue = targetBadgeBg,
                        animationSpec = tween(200),
                        label = "option_badge_$idx"
                    )

                    Surface(
                        onClick = {
                            if (isExamMode) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectOption(idx)
                            } else if (!answered) {
                                haptics.performHapticFeedback(
                                    if (idx == question.correctIndex) HapticFeedbackType.TextHandleMove
                                    else HapticFeedbackType.LongPress
                                )
                                onSelectOption(idx)
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = bgColor,
                        shadowElevation = if ((isExamMode && isSelected) || (!isExamMode && answered && (isCorrectOption || isSelected))) 4.dp else 1.5.dp,
                        border = BorderStroke(
                            width = if ((isExamMode && isSelected) || (!isExamMode && answered && (isCorrectOption || isSelected))) 2.dp else 1.dp,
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
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(badgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    !isExamMode && answered && isCorrectOption -> Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Correct",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    !isExamMode && answered && isSelected && !isCorrectOption -> Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Wrong",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    else -> EnglishText(
                                        text = letters.getOrElse(idx) { "" },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isExamMode && isSelected) Color.White else GoldBright,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            StrictBilingualStack(
                                firstText = optSd,
                                secondText = optEn,
                                preferSindhiFirst = language == AppLanguage.SINDHI,
                                sindhiStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if ((isExamMode && isSelected) || (!isExamMode && answered && (isCorrectOption || isSelected))) FontWeight.Bold else FontWeight.Medium
                                ),
                                englishStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if ((isExamMode && isSelected) || (!isExamMode && answered && (isCorrectOption || isSelected))) FontWeight.Bold else FontWeight.Medium
                                ),
                                primaryColor = MaterialTheme.colorScheme.onSurface,
                                secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                secondaryScaleDown = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Clean Explanation Reveal Box after answering (hidden in Scheduled Exam Mode)
                AnimatedVisibility(
                    visible = answered && !isExamMode,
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
                                    val expTextColor = if (darkTheme) Color(0xFFFFE590) else ExplanationTextDark
                                    StrictBilingualStack(
                                        firstText = question.explanationSd,
                                        secondText = question.explanationEn,
                                        preferSindhiFirst = language == AppLanguage.SINDHI,
                                        sindhiStyle = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                                        englishStyle = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                        primaryColor = expTextColor,
                                        secondaryColor = expTextColor,
                                        showDivider = true,
                                        dividerColor = (if (darkTheme) DarkExplanationBorder else ExplanationBorder).copy(alpha = 0.45f)
                                    )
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
                            text = if (qNumber == total) {
                                if (isExamMode) "Submit Exam" else "Submit"
                            } else "Next",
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

@Composable
private fun CircularRingTimer(
    fraction: Float,
    label: String,
    isUrgent: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (fraction.coerceIn(0f, 1f)) * 360f,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "timer_ring_sweep"
    )
    val ringColor by animateColorAsState(
        targetValue = if (isUrgent) AjrakRed else GoldBright,
        animationSpec = tween(220),
        label = "timer_ring_color"
    )
    val trackColor = Color.White.copy(alpha = 0.22f)
    val bgFill = if (isUrgent) AjrakRed.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.24f)

    Box(
        modifier = modifier.size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 3.6.dp.toPx()
            val inset = strokePx / 2f + 1.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            drawCircle(
                color = bgFill,
                radius = (size.minDimension - inset * 2f) / 2f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        EnglishText(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = if (label.length > 4) 9.5.sp else 11.5.sp),
            color = if (isUrgent) Color.White else GoldBright,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

/**
 * Strictly separates Sindhi (RTL) and English (LTR) lines while preventing duplicate
 * rendering when both fields hold the same text (or when English text was placed in
 * the Sindhi field). Ensures '?' and punctuation stay on the right side for English.
 */
@Composable
private fun StrictBilingualStack(
    firstText: String,
    secondText: String,
    preferSindhiFirst: Boolean,
    sindhiStyle: androidx.compose.ui.text.TextStyle,
    englishStyle: androidx.compose.ui.text.TextStyle,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    showDivider: Boolean = false,
    dividerColor: Color = CreamOutline.copy(alpha = 0.5f),
    secondaryScaleDown: Boolean = false
) {
    val lines = remember(firstText, secondText, preferSindhiFirst) {
        val rawCandidates = if (preferSindhiFirst) listOf(firstText, secondText) else listOf(secondText, firstText)
        val seen = LinkedHashSet<String>()
        buildList {
            for (raw in rawCandidates) {
                val clean = raw.trim()
                if (clean.isBlank()) continue
                val key = normalizeForDedup(clean)
                if (seen.add(key)) {
                    add(clean to hasSindhiScript(clean))
                }
            }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (showDivider) 8.dp else 2.dp)
    ) {
        lines.forEachIndexed { idx, (text, isSindhi) ->
            if (idx > 0 && showDivider) {
                HorizontalDivider(color = dividerColor)
            }
            val color = if (idx == 0) primaryColor else secondaryColor
            val baseStyle = if (isSindhi) sindhiStyle else englishStyle
            val finalStyle = if (idx > 0 && secondaryScaleDown) {
                baseStyle.copy(
                    fontSize = (baseStyle.fontSize.value * 0.84f).sp,
                    fontWeight = FontWeight.Normal
                )
            } else {
                baseStyle
            }
            if (isSindhi) {
                SindhiText(
                    text = text,
                    style = finalStyle,
                    color = color,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                EnglishText(
                    text = text,
                    style = finalStyle,
                    color = color,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun hasSindhiScript(text: String): Boolean =
    text.any { ch -> ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF' }

private fun normalizeForDedup(text: String): String =
    text.trim().replace(Regex("\\s+"), " ").lowercase()

private fun formatShortTimer(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return if (mins >= 60) "${mins / 60}h${mins % 60}m" else "%02d:%02d".format(mins, secs)
}

private fun formatTimer(seconds: Int): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) "%02d:%02d:%02d".format(hrs, mins, secs)
    else "%02d:%02d".format(mins, secs)
}

