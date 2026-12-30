package com.example.teachersstudio.data

import androidx.compose.ui.unit.LayoutDirection
import org.json.JSONArray
import org.json.JSONObject

enum class StudioLanguage(
    val code: String,
    val label: String,
    val nativeLabel: String,
    val isRtl: Boolean
) {
    ENGLISH("en", "English", "English", false),
    SINDHI("sd", "Sindhi", "سنڌي", true),
    URDU("ur", "Urdu", "اردو", true);

    val layoutDirection: LayoutDirection
        get() = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    companion object {
        fun fromCode(code: String?): StudioLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class StudioSection(val titleEn: String, val subtitleEn: String) {
    CORE("Core Tools", "Papers, lesson plans, worksheets, photo solver & chat"),
    CLASSROOM("Classroom & Evaluation", "Answer checker, marksheets, homework, scripts & attendance"),
    MEDIA_TRAINING("Media & Training", "PDF assistant, slides, diagrams, voice teacher & academy")
}

enum class StudioToolId(
    val id: String,
    val titleEn: String,
    val subtitleEn: String,
    val section: StudioSection,
    val badge: String
) {
    PAPER_GENERATOR("paper_generator", "AI Paper Generator", "MCQs, short, long & answer key + PDF", StudioSection.CORE, "PDF"),
    LESSON_PLANNER("lesson_planner", "AI Lesson Planner", "Objectives, activities, homework & plan", StudioSection.CORE, "PDF"),
    WORKSHEET_GENERATOR("worksheet_generator", "AI Worksheet Generator", "Blanks, T/F, matching & key + PDF", StudioSection.CORE, "PDF"),
    QUESTION_SOLVER("question_solver", "AI Question Solver", "Photo/camera step-by-step solutions", StudioSection.CORE, "VISION"),
    TEACHING_ASSISTANT("teaching_assistant", "AI Teaching Assistant", "Streaming pedagogy chat & favorites", StudioSection.CORE, "LIVE"),

    ANSWER_CHECKER("answer_checker", "AI Answer Sheet Checker", "OCR, rubrics, flags & teacher approval", StudioSection.CLASSROOM, "REVIEW"),
    RESULT_GENERATOR("result_generator", "AI Result Generator", "Marks, grades, charts & marksheets", StudioSection.CLASSROOM, "PDF"),
    HOMEWORK_GENERATOR("homework_generator", "AI Homework Generator", "Chapter assignments & printable sheet", StudioSection.CLASSROOM, "PDF"),
    LECTURE_SCRIPT("lecture_script", "AI Lecture Script", "Examples, prompts & classroom script", StudioSection.CLASSROOM, "SCRIPT"),
    CLASS_MANAGEMENT("class_management", "Smart Class Management", "Students, attendance & schedules", StudioSection.CLASSROOM, "SYNC"),

    PDF_ASSISTANT("pdf_assistant", "AI PDF & Textbook", "Summaries, MCQs & Q&A w/ page refs", StudioSection.MEDIA_TRAINING, "PDF"),
    PRESENTATION_MAKER("presentation_maker", "AI Presentation Maker", "Slides, speaker notes, PPTX & PDF", StudioSection.MEDIA_TRAINING, "PPTX"),
    DIAGRAM_MAKER("diagram_maker", "AI Diagram & Infographic", "Educational visuals & PNG export", StudioSection.MEDIA_TRAINING, "IMG"),
    VOICE_TEACHER("voice_teacher", "AI Voice Teacher", "Speak questions & hear explanations", StudioSection.MEDIA_TRAINING, "VOICE"),
    TEACHER_TRAINING("teacher_training", "Teacher Training Academy", "Micro-courses, quizzes & badges", StudioSection.MEDIA_TRAINING, "LMS");

    companion object {
        fun fromId(id: String): StudioToolId? = entries.firstOrNull { it.id == id }
    }
}

sealed interface StudioUiState<out T> {
    data object Idle : StudioUiState<Nothing>
    data class Loading(val label: String = "Working...") : StudioUiState<Nothing>
    data class Streaming(val partialText: String) : StudioUiState<Nothing>
    data class Success<T>(val data: T) : StudioUiState<T>
    data class Error(val message: String, val isRetryable: Boolean = true) : StudioUiState<Nothing>
}

data class StudioHistoryItem(
    val id: String,
    val toolId: String,
    val title: String,
    val subtitle: String = "",
    val languageCode: String = "en",
    val content: String,
    val secondaryContent: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("toolId", toolId)
        put("title", title)
        put("subtitle", subtitle)
        put("languageCode", languageCode)
        put("content", content)
        put("secondaryContent", secondaryContent)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): StudioHistoryItem = StudioHistoryItem(
            id = o.optString("id"),
            toolId = o.optString("toolId"),
            title = o.optString("title"),
            subtitle = o.optString("subtitle"),
            languageCode = o.optString("languageCode", "en"),
            content = o.optString("content"),
            secondaryContent = o.optString("secondaryContent"),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
        )
    }
}

