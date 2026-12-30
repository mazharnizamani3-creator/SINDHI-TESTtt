package com.example.teachersstudio.ui.classroom

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.data.StudentResultRecord
import com.example.teachersstudio.data.StudioLanguage
import com.example.teachersstudio.data.SubjectMark
import com.example.teachersstudio.export.TeacherPdfExporter
import com.example.teachersstudio.ui.TeacherStudioViewModel
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun ResultGeneratorScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val results by viewModel.results.collectAsStateWithLifecycle()

    var editingId by remember { mutableStateOf<String?>(null) }
    var studentName by remember { mutableStateOf("") }
    var rollNo by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("Class 9") }
    var examTitle by remember { mutableStateOf("Mid-Term Examination") }
    var remarks by remember { mutableStateOf("") }

    var newSubj by remember { mutableStateOf("") }
    var newObt by remember { mutableStateOf("") }
    var newMax by remember { mutableStateOf("100") }

    val subjectRows = remember {
        mutableStateListOf(
            SubjectMark("Sindhi", 0, 100),
            SubjectMark("English", 0, 100),
            SubjectMark("Mathematics", 0, 100),
            SubjectMark("Science", 0, 100)
        )
    }

    val saveRecord: () -> Unit = {
        if (studentName.isBlank()) {
            Toast.makeText(context, "Enter student name.", Toast.LENGTH_SHORT).show()
        } else if (subjectRows.isEmpty()) {
            Toast.makeText(context, "Add at least one subject.", Toast.LENGTH_SHORT).show()
        } else {
            val rec = StudentResultRecord(
                id = editingId ?: "res_${System.currentTimeMillis()}",
                studentName = studentName.trim(),
                rollNumber = rollNo.trim(),
                className = className.trim(),
                examTitle = examTitle.trim().ifBlank { "Term Exam" },
                subjects = subjectRows.toList(),
                remarks = remarks.trim()
            )
            viewModel.saveResult(rec)
            editingId = null
            studentName = ""
            rollNo = ""
            remarks = ""
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI Result Generator", onBackClick = onBack, roundedBottom = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create / Edit Marksheet", style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(studentName, { studentName = it }, label = { Text("Student Name") }, modifier = Modifier.weight(1.3f), singleLine = true)
                        OutlinedTextField(rollNo, { rollNo = it }, label = { Text("Roll No") }, modifier = Modifier.weight(0.7f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(className, { className = it }, label = { Text("Class") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(examTitle, { examTitle = it }, label = { Text("Exam Title") }, modifier = Modifier.weight(1.3f), singleLine = true)
                    }

                    subjectRows.forEachIndexed { idx, row ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(row.subject, modifier = Modifier.weight(1.1f), fontWeight = FontWeight.SemiBold)
                            OutlinedTextField(
                                value = if (row.obtained == 0) "" else row.obtained.toString(),
                                onValueChange = { v ->
                                    val n = v.filter(Char::isDigit).toIntOrNull()?.coerceIn(0, row.maxMarks) ?: 0
                                    subjectRows[idx] = row.copy(obtained = n)
                                },
                                label = { Text("Obt") },
                                modifier = Modifier.weight(0.6f),
                                singleLine = true
                            )
                            Text("/${row.maxMarks}", style = MaterialTheme.typography.labelMedium)
                            IconButton(onClick = { subjectRows.removeAt(idx) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove subject", tint = AjrakRed)
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(newSubj, { newSubj = it }, label = { Text("Add Subject") }, modifier = Modifier.weight(1.1f), singleLine = true)
                        OutlinedTextField(newObt, { newObt = it.filter(Char::isDigit) }, label = { Text("Obt") }, modifier = Modifier.weight(0.55f), singleLine = true)
                        OutlinedTextField(newMax, { newMax = it.filter(Char::isDigit) }, label = { Text("Max") }, modifier = Modifier.weight(0.55f), singleLine = true)
                        IconButton(onClick = {
                            if (newSubj.isNotBlank()) {
                                val maxM = newMax.toIntOrNull()?.coerceAtLeast(1) ?: 100
                                val obt = newObt.toIntOrNull()?.coerceIn(0, maxM) ?: 0
                                subjectRows.add(SubjectMark(newSubj.trim(), obt, maxM))
                                newSubj = ""
                                newObt = ""
                            }
                        }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add subject", tint = EmeraldPrimary)
                        }
                    }

                    OutlinedTextField(remarks, { remarks = it }, label = { Text("Teacher Remarks") }, modifier = Modifier.fillMaxWidth())

                    val totalObt = subjectRows.sumOf { it.obtained }
                    val totalMax = subjectRows.sumOf { it.maxMarks }.coerceAtLeast(1)
                    val pct = (totalObt * 100.0) / totalMax
                    Surface(shape = RoundedCornerShape(12.dp), color = EmeraldLightContainer, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Live Total: $totalObt / $totalMax  •  ${"%.1f".format(pct)}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Button(
                        onClick = saveRecord,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("result_save_btn")
                    ) {
                        Text(if (editingId != null) "Update Marksheet" else "Save Marksheet", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Simple Class Performance Analytics
            if (results.isNotEmpty()) {
                val avgPct = results.map { it.percentage }.average()
                val topStudent = results.maxByOrNull { it.percentage }
                Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, GoldAccent)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Class Performance Analytics", style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "Students: ${results.size}  •  Class Avg: ${"%.1f".format(avgPct)}%  •  Top: ${topStudent?.studentName.orEmpty()} (${"%.1f".format(topStudent?.percentage ?: 0.0)}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        val barData = results.take(8)
                        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp).padding(top = 6.dp)) {
                            val barCount = barData.size.coerceAtLeast(1)
                            val gap = 14f
                            val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(18f)
                            barData.forEachIndexed { i, r ->
                                val h = (r.percentage.toFloat() / 100f).coerceIn(0.05f, 1f) * (size.height - 16f)
                                val x = i * (barW + gap)
                                val color = when {
                                    r.percentage >= 80 -> Color(0xFF0B4F3A)
                                    r.percentage >= 50 -> Color(0xFFD4AF37)
                                    else -> Color(0xFFA94339)
                                }
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(barW, h),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                            }
                        }
                    }
                }
            }

            // Saved Marksheets List
            results.forEach { rec ->
                Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rec.studentName} (${rec.grade})", fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text("${rec.className} • ${rec.examTitle} • ${rec.totalObtained}/${rec.totalMax} (${"%.1f".format(rec.percentage)}%)", style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = { viewModel.deleteResult(rec.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AjrakRed)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    editingId = rec.id
                                    studentName = rec.studentName
                                    rollNo = rec.rollNumber
                                    className = rec.className
                                    examTitle = rec.examTitle
                                    remarks = rec.remarks
                                    subjectRows.clear()
                                    subjectRows.addAll(rec.subjects)
                                },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Edit") }
                            Button(
                                onClick = {
                                    TeacherPdfExporter.exportTextDocumentPdf(context, "Marksheet — ${rec.studentName}", "${rec.className} • ${rec.examTitle}", rec.toMarksheetText(), StudioLanguage.ENGLISH)
                                        .onSuccess { TeacherPdfExporter.shareFile(context, it, "application/pdf", "Marksheet") }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF")
                            }
                            OutlinedButton(
                                onClick = {
                                    TeacherPdfExporter.exportTextDocumentPdf(context, "Marksheet — ${rec.studentName}", "${rec.className} • ${rec.examTitle}", rec.toMarksheetText(), StudioLanguage.ENGLISH)
                                        .onSuccess { TeacherPdfExporter.printPdfFile(context, it, "Marksheet ${rec.studentName}") }
                                },
                                modifier = Modifier.height(48.dp)
                            ) { Icon(Icons.Rounded.Print, contentDescription = "Print") }
                        }
                    }
                }
            }
        }
    }
}
