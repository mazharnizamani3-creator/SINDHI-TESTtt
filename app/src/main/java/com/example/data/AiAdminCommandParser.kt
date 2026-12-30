package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

object AiAdminCommandParser {
    private const val TAG = "AiAdminCommandParser"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L
    private const val MAX_INLINE_TOTAL_BYTES = 19L * 1024L * 1024L
    private const val MAX_TEXT_DOC_CHARS = 180_000

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    private val SYSTEM_PROMPT = """
        You are the Smart Sindh Admin Command Assistant.
        Understand natural-language commands in English, Roman Urdu, or Sindhi (preserve UTF-8 / Sindhi RTL exactly).
        Convert the admin's prompt and any attached document/image/audio into ONE structured JSON action:

        Allowed actionType values:
        1. "add_mcqs" — Extract MCQs from an attached PDF/CSV/JSON or from the text prompt.
           - Map subjectId strictly to one of: SINDHI, ENGLISH, GENERAL_KNOWLEDGE, MATHEMATICS, SCIENCE, COMPUTER, PAKISTAN_STUDIES, ISLAMIAT.
           - Map categoryId strictly to one of: STS, SPSC, SINDH_POLICE, TEACHING, IBA_SUKKUR, OTHER_GOVT (default TEACHING).
           - Keep Sindhi text in *Sd fields and English text in *En fields (if only one language is given, fill that field cleanly and keep the other empty or brief translation only if obvious).
           - correctIndex must be 0, 1, 2, or 3 (A=0, B=1, C=2, D=3).
        2. "update_image" — When an image is attached or requested to update an app visual slot.
           - Choose a clean snake_case targetSlot such as: home_banner, app_logo, heritage_cover, crop_disease_melon, crop_disease_cotton, crop_disease_tomato, crop_disease_wheat, crop_disease_rice, crop_disease_mango, crop_disease_sugarcane, crop_disease_onion.
        3. "update_audio" — When an audio file is attached or requested to update an app audio slot.
           - Choose a clean snake_case targetSlot such as: word_of_day_audio, folk_music_audio, heritage_audio.
        4. "upload_video" — When a video file (.mp4/.mov/.webm) is attached or requested to publish a video to the Smart Sindh Video Library.
           - Fill the "video" object with title, creator, category (poetry_recitals, sindh_heritage, or motivational), durationLabel, and description.
        5. "update_announcement" — Update the Scheduled Mock Test announcement/popup (app_config/mock_schedule).
        6. "update_content" — Edit app content. Set contentType to one of:
           - "remarks_config" (fill remarks object for percentage remarks)
           - "certificate_config" (fill certificate object)
           - "opportunity" (fill opportunity object for a job/scholarship/internship)
           - "notice" (fill notice object for weather/crop/general alert)

        Always provide a concise human-readable "summary" of what will change.
        Never invent fake MCQs when a document is unreadable; return an empty mcqs list and explain in summary.
    """.trimIndent()

    private val mcqSchema = Schema.obj(
        properties = mapOf(
            "subjectId" to Schema.string(description = "One of SINDHI, ENGLISH, GENERAL_KNOWLEDGE, MATHEMATICS, SCIENCE, COMPUTER, PAKISTAN_STUDIES, ISLAMIAT"),
            "categoryId" to Schema.string(description = "One of STS, SPSC, SINDH_POLICE, TEACHING, IBA_SUKKUR, OTHER_GOVT"),
            "questionSd" to Schema.string(description = "Question in Sindhi UTF-8 RTL or empty"),
            "questionEn" to Schema.string(description = "Question in English or empty"),
            "optionASd" to Schema.string(),
            "optionBSd" to Schema.string(),
            "optionCSd" to Schema.string(),
            "optionDSd" to Schema.string(),
            "optionAEn" to Schema.string(),
            "optionBEn" to Schema.string(),
            "optionCEn" to Schema.string(),
            "optionDEn" to Schema.string(),
            "correctIndex" to Schema.integer(description = "0=A, 1=B, 2=C, 3=D"),
            "explanationSd" to Schema.string(),
            "explanationEn" to Schema.string(),
            "pastPaper" to Schema.boolean(),
            "pastPaperYear" to Schema.integer(nullable = true)
        ),
        optionalProperties = listOf(
            "questionSd", "questionEn",
            "optionASd", "optionBSd", "optionCSd", "optionDSd",
            "optionAEn", "optionBEn", "optionCEn", "optionDEn",
            "explanationSd", "explanationEn", "pastPaper", "pastPaperYear"
        )
    )