data class FavoriteResponseItem(
    val id: String,
    val prompt: String,
    val text: String,
    val languageCode: String = "en",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("prompt", prompt)
        put("text", text)
        put("languageCode", languageCode)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): FavoriteResponseItem = FavoriteResponseItem(
            id = o.optString("id"),
            prompt = o.optString("prompt"),
            text = o.optString("text"),
            languageCode = o.optString("languageCode", "en"),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
        )
    }
}

data class ChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class GeneratedDocument(
    val title: String,
    val subtitle: String,
    val body: String,
    val answerKey: String = "",
    val language: StudioLanguage = StudioLanguage.ENGLISH,
    val toolId: StudioToolId = StudioToolId.PAPER_GENERATOR
)

data class QuestionEvaluationItem(
    val questionLabel: String,
    val extractedAnswer: String,
    val suggestedMarks: Int,
    val maxMarks: Int,
    val feedback: String,
    val uncertainHandwriting: Boolean
)

data class AnswerSheetEvaluation(
    val id: String = "eval_${System.currentTimeMillis()}",
    val studentName: String,
    val rollNumber: String = "",
    val className: String = "",
    val subject: String = "",
    val totalSuggestedMarks: Int,
    val totalMaxMarks: Int,
    val overallFeedback: String,
    val items: List<QuestionEvaluationItem>,
    val uncertainFlags: List<String>,
    val teacherApproved: Boolean = false,
    val finalizedMarks: Int = totalSuggestedMarks,
    val teacherNotes: String = "",
    val languageCode: String = "en",
    val attachmentUrl: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toReportText(): String = buildString {
        appendLine("AI ANSWER SHEET EVALUATION REPORT")
        appendLine("Student: $studentName" + if (rollNumber.isNotBlank()) " | Roll: $rollNumber" else "")
        if (className.isNotBlank() || subject.isNotBlank()) {
            appendLine("Class: $className | Subject: $subject")
        }
        appendLine("Status: ${if (teacherApproved) "APPROVED BY TEACHER" else "PENDING TEACHER APPROVAL"}")
        appendLine("Final Score: ${if (teacherApproved) finalizedMarks else totalSuggestedMarks} / $totalMaxMarks (AI Suggested: $totalSuggestedMarks / $totalMaxMarks)")
        appendLine()
        appendLine("Overall Feedback:")
        appendLine(overallFeedback)
        if (uncertainFlags.isNotEmpty()) {
            appendLine()
            appendLine("Uncertain Handwriting Flags (Verify Manually):")
            uncertainFlags.forEach { appendLine("- $it") }
        }
        appendLine()
        appendLine("Question-by-Question Breakdown:")
        items.forEach { item ->
            val flag = if (item.uncertainHandwriting) " [VERIFY HANDWRITING]" else ""
            appendLine("${item.questionLabel}$flag — ${item.suggestedMarks}/${item.maxMarks} marks")
            appendLine("Extracted: ${item.extractedAnswer}")
            appendLine("Feedback: ${item.feedback}")
            appendLine()
        }
        if (teacherNotes.isNotBlank()) {
            appendLine("Teacher Remarks: $teacherNotes")
        }
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("studentName", studentName)
        put("rollNumber", rollNumber)
        put("className", className)
        put("subject", subject)
        put("totalSuggestedMarks", totalSuggestedMarks)
        put("totalMaxMarks", totalMaxMarks)
        put("overallFeedback", overallFeedback)
        put("teacherApproved", teacherApproved)
        put("finalizedMarks", finalizedMarks)
        put("teacherNotes", teacherNotes)
        put("languageCode", languageCode)
        put("attachmentUrl", attachmentUrl)
        put("updatedAt", updatedAt)
        put("uncertainFlags", JSONArray(uncertainFlags))
        put("items", JSONArray().apply {
            items.forEach { q ->
                put(JSONObject().apply {
                    put("questionLabel", q.questionLabel)
                    put("extractedAnswer", q.extractedAnswer)
                    put("suggestedMarks", q.suggestedMarks)
                    put("maxMarks", q.maxMarks)
                    put("feedback", q.feedback)
                    put("uncertainHandwriting", q.uncertainHandwriting)
                })
            }
        })
    }

    companion object {
        fun fromJson(o: JSONObject): AnswerSheetEvaluation {
            val itemsArr = o.optJSONArray("items") ?: JSONArray()
            val items = buildList {
                for (i in 0 until itemsArr.length()) {
                    val q = itemsArr.optJSONObject(i) ?: continue
                    add(
                        QuestionEvaluationItem(
                            questionLabel = q.optString("questionLabel", "Q${i + 1}"),
                            extractedAnswer = q.optString("extractedAnswer"),
                            suggestedMarks = q.optInt("suggestedMarks"),
                            maxMarks = q.optInt("maxMarks", 10),
                            feedback = q.optString("feedback"),
                            uncertainHandwriting = q.optBoolean("uncertainHandwriting", false)
                        )
                    )
                }
            }
            val flagsArr = o.optJSONArray("uncertainFlags") ?: JSONArray()
            val flags = buildList {
                for (i in 0 until flagsArr.length()) {
                    val s = flagsArr.optString(i)
                    if (s.isNotBlank()) add(s)
                }
            }
            val totalSug = o.optInt("totalSuggestedMarks")
            return AnswerSheetEvaluation(
                id = o.optString("id", "eval_${System.currentTimeMillis()}"),
                studentName = o.optString("studentName"),
                rollNumber = o.optString("rollNumber"),
                className = o.optString("className"),
                subject = o.optString("subject"),
                totalSuggestedMarks = totalSug,
                totalMaxMarks = o.optInt("totalMaxMarks", 100),
                overallFeedback = o.optString("overallFeedback"),
                items = items,
                uncertainFlags = flags,
                teacherApproved = o.optBoolean("teacherApproved", false),
                finalizedMarks = o.optInt("finalizedMarks", totalSug),
                teacherNotes = o.optString("teacherNotes"),
                languageCode = o.optString("languageCode", "en"),
                attachmentUrl = o.optString("attachmentUrl"),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }
    }
}

data class SlideItem(
    val title: String,
    val bullets: List<String>,
    val diagramSuggestion: String,
    val speakerNotes: String
)

data class SlideDeck(
    val title: String,
    val subtitle: String,
    val languageCode: String = "en",
    val slides: List<SlideItem>
) {
    fun toPlainText(): String = buildString {
        appendLine(title)
        if (subtitle.isNotBlank()) appendLine(subtitle)
        appendLine()
        slides.forEachIndexed { idx, s ->
            appendLine("Slide ${idx + 1}: ${s.title}")
            s.bullets.forEach { appendLine("• $it") }
            if (s.diagramSuggestion.isNotBlank()) {
                appendLine("Visual / Diagram Idea: ${s.diagramSuggestion}")
            }
            if (s.speakerNotes.isNotBlank()) {
                appendLine("Speaker Notes: ${s.speakerNotes}")
            }
            appendLine()
        }
    }
}

data class TeacherStudent(
    val id: String,
    val fullName: String,
    val rollNumber: String,
    val className: String,
    val guardianContact: String = "",
    val progressNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("fullName", fullName)
        put("rollNumber", rollNumber)
        put("className", className)
        put("guardianContact", guardianContact)
        put("progressNote", progressNote)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): TeacherStudent = TeacherStudent(
            id = o.optString("id"),
            fullName = o.optString("fullName"),
            rollNumber = o.optString("rollNumber"),
            className = o.optString("className"),
            guardianContact = o.optString("guardianContact"),
            progressNote = o.optString("progressNote"),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
        )
    }
}

