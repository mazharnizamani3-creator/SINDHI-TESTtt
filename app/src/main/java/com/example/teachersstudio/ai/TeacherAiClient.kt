package com.example.teachersstudio.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.teachersstudio.data.AnswerSheetEvaluation
import com.example.teachersstudio.data.ChatTurn
import com.example.teachersstudio.data.QuestionEvaluationItem
import com.example.teachersstudio.data.SlideDeck
import com.example.teachersstudio.data.SlideItem
import com.example.teachersstudio.data.StudioLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

object TeacherAiClient {
    private const val TAG = "TeacherAiClient"
    private const val PRIMARY_MODEL = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    private const val IMAGE_MODEL = "gemini-nano-banana-2.1"

    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L
    private const val IMAGE_TIMEOUT_MS = 60_000L

    private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_PHRASES = listOf(
        "unavailable", "overloaded", "high demand", "resource exhausted",
        "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
    )

    private const val TEXT_SYSTEM_PROMPT = """
        You are Smart Sindh AI Teachers Studio — an expert senior educator and curriculum designer
        for Sindh, Pakistan (Sindh Textbook Board / STBB, STS, SPSC, school & college classrooms).
        Always write clean, well-structured, classroom-ready educational content.
        When Sindhi is requested, write accurate, natural Sindhi script (UTF-8 RTL).
        When Urdu is requested, write accurate, natural Urdu script (UTF-8 RTL).
        When English is requested, write clear, crisp English (LTR).
        Use clear section headings, numbered questions, bullet points, and accurate formulas.
        Do not wrap the entire response in markdown code fences.
    """

