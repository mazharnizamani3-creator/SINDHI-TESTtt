package com.example.teachersstudio.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.data.StudioHistoryItem
import com.example.teachersstudio.data.StudioSection
import com.example.teachersstudio.data.StudioToolId
import com.example.teachersstudio.export.TeacherPdfExporter
import com.example.teachersstudio.ui.classroom.AnswerSheetCheckerScreen
import com.example.teachersstudio.ui.classroom.ResultGeneratorScreen
import com.example.teachersstudio.ui.classroom.SmartClassManagementScreen
import com.example.teachersstudio.ui.components.StudioSyncChip
import com.example.teachersstudio.ui.core.HomeworkGeneratorScreen
import com.example.teachersstudio.ui.core.LectureScriptScreen
import com.example.teachersstudio.ui.core.LessonPlannerScreen
import com.example.teachersstudio.ui.core.PaperGeneratorScreen
import com.example.teachersstudio.ui.core.QuestionSolverScreen
import com.example.teachersstudio.ui.core.TeachingAssistantChatScreen
import com.example.teachersstudio.ui.core.WorksheetGeneratorScreen
import com.example.teachersstudio.ui.media.DiagramMakerScreen
import com.example.teachersstudio.ui.media.PdfTextbookAssistantScreen
import com.example.teachersstudio.ui.media.PresentationMakerScreen
import com.example.teachersstudio.ui.media.TeacherTrainingAcademyScreen
import com.example.teachersstudio.ui.media.VoiceTeacherScreen
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TeacherStudioHostScreen(
    viewModel: TeacherStudioViewModel,
    onExitStudio: () -> Unit,
    onNavigateToAuth: () -> Unit = {}
) {
    val activeTool by viewModel.activeTool.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    BackHandler(enabled = activeTool != null) {
        viewModel.openTool(null)
    }

    // Default Studio UI chrome is crisp English LTR while generated content renders RTL/LTR per language
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
            when (activeTool) {
                null -> TeacherStudioDashboardScreen(
                    viewModel = viewModel,
                    onBack = onExitStudio,
                    onNavigateToAuth = onNavigateToAuth
                )
                StudioToolId.PAPER_GENERATOR -> PaperGeneratorScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.LESSON_PLANNER -> LessonPlannerScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.WORKSHEET_GENERATOR -> WorksheetGeneratorScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.QUESTION_SOLVER -> QuestionSolverScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.TEACHING_ASSISTANT -> TeachingAssistantChatScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.ANSWER_CHECKER -> AnswerSheetCheckerScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.RESULT_GENERATOR -> ResultGeneratorScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.HOMEWORK_GENERATOR -> HomeworkGeneratorScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.LECTURE_SCRIPT -> LectureScriptScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.CLASS_MANAGEMENT -> SmartClassManagementScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.PDF_ASSISTANT -> PdfTextbookAssistantScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.PRESENTATION_MAKER -> PresentationMakerScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.DIAGRAM_MAKER -> DiagramMakerScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.VOICE_TEACHER -> VoiceTeacherScreen(viewModel) { viewModel.openTool(null) }
                StudioToolId.TEACHER_TRAINING -> TeacherTrainingAcademyScreen(viewModel) { viewModel.openTool(null) }
            }

            if (banner != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldDark,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 22.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = banner.orEmpty(),
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.clearBanner() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = GoldBright)
                        }
                    }
                }
            }
        }
    }
}