data class AttendanceRecord(
    val id: String, // e.g. dateKey_className
    val dateKey: String, // YYYY-MM-DD
    val className: String,
    val statusByStudentId: Map<String, String>, // "P", "A", "L"
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("dateKey", dateKey)
        put("className", className)
        put("updatedAt", updatedAt)
        put("statusMap", JSONObject(statusByStudentId))
    }

    companion object {
        fun fromJson(o: JSONObject): AttendanceRecord {
            val mapObj = o.optJSONObject("statusMap") ?: JSONObject()
            val map = mutableMapOf<String, String>()
            val keys = mapObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = mapObj.optString(k, "P")
            }
            return AttendanceRecord(
                id = o.optString("id"),
                dateKey = o.optString("dateKey"),
                className = o.optString("className"),
                statusByStudentId = map,
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }
    }
}

data class ClassScheduleItem(
    val id: String,
    val dayOfWeek: String,
    val timeLabel: String,
    val className: String,
    val subject: String,
    val room: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("dayOfWeek", dayOfWeek)
        put("timeLabel", timeLabel)
        put("className", className)
        put("subject", subject)
        put("room", room)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): ClassScheduleItem = ClassScheduleItem(
            id = o.optString("id"),
            dayOfWeek = o.optString("dayOfWeek", "Monday"),
            timeLabel = o.optString("timeLabel"),
            className = o.optString("className"),
            subject = o.optString("subject"),
            room = o.optString("room"),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
        )
    }
}