    private val commandSchema = Schema.obj(
        properties = mapOf(
            "actionType" to Schema.enumeration(
                listOf("add_mcqs", "update_image", "update_audio", "upload_video", "update_announcement", "update_content"),
                description = "The action to apply"
            ),
            "summary" to Schema.string(description = "Clear summary of changes to preview before saving"),
            "targetSlot" to Schema.string(description = "Sanitized snake_case slot ID for media overrides or collection target"),
            "contentType" to Schema.string(description = "remarks_config, certificate_config, opportunity, or notice"),
            "mediaLabel" to Schema.string(description = "Human-readable title for image/audio slot"),
            "mcqs" to Schema.array(items = mcqSchema, description = "Extracted MCQs when actionType=add_mcqs"),
            "announcement" to Schema.obj(
                properties = mapOf(
                    "titleEn" to Schema.string(),
                    "titleSd" to Schema.string(),
                    "testDateTimeLabel" to Schema.string(),
                    "customMessage" to Schema.string(),
                    "announcePopupEnabled" to Schema.boolean(),
                    "enabled" to Schema.boolean()
                ),
                optionalProperties = listOf("titleEn", "titleSd", "testDateTimeLabel", "customMessage", "announcePopupEnabled", "enabled")
            ),
            "remarks" to Schema.obj(
                properties = mapOf(
                    "below40" to Schema.string(),
                    "range40to49" to Schema.string(),
                    "range50to59" to Schema.string(),
                    "range60to69" to Schema.string(),
                    "range70to79" to Schema.string(),
                    "range80to89" to Schema.string(),
                    "range90plus" to Schema.string()
                ),
                optionalProperties = listOf("below40", "range40to49", "range50to59", "range60to69", "range70to79", "range80to89", "range90plus")
            ),
            "certificate" to Schema.obj(
                properties = mapOf(
                    "title1st" to Schema.string(),
                    "message1st" to Schema.string(),
                    "title2nd" to Schema.string(),
                    "message2nd" to Schema.string(),
                    "title3rd" to Schema.string(),
                    "message3rd" to Schema.string(),
                    "signatoryName" to Schema.string()
                ),
                optionalProperties = listOf("title1st", "message1st", "title2nd", "message2nd", "title3rd", "message3rd", "signatoryName")
            ),
            "opportunity" to Schema.obj(
                properties = mapOf(
                    "type" to Schema.string(description = "JOB, SCHOLARSHIP, or INTERNSHIP"),
                    "category" to Schema.string(),
                    "titleEn" to Schema.string(),
                    "titleSd" to Schema.string(),
                    "organizationEn" to Schema.string(),
                    "organizationSd" to Schema.string(),
                    "locationEn" to Schema.string(),
                    "locationSd" to Schema.string(),
                    "lastDate" to Schema.string(),
                    "applyUrl" to Schema.string(),
                    "detailsEn" to Schema.string(),
                    "detailsSd" to Schema.string(),
                    "featured" to Schema.boolean()
                ),
                optionalProperties = listOf("category", "titleSd", "organizationSd", "locationEn", "locationSd", "lastDate", "applyUrl", "detailsEn", "detailsSd", "featured")
            ),
            "notice" to Schema.obj(
                properties = mapOf(
                    "titleEn" to Schema.string(),
                    "titleSd" to Schema.string(),
                    "bodyEn" to Schema.string(),
                    "bodySd" to Schema.string(),
                    "badgeText" to Schema.string(),
                    "active" to Schema.boolean()
                ),
                optionalProperties = listOf("titleSd", "bodySd", "badgeText", "active")
            ),
            "video" to Schema.obj(
                properties = mapOf(
                    "title" to Schema.string(),
                    "creator" to Schema.string(),
                    "category" to Schema.string(description = "poetry_recitals, sindh_heritage, or motivational"),
                    "durationLabel" to Schema.string(),
                    "description" to Schema.string(),
                    "youtubeUrl" to Schema.string()
                ),
                optionalProperties = listOf("creator", "category", "durationLabel", "description", "youtubeUrl")
            )
        ),
        optionalProperties = listOf(
            "targetSlot", "contentType", "mediaLabel", "mcqs",
            "announcement", "remarks", "certificate", "opportunity", "notice", "video"
        )
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(SYSTEM_PROMPT) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = commandSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL returns HTTP 400).
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun parseCommand(
        context: Context,
        prompt: String,
        attachments: List<AiAttachment>,
        existingMcqs: List<McqDoc>
    ): Result<AiParsedCommand> = withContext(Dispatchers.IO) {
        try {
            val cleanPrompt = prompt.trim()
            if (cleanPrompt.isBlank() && attachments.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Enter a command or attach a file, image, or audio clip.")
                )
            }

            val payload = buildMultimodalContent(context, cleanPrompt, attachments)
                .getOrElse { return@withContext Result.failure(it) }

            val rawJson = runWithFallback { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(payload).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                    }
                }
                accumulated.toString()
            }.trim()

            if (rawJson.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("AI returned an empty response. Please try again with clearer instructions.")
                )
            }

            val parsed = decodeStructuredCommand(rawJson, existingMcqs, attachments)
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI command parsing timed out", e)
            Result.failure(IllegalStateException("AI request timed out. Please try a shorter prompt or smaller file.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic command parse failed", e)
            val msg = e.message.orEmpty()
            val readable = when {
                "app check" in msg.lowercase() || "403" in msg ->
                    "Firebase AI Logic / App Check rejected the request ($msg). Ensure Firebase AI Logic is provisioned for this app."
                else -> e.localizedMessage ?: "Failed to process AI command."
            }
            Result.failure(IllegalStateException(readable, e))
        }
    }

    private fun buildMultimodalContent(
        context: Context,
        prompt: String,
        attachments: List<AiAttachment>
    ): Result<Content> {
        var inlineTotal = 0L
        val textParts = mutableListOf<String>()
        val binaryParts = mutableListOf<Pair<ByteArray, String>>()

        if (prompt.isNotBlank()) {
            textParts.add("Admin Command:\n$prompt")
        } else {
            textParts.add("Admin attached files without extra text. Infer the most appropriate Smart Sindh update action.")
        }

        if (attachments.isNotEmpty()) {
            val listing = attachments.joinToString("\n") { "- ${it.displayName} (${it.mimeType}, kind=${it.kind.label})" }
            textParts.add("Attached Files:\n$listing")
        }

        attachments.forEach { att ->
            val mime = att.mimeType.lowercase()
            val isTextDoc = mime.contains("json") || mime.contains("csv") || mime == "text/plain" ||
                att.displayName.endsWith(".json", true) || att.displayName.endsWith(".csv", true)

            if (att.kind == AiAttachmentKind.VIDEO && att.sizeBytes > 15L * 1024L * 1024L) {
                textParts.add(
                    "Note: Attached video '${att.displayName}' (${att.sizeBytes / (1024L * 1024L)} MB) will be uploaded directly to Firebase Storage after admin confirmation; inline frames were skipped for size."
                )
            } else if (isTextDoc) {
                val textData = context.contentResolver.openInputStream(att.uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: return Result.failure(IllegalStateException("Could not read ${att.displayName}."))
                val capped = if (textData.length > MAX_TEXT_DOC_CHARS) {
                    textData.take(MAX_TEXT_DOC_CHARS) + "\n...[truncated]..."
                } else textData
                textParts.add("File Content (${att.displayName}):\n$capped")
            } else {
                val bytes = context.contentResolver.openInputStream(att.uri)?.use { it.readBytes() }
                    ?: return Result.failure(IllegalStateException("Could not read ${att.displayName}."))
                inlineTotal += bytes.size.toLong()
                if (inlineTotal > MAX_INLINE_TOTAL_BYTES) {
                    return Result.failure(
                        IllegalArgumentException("Attached media exceeds the 19 MB inline AI analysis limit.")
                    )
                }
                binaryParts.add(bytes to att.mimeType)
            }
        }

        val built = content {
            textParts.forEach { text(it) }
            binaryParts.forEach { (bytes, mimeType) ->
                inlineData(bytes, mimeType)
            }
        }
        return Result.success(built)
    }

    private fun normalizeQuestionKey(text: String): String =
        text.trim().lowercase().replace(Regex("\\s+"), " ")

    private fun sanitizeSlotId(raw: String, fallback: String): String {
        val clean = raw.trim().lowercase()
            .replace(Regex("[^a-z0-9_\\-]+"), "_")
            .trim('_', '-')
            .take(80)
        return clean.ifBlank { fallback }
    }

    private fun sanitizeSubjectId(raw: String): String {
        val candidate = raw.trim().uppercase()
        if (SubjectId.entries.any { it.name == candidate }) return candidate
        return when {
            "SINDH" in candidate -> SubjectId.SINDHI.name
            "ENG" in candidate -> SubjectId.ENGLISH.name
            "MATH" in candidate -> SubjectId.MATHEMATICS.name
            "SCI" in candidate -> SubjectId.SCIENCE.name
            "COMP" in candidate || "IT" == candidate -> SubjectId.COMPUTER.name
            "PAK" in candidate -> SubjectId.PAKISTAN_STUDIES.name
            "ISLAM" in candidate -> SubjectId.ISLAMIAT.name
            else -> SubjectId.GENERAL_KNOWLEDGE.name
        }
    }

    private fun sanitizeCategoryId(raw: String): String {
        val candidate = raw.trim().uppercase()
        if (ExamCategoryId.entries.any { it.name == candidate }) return candidate
        return when {
            "STS" in candidate -> ExamCategoryId.STS.name
            "SPSC" in candidate -> ExamCategoryId.SPSC.name
            "POLICE" in candidate -> ExamCategoryId.SINDH_POLICE.name
            "IBA" in candidate -> ExamCategoryId.IBA_SUKKUR.name
            "OTHER" in candidate -> ExamCategoryId.OTHER_GOVT.name
            else -> ExamCategoryId.TEACHING.name
        }
    }

    private fun decodeStructuredCommand(
        rawJson: String,
        existingMcqs: List<McqDoc>,
        attachments: List<AiAttachment>
    ): AiParsedCommand {
        val root = JSONObject(rawJson)
        val actionType = AiActionType.fromWire(root.optString("actionType", "update_content"))
        val summary = root.optString("summary", "Prepared content update").trim()
        val rawSlot = root.optString("targetSlot", "")
        val contentType = root.optString("contentType", "").trim().lowercase()
        val mediaLabel = root.optString("mediaLabel", "").trim()

        val defaultSlot = when (actionType) {
            AiActionType.UPDATE_IMAGE -> "home_banner"
            AiActionType.UPDATE_AUDIO -> "word_of_day_audio"
            AiActionType.UPLOAD_VIDEO -> "video_library"
            AiActionType.ADD_MCQS -> "mcqs"
            AiActionType.UPDATE_ANNOUNCEMENT -> "mock_schedule"
            AiActionType.UPDATE_CONTENT -> contentType.ifBlank { "content" }
        }
        val targetSlot = sanitizeSlotId(rawSlot, defaultSlot)

        // Parse & deduplicate MCQs
        val existingKeys = existingMcqs.flatMap { mcq ->
            listOfNotNull(
                mcq.questionEn.takeIf { it.isNotBlank() }?.let(::normalizeQuestionKey),
                mcq.questionSd.takeIf { it.isNotBlank() }?.let(::normalizeQuestionKey)
            )
        }.toMutableSet()

        val parsedMcqs = mutableListOf<McqDoc>()
        var duplicatesSkipped = 0
        val mcqsArr = root.optJSONArray("mcqs")
        if (mcqsArr != null) {
            for (i in 0 until mcqsArr.length()) {
                val obj = mcqsArr.optJSONObject(i) ?: continue
                val qSd = obj.optString("questionSd", "").trim().take(2000)
                val qEn = obj.optString("questionEn", "").trim().take(2000)
                if (qSd.isBlank() && qEn.isBlank()) continue
                val keyEn = qEn.takeIf { it.isNotBlank() }?.let(::normalizeQuestionKey)
                val keySd = qSd.takeIf { it.isNotBlank() }?.let(::normalizeQuestionKey)
                if ((keyEn != null && keyEn in existingKeys) || (keySd != null && keySd in existingKeys)) {
                    duplicatesSkipped++
                    continue
                }
                keyEn?.let { existingKeys.add(it) }
                keySd?.let { existingKeys.add(it) }
                val yearVal = if (obj.has("pastPaperYear") && !obj.isNull("pastPaperYear")) {
                    obj.optLong("pastPaperYear").takeIf { it in 1990L..2100L }
                } else null
                parsedMcqs.add(
                    McqDoc(
                        subjectId = sanitizeSubjectId(obj.optString("subjectId", "GENERAL_KNOWLEDGE")),
                        categoryId = sanitizeCategoryId(obj.optString("categoryId", "TEACHING")),
                        questionSd = qSd,
                        questionEn = qEn,
                        optionASd = obj.optString("optionASd", "").trim().take(500),
                        optionBSd = obj.optString("optionBSd", "").trim().take(500),
                        optionCSd = obj.optString("optionCSd", "").trim().take(500),
                        optionDSd = obj.optString("optionDSd", "").trim().take(500),
                        optionAEn = obj.optString("optionAEn", "").trim().take(500),
                        optionBEn = obj.optString("optionBEn", "").trim().take(500),
                        optionCEn = obj.optString("optionCEn", "").trim().take(500),
                        optionDEn = obj.optString("optionDEn", "").trim().take(500),
                        correctIndex = obj.optLong("correctIndex", 0L).coerceIn(0L, 3L),
                        explanationSd = obj.optString("explanationSd", "").trim().take(2000),
                        explanationEn = obj.optString("explanationEn", "").trim().take(2000),
                        pastPaper = obj.optBoolean("pastPaper", false),
                        pastPaperYear = yearVal
                    )
                )
            }
        }

        val announcementDraft = root.optJSONObject("announcement")?.let { o ->
            AiAnnouncementDraft(
                titleEn = o.optString("titleEn", "").trim().take(160),
                titleSd = o.optString("titleSd", "").trim().take(160),
                testDateTimeLabel = o.optString("testDateTimeLabel", "").trim().take(120),
                customMessage = o.optString("customMessage", "").trim().take(500),
                announcePopupEnabled = o.optBoolean("announcePopupEnabled", true),
                enabled = o.optBoolean("enabled", true)
            )
        }

        val remarksDraft = root.optJSONObject("remarks")?.let { o ->
            DynamicRemarksConfigDoc(
                below40 = o.optString("below40", "").trim().take(400),
                range40to49 = o.optString("range40to49", "").trim().take(400),
                range50to59 = o.optString("range50to59", "").trim().take(400),
                range60to69 = o.optString("range60to69", "").trim().take(400),
                range70to79 = o.optString("range70to79", "").trim().take(400),
                range80to89 = o.optString("range80to89", "").trim().take(400),
                range90plus = o.optString("range90plus", "").trim().take(400)
            )
        }

        val certDraft = root.optJSONObject("certificate")?.let { o ->
            CertificateConfigDoc(
                title1st = o.optString("title1st", "").trim().take(160),
                message1st = o.optString("message1st", "").trim().take(400),
                title2nd = o.optString("title2nd", "").trim().take(160),
                message2nd = o.optString("message2nd", "").trim().take(400),
                title3rd = o.optString("title3rd", "").trim().take(160),
                message3rd = o.optString("message3rd", "").trim().take(400),
                signatoryName = o.optString("signatoryName", "").trim().take(120)
            )
        }

        val oppDraft = root.optJSONObject("opportunity")?.let { o ->
            val typeRaw = o.optString("type", "JOB").trim().uppercase()
            val validType = if (typeRaw in setOf("JOB", "SCHOLARSHIP", "INTERNSHIP")) typeRaw else "JOB"
            OpportunityDoc(
                type = validType,
                category = o.optString("category", "BPS / Govt").trim().ifBlank { "BPS / Govt" }.take(80),
                titleEn = o.optString("titleEn", "").trim().take(160),
                titleSd = o.optString("titleSd", "").trim().take(160),
                organizationEn = o.optString("organizationEn", "").trim().take(160),
                organizationSd = o.optString("organizationSd", "").trim().take(160),
                locationEn = o.optString("locationEn", "Sindh").trim().ifBlank { "Sindh" }.take(120),
                locationSd = o.optString("locationSd", "سنڌ").trim().ifBlank { "سنڌ" }.take(120),
                lastDate = o.optString("lastDate", "Verify on portal").trim().ifBlank { "Verify on portal" }.take(80),
                applyUrl = o.optString("applyUrl", "").trim().take(500),
                detailsEn = o.optString("detailsEn", "").trim().take(2000),
                detailsSd = o.optString("detailsSd", "").trim().take(2000),
                featured = o.optBoolean("featured", false),
                active = true
            )
        }

        val noticeDraft = root.optJSONObject("notice")?.let { o ->
            NoticeDoc(
                titleEn = o.optString("titleEn", "").trim().take(160),
                titleSd = o.optString("titleSd", "").trim().take(160),
                bodyEn = o.optString("bodyEn", "").trim().take(2000),
                bodySd = o.optString("bodySd", "").trim().take(2000),
                badgeText = o.optString("badgeText", "ALERT").trim().ifBlank { "ALERT" }.take(32),
                active = o.optBoolean("active", true)
            )
        }

        val videoDraft = root.optJSONObject("video")?.let { o ->
            VideoItem(
                id = "vid_${System.currentTimeMillis()}",
                title = o.optString("title", "").trim().take(160),
                creator = o.optString("creator", "Smart Sindh").trim().ifBlank { "Smart Sindh" }.take(120),
                category = VideoCategory.fromKey(o.optString("category", "motivational")),
                youtubeUrl = o.optString("youtubeUrl", "").trim().take(1200),
                durationLabel = o.optString("durationLabel", "").trim().take(40),
                description = o.optString("description", "").trim().take(1500),
                isCustom = true,
                isDirectUpload = attachments.any { it.kind == AiAttachmentKind.VIDEO }
            )
        } ?: if (attachments.any { it.kind == AiAttachmentKind.VIDEO }) {
            val att = attachments.first { it.kind == AiAttachmentKind.VIDEO }
            VideoItem(
                id = "vid_${System.currentTimeMillis()}",
                title = mediaLabel.ifBlank { att.displayName.substringBeforeLast('.') },
                creator = "Smart Sindh",
                category = VideoCategory.MOTIVATIONAL,
                youtubeUrl = "",
                durationLabel = "",
                description = summary,
                isCustom = true,
                isDirectUpload = true
            )
        } else null

        val effectiveAction = when {
            attachments.any { it.kind == AiAttachmentKind.VIDEO } -> AiActionType.UPLOAD_VIDEO
            actionType == AiActionType.UPDATE_IMAGE && attachments.none { it.kind == AiAttachmentKind.IMAGE } ->
                AiActionType.UPDATE_IMAGE
            else -> actionType
        }

        return AiParsedCommand(
            actionType = effectiveAction,
            summary = summary,
            targetSlot = targetSlot,
            contentType = contentType,
            mcqs = parsedMcqs,
            duplicateMcqsSkipped = duplicatesSkipped,
            announcement = announcementDraft,
            remarksConfig = remarksDraft,
            certificateConfig = certDraft,
            opportunity = oppDraft,
            notice = noticeDraft,
            videoDraft = videoDraft,
            mediaLabel = mediaLabel.ifBlank { targetSlot.replace('_', ' ').replaceFirstChar { it.uppercase() } },
            rawJson = rawJson
        )
    }
}