private fun iconForTool(tool: StudioToolId): Pair<ImageVector, Color> = when (tool) {
    StudioToolId.PAPER_GENERATOR -> Icons.Rounded.Description to EmeraldPrimary
    StudioToolId.LESSON_PLANNER -> Icons.Rounded.MenuBook to Color(0xFF1E56A0)
    StudioToolId.WORKSHEET_GENERATOR -> Icons.Rounded.Assignment to AjrakRed
    StudioToolId.QUESTION_SOLVER -> Icons.Rounded.CameraAlt to Color(0xFF9A7712)
    StudioToolId.TEACHING_ASSISTANT -> Icons.Rounded.Chat to Color(0xFF6B3FA0)
    StudioToolId.ANSWER_CHECKER -> Icons.Rounded.FactCheck to AjrakRed
    StudioToolId.RESULT_GENERATOR -> Icons.Rounded.TableChart to EmeraldPrimary
    StudioToolId.HOMEWORK_GENERATOR -> Icons.Rounded.Assignment to Color(0xFF0E7490)
    StudioToolId.LECTURE_SCRIPT -> Icons.Rounded.RecordVoiceOver to Color(0xFF9A7712)
    StudioToolId.CLASS_MANAGEMENT -> Icons.Rounded.Groups to Color(0xFF1E56A0)
    StudioToolId.PDF_ASSISTANT -> Icons.Rounded.PictureAsPdf to AjrakRed
    StudioToolId.PRESENTATION_MAKER -> Icons.Rounded.Slideshow to Color(0xFF9A7712)
    StudioToolId.DIAGRAM_MAKER -> Icons.Rounded.Image to EmeraldPrimary
    StudioToolId.VOICE_TEACHER -> Icons.Rounded.Mic to Color(0xFF6B3FA0)
    StudioToolId.TEACHER_TRAINING -> Icons.Rounded.School to RoyalEmerald
}

@Composable
private fun TeacherStudioDashboardScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    val context = LocalContext.current
    val history by viewModel.history.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val training by viewModel.trainingProgress.collectAsStateWithLifecycle()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(
            title = "AI Teachers Studio",
            onBackClick = onBack,
            roundedBottom = false
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = navBottom + 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Premium Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = GoldAccent.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, GoldBright),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = GoldBright,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Teacher Productivity Suite",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Sindhi • Urdu • English • PDF & PPTX",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeroStatTile(Modifier.weight(1f), "${history.size}", "Saved Docs")
                            HeroStatTile(Modifier.weight(1f), "${students.size}", "Students")
                            HeroStatTile(Modifier.weight(1f), "${results.size}", "Marksheets")
                            HeroStatTile(
                                Modifier.weight(1f),
                                "${training.values.count { it.quizPassed }}",
                                "Badges"
                            )
                        }

                        StudioSyncChip(
                            isSignedIn = viewModel.isSignedIn,
                            onSignInHintClick = onNavigateToAuth
                        )
                    }
                }
            }

            // 3 Structured Sections
            StudioSection.entries.forEach { section ->
                val tools = StudioToolId.entries.filter { it.section == section }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(GoldAccent)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = section.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = section.subtitleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }

                items(tools.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { tool ->
                            StudioToolCard(
                                tool = tool,
                                onClick = { viewModel.openTool(tool) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Recent History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Recent Studio History",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (history.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CreamCard,
                        border = BorderStroke(1.dp, CreamOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Generated papers, lesson plans, worksheets, slides, and PDF summaries will appear here so you can reopen, edit, re-export, or share anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(history.take(12), key = { it.id }) { item ->
                    HistoryItemCard(
                        item = item,
                        onOpen = { viewModel.openHistoryItem(item) },
                        onShare = { TeacherPdfExporter.shareText(context, item.title, item.content) },
                        onDelete = { viewModel.deleteHistoryItem(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatTile(modifier: Modifier, value: String, label: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.13f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = GoldBright,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StudioToolCard(
    tool: StudioToolId,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, tint) = iconForTool(tool)
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("studio_tool_${tool.id}"),
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tint.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = tool.titleEn, tint = tint, modifier = Modifier.size(22.dp))
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldLightContainer
                ) {
                    Text(
                        text = tool.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = tool.titleEn,
                style = MaterialTheme.typography.titleSmall,
                color = EmeraldDark,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tool.subtitleEn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HistoryItemCard(
    item: StudioHistoryItem,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(item.updatedAt))
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("studio_history_item_${item.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = EmeraldDark,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.subtitle.ifBlank { item.toolId }} • $dateLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onShare) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = EmeraldPrimary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AjrakRed)
            }
        }
    }
}