data class HomeworkRecord(
    val id: String,
    val title: String,
    val className: String,
    val subject: String,
    val dueDate: String,
    val details: String,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("className", className)
        put("subject", subject)
        put("dueDate", dueDate)
        put("details", details)
        put("updatedAt", updatedAt)
    }

    companion object {
        fun fromJson(o: JSONObject): HomeworkRecord = HomeworkRecord(
            id = o.optString("id"),
            title = o.optString("title"),
            className = o.optString("className"),
            subject = o.optString("subject"),
            dueDate = o.optString("dueDate"),
            details = o.optString("details"),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
        )
    }
}

data class SubjectMark(
    val subject: String,
    val obtained: Int,
    val maxMarks: Int
)

data class StudentResultRecord(
    val id: String,
    val studentName: String,
    val rollNumber: String,
    val className: String,
    val examTitle: String,
    val subjects: List<SubjectMark>,
    val remarks: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalObtained: Int get() = subjects.sumOf { it.obtained }
    val totalMax: Int get() = subjects.sumOf { it.maxMarks }.coerceAtLeast(1)
    val percentage: Double get() = (totalObtained * 100.0) / totalMax
    val grade: String
        get() = when {
            percentage >= 90 -> "A+"
            percentage >= 80 -> "A"
            percentage >= 70 -> "B+"
            percentage >= 60 -> "B"
            percentage >= 50 -> "C"
            percentage >= 40 -> "D"
            else -> "F"
        }

    fun toMarksheetText(): String = buildString {
        appendLine("OFFICIAL STUDENT MARKSHEET")
        appendLine("Exam: $examTitle")
        appendLine("Student: $studentName | Roll No: ${rollNumber.ifBlank { "—" }} | Class: $className")
        appendLine("------------------------------------------------")
        subjects.forEach { s ->
            val pct = if (s.maxMarks > 0) (s.obtained * 100) / s.maxMarks else 0
            appendLine("${s.subject}: ${s.obtained} / ${s.maxMarks} ($pct%)")
        }
        appendLine("------------------------------------------------")
        appendLine("Total: $totalObtained / $totalMax")
        appendLine("Percentage: ${"%.1f".format(percentage)}%")
        appendLine("Grade: $grade")
        if (remarks.isNotBlank()) appendLine("Teacher Remarks: $remarks")
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("studentName", studentName)
        put("rollNumber", rollNumber)
        put("className", className)
        put("examTitle", examTitle)
        put("remarks", remarks)
        put("updatedAt", updatedAt)
        put("subjects", JSONArray().apply {
            subjects.forEach { s ->
                put(JSONObject().apply {
                    put("subject", s.subject)
                    put("obtained", s.obtained)
                    put("maxMarks", s.maxMarks)
                })
            }
        })
    }

    companion object {
        fun fromJson(o: JSONObject): StudentResultRecord {
            val arr = o.optJSONArray("subjects") ?: JSONArray()
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val s = arr.optJSONObject(i) ?: continue
                    add(
                        SubjectMark(
                            subject = s.optString("subject"),
                            obtained = s.optInt("obtained"),
                            maxMarks = s.optInt("maxMarks", 100)
                        )
                    )
                }
            }
            return StudentResultRecord(
                id = o.optString("id"),
                studentName = o.optString("studentName"),
                rollNumber = o.optString("rollNumber"),
                className = o.optString("className"),
                examTitle = o.optString("examTitle", "Term Exam"),
                subjects = list,
                remarks = o.optString("remarks"),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }
    }
}

data class TrainingQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

data class TrainingLesson(
    val id: String,
    val title: String,
    val summary: String,
    val keyPoints: List<String>,
    val actionChecklist: List<String>
)

data class TrainingCourse(
    val id: String,
    val title: String,
    val category: String,
    val durationLabel: String,
    val description: String,
    val lessons: List<TrainingLesson>,
    val quiz: List<TrainingQuizQuestion>
)

data class TrainingCourseProgress(
    val courseId: String,
    val completedLessonIds: Set<String> = emptySet(),
    val quizPassed: Boolean = false,
    val quizScore: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
