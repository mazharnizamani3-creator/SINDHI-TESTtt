package com.example.teachersstudio.ui.media

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.data.TeacherTrainingCatalog
import com.example.teachersstudio.data.TrainingCourse
import com.example.teachersstudio.ui.TeacherStudioViewModel
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun TeacherTrainingAcademyScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val progressMap by viewModel.trainingProgress.collectAsStateWithLifecycle()
    var activeCourse by remember { mutableStateOf<TrainingCourse?>(null) }

    BackHandler(enabled = activeCourse != null) {
        activeCourse = null
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(
            title = activeCourse?.title ?: "Teacher Training Academy",
            onBackClick = {
                if (activeCourse != null) activeCourse = null else onBack()
            },
            roundedBottom = false
        )

        val course = activeCourse
        if (course == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val earnedBadges = progressMap.values.count { it.quizPassed }
                Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Professional Growth Progress", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                "$earnedBadges / ${TeacherTrainingCatalog.courses.size} Badges Earned",
                                color = GoldAccent,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                TeacherTrainingCatalog.courses.forEach { c ->
                    val prog = progressMap[c.id]
                    val doneCount = prog?.completedLessonIds?.size ?: 0
                    val total = c.lessons.size.coerceAtLeast(1)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CreamCard,
                        border = BorderStroke(1.dp, if (prog?.quizPassed == true) EmeraldPrimary else CreamOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeCourse = c }
                            .testTag("training_course_${c.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (prog?.quizPassed == true) Icons.Rounded.CheckCircle else Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = if (prog?.quizPassed == true) EmeraldPrimary else GoldAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(c.title, style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            }
                            Text("${c.category} • ${c.durationLabel}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                            Text(c.description, style = MaterialTheme.typography.bodySmall)
                            LinearProgressIndicator(
                                progress = { (doneCount.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                                color = EmeraldPrimary,
                                trackColor = EmeraldLightContainer,
                                modifier = Modifier.fillMaxWidth().height(6.dp)
                            )
                            Text(
                                if (prog?.quizPassed == true) "Badge Earned • Quiz Passed ($doneCount/$total lessons)"
                                else "$doneCount/$total lessons completed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            val prog = progressMap[course.id]
            val selectedAnswers = remember(course.id) { mutableStateMapOf<Int, Int>() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                course.lessons.forEach { lesson ->
                    val completed = prog?.completedLessonIds?.contains(lesson.id) == true
                    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, if (completed) EmeraldPrimary else CreamOutline)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.Bold)
                            Text(lesson.summary, style = MaterialTheme.typography.bodySmall)
                            Text("Key Takeaways:", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            lesson.keyPoints.forEach { pt ->
                                Text("• $pt", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("Action Checklist:", style = MaterialTheme.typography.labelMedium, color = EmeraldDark, fontWeight = FontWeight.Bold)
                            lesson.actionChecklist.forEach { act ->
                                Text("☐ $act", style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = { viewModel.markLessonComplete(course.id, lesson.id) },
                                enabled = !completed,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(if (completed) "Lesson Completed ✓" else "Mark Lesson Complete", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Mini Quiz
                Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, GoldAccent)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Quick Mastery Quiz (60%+ earns badge)", style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                        course.quiz.forEachIndexed { qIdx, q ->
                            Text("${qIdx + 1}. ${q.question}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            q.options.forEachIndexed { oIdx, opt ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().clickable { selectedAnswers[qIdx] = oIdx }
                                ) {
                                    RadioButton(
                                        selected = selectedAnswers[qIdx] == oIdx,
                                        onClick = { selectedAnswers[qIdx] = oIdx }
                                    )
                                    Text(opt, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        Button(
                            onClick = {
                                val score = course.quiz.indices.count { selectedAnswers[it] == course.quiz[it].correctIndex }
                                viewModel.recordCourseQuizResult(course.id, score, course.quiz.size)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("training_submit_quiz_btn")
                        ) { Text("Submit Quiz & Check Badge", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}
