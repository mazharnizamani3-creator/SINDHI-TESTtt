package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.PastPaperQuestion
import com.example.data.PastPaperSection
import com.example.data.PastPapersCatalog
import com.example.data.PastPapersRepository
import com.example.data.QuestionEntity
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.components.DeveloperSignatureFooter
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmerald
import kotlinx.coroutines.launch

@Composable
fun PastPapersScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onStartPaperQuiz: (titleEn: String, titleSd: String, questions: List<QuestionEntity>) -> Unit,
    onShowToast: (String) -> Unit = {}
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var allQuestions by remember { mutableStateOf(PastPapersRepository.loadAll(context)) }
    var selectedSection by remember { mutableStateOf(PastPaperSection.ALL) }
    var isSyncing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val loadedWithAssets = PastPapersRepository.loadAllWithAssets(context)
        if (loadedWithAssets.isNotEmpty()) {
            allQuestions = loadedWithAssets
        }
    }

    val filteredQuestions = remember(allQuestions, selectedSection) {
        if (selectedSection == PastPaperSection.ALL) allQuestions
        else allQuestions.filter { it.section == selectedSection }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("past_papers_screen")
    ) {
        // Curved Deep Emerald Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            color = EmeraldPrimary,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = statusTopPadding + 8.dp, start = 8.dp, end = 8.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("past_papers_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        EnglishText(
                            text = "PST & JEST Past Papers",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        SindhiText(
                            text = "گذريل پيپرز — پي ايس ٽي ۽ جي اي ايس ٽي",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(
                        enabled = !isSyncing,
                        onClick = {
                            scope.launch {
                                isSyncing = true
                                val (ok, updated) = PastPapersRepository.syncFromGitHub(context)
                                allQuestions = updated
                                isSyncing = false
                                onShowToast(
                                    if (ok) "Synced ${updated.size} past paper questions"
                                    else "Offline — showing saved past papers"
                                )
                            }
                        },
                        modifier = Modifier.testTag("past_papers_sync_button")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = GoldBright,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = "Sync Past Papers",
                                tint = GoldBright
                            )
                        }
                    }
                }
                AjrakBorderStrip(height = 8.dp, backgroundColor = EmeraldDark, accentColor = GoldBright)
            }
        }

        // Subject Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PastPaperSection.entries.forEach { sec ->
                FilterChip(
                    selected = selectedSection == sec,
                    onClick = { selectedSection = sec },
                    label = {
                        EnglishText(
                            text = sec.titleEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedSection == sec) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Start Paper Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EmeraldDark,
                    border = BorderStroke(1.2.dp, GoldAccent),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldAccent.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            EnglishText(
                                text = "${selectedSection.titleEn} (${filteredQuestions.size} Qs)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            EnglishText(
                                text = "Includes 256+ solved MCQs offline & online",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                        Button(
                            onClick = {
                                if (filteredQuestions.isNotEmpty()) {
                                    onStartPaperQuiz(
                                        "Past Paper: ${selectedSection.titleEn}",
                                        "گذريل پيپر: ${selectedSection.titleSd}",
                                        filteredQuestions.map { it.toQuestionEntity() }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("past_papers_start_quiz_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EmeraldDark)
                            Spacer(Modifier.width(4.dp))
                            EnglishText("Start", color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Reading Comprehension Passage Card for English / All
            if (selectedSection == PastPaperSection.ALL || selectedSection == PastPaperSection.ENGLISH) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = GoldAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                EnglishText(
                                    text = "Reading Comprehension Passage (PST / JEST)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            EnglishText(
                                text = PastPapersCatalog.READING_PASSAGE_EN,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SindhiText(
                                text = PastPapersCatalog.READING_PASSAGE_SD,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Past Paper Question Cards with Expandable Answer & Explanation
            itemsIndexed(filteredQuestions, key = { _, item -> item.id }) { idx, q ->
                PastPaperQuestionCard(number = idx + 1, item = q)
            }

            item {
                DeveloperSignatureFooter(modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun PastPaperQuestionCard(
    number: Int,
    item: PastPaperQuestion
) {
    var showAnswer by remember { mutableStateOf(false) }

    val isQuestionRtl = remember(item.questionEn) { containsArabicOrSindhi(item.questionEn) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showAnswer = !showAnswer }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(100),
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    val labelText = "${item.examLabel} • ${item.section.titleEn}"
                    if (containsArabicOrSindhi(labelText)) {
                        SindhiText(
                            text = item.examLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    } else {
                        EnglishText(
                            text = labelText,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EnglishText(
                        text = if (showAnswer) "Hide Answer" else "View Answer",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (showAnswer) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (isQuestionRtl) {
                SindhiText(
                    text = "$number. ${item.questionSd}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            } else {
                EnglishText(
                    text = "$number. ${item.questionEn}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                if (item.questionSd.isNotBlank() && item.questionSd != item.questionEn) {
                    SindhiText(
                        text = item.questionSd,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Options A-D
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                item.optionsEn.forEachIndexed { optIdx, optText ->
                    val letter = ('A' + optIdx).toString()
                    val isCorrect = optIdx == item.correctIndex
                    val highlight = showAnswer && isCorrect
                    val isOptRtl = containsArabicOrSindhi(optText)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (highlight) EmeraldPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (highlight) EmeraldPrimary else CreamOutline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isOptRtl) {
                                EnglishText(
                                    text = "$letter) ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (highlight) EmeraldDark else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                SindhiText(
                                    text = optText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (highlight) EmeraldDark else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                EnglishText(
                                    text = "$letter) $optText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (highlight) EmeraldDark else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (highlight) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct Answer",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showAnswer) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPrimary.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (containsArabicOrSindhi(item.explanationEn)) {
                            SindhiText(
                                text = item.explanationSd.ifBlank { item.explanationEn },
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            EnglishText(
                                text = "Explanation: ${item.explanationEn}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldDark,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (item.explanationSd.isNotBlank() && item.explanationSd != item.explanationEn) {
                                SindhiText(
                                    text = item.explanationSd,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun containsArabicOrSindhi(text: String): Boolean =
    text.any { ch -> ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' }
