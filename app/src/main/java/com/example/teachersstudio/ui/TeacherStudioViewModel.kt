package com.example.teachersstudio.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.teachersstudio.ai.RenderedPdfPage
import com.example.teachersstudio.ai.TeacherAiClient
import com.example.teachersstudio.ai.TeacherMediaCompressor
import com.example.teachersstudio.data.AnswerSheetEvaluation
import com.example.teachersstudio.data.AttendanceRecord
import com.example.teachersstudio.data.ChatTurn
import com.example.teachersstudio.data.ClassScheduleItem
import com.example.teachersstudio.data.FavoriteResponseItem
import com.example.teachersstudio.data.GeneratedDocument
import com.example.teachersstudio.data.HomeworkRecord
import com.example.teachersstudio.data.SlideDeck
import com.example.teachersstudio.data.StudentResultRecord
import com.example.teachersstudio.data.StudioHistoryItem
import com.example.teachersstudio.data.StudioLanguage
import com.example.teachersstudio.data.StudioToolId
import com.example.teachersstudio.data.StudioUiState
import com.example.teachersstudio.data.TeacherStudent
import com.example.teachersstudio.data.TeacherStudioRepository
import com.example.teachersstudio.data.TrainingCourseProgress
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TeacherStudioViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = TeacherStudioRepository(application)

    private val _language = MutableStateFlow(repo.loadPreferredLanguage())
    val language: StateFlow<StudioLanguage> = _language.asStateFlow()

    private val _activeTool = MutableStateFlow<StudioToolId?>(null)
    val activeTool: StateFlow<StudioToolId?> = _activeTool.asStateFlow()

    private val _history = MutableStateFlow<List<StudioHistoryItem>>(emptyList())
    val history: StateFlow<List<StudioHistoryItem>> = _history.asStateFlow()

    private val _favorites = MutableStateFlow<List<FavoriteResponseItem>>(emptyList())
    val favorites: StateFlow<List<FavoriteResponseItem>> = _favorites.asStateFlow()

    private val _students = MutableStateFlow<List<TeacherStudent>>(emptyList())
    val students: StateFlow<List<TeacherStudent>> = _students.asStateFlow()

    private val _attendance = MutableStateFlow<List<AttendanceRecord>>(emptyList())
    val attendance: StateFlow<List<AttendanceRecord>> = _attendance.asStateFlow()

    private val _schedules = MutableStateFlow<List<ClassScheduleItem>>(emptyList())
    val schedules: StateFlow<List<ClassScheduleItem>> = _schedules.asStateFlow()

    private val _homework = MutableStateFlow<List<HomeworkRecord>>(emptyList())
    val homework: StateFlow<List<HomeworkRecord>> = _homework.asStateFlow()

    private val _results = MutableStateFlow<List<StudentResultRecord>>(emptyList())
    val results: StateFlow<List<StudentResultRecord>> = _results.asStateFlow()

    private val _evaluations = MutableStateFlow<List<AnswerSheetEvaluation>>(emptyList())
    val evaluations: StateFlow<List<AnswerSheetEvaluation>> = _evaluations.asStateFlow()

    private val _trainingProgress = MutableStateFlow<Map<String, TrainingCourseProgress>>(emptyMap())
    val trainingProgress: StateFlow<Map<String, TrainingCourseProgress>> = _trainingProgress.asStateFlow()

    private val _docState = MutableStateFlow<StudioUiState<GeneratedDocument>>(StudioUiState.Idle)
    val docState: StateFlow<StudioUiState<GeneratedDocument>> = _docState.asStateFlow()

    private val _solverState = MutableStateFlow<StudioUiState<String>>(StudioUiState.Idle)
    val solverState: StateFlow<StudioUiState<String>> = _solverState.asStateFlow()

    private val _evalState = MutableStateFlow<StudioUiState<AnswerSheetEvaluation>>(StudioUiState.Idle)
    val evalState: StateFlow<StudioUiState<AnswerSheetEvaluation>> = _evalState.asStateFlow()

    private val _pdfAssistantState = MutableStateFlow<StudioUiState<String>>(StudioUiState.Idle)
    val pdfAssistantState: StateFlow<StudioUiState<String>> = _pdfAssistantState.asStateFlow()

    private val _pdfPagesPreview = MutableStateFlow<List<RenderedPdfPage>>(emptyList())
    val pdfPagesPreview: StateFlow<List<RenderedPdfPage>> = _pdfPagesPreview.asStateFlow()

    private val _deckState = MutableStateFlow<StudioUiState<SlideDeck>>(StudioUiState.Idle)
    val deckState: StateFlow<StudioUiState<SlideDeck>> = _deckState.asStateFlow()

    private val _diagramState = MutableStateFlow<StudioUiState<Bitmap>>(StudioUiState.Idle)
    val diagramState: StateFlow<StudioUiState<Bitmap>> = _diagramState.asStateFlow()

    private val _chatTurns = MutableStateFlow<List<ChatTurn>>(emptyList())
    val chatTurns: StateFlow<List<ChatTurn>> = _chatTurns.asStateFlow()

    private val _chatStreaming = MutableStateFlow(false)
    val chatStreaming: StateFlow<Boolean> = _chatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _voiceReplyState = MutableStateFlow<StudioUiState<String>>(StudioUiState.Idle)
    val voiceReplyState: StateFlow<StudioUiState<String>> = _voiceReplyState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var activeGenJob: Job? = null

    val isSignedIn: Boolean get() = repo.isSignedIn()

    init {
        refreshAllData()
    }

    fun refreshAllData() {
        viewModelScope.launch {
            _history.value = repo.loadHistory()
            _favorites.value = repo.loadFavorites()
            _students.value = repo.loadStudents()
            _attendance.value = repo.loadAttendance()
            _schedules.value = repo.loadSchedules()
            _homework.value = repo.loadHomework()
            _results.value = repo.loadResults()
            _evaluations.value = repo.loadEvaluations()
            _trainingProgress.value = repo.loadTrainingProgress()
        }
    }

    fun setLanguage(lang: StudioLanguage) {
        _language.value = lang
        repo.savePreferredLanguage(lang)
    }

    fun openTool(tool: StudioToolId?) {
        activeGenJob?.cancel()
        _activeTool.value = tool
        _statusBanner.value = null
    }

    fun openHistoryItem(item: StudioHistoryItem) {
        val tool = StudioToolId.fromId(item.toolId) ?: StudioToolId.PAPER_GENERATOR
        val lang = StudioLanguage.fromCode(item.languageCode)
        _language.value = lang
        _docState.value = StudioUiState.Success(
            GeneratedDocument(
                title = item.title,
                subtitle = item.subtitle,
                body = item.content,
                answerKey = item.secondaryContent,
                language = lang,
                toolId = tool
            )
        )
        _activeTool.value = when (tool) {
            StudioToolId.PAPER_GENERATOR,
            StudioToolId.WORKSHEET_GENERATOR,
            StudioToolId.LESSON_PLANNER,
            StudioToolId.HOMEWORK_GENERATOR,
            StudioToolId.LECTURE_SCRIPT -> tool
            StudioToolId.QUESTION_SOLVER -> {
                _solverState.value = StudioUiState.Success(item.content)
                tool
            }
            StudioToolId.PDF_ASSISTANT -> {
                _pdfAssistantState.value = StudioUiState.Success(item.content)
                tool
            }
            else -> StudioToolId.PAPER_GENERATOR
        }
    }

    fun resetDocState() {
        _docState.value = StudioUiState.Idle
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    private fun showBanner(msg: String) {
        _statusBanner.value = msg
    }

    fun generateDocument(
        toolId: StudioToolId,
        title: String,
        subtitle: String,
        prompt: String,
        expectAnswerKeySplit: Boolean = false
    ) {
        activeGenJob?.cancel()
        val lang = _language.value
        activeGenJob = viewModelScope.launch {
            _docState.value = StudioUiState.Loading("Generating ${toolId.titleEn} in ${lang.label}...")
            val finalPrompt = buildString {
                appendLine("Output Language: ${lang.label} (${lang.nativeLabel}).")
                appendLine(prompt)
                if (expectAnswerKeySplit) {
                    appendLine()
                    appendLine("IMPORTANT: Put the exact marker line ===ANSWER_KEY=== before the Answer Key & Marking Scheme section so the app can print it separately.")
                }
            }
            var failed = false
            try {
                TeacherAiClient.streamText(finalPrompt).collect { partial ->
                    _docState.value = StudioUiState.Streaming(partial)
                }
            } catch (e: Exception) {
                failed = true
                _docState.value = StudioUiState.Error(e.localizedMessage ?: "Generation failed.")
            }
            if (!failed) {
                val raw = (_docState.value as? StudioUiState.Streaming)?.partialText.orEmpty().trim()
                if (raw.isBlank()) {
                    _docState.value = StudioUiState.Error("No content received. Please retry.")
                } else {
                    val parts = if (expectAnswerKeySplit && raw.contains("===ANSWER_KEY===")) {
                        val split = raw.split("===ANSWER_KEY===", limit = 2)
                        split[0].trim() to split.getOrElse(1) { "" }.trim()
                    } else {
                        raw to ""
                    }
                    val doc = GeneratedDocument(
                        title = title,
                        subtitle = subtitle,
                        body = parts.first,
                        answerKey = parts.second,
                        language = lang,
                        toolId = toolId
                    )
                    _docState.value = StudioUiState.Success(doc)
                    saveDocumentToHistory(doc)
                }
            }
        }
    }

    fun saveDocumentToHistory(doc: GeneratedDocument) {
        viewModelScope.launch {
            val item = StudioHistoryItem(
                id = "${doc.toolId.id}_${System.currentTimeMillis()}",
                toolId = doc.toolId.id,
                title = doc.title.take(180),
                subtitle = doc.subtitle.take(240),
                languageCode = doc.language.code,
                content = doc.body,
                secondaryContent = doc.answerKey,
                updatedAt = System.currentTimeMillis()
            )
            val synced = repo.saveHistory(item)
            _history.value = repo.loadHistory()
            showBanner(if (synced) "Saved to cloud history." else "Saved locally on device (sign in to sync).")
        }
    }

    fun deleteHistoryItem(id: String) {
        viewModelScope.launch {
            repo.deleteHistory(id)
            _history.value = repo.loadHistory()
        }
    }

    // -------- Photo Question Solver --------
    fun solveQuestionFromUri(uri: Uri, extraNote: String) {
        activeGenJob?.cancel()
        val lang = _language.value
        activeGenJob = viewModelScope.launch {
            _solverState.value = StudioUiState.Loading("Compressing photo & analyzing question...")
            val compressed = TeacherMediaCompressor.compressImageUri(getApplication(), uri)
                .getOrElse {
                    _solverState.value = StudioUiState.Error(it.localizedMessage ?: "Unable to read photo.")
                    return@launch
                }
            val prompt = buildString {
                appendLine("You are solving a textbook or exam question from this photo.")
                appendLine("Language: ${lang.label} (${lang.nativeLabel}).")
                appendLine("Provide: (1) Problem statement transcribed cleanly, (2) Step-by-step solution with formulas, (3) Final boxed/highlighted answer, (4) A quick teaching tip for explaining it in class.")
                if (extraNote.isNotBlank()) appendLine("Teacher note: $extraNote")
            }
            var failed = false
            try {
                TeacherAiClient.streamText(prompt, listOf(compressed.bytes to compressed.mimeType))
                    .collect { partial -> _solverState.value = StudioUiState.Streaming(partial) }
            } catch (e: Exception) {
                failed = true
                _solverState.value = StudioUiState.Error(e.localizedMessage ?: "Failed to solve photo.")
            }
            if (!failed) {
                val text = (_solverState.value as? StudioUiState.Streaming)?.partialText.orEmpty().trim()
                if (text.isBlank()) {
                    _solverState.value = StudioUiState.Error("No solution returned. Try a clearer photo.")
                } else {
                    _solverState.value = StudioUiState.Success(text)
                    saveDocumentToHistory(
                        GeneratedDocument(
                            title = "Solved Question: ${extraNote.ifBlank { "Photo Solution" }}",
                            subtitle = "AI Question Solver • ${lang.label}",
                            body = text,
                            language = lang,
                            toolId = StudioToolId.QUESTION_SOLVER
                        )
                    )
                }
            }
        }
    }

    // -------- Teaching Assistant Chat --------
    fun sendChatMessage(message: String) {
        val clean = message.trim()
        if (clean.isBlank() || _chatStreaming.value) return
        _chatError.value = null
        val userTurn = ChatTurn(id = "u_${System.currentTimeMillis()}", isUser = true, text = clean)
        val assistantId = "a_${System.currentTimeMillis() + 1}"
        val prior = _chatTurns.value
        _chatTurns.value = prior + userTurn + ChatTurn(id = assistantId, isUser = false, text = "")
        _chatStreaming.value = true

        viewModelScope.launch {
            val res = TeacherAiClient.streamChatTurn(prior, clean, _language.value) { partial ->
                _chatTurns.value = _chatTurns.value.map {
                    if (it.id == assistantId) it.copy(text = partial) else it
                }
            }
            _chatStreaming.value = false
            res.onFailure { err ->
                _chatError.value = err.localizedMessage ?: "Reply failed."
                _chatTurns.value = _chatTurns.value.filterNot { it.id == assistantId && it.text.isBlank() }
            }
        }
    }

    fun clearChat() {
        _chatTurns.value = emptyList()
        _chatError.value = null
    }

    fun saveFavoriteReply(prompt: String, text: String) {
        viewModelScope.launch {
            val fav = FavoriteResponseItem(
                id = "fav_${System.currentTimeMillis()}",
                prompt = prompt.ifBlank { "Teaching Assistant Note" },
                text = text,
                languageCode = _language.value.code
            )
            val synced = repo.saveFavorite(fav)
            _favorites.value = repo.loadFavorites()
            showBanner(if (synced) "Saved to Favorites (cloud synced)." else "Saved to Favorites locally.")
        }
    }

    fun deleteFavorite(id: String) {
        viewModelScope.launch {
            repo.deleteFavorite(id)
            _favorites.value = repo.loadFavorites()
        }
    }

    // -------- Answer Sheet Checker --------
    fun evaluateAnswerSheet(
        studentName: String,
        rollNumber: String,
        className: String,
        subject: String,
        markingScheme: String,
        totalMaxMarks: Int,
        imageUris: List<Uri>,
        pdfUri: Uri?
    ) {
        activeGenJob?.cancel()
        val lang = _language.value
        activeGenJob = viewModelScope.launch {
            _evalState.value = StudioUiState.Loading("Preparing & compressing answer sheets...")
            val media = mutableListOf<Pair<ByteArray, String>>()
            for (uri in imageUris.take(6)) {
                TeacherMediaCompressor.compressImageUri(getApplication(), uri, maxDimension = 1280, quality = 74)
                    .onSuccess { media.add(it.bytes to it.mimeType) }
            }
            if (pdfUri != null && media.size < 6) {
                TeacherMediaCompressor.renderPdfPages(
                    context = getApplication(),
                    uri = pdfUri,
                    startPage1Based = 1,
                    endPage1Based = (6 - media.size).coerceAtLeast(1),
                    maxPages = (6 - media.size).coerceAtLeast(1)
                ).onSuccess { pages ->
                    pages.forEach { media.add(it.jpegBytes to "image/jpeg") }
                }
            }
            if (media.isEmpty()) {
                _evalState.value = StudioUiState.Error("Please attach at least one readable photo or PDF of the answer sheet.")
                return@launch
            }
            _evalState.value = StudioUiState.Loading("Analyzing handwriting & rubric (${media.size} page(s))...")
            val uploadUrl = if (repo.isSignedIn()) {
                repo.uploadTeacherSheetBytes(media.first().first, "sheet_${studentName}", "image/jpeg").orEmpty()
            } else ""

            val result = TeacherAiClient.evaluateAnswerSheets(
                studentName = studentName,
                rollNumber = rollNumber,
                className = className,
                subject = subject,
                markingScheme = markingScheme,
                totalMaxMarks = totalMaxMarks,
                language = lang,
                mediaPages = media
            )
            result.onSuccess { eval ->
                val withUrl = eval.copy(attachmentUrl = uploadUrl)
                _evalState.value = StudioUiState.Success(withUrl)
            }.onFailure { err ->
                _evalState.value = StudioUiState.Error(err.localizedMessage ?: "Evaluation failed.")
            }
        }
    }

    fun approveAndSaveEvaluation(eval: AnswerSheetEvaluation, finalizedMarks: Int, teacherNotes: String) {
        viewModelScope.launch {
            val approved = eval.copy(
                teacherApproved = true,
                finalizedMarks = finalizedMarks.coerceIn(0, eval.totalMaxMarks),
                teacherNotes = teacherNotes.trim(),
                updatedAt = System.currentTimeMillis()
            )
            _evalState.value = StudioUiState.Success(approved)
            val synced = repo.saveEvaluation(approved)
            _evaluations.value = repo.loadEvaluations()
            showBanner(
                if (synced) "Evaluation approved & synced securely."
                else "Evaluation approved & saved on device (sign in to sync)."
            )
        }
    }

    // -------- PDF & Textbook Assistant --------
    fun inspectAndRunPdfAssistant(
        uri: Uri,
        startPage: Int,
        endPage: Int,
        taskMode: String,
        questionText: String
    ) {
        activeGenJob?.cancel()
        val lang = _language.value
        activeGenJob = viewModelScope.launch {
            _pdfAssistantState.value = StudioUiState.Loading("Rendering PDF pages $startPage–$endPage...")
            val pages = TeacherMediaCompressor.renderPdfPages(
                context = getApplication(),
                uri = uri,
                startPage1Based = startPage,
                endPage1Based = endPage,
                maxPages = 6
            ).getOrElse {
                _pdfAssistantState.value = StudioUiState.Error(it.localizedMessage ?: "Could not render PDF pages.")
                return@launch
            }
            _pdfPagesPreview.value = pages
            val pageRangeLabel = pages.joinToString(", ") { "Page ${it.pageNumber}" }
            val prompt = buildString {
                appendLine("You are analyzing scanned textbook/PDF pages in order: $pageRangeLabel.")
                appendLine("ALWAYS cite exact page references (e.g., [Page ${pages.first().pageNumber}]) beside summaries, answers, and questions.")
                appendLine("Output Language: ${lang.label} (${lang.nativeLabel}).")
                appendLine("Task Mode: $taskMode")
                if (questionText.isNotBlank()) appendLine("Teacher Question / Focus: $questionText")
            }
            val media = pages.map { it.jpegBytes to "image/jpeg" }
            var failed = false
            try {
                TeacherAiClient.streamText(prompt, media).collect { partial ->
                    _pdfAssistantState.value = StudioUiState.Streaming(partial)
                }
            } catch (e: Exception) {
                failed = true
                _pdfAssistantState.value = StudioUiState.Error(e.localizedMessage ?: "PDF analysis failed.")
            }
            if (!failed) {
                val out = (_pdfAssistantState.value as? StudioUiState.Streaming)?.partialText.orEmpty().trim()
                if (out.isBlank()) {
                    _pdfAssistantState.value = StudioUiState.Error("No text generated. Try fewer pages or a clearer PDF.")
                } else {
                    _pdfAssistantState.value = StudioUiState.Success(out)
                    saveDocumentToHistory(
                        GeneratedDocument(
                            title = "PDF $taskMode ($pageRangeLabel)",
                            subtitle = "AI PDF Assistant • ${lang.label}",
                            body = out,
                            language = lang,
                            toolId = StudioToolId.PDF_ASSISTANT
                        )
                    )
                }
            }
        }
    }

    // -------- Presentation Maker --------
    fun generatePresentation(topic: String, grade: String, slideCount: Int, notes: String) {
        activeGenJob?.cancel()
        val lang = _language.value
        activeGenJob = viewModelScope.launch {
            _deckState.value = StudioUiState.Loading("Designing $slideCount slides in ${lang.label}...")
            val res = TeacherAiClient.generateSlideDeck(topic, grade, slideCount, lang, notes)
            res.onSuccess { deck ->
                _deckState.value = StudioUiState.Success(deck)
                saveDocumentToHistory(
                    GeneratedDocument(
                        title = deck.title,
                        subtitle = "Presentation • ${deck.slides.size} slides",
                        body = deck.toPlainText(),
                        language = lang,
                        toolId = StudioToolId.PRESENTATION_MAKER
                    )
                )
            }.onFailure { err ->
                _deckState.value = StudioUiState.Error(err.localizedMessage ?: "Slide generation failed.")
            }
        }
    }

    fun updateDeck(deck: SlideDeck) {
        _deckState.value = StudioUiState.Success(deck)
    }

    // -------- Diagram & Infographic Maker --------
    fun generateDiagram(subject: String, topic: String, styleType: String, details: String) {
        activeGenJob?.cancel()
        activeGenJob = viewModelScope.launch {
            _diagramState.value = StudioUiState.Loading("Generating educational visual (may take 30–60s)...")
            val res = TeacherAiClient.generateDiagramImage(subject, topic, styleType, details)
            res.onSuccess { bmp ->
                _diagramState.value = StudioUiState.Success(bmp)
            }.onFailure { err ->
                _diagramState.value = StudioUiState.Error(err.localizedMessage ?: "Diagram generation failed.")
            }
        }
    }

    // -------- Voice Teacher --------
    fun askVoiceTeacher(spokenQuestion: String) {
        val q = spokenQuestion.trim()
        if (q.isBlank()) return
        val lang = _language.value
        activeGenJob?.cancel()
        activeGenJob = viewModelScope.launch {
            _voiceReplyState.value = StudioUiState.Loading("Preparing spoken explanation...")
            val prompt = """
                A teacher or student just asked this question aloud: "$q"
                Respond in ${lang.label} (${lang.nativeLabel}) in a warm, clear, speakable classroom voice.
                Keep it concise (5–8 short sentences) with zero markdown symbols so Text-to-Speech reads it smoothly.
            """.trimIndent()
            var failed = false
            try {
                TeacherAiClient.streamText(prompt).collect { partial ->
                    _voiceReplyState.value = StudioUiState.Streaming(partial)
                }
            } catch (e: Exception) {
                failed = true
                _voiceReplyState.value = StudioUiState.Error(e.localizedMessage ?: "Voice answer failed.")
            }
            if (!failed) {
                val out = (_voiceReplyState.value as? StudioUiState.Streaming)?.partialText.orEmpty().trim()
                if (out.isBlank()) _voiceReplyState.value = StudioUiState.Error("Empty reply. Please retry.")
                else _voiceReplyState.value = StudioUiState.Success(out)
            }
        }
    }

    // -------- Classroom CRUD --------
    fun saveStudent(student: TeacherStudent) {
        viewModelScope.launch {
            val synced = repo.saveStudent(student)
            _students.value = repo.loadStudents()
            showBanner(if (synced) "Student saved to cloud." else "Student saved locally.")
        }
    }

    fun deleteStudent(id: String) {
        viewModelScope.launch {
            repo.deleteStudent(id)
            _students.value = repo.loadStudents()
        }
    }

    fun saveAttendance(record: AttendanceRecord) {
        viewModelScope.launch {
            val synced = repo.saveAttendance(record)
            _attendance.value = repo.loadAttendance()
            showBanner(if (synced) "Attendance saved & synced." else "Attendance saved on device.")
        }
    }

    fun saveSchedule(item: ClassScheduleItem) {
        viewModelScope.launch {
            repo.saveSchedule(item)
            _schedules.value = repo.loadSchedules()
        }
    }

    fun deleteSchedule(id: String) {
        viewModelScope.launch {
            repo.deleteSchedule(id)
            _schedules.value = repo.loadSchedules()
        }
    }

    fun saveHomework(item: HomeworkRecord) {
        viewModelScope.launch {
            val synced = repo.saveHomework(item)
            _homework.value = repo.loadHomework()
            showBanner(if (synced) "Homework recorded & synced." else "Homework saved locally.")
        }
    }

    fun deleteHomework(id: String) {
        viewModelScope.launch {
            repo.deleteHomework(id)
            _homework.value = repo.loadHomework()
        }
    }

    fun saveResult(record: StudentResultRecord) {
        viewModelScope.launch {
            val synced = repo.saveResult(record)
            _results.value = repo.loadResults()
            showBanner(if (synced) "Marksheet saved & synced." else "Marksheet saved locally.")
        }
    }

    fun deleteResult(id: String) {
        viewModelScope.launch {
            repo.deleteResult(id)
            _results.value = repo.loadResults()
        }
    }

    // -------- Training Progress --------
    fun markLessonComplete(courseId: String, lessonId: String) {
        viewModelScope.launch {
            val existing = _trainingProgress.value[courseId] ?: TrainingCourseProgress(courseId)
            val updated = existing.copy(
                completedLessonIds = existing.completedLessonIds + lessonId,
                updatedAt = System.currentTimeMillis()
            )
            repo.saveTrainingProgress(updated)
            _trainingProgress.value = _trainingProgress.value + (courseId to updated)
        }
    }

    fun recordCourseQuizResult(courseId: String, score: Int, total: Int) {
        viewModelScope.launch {
            val existing = _trainingProgress.value[courseId] ?: TrainingCourseProgress(courseId)
            val passed = total > 0 && (score * 100) / total >= 60
            val updated = existing.copy(
                quizPassed = existing.quizPassed || passed,
                quizScore = maxOf(existing.quizScore, score),
                updatedAt = System.currentTimeMillis()
            )
            repo.saveTrainingProgress(updated)
            _trainingProgress.value = _trainingProgress.value + (courseId to updated)
            showBanner(if (passed) "Badge earned! Quiz passed ($score/$total)." else "Quiz completed ($score/$total). Score 60%+ to earn badge.")
        }
    }
}
