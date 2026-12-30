package com.example.teachersstudio.ui.core

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.data.HomeworkRecord
import com.example.teachersstudio.data.StudioToolId
import com.example.teachersstudio.data.StudioUiState
import com.example.teachersstudio.export.TeacherPdfExporter
import com.example.teachersstudio.ui.TeacherStudioViewModel
import com.example.teachersstudio.ui.components.StudioLanguageSelector
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldPrimary

@Composable
fun LessonPlannerScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.docState.collectAsStateWithLifecycle()

    var grade by remember { mutableStateOf("Class 8") }
    var subject by remember { mutableStateOf("Mathematics") }
    var topic by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("40 minutes") }

    val generate: () -> Unit = {
        val cleanTopic = topic.ifBlank { "Linear Equations" }
        val prompt = """
            Design a complete, practical Lesson Plan for a school teacher:
            Class: $grade | Subject: $subject | Topic: $cleanTopic | Duration: $duration
            Include clear sections:
            1. Measurable Learning Objectives (SLO)
            2. Teaching Aids & Preparation
            3. Warm-Up / Introduction (5 min)
            4. Main Explanation & Key Concepts (with Sindh-relatable examples)
            5. Interactive Classroom Activity
            6. Teaching Methodology
            7. Assessment Questions (oral & quick exit check)
            8. Homework Assignment & Wrap-Up
        """.trimIndent()
        viewModel.generateDocument(
            toolId = StudioToolId.LESSON_PLANNER,
            title = "Lesson Plan: $cleanTopic",
            subtitle = "$grade • $subject • $duration",
            prompt = prompt
        )
    }

    SimpleDocToolScaffold(
        headerTitle = "AI Lesson Planner",
        viewModel = viewModel,
        toolId = StudioToolId.LESSON_PLANNER,
        state = state,
        language = language,
        onBack = onBack,
        onRetry = generate,
        context = context
    ) {
        OutlinedTextField(grade, { grade = it }, label = { Text("Class / Grade") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(topic, { topic = it }, label = { Text("Topic / Chapter") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("35 min", "40 min", "45 min", "60 min").forEach { d ->
                FilterChip(selected = duration.startsWith(d.take(2)), onClick = { duration = d }, label = { Text(d) }, modifier = Modifier.height(48.dp))
            }
        }
        Button(
            onClick = generate,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_lesson_btn")
        ) {
            Text("Generate Lesson Plan", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun HomeworkGeneratorScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.docState.collectAsStateWithLifecycle()

    var grade by remember { mutableStateOf("Class 7") }
    var subject by remember { mutableStateOf("Science") }
    var chapter by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("Medium") }
    var dueDate by remember { mutableStateOf("Tomorrow") }

    val generate: () -> Unit = {
        val cleanChapter = chapter.ifBlank { "Water Cycle & Conservation" }
        val prompt = """
            Create a printable, student-friendly Homework Assignment Sheet:
            Class: $grade | Subject: $subject | Chapter: $cleanChapter | Difficulty: $difficulty | Due: $dueDate
            Include:
            - Clear student instructions header
            - Part A: Quick Recall (4 items)
            - Part B: Practice Exercises (4 items)
            - Part C: Real-life Sindh application / Mini Activity
            - Parent / Guardian check line
            After ===ANSWER_KEY=== provide quick grading hints.
        """.trimIndent()
        viewModel.generateDocument(
            toolId = StudioToolId.HOMEWORK_GENERATOR,
            title = "Homework: $cleanChapter",
            subtitle = "$grade • $subject • Due $dueDate",
            prompt = prompt,
            expectAnswerKeySplit = true
        )
    }

    SimpleDocToolScaffold(
        headerTitle = "AI Homework Generator",
        viewModel = viewModel,
        toolId = StudioToolId.HOMEWORK_GENERATOR,
        state = state,
        language = language,
        onBack = onBack,
        onRetry = generate,
        context = context,
        onExtraSave = { title, body ->
            viewModel.saveHomework(
                HomeworkRecord(
                    id = "hw_${System.currentTimeMillis()}",
                    title = title,
                    className = grade,
                    subject = subject,
                    dueDate = dueDate,
                    details = body
                )
            )
        }
    ) {
        OutlinedTextField(grade, { grade = it }, label = { Text("Class / Grade") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(chapter, { chapter = it }, label = { Text("Chapter / Topic") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(dueDate, { dueDate = it }, label = { Text("Due Date") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Easy", "Medium", "Challenge").forEach { d ->
                FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d) }, modifier = Modifier.height(48.dp))
            }
        }
        Button(
            onClick = generate,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_homework_btn")
        ) {
            Text("Generate Homework Sheet", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LectureScriptScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.docState.collectAsStateWithLifecycle()

    var grade by remember { mutableStateOf("Class 10") }
    var subject by remember { mutableStateOf("Sindhi / Social Studies") }
    var topic by remember { mutableStateOf("") }
    var tone by remember { mutableStateOf("Engaging & Story-Driven") }

    val generate: () -> Unit = {
        val cleanTopic = topic.ifBlank { "Shah Abdul Latif Bhittai's Message of Peace" }
        val prompt = """
            Write a spoken Classroom Lecture Script ready for a teacher to deliver aloud:
            Class: $grade | Subject: $subject | Topic: $cleanTopic | Tone: $tone
            Structure with spoken cues ([Pause], [Write on Board], [Ask Class]):
            1. Hook & Introduction
            2. Step-by-Step Main Explanation
            3. 2 Relatable Real-Life Examples
            4. 3 Interactive Classroom Questions (with expected student responses)
            5. Powerful Conclusion & Takeaway
        """.trimIndent()
        viewModel.generateDocument(
            toolId = StudioToolId.LECTURE_SCRIPT,
            title = "Lecture Script: $cleanTopic",
            subtitle = "$grade • $subject",
            prompt = prompt
        )
    }

    SimpleDocToolScaffold(
        headerTitle = "AI Lecture Script",
        viewModel = viewModel,
        toolId = StudioToolId.LECTURE_SCRIPT,
        state = state,
        language = language,
        onBack = onBack,
        onRetry = generate,
        context = context
    ) {
        OutlinedTextField(grade, { grade = it }, label = { Text("Class / Grade") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(topic, { topic = it }, label = { Text("Lecture Topic") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(tone, { tone = it }, label = { Text("Teaching Tone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(
            onClick = generate,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_script_btn")
        ) {
            Text("Generate Lecture Script", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SimpleDocToolScaffold(
    headerTitle: String,
    viewModel: TeacherStudioViewModel,
    toolId: StudioToolId,
    state: StudioUiState<com.example.teachersstudio.data.GeneratedDocument>,
    language: com.example.teachersstudio.data.StudioLanguage,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    context: android.content.Context,
    onExtraSave: ((String, String) -> Unit)? = null,
    formContent: @Composable () -> Unit
) {
    var showAnswerKey by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = headerTitle, onBackClick = onBack, roundedBottom = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StudioLanguageSelector(selected = language, onSelect = viewModel::setLanguage)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, CreamOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    formContent()
                }
            }
            DocumentResultSection(
                state = state,
                toolFilter = toolId,
                fallbackLanguage = language,
                showAnswerKey = showAnswerKey,
                onToggleAnswerKey = { showAnswerKey = it },
                onRetry = onRetry,
                onSave = { doc ->
                    viewModel.saveDocumentToHistory(doc)
                    onExtraSave?.invoke(doc.title, doc.body)
                },
                onExportPdf = { doc ->
                    TeacherPdfExporter.exportTextDocumentPdf(context, doc.title, doc.subtitle, doc.body, doc.language, doc.answerKey)
                        .onSuccess { TeacherPdfExporter.shareFile(context, it, "application/pdf", doc.title) }
                        .onFailure { Toast.makeText(context, "PDF failed: ${it.message}", Toast.LENGTH_SHORT).show() }
                },
                onPrintPdf = { doc ->
                    TeacherPdfExporter.exportTextDocumentPdf(context, doc.title, doc.subtitle, doc.body, doc.language, doc.answerKey)
                        .onSuccess { TeacherPdfExporter.printPdfFile(context, it, doc.title) }
                },
                onShareText = { doc -> TeacherPdfExporter.shareText(context, doc.title, doc.body) }
            )
        }
    }
}
