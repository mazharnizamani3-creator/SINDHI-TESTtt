package com.example.teachersstudio.ui.classroom

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.teachersstudio.data.StudioLanguage
import com.example.teachersstudio.data.StudioUiState
import com.example.teachersstudio.export.TeacherPdfExporter
import com.example.teachersstudio.ui.TeacherStudioViewModel
import com.example.teachersstudio.ui.components.RtlAwareText
import com.example.teachersstudio.ui.components.StudioDocumentExportBar
import com.example.teachersstudio.ui.components.StudioErrorCard
import com.example.teachersstudio.ui.components.StudioLanguageSelector
import com.example.teachersstudio.ui.components.StudioSkeletonLoader
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedSoft
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun AnswerSheetCheckerScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.evalState.collectAsStateWithLifecycle()
    val savedEvals by viewModel.evaluations.collectAsStateWithLifecycle()

    var studentName by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("Class 9") }
    var subject by remember { mutableStateOf("Science") }
    var totalMaxMarks by remember { mutableStateOf("50") }
    var markingScheme by remember { mutableStateOf("") }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var selectedPdf by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris ->
        if (uris.isNotEmpty()) selectedImages = uris
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) selectedPdf = uri
    }

    val runEval: () -> Unit = {
        if (studentName.isBlank()) {
            Toast.makeText(context, "Enter the student's name.", Toast.LENGTH_SHORT).show()
        } else if (markingScheme.isBlank()) {
            Toast.makeText(context, "Enter the marking scheme / answer key.", Toast.LENGTH_SHORT).show()
        } else if (selectedImages.isEmpty() && selectedPdf == null) {
            Toast.makeText(context, "Attach at least one answer sheet photo or PDF.", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.evaluateAnswerSheet(
                studentName = studentName.trim(),
                rollNumber = rollNumber.trim(),
                className = className.trim(),
                subject = subject.trim(),
                markingScheme = markingScheme.trim(),
                totalMaxMarks = totalMaxMarks.toIntOrNull()?.coerceIn(1, 500) ?: 50,
                imageUris = selectedImages,
                pdfUri = selectedPdf
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI Answer Sheet Checker", onBackClick = onBack, roundedBottom = false)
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
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFF8E1),
                border = BorderStroke(1.dp, GoldAccent)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFF9A7712))
                    Text(
                        "AI suggests marks and flags unclear handwriting. Final marks are ONLY finalized after your explicit teacher approval.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF452E03),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(studentName, { studentName = it }, label = { Text("Student Name") }, modifier = Modifier.weight(1.3f), singleLine = true)
                        OutlinedTextField(rollNumber, { rollNumber = it }, label = { Text("Roll No") }, modifier = Modifier.weight(0.7f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(className, { className = it }, label = { Text("Class") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(totalMaxMarks, { totalMaxMarks = it.filter(Char::isDigit).take(3) }, label = { Text("Max") }, modifier = Modifier.weight(0.7f), singleLine = true)
                    }
                    OutlinedTextField(
                        value = markingScheme,
                        onValueChange = { markingScheme = it },
                        label = { Text("Teacher Marking Scheme / Answer Key") },
                        placeholder = { Text("Q1 (5 marks): Definition of osmosis...\nQ2 (10 marks): Newton's 2nd law...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("checker_pick_images_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedImages.isEmpty()) "Photos" else "${selectedImages.size} Photo(s)")
                        }
                        OutlinedButton(
                            onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("checker_pick_pdf_btn")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedPdf == null) "PDF Sheet" else "PDF Ready")
                        }
                    }
                    Button(
                        onClick = runEval,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("checker_evaluate_btn")
                    ) {
                        Text("Analyze Answer Sheet", fontWeight = FontWeight.Bold)
                    }
                }
            }

            when (val s = state) {
                is StudioUiState.Idle -> Unit
                is StudioUiState.Loading -> StudioSkeletonLoader(s.label)
                is StudioUiState.Streaming -> StudioSkeletonLoader("Evaluating responses...")
                is StudioUiState.Error -> StudioErrorCard(message = s.message, onRetry = runEval)
                is StudioUiState.Success -> {
                    val eval = s.data
                    var confirmChecked by remember(eval.id) { mutableStateOf(eval.teacherApproved) }
                    var finalMarksInput by remember(eval.id) { mutableStateOf(eval.finalizedMarks.toString()) }
                    var teacherNotes by remember(eval.id) { mutableStateOf(eval.teacherNotes) }
                    LaunchedEffect(eval.teacherApproved) {
                        if (eval.teacherApproved) confirmChecked = true
                    }

                    Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f))) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    Text(eval.studentName, style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        "AI Suggested: ${eval.totalSuggestedMarks} / ${eval.totalMaxMarks}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (eval.teacherApproved) EmeraldLightContainer else AjrakRedSoft
                                ) {
                                    Text(
                                        text = if (eval.teacherApproved) "APPROVED" else "NEEDS APPROVAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (eval.teacherApproved) EmeraldDark else AjrakRed,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (eval.uncertainFlags.isNotEmpty()) {
                                Surface(shape = RoundedCornerShape(12.dp), color = AjrakRedSoft, border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.4f))) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Uncertain Handwriting Flags — Verify Manually:", style = MaterialTheme.typography.labelMedium, color = AjrakRed, fontWeight = FontWeight.Bold)
                                        eval.uncertainFlags.forEach { flag ->
                                            Text("• $flag", style = MaterialTheme.typography.bodySmall, color = Color(0xFF5A1D17))
                                        }
                                    }
                                }
                            }

                            RtlAwareText(eval.overallFeedback, StudioLanguage.fromCode(eval.languageCode))

                            eval.items.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (item.uncertainHandwriting) AjrakRedSoft.copy(alpha = 0.65f) else CreamBackground,
                                    border = BorderStroke(1.dp, if (item.uncertainHandwriting) AjrakRed else CreamOutline)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(item.questionLabel + if (item.uncertainHandwriting) " [VERIFY]" else "", fontWeight = FontWeight.Bold, color = if (item.uncertainHandwriting) AjrakRed else EmeraldDark)
                                            Text("${item.suggestedMarks}/${item.maxMarks}", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                        }
                                        Text("Student wrote: ${item.extractedAnswer}", style = MaterialTheme.typography.bodySmall)
                                        RtlAwareText(item.feedback, StudioLanguage.fromCode(eval.languageCode), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = finalMarksInput,
                                onValueChange = { finalMarksInput = it.filter(Char::isDigit).take(3) },
                                label = { Text("Final Approved Marks (max ${eval.totalMaxMarks})") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = teacherNotes,
                                onValueChange = { teacherNotes = it },
                                label = { Text("Teacher Remarks / Corrections") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = confirmChecked,
                                    onCheckedChange = { confirmChecked = it },
                                    modifier = Modifier.testTag("checker_approval_checkbox")
                                )
                                Text(
                                    "I have reviewed all answers and flagged handwriting and approve finalizing these marks.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                onClick = {
                                    val finalScore = finalMarksInput.toIntOrNull() ?: eval.totalSuggestedMarks
                                    viewModel.approveAndSaveEvaluation(eval, finalScore, teacherNotes)
                                },
                                enabled = confirmChecked,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("checker_approve_save_btn")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Approve & Finalize Evaluation", fontWeight = FontWeight.Bold)
                            }

                            val reportText = eval.toReportText()
                            val reportTitle = "Evaluation — ${eval.studentName}"
                            StudioDocumentExportBar(
                                onExportPdf = {
                                    TeacherPdfExporter.exportTextDocumentPdf(context, reportTitle, "${eval.className} • ${eval.subject}", reportText, StudioLanguage.fromCode(eval.languageCode))
                                        .onSuccess { TeacherPdfExporter.shareFile(context, it, "application/pdf", reportTitle) }
                                },
                                onPrintPdf = {
                                    TeacherPdfExporter.exportTextDocumentPdf(context, reportTitle, "${eval.className} • ${eval.subject}", reportText, StudioLanguage.fromCode(eval.languageCode))
                                        .onSuccess { TeacherPdfExporter.printPdfFile(context, it, reportTitle) }
                                },
                                onShareText = { TeacherPdfExporter.shareText(context, reportTitle, reportText) }
                            )
                        }
                    }
                }
            }

            if (savedEvals.isNotEmpty()) {
                Text("Approved Evaluations (${savedEvals.size})", style = MaterialTheme.typography.titleSmall, color = EmeraldDark, fontWeight = FontWeight.Bold)
                savedEvals.take(6).forEach { ev ->
                    Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(ev.studentName, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text("${ev.subject} • ${ev.finalizedMarks}/${ev.totalMaxMarks}", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(if (ev.teacherApproved) "APPROVED" else "DRAFT", color = if (ev.teacherApproved) EmeraldPrimary else AjrakRed, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