    private fun createTextModel(modelName: String, level: ThinkingLevel, systemPrompt: String = TEXT_SYSTEM_PROMPT): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPrompt.trimIndent()) },
            generationConfig = generationConfig {
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryTextModel: GenerativeModel by lazy {
        createTextModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackTextModel: GenerativeModel by lazy {
        createTextModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "totalSuggestedMarks" to Schema.integer(),
            "totalMaxMarks" to Schema.integer(),
            "overallFeedback" to Schema.string(),
            "uncertainFlags" to Schema.array(Schema.string()),
            "items" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "questionLabel" to Schema.string(),
                        "extractedAnswer" to Schema.string(),
                        "suggestedMarks" to Schema.integer(),
                        "maxMarks" to Schema.integer(),
                        "feedback" to Schema.string(),
                        "uncertainHandwriting" to Schema.boolean()
                    )
                )
            )
        )
    )

    private fun createEvalModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are a careful exam evaluator assisting a human teacher. " +
                        "Transcribe handwritten student answers faithfully from the provided images/PDF pages, " +
                        "compare strictly against the teacher's marking scheme/rubric, explain mistakes clearly, " +
                        "suggest fair marks, and ALWAYS flag any illegible or ambiguous handwriting with uncertainHandwriting=true " +
                        "and a short note in uncertainFlags. Respond strictly in JSON matching the schema."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = evaluationSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryEvalModel: GenerativeModel by lazy {
        createEvalModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackEvalModel: GenerativeModel by lazy {
        createEvalModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val slideDeckSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(),
            "subtitle" to Schema.string(),
            "slides" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(),
                        "bullets" to Schema.array(Schema.string()),
                        "diagramSuggestion" to Schema.string(),
                        "speakerNotes" to Schema.string()
                    )
                )
            )
        )
    )

    private fun createSlidesModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are an expert classroom presentation designer. Build engaging, concise, " +
                        "teacher-ready slide decks with clear bullet points, practical diagram/visual suggestions, " +
                        "and helpful speaker notes in the requested language. Respond strictly in JSON."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = slideDeckSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primarySlidesModel: GenerativeModel by lazy {
        createSlidesModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackSlidesModel: GenerativeModel by lazy {
        createSlidesModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val imageModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = IMAGE_MODEL,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private fun formatUserError(e: Exception): String {
        val raw = e.message.orEmpty()
        val lower = raw.lowercase()
        return when {
            "app check" in lower || "403" in lower ->
                "Firebase AI / App Check rejected the request. Please verify internet and Firebase setup, then retry."
            e is QuotaExceededException || "quota" in lower || "429" in lower ->
                "AI rate limit reached. Wait a moment and tap Retry."
            e is TimeoutCancellationException || e is RequestTimeoutException ->
                "Request timed out. Check your internet connection and tap Retry."
            "billing" in lower || "blaze" in lower ->
                "This feature requires the Firebase Blaze plan to be active on the project."
            else -> e.localizedMessage?.takeIf { it.isNotBlank() } ?: "AI request failed. Please try again."
        }
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; switching to $FALLBACK_MODEL")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; switching to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamText(
        prompt: String,
        inlineMedia: List<Pair<ByteArray, String>> = emptyList()
    ): Flow<String> = flow {
        val payload = content {
            text(prompt)
            inlineMedia.forEach { (bytes, mime) ->
                inlineData(bytes, mime)
            }
        }
        val tryPrimary = try {
            val acc = StringBuilder()
            withTimeout(PRIMARY_TIMEOUT_MS) {
                primaryTextModel.generateContentStream(payload).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        emit(acc.toString())
                    }
                }
            }
            if (acc.isNotEmpty()) return@flow
            true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) {
                throw IllegalStateException(formatUserError(e), e)
            }
            true
        }

        if (tryPrimary) {
            try {
                val acc = StringBuilder()
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    fallbackTextModel.generateContentStream(payload).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            acc.append(delta)
                            emit(acc.toString())
                        }
                    }
                }
                if (acc.isEmpty()) {
                    throw IllegalStateException("AI returned an empty response. Please retry.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                throw IllegalStateException(formatUserError(e), e)
            }
        }
    }

    suspend fun generateText(
        prompt: String,
        inlineMedia: List<Pair<ByteArray, String>> = emptyList()
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val payload = content {
                text(prompt)
                inlineMedia.forEach { (bytes, mime) ->
                    inlineData(bytes, mime)
                }
            }
            val result = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
                val acc = StringBuilder()
                model.generateContentStream(payload).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) acc.append(delta)
                }
                acc.toString().trim()
            }
            if (result.isBlank()) {
                Result.failure(IllegalStateException("AI returned an empty response. Please retry."))
            } else {
                Result.success(result)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "generateText failed", e)
            Result.failure(IllegalStateException(formatUserError(e), e))
        }
    }

    suspend fun streamChatTurn(
        history: List<ChatTurn>,
        userMessage: String,
        language: StudioLanguage,
        onPartial: (String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        val transcript = buildString {
            appendLine("Respond in ${language.label} (${language.nativeLabel}). Act as a supportive, practical mentor for school teachers.")
            if (history.isNotEmpty()) {
                appendLine("\nRecent Conversation:")
                history.takeLast(10).forEach { turn ->
                    val role = if (turn.isUser) "Teacher" else "Assistant"
                    appendLine("$role: ${turn.text}")
                }
            }
            appendLine("\nTeacher: $userMessage")
            appendLine("Assistant:")
        }
        try {
            var latest = ""
            streamText(transcript).collect { partial ->
                latest = partial
                onPartial(partial)
            }
            if (latest.isBlank()) {
                Result.failure(IllegalStateException("No reply received. Please retry."))
            } else {
                Result.success(latest)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Chat request failed.", e))
        }
    }

    suspend fun evaluateAnswerSheets(
        studentName: String,
        rollNumber: String,
        className: String,
        subject: String,
        markingScheme: String,
        totalMaxMarks: Int,
        language: StudioLanguage,
        mediaPages: List<Pair<ByteArray, String>>
    ): Result<AnswerSheetEvaluation> = withContext(Dispatchers.IO) {
        if (mediaPages.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Attach at least one answer sheet photo or PDF page."))
        }
        try {
            val promptText = """
                Evaluate this student's handwritten answer sheet carefully.
                Student: $studentName
                Class: $className | Subject: $subject
                Total Marks: $totalMaxMarks
                Feedback Language: ${language.label} (${language.nativeLabel})
                Teacher Marking Scheme / Answer Key:
                $markingScheme

                Extract each answer, compare with the marking scheme, suggest marks per question (sum <= $totalMaxMarks),
                explain mistakes clearly, and set uncertainHandwriting=true for any unclear/crossed-out/ambiguous words.
            """.trimIndent()

            val payload: Content = content {
                text(promptText)
                mediaPages.forEach { (bytes, mime) ->
                    inlineData(bytes, mime)
                }
            }

            val rawJson = runWithFallback(primaryEvalModel, fallbackEvalModel) { model ->
                val acc = StringBuilder()
                model.generateContentStream(payload).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) acc.append(d)
                }
                acc.toString().trim()
            }

            val root = JSONObject(rawJson)
            val itemsArr = root.optJSONArray("items")
            val items = buildList {
                if (itemsArr != null) {
                    for (i in 0 until itemsArr.length()) {
                        val o = itemsArr.optJSONObject(i) ?: continue
                        add(
                            QuestionEvaluationItem(
                                questionLabel = o.optString("questionLabel", "Q${i + 1}"),
                                extractedAnswer = o.optString("extractedAnswer"),
                                suggestedMarks = o.optInt("suggestedMarks").coerceAtLeast(0),
                                maxMarks = o.optInt("maxMarks", 10).coerceAtLeast(1),
                                feedback = o.optString("feedback"),
                                uncertainHandwriting = o.optBoolean("uncertainHandwriting", false)
                            )
                        )
                    }
                }
            }
            val flagsArr = root.optJSONArray("uncertainFlags")
            val flags = buildList {
                if (flagsArr != null) {
                    for (i in 0 until flagsArr.length()) {
                        val s = flagsArr.optString(i).trim()
                        if (s.isNotBlank()) add(s)
                    }
                }
            }
            val suggestedTotal = root.optInt("totalSuggestedMarks", items.sumOf { it.suggestedMarks })
                .coerceIn(0, totalMaxMarks.coerceAtLeast(1))
            val eval = AnswerSheetEvaluation(
                studentName = studentName,
                rollNumber = rollNumber,
                className = className,
                subject = subject,
                totalSuggestedMarks = suggestedTotal,
                totalMaxMarks = totalMaxMarks.coerceAtLeast(1),
                overallFeedback = root.optString("overallFeedback", "Review question-level feedback below."),
                items = items,
                uncertainFlags = flags,
                teacherApproved = false,
                finalizedMarks = suggestedTotal,
                languageCode = language.code
            )
            Result.success(eval)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "evaluateAnswerSheets failed", e)
            Result.failure(IllegalStateException(formatUserError(e), e))
        }
    }

    suspend fun generateSlideDeck(
        topic: String,
        gradeLevel: String,
        slideCount: Int,
        language: StudioLanguage,
        notes: String
    ): Result<SlideDeck> = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                Create a structured educational presentation on "$topic" for $gradeLevel.
                Number of slides: ${slideCount.coerceIn(4, 15)}.
                Output Language: ${language.label} (${language.nativeLabel}).
                Extra focus/notes: ${notes.ifBlank { "Include clear explanations, Sindh-relevant examples, and a recap quiz slide." }}
                For every slide include a title, 3-5 concise bullets, a practical diagramSuggestion, and speakerNotes.
            """.trimIndent()

            val rawJson = runWithFallback(primarySlidesModel, fallbackSlidesModel) { model ->
                val acc = StringBuilder()
                model.generateContentStream(content { text(prompt) }).collect { chunk ->
                    val d = chunk.text
                    if (!d.isNullOrEmpty()) acc.append(d)
                }
                acc.toString().trim()
            }

            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("slides")
            val slides = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val bulletsArr = o.optJSONArray("bullets")
                        val bullets = buildList {
                            if (bulletsArr != null) {
                                for (b in 0 until bulletsArr.length()) {
                                    val s = bulletsArr.optString(b).trim()
                                    if (s.isNotBlank()) add(s)
                                }
                            }
                        }
                        add(
                            SlideItem(
                                title = o.optString("title", "Slide ${i + 1}"),
                                bullets = bullets,
                                diagramSuggestion = o.optString("diagramSuggestion"),
                                speakerNotes = o.optString("speakerNotes")
                            )
                        )
                    }
                }
            }
            if (slides.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("AI returned an empty slide deck. Please retry."))
            }
            Result.success(
                SlideDeck(
                    title = root.optString("title", topic),
                    subtitle = root.optString("subtitle", gradeLevel),
                    languageCode = language.code,
                    slides = slides
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "generateSlideDeck failed", e)
            Result.failure(IllegalStateException(formatUserError(e), e))
        }
    }

    suspend fun generateDiagramImage(
        subject: String,
        topic: String,
        styleType: String,
        details: String
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                Create a clean, crisp, textbook-quality educational $styleType for classroom teaching.
                Subject: $subject. Topic: $topic.
                Visual details: ${details.ifBlank { "Well-spaced, clearly labeled parts, white/cream clean background, high readability for printing and projecting." }}
                Color accents inspired by deep emerald green (#0B4F3A), warm gold (#D4AF37), and muted terracotta (#A94339).
                Keep labels concise and legible. No clutter or watermarks.
            """.trimIndent()

            val bitmap = withTimeout(IMAGE_TIMEOUT_MS) {
                val response = imageModel.generateContent(prompt)
                response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()?.image
            }
            if (bitmap != null) {
                Result.success(bitmap)
            } else {
                Result.failure(IllegalStateException("No image was returned by the model. Please refine your prompt and retry."))
            }
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Diagram generation timed out after 60 seconds. Please retry.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "generateDiagramImage failed", e)
            val msg = formatUserError(e)
            val enhanced = if ("quota" in e.message.orEmpty().lowercase() || "billing" in e.message.orEmpty().lowercase()) {
                "$msg (Image generation with $IMAGE_MODEL requires the Firebase Blaze plan.)"
            } else msg
            Result.failure(IllegalStateException(enhanced, e))
        }
    }
}
