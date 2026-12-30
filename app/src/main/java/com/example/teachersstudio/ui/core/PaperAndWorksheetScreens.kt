package com.example.teachersstudio.ui.core

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.data.GeneratedDocument
import com.example.teachersstudio.data.StudioToolId
import com.example.teachersstudio.data.StudioUiState
import com.example.teachersstudio.export.TeacherPdfExporter
import com.example.teachersstudio.ui.TeacherStudioViewModel
import com.example.teachersstudio.ui.components.RtlAwareText
import com.example.teachersstudio.ui.components.StudioDocumentExportBar
import com.example.teachersstudio.ui.components.StudioErrorCard
import com.example.teachersstudio.ui.components.StudioLanguageSelector
import com.example.teachersstudio.ui.components.StudioSkeletonLoader
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun PaperGeneratorScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.docState.collectAsStateWithLifecycle()

    var grade by remember { mutableStateOf("Class 9") }
    var subject by remember { mutableStateOf("General Science") }
    var topic by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("Medium") }
    var totalMarks by remember { mutableStateOf("50") }
    var mcqCount by remember { mutableStateOf("10") }
    var shortCount by remember { mutableStateOf("6") }
    var longCount by remember { mutableStateOf("3") }
    var showAnswerKey by remember { mutableStateOf(false) }

    val generate: () -> Unit = {
        val cleanTopic = topic.ifBlank { "Full Syllabus Review" }
        val prompt = """
            Generate a complete, print-ready School Examination Paper:
            Class/Grade: $grade
            Subject: $subject
            Chapter/Topic: $cleanTopic
            Difficulty: $difficulty
            Total Marks: $totalMarks
            Structure:
            - School header placeholder, Time allowed, Total Marks, Student Name & Roll No line.
            - Section A: $mcqCount MCQs (A, B, C, D options).
            - Section B: $shortCount Short Questions (with marks per question).
            - Section C: $longCount Long / Descriptive Questions (with marks per question).
            After the marker ===ANSWER_KEY=== provide:
            - Complete MCQ Answer Key
            - Marking Scheme / Key rubric points for every Short & Long Question.
        """.trimIndent()
        viewModel.generateDocument(
            toolId = StudioToolId.PAPER_GENERATOR,
            title = "$subject Paper — $grade",
            subtitle = "$cleanTopic • $totalMarks Marks • $difficulty",
            prompt = prompt,
            expectAnswerKeySplit = true
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI Paper Generator", onBackClick = onBack, roundedBottom = false)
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = grade,
                            onValueChange = { grade = it },
                            label = { Text("Class / Grade") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = totalMarks,
                            onValueChange = { totalMarks = it.filter(Char::isDigit).take(3) },
                            label = { Text("Total Marks") },
                            modifier = Modifier.weight(0.75f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Chapter / Topic") },
                        placeholder = { Text("e.g. Force & Motion, Indus Valley Civilization") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Easy", "Medium", "Hard").forEach { d ->
                            FilterChip(
                                selected = difficulty == d,
                                onClick = { difficulty = d },
                                label = { Text(d) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mcqCount,
                            onValueChange = { mcqCount = it.filter(Char::isDigit).take(2) },
                            label = { Text("MCQs") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = shortCount,
                            onValueChange = { shortCount = it.filter(Char::isDigit).take(2) },
                            label = { Text("Short Qs") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = longCount,
                            onValueChange = { longCount = it.filter(Char::isDigit).take(2) },
                            label = { Text("Long Qs") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Button(
                        onClick = generate,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_paper_btn")
                    ) {
                        Text("Generate Exam Paper + Answer Key", fontWeight = FontWeight.Bold)
                    }
                }
            }

            DocumentResultSection(
                state = state,
                toolFilter = StudioToolId.PAPER_GENERATOR,
                fallbackLanguage = language,
                showAnswerKey = showAnswerKey,
                onToggleAnswerKey = { showAnswerKey = it },
                onRetry = generate,
                onSave = viewModel::saveDocumentToHistory,
                onExportPdf = { doc ->
                    TeacherPdfExporter.exportTextDocumentPdf(
                        context, doc.title, doc.subtitle, doc.body, doc.language, doc.answerKey
                    ).onSuccess { file ->
                        TeacherPdfExporter.shareFile(context, file, "application/pdf", doc.title)
                    }.onFailure {
                        Toast.makeText(context, "PDF failed: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                },
                onPrintPdf = { doc ->
                    TeacherPdfExporter.exportTextDocumentPdf(
                        context, doc.title, doc.subtitle, doc.body, doc.language, doc.answerKey
                    ).onSuccess { file ->
                        TeacherPdfExporter.printPdfFile(context, file, doc.title)
                    }.onFailure {
                        Toast.makeText(context, "Print failed: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                },
                onShareText = { doc ->
                    TeacherPdfExporter.shareText(
                        context,
                        doc.title,
                        if (doc.answerKey.isNotBlank()) "${doc.body}\n\n--- ANSWER KEY ---\n${doc.answerKey}" else doc.body
                    )
                }
            )
        }
    }
}

@Composable
fun WorksheetGeneratorScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.docState.collectAsStateWithLifecycle()

    var grade by remember { mutableStateOf("Class 6") }
    var subject by remember { mutableStateOf("English") }
    var topic by remember { mutableStateOf("") }
    var includeMatching by remember { mutableStateOf(true) }
    var includeLong by remember { mutableStateOf(true) }
    var showAnswerKey by remember { mutableStateOf(false) }

    val generate: () -> Unit = {
        val cleanTopic = topic.ifBlank { "Parts of Speech & Reading Comprehension" }
        val prompt = """
            Create a printable classroom Practice Worksheet:
            Class: $grade | Subject: $subject | Topic: $cleanTopic
            Include:
            1. Fill in the Blanks (6 items)
            2. Multiple Choice Questions (6 items)
            3. True / False (6 items)
            ${if (includeMatching) "4. Column Matching Exercise (6 pairs)" else ""}
            5. Short Answer Questions (4 items)
            ${if (includeLong) "6. Long / Creative Response Question (2 items)" else ""}
            After ===ANSWER_KEY=== provide the complete Teacher Answer Key.
        """.trimIndent()
        viewModel.generateDocument(
            toolId = StudioToolId.WORKSHEET_GENERATOR,
            title = "$subject Worksheet — $grade",
            subtitle = cleanTopic,
            prompt = prompt,
            expectAnswerKeySplit = true
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI Worksheet Generator", onBackClick = onBack, roundedBottom = false)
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
                    OutlinedTextField(grade, { grade = it }, label = { Text("Class / Grade") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(topic, { topic = it }, label = { Text("Chapter / Topic") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Include Column Matching", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = includeMatching, onCheckedChange = { includeMatching = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Include Long Questions", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = includeLong, onCheckedChange = { includeLong = it })
                    }
                    Button(
                        onClick = generate,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_worksheet_btn")
                    ) {
                        Text("Generate Worksheet + Key", fontWeight = FontWeight.Bold)
                    }
                }
            }

            DocumentResultSection(
                state = state,
                toolFilter = StudioToolId.WORKSHEET_GENERATOR,
                fallbackLanguage = language,
                showAnswerKey = showAnswerKey,
                onToggleAnswerKey = { showAnswerKey = it },
                onRetry = generate,
                onSave = viewModel::saveDocumentToHistory,
                onExportPdf = { doc ->
                    TeacherPdfExporter.exportTextDocumentPdf(context, doc.title, doc.subtitle, doc.body, doc.language, doc.answerKey)
                        .onSuccess { TeacherPdfExporter.shareFile(context, it, "application/pdf", doc.title) }
                },
                onPrintPdf = { doc ->
                    TeacherPdfExporter.exportTextDocumentPdf(context, doc.title, doc.subtitle, doc.body, doc.language, doc.answerKey)
                        .onSuccess { TeacherPdfExporter.printPdfFile(context, it, doc.title) }
                },
                onShareText = { doc ->
                    TeacherPdfExporter.shareText(context, doc.title, doc.body + if (doc.answerKey.isNotBlank()) "\n\n${doc.answerKey}" else "")
                }
            )
        }
    }
}

@Composable
internal fun DocumentResultSection(
    state: StudioUiState<GeneratedDocument>,
    toolFilter: StudioToolId,
    fallbackLanguage: com.example.teachersstudio.data.StudioLanguage,
    showAnswerKey: Boolean = false,
    onToggleAnswerKey: ((Boolean) -> Unit)? = null,
    onRetry: () -> Unit,
    onSave: (GeneratedDocument) -> Unit,
    onExportPdf: (GeneratedDocument) -> Unit,
    onPrintPdf: (GeneratedDocument) -> Unit,
    onShareText: (GeneratedDocument) -> Unit
) {
    when (state) {
        is StudioUiState.Idle -> Unit
        is StudioUiState.Loading -> StudioSkeletonLoader(label = state.label)
        is StudioUiState.Streaming -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Writing live...", style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    RtlAwareText(text = state.partialText, language = fallbackLanguage)
                }
            }
        }
        is StudioUiState.Error -> StudioErrorCard(message = state.message, onRetry = onRetry)
        is StudioUiState.Success -> {
            val doc = state.data
            if (doc.toolId != toolFilter) return
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(doc.title, style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                    if (doc.answerKey.isNotBlank() && onToggleAnswerKey != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !showAnswerKey,
                                onClick = { onToggleAnswerKey(false) },
                                label = { Text("Student Copy") },
                                modifier = Modifier.height(48.dp)
                            )
                            FilterChip(
                                selected = showAnswerKey,
                                onClick = { onToggleAnswerKey(true) },
                                label = { Text("Answer Key") },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                    StudioDocumentExportBar(
                        onSave = { onSave(doc) },
                        onExportPdf = { onExportPdf(doc) },
                        onPrintPdf = { onPrintPdf(doc) },
                        onShareText = { onShareText(doc) }
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    RtlAwareText(
                        text = if (showAnswerKey && doc.answerKey.isNotBlank()) doc.answerKey else doc.body,
                        language = doc.language
                    )
                }
            }
        }
    }
}
