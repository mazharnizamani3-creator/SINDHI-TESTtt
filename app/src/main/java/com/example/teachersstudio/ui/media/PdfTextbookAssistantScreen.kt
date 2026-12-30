package com.example.teachersstudio.ui.media

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.ai.TeacherMediaCompressor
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
import kotlinx.coroutines.launch

@Composable
fun PdfTextbookAssistantScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.pdfAssistantState.collectAsStateWithLifecycle()
    val pageThumbs by viewModel.pdfPagesPreview.collectAsStateWithLifecycle()

    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var totalPages by remember { mutableIntStateOf(0) }
    var startPage by remember { mutableStateOf("1") }
    var endPage by remember { mutableStateOf("3") }
    var taskMode by remember { mutableStateOf("Chapter Summary") }
    var question by remember { mutableStateOf("") }

    val modes = listOf(
        "Chapter Summary",
        "Important Questions",
        "MCQs & Short Notes",
        "Explain Difficult Paragraphs",
        "Ask Q&A with Page Refs"
    )

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pdfUri = uri
            scope.launch {
                TeacherMediaCompressor.getPdfPageCount(context, uri)
                    .onSuccess { count ->
                        totalPages = count
                        startPage = "1"
                        endPage = minOf(3, count).toString()
                    }
                    .onFailure {
                        Toast.makeText(context, it.message ?: "Unable to read PDF.", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    val runTask: () -> Unit = {
        val uri = pdfUri
        if (uri == null) {
            Toast.makeText(context, "Select a textbook or document PDF first.", Toast.LENGTH_SHORT).show()
        } else {
            val s = startPage.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val e = endPage.toIntOrNull()?.coerceAtLeast(s) ?: s
            viewModel.inspectAndRunPdfAssistant(uri, s, e, taskMode, question)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI PDF & Textbook", onBackClick = onBack, roundedBottom = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StudioLanguageSelector(selected = language, onSelect = viewModel::setLanguage)

            Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pdf_assistant_pick_btn")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (pdfUri == null) "Select Textbook / Document PDF"
                            else "PDF Loaded ($totalPages pages)"
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(startPage, { startPage = it.filter(Char::isDigit).take(4) }, label = { Text("From Page") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(endPage, { endPage = it.filter(Char::isDigit).take(4) }, label = { Text("To Page (max 6)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }

                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        modes.forEach { mode ->
                            FilterChip(
                                selected = taskMode == mode,
                                onClick = { taskMode = mode },
                                label = { Text(mode) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Optional Question / Difficult Paragraph") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = runTask,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pdf_assistant_run_btn")
                    ) {
                        Text("Analyze PDF Pages", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (pageThumbs.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pageThumbs.forEach { pg ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                bitmap = pg.thumbnail.asImageBitmap(),
                                contentDescription = "PDF Page ${pg.pageNumber}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 72.dp, height = 96.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Text("P.${pg.pageNumber}", style = MaterialTheme.typography.labelSmall, color = EmeraldDark)
                        }
                    }
                }
            }

            when (val s = state) {
                is StudioUiState.Idle -> Unit
                is StudioUiState.Loading -> StudioSkeletonLoader(s.label)
                is StudioUiState.Streaming -> {
                    Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, GoldAccent)) {
                        RtlAwareText(s.partialText, language, modifier = Modifier.padding(14.dp))
                    }
                }
                is StudioUiState.Error -> StudioErrorCard(message = s.message, onRetry = runTask)
                is StudioUiState.Success -> {
                    Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StudioDocumentExportBar(
                                onExportPdf = {
                                    TeacherPdfExporter.exportTextDocumentPdf(context, "PDF $taskMode", "Pages $startPage–$endPage", s.data, language)
                                        .onSuccess { TeacherPdfExporter.shareFile(context, it, "application/pdf", "PDF Notes") }
                                },
                                onPrintPdf = {
                                    TeacherPdfExporter.exportTextDocumentPdf(context, "PDF $taskMode", "Pages $startPage–$endPage", s.data, language)
                                        .onSuccess { TeacherPdfExporter.printPdfFile(context, it, "PDF Notes") }
                                },
                                onShareText = { TeacherPdfExporter.shareText(context, "PDF $taskMode", s.data) }
                            )
                            RtlAwareText(s.data, language)
                        }
                    }
                }
            }
        }
    }
}
