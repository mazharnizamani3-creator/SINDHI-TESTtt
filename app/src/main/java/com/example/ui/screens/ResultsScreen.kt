package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.QuizReviewItem
import com.example.data.TestAttemptEntity
import com.example.ui.AppText
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed
import java.util.Locale

@Composable
fun ResultsScreen(
    language: AppLanguage,
    attempt: TestAttemptEntity?,
    finalScore: Double = (attempt?.correctCount ?: 0).toDouble(),
    timedOutCount: Int = 0,
    mistakesSavedCount: Int = 0,
    reviewItems: List<QuizReviewItem> = emptyList(),
    isScheduledExamMode: Boolean = false,
    resultAnnouncementLabel: String = "",
    onTryAgain: () -> Unit,
    onOpenHistory: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    if (isScheduledExamMode) {
        val announcementText = resultAnnouncementLabel.trim()
            .ifBlank { "the scheduled announcement date" }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldDark)))
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .testTag("exam_submitted_confirmation_screen"),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF8)),
                border = BorderStroke(2.dp, GoldAccent),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Test Submitted",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                    EnglishText(
                        text = "Submission Received",
                        style = MaterialTheme.typography.headlineSmall,
                        color = EmeraldDark,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    EnglishText(
                        text = "Thank you! Your test has been submitted successfully. Your result will be announced on $announcementText and forwarded to your registered email.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF2B3531),
                        textAlign = TextAlign.Center
                    )
                    com.example.ui.components.SindhiText(
                        text = "مهرباني! توهان جي ٽيسٽ ڪاميابي سان جمع ٿي وئي آهي. توهان جو نتيجو مقرر تاريخ تي سڀني اميدوارن سان گڏ ظاهر ڪيو ويندو ۽ رجسٽرڊ اي ميل تي موڪليو ويندو.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldPrimary,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GoldAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                    ) {
                        EnglishText(
                            text = "Status: Pending Announcement",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldDeep,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onBackHome,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("exam_submitted_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        EnglishText(
                            text = "Back to Home",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
        return
    }
    val context = LocalContext.current
    var showReviewDialog by remember { mutableStateOf(false) }

    val total = attempt?.totalQuestions ?: 0
    val correct = attempt?.correctCount ?: 0
    val wrong = attempt?.wrongCount ?: 0
    val percentage = attempt?.percentage ?: 0
    val durationSeconds = attempt?.durationSeconds ?: 0
    val timeFormatted = "%02d:%02d".format(Locale.US, durationSeconds / 60, durationSeconds % 60)
    val scoreFormatted = if (finalScore % 1.0 == 0.0) {
        "${finalScore.toInt()} / $total"
    } else {
        String.format(Locale.US, "%.2f / %d", finalScore, total)
    }

    val sweepProgress = remember { Animatable(0f) }
    LaunchedEffect(percentage) {
        sweepProgress.animateTo(
            targetValue = percentage / 100f,
            animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
        )
    }
    val displayedPct = (sweepProgress.value * 100f).toInt().coerceIn(0, 100)

    val confettiTransition = rememberInfiniteTransition(label = "confetti_fall")
    val confettiPhase by confettiTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 3600, easing = LinearEasing)),
        label = "confetti_y"
    )

    val shareScoreCard: () -> Unit = {
        val title = attempt?.let { if (language == AppLanguage.SINDHI) it.titleSd else it.titleEn }
            ?: "Sindh Test Preparation"
        val shareText = buildString {
            append("سنڌ ٽيسٽ تياري — Score Card\n")
            append("Test: $title\n")
            append("Score: $scoreFormatted ($percentage%)\n")
            append("Correct: $correct | Wrong: $wrong | Timed Out: $timedOutCount\n")
            append("Time Taken: $timeFormatted\n")
            append("Learn • Practice • Succeed")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            setPackage("com.whatsapp")
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            val fallback = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                },
                "Share Score Card"
            )
            runCatching { context.startActivity(fallback) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldDark)))
            .testTag("results_screen")
    ) {
        // Lightweight falling confetti animation when scoring 70%+
        if (percentage >= 70) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                val particles = listOf(
                    0.08f to GoldAccent, 0.16f to GoldBright, 0.25f to EmeraldBright,
                    0.35f to Color.White, 0.48f to GoldAccent, 0.58f to GoldBright,
                    0.67f to EmeraldBright, 0.78f to GoldAccent, 0.87f to GoldBright,
                    0.93f to Color.White, 0.12f to EmeraldBright, 0.72f to GoldAccent
                )
                particles.forEachIndexed { idx, (xFrac, color) ->
                    val yOffset = ((confettiPhase + idx * 0.13f) % 1f) * size.height
                    val center = Offset(size.width * xFrac, yOffset)
                    if (idx % 2 == 0) {
                        drawRect(
                            color = color.copy(alpha = 0.85f),
                            topLeft = center,
                            size = Size(8.dp.toPx(), 13.dp.toPx())
                        )
                    } else {
                        drawCircle(
                            color = color.copy(alpha = 0.9f),
                            radius = 4.5.dp.toPx(),
                            center = center
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Image(
                painter = painterResource(id = R.drawable.ic_trophy_gold),
                contentDescription = "Golden Trophy",
                modifier = Modifier.size(width = 138.dp, height = 112.dp)
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldDark,
                border = BorderStroke(1.5.dp, GoldAccent),
                shadowElevation = 6.dp,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = AppText.fullResult(language),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 26.dp, vertical = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Animated Score Ring + Count-up Percentage
                    Box(
                        modifier = Modifier.size(156.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(
                                color = Color(0xFFE5ECE7),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = stroke
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(GoldAccent, EmeraldBright, EmeraldPrimary, GoldAccent)
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * sweepProgress.value,
                                useCenter = false,
                                style = stroke
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$displayedPct%",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = scoreFormatted,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Correct / Wrong / Timed Out / Time Taken stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatBadge(
                            label = AppText.correctLabel(language),
                            value = "$correct",
                            color = EmeraldBright
                        )
                        StatBadge(
                            label = AppText.wrongLabel(language),
                            value = "$wrong",
                            color = WrongRed
                        )
                        StatBadge(
                            label = if (language == AppLanguage.SINDHI) "ٽائيم آئوٽ" else "Timed Out",
                            value = "$timedOutCount",
                            color = GoldDeep
                        )
                        StatBadge(
                            label = if (language == AppLanguage.SINDHI) "وقت" else "Time",
                            value = timeFormatted,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Result Message Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldLightContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppText.resultBannerMessage(language, percentage),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (mistakesSavedCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WrongRed.copy(alpha = 0.08f),
                            border = BorderStroke(0.8.dp, WrongRed.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = WrongRed, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (language == AppLanguage.SINDHI) {
                                        "$mistakesSavedCount غلط/ٽائيم آئوٽ سوال غلطين جي نوٽ بڪ ۾ محفوظ ٿيا"
                                    } else {
                                        "$mistakesSavedCount wrong/timed-out MCQs saved to Mistake Notebook"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = WrongRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Review Answers + Share Score Card Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showReviewDialog = true },
                            enabled = reviewItems.isNotEmpty(),
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldDark,
                                contentColor = GoldBright
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("review_answers_button")
                        ) {
                            Icon(Icons.Filled.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.SINDHI) "جواب چيڪ" else "Review Answers",
                                maxLines = 1,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = shareScoreCard,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = EmeraldDark
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("share_score_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.SINDHI) "شيئر ڪريو" else "Share Score",
                                maxLines = 1,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onTryAgain,
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("try_again_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppText.tryAgain(language),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenHistory,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("view_results_history_button")
                        ) {
                            Icon(Icons.Filled.BarChart, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppText.saveResult(language), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onBackHome,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("back_home_button")
                        ) {
                            Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppText.goHome(language), maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = {
                Text(if (language == AppLanguage.SINDHI) "جوابن جو جائزو" else "Review Answers (${reviewItems.size})")
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(reviewItems) { idx, item ->
                        val options = item.question.options(language)
                        val statusColor = when {
                            item.isCorrect -> EmeraldBright
                            item.isTimedOut -> GoldDeep
                            else -> WrongRed
                        }
                        val statusLabel = when {
                            item.isCorrect -> if (language == AppLanguage.SINDHI) "صحيح" else "Correct"
                            item.isTimedOut -> if (language == AppLanguage.SINDHI) "ٽائيم آئوٽ" else "Timed Out"
                            else -> if (language == AppLanguage.SINDHI) "غلط" else "Wrong"
                        }
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Q${idx + 1}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                    Text(statusLabel, color = statusColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                }
                                val qText = item.question.questionText(language)
                                val qIsSindhi = qText.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
                                if (qIsSindhi) {
                                    SindhiText(
                                        text = qText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                } else {
                                    EnglishText(
                                        text = qText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (item.selectedOptionIndex != null && !item.isCorrect) {
                                    val selectedOpt = options.getOrElse(item.selectedOptionIndex) { "-" }
                                    val selIsSindhi = selectedOpt.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
                                    if (selIsSindhi) {
                                        SindhiText(
                                            text = "You: $selectedOpt",
                                            color = WrongRed,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    } else {
                                        EnglishText(
                                            text = "You: $selectedOpt",
                                            color = WrongRed,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                val correctOpt = options.getOrElse(item.question.correctIndex) { "" }
                                val corIsSindhi = correctOpt.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
                                if (corIsSindhi) {
                                    SindhiText(
                                        text = "✓ $correctOpt",
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                } else {
                                    EnglishText(
                                        text = "✓ $correctOpt",
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                val expText = item.question.explanationText(language)
                                if (expText.isNotBlank()) {
                                    val expIsSindhi = expText.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' }
                                    if (expIsSindhi) {
                                        SindhiText(
                                            text = expText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        EnglishText(
                                            text = expText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text(if (language == AppLanguage.SINDHI) "بند ڪريو" else "Close")
                }
            }
        )
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
