package com.example.teachersstudio.ui.classroom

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.teachersstudio.data.AttendanceRecord
import com.example.teachersstudio.data.ClassScheduleItem
import com.example.teachersstudio.data.HomeworkRecord
import com.example.teachersstudio.data.TeacherStudent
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SmartClassManagementScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Students", "Attendance", "Schedule", "Homework")

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "Smart Class Management", onBackClick = onBack, roundedBottom = false)
        TabRow(selectedTabIndex = selectedTab, containerColor = CreamCard, contentColor = EmeraldPrimary) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> StudentsTab(viewModel)
                1 -> AttendanceTab(viewModel)
                2 -> ScheduleTab(viewModel)
                3 -> HomeworkTab(viewModel)
            }
        }
    }
}

@Composable
private fun StudentsTab(viewModel: TeacherStudioViewModel) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()

    var fullName by remember { mutableStateOf("") }
    var rollNo by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("Class 9") }
    var contact by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Add Student", fontWeight = FontWeight.Bold, color = EmeraldDark)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(fullName, { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.weight(1.3f), singleLine = true)
                OutlinedTextField(rollNo, { rollNo = it }, label = { Text("Roll #") }, modifier = Modifier.weight(0.7f), singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(className, { className = it }, label = { Text("Class") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(contact, { contact = it }, label = { Text("Guardian Phone") }, modifier = Modifier.weight(1.2f), singleLine = true)
            }
            OutlinedTextField(note, { note = it }, label = { Text("Progress / Behavior Note") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (fullName.isBlank()) {
                        Toast.makeText(context, "Enter student name.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.saveStudent(
                            TeacherStudent(
                                id = "stu_${System.currentTimeMillis()}",
                                fullName = fullName.trim(),
                                rollNumber = rollNo.trim(),
                                className = className.trim(),
                                guardianContact = contact.trim(),
                                progressNote = note.trim()
                            )
                        )
                        fullName = ""; rollNo = ""; contact = ""; note = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("class_add_student_btn")
            ) { Text("Save Student", fontWeight = FontWeight.Bold) }
        }
    }

    Text("Enrolled Students (${students.size})", style = MaterialTheme.typography.titleSmall, color = EmeraldDark, fontWeight = FontWeight.Bold)
    students.forEach { s ->
        Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${s.fullName} (Roll ${s.rollNumber.ifBlank { "—" }})", fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text("${s.className}" + if (s.guardianContact.isNotBlank()) " • ${s.guardianContact}" else "", style = MaterialTheme.typography.labelSmall)
                    if (s.progressNote.isNotBlank()) {
                        Text(s.progressNote, style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                    }
                }
                IconButton(onClick = { viewModel.deleteStudent(s.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete student", tint = AjrakRed)
                }
            }
        }
    }
}

@Composable
private fun AttendanceTab(viewModel: TeacherStudioViewModel) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val attendance by viewModel.attendance.collectAsStateWithLifecycle()
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val monthPrefix = remember { todayKey.take(7) }
    val marks = remember { mutableStateMapOf<String, String>() }

    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Daily Attendance — $todayKey", fontWeight = FontWeight.Bold, color = EmeraldDark)
            if (students.isEmpty()) {
                Text("Add students in the Students tab first.", style = MaterialTheme.typography.bodySmall)
            } else {
                students.forEach { stu ->
                    val status = marks[stu.id] ?: "P"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${stu.rollNumber.ifBlank { "-" }} • ${stu.fullName}", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("P" to EmeraldPrimary, "A" to AjrakRed, "L" to Color(0xFF9A7712)).forEach { (code, _) ->
                                FilterChip(
                                    selected = status == code,
                                    onClick = { marks[stu.id] = code },
                                    label = { Text(code) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        val map = students.associate { it.id to (marks[it.id] ?: "P") }
                        val cls = students.firstOrNull()?.className ?: "General"
                        viewModel.saveAttendance(
                            AttendanceRecord(
                                id = "${todayKey}_${cls.replace(" ", "_")}",
                                dateKey = todayKey,
                                className = cls,
                                statusByStudentId = map
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("class_save_attendance_btn")
                ) { Text("Save Today's Attendance", fontWeight = FontWeight.Bold) }
            }
        }
    }

    // Monthly Report
    val monthRecords = attendance.filter { it.dateKey.startsWith(monthPrefix) }
    Surface(shape = RoundedCornerShape(16.dp), color = EmeraldLightContainer, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Monthly Attendance Report ($monthPrefix)", fontWeight = FontWeight.ExtraBold, color = EmeraldDark)
            Text("Days recorded: ${monthRecords.size}", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
            students.forEach { stu ->
                val present = monthRecords.count { it.statusByStudentId[stu.id] == "P" }
                val total = monthRecords.count { stu.id in it.statusByStudentId }
                val pct = if (total > 0) (present * 100) / total else 0
                Text("${stu.fullName}: $present/$total days present ($pct%)", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ScheduleTab(viewModel: TeacherStudioViewModel) {
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()
    var day by remember { mutableStateOf("Monday") }
    var timeLabel by remember { mutableStateOf("09:00 AM") }
    var className by remember { mutableStateOf("Class 9") }
    var subject by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }

    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Add Class Period", fontWeight = FontWeight.Bold, color = EmeraldDark)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(day, { day = it }, label = { Text("Day") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(timeLabel, { timeLabel = it }, label = { Text("Time") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(className, { className = it }, label = { Text("Class") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(room, { room = it }, label = { Text("Room") }, modifier = Modifier.weight(0.7f), singleLine = true)
            }
            OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Button(
                onClick = {
                    if (subject.isNotBlank()) {
                        viewModel.saveSchedule(
                            ClassScheduleItem(
                                id = "sch_${System.currentTimeMillis()}",
                                dayOfWeek = day.trim(),
                                timeLabel = timeLabel.trim(),
                                className = className.trim(),
                                subject = subject.trim(),
                                room = room.trim()
                            )
                        )
                        subject = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Add to Timetable", fontWeight = FontWeight.Bold) }
        }
    }

    schedules.forEach { item ->
        Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${item.dayOfWeek} • ${item.timeLabel}", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    Text("${item.subject} — ${item.className}" + if (item.room.isNotBlank()) " (Room ${item.room})" else "", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { viewModel.deleteSchedule(item.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete period", tint = AjrakRed)
                }
            }
        }
    }
}

@Composable
private fun HomeworkTab(viewModel: TeacherStudioViewModel) {
    val context = LocalContext.current
    val homework by viewModel.homework.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("Class 9") }
    var subject by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Log Homework Assignment", fontWeight = FontWeight.Bold, color = EmeraldDark)
            OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(className, { className = it }, label = { Text("Class") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(dueDate, { dueDate = it }, label = { Text("Due Date") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(details, { details = it }, label = { Text("Instructions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.saveHomework(
                            HomeworkRecord(
                                id = "hw_${System.currentTimeMillis()}",
                                title = title.trim(),
                                className = className.trim(),
                                subject = subject.trim(),
                                dueDate = dueDate.trim(),
                                details = details.trim()
                            )
                        )
                        title = ""; details = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Save Homework Record", fontWeight = FontWeight.Bold) }
        }
    }

    homework.forEach { hw ->
        Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(hw.title, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text("${hw.className} • ${hw.subject} • Due: ${hw.dueDate.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall)
                    if (hw.details.isNotBlank()) Text(hw.details, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                }
                IconButton(onClick = { TeacherPdfExporter.shareText(context, hw.title, hw.details) }) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share homework", tint = EmeraldPrimary)
                }
                IconButton(onClick = { viewModel.deleteHomework(hw.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete homework", tint = AjrakRed)
                }
            }
        }
    }
}
