package com.example.ui.screens

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AiActionLogDoc
import com.example.data.AiActionType
import com.example.data.AiAdminCommandParser
import com.example.data.AiAttachment
import com.example.data.AiAttachmentKind
import com.example.data.AiParsedCommand
import com.example.data.FirebaseStorageUploadHelper
import com.example.data.McqDoc
import com.example.data.MediaOverrideDoc
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.WrongRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAiAssistantTab(
    existingMcqs: List<McqDoc>,
    aiActionLogs: List<AiActionLogDoc>,
    mediaOverrides: List<MediaOverrideDoc>,
    signedInEmail: String?,
    onApplyAiCommand: suspend (
        prompt: String,
        command: AiParsedCommand,
        attachments: List<AiAttachment>,
        adminEmail: String,
        onProgress: (Int) -> Unit
    ) -> Result<String>,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var promptText by remember { mutableStateOf("") }
    var attachments by remember { mutableStateOf<List<AiAttachment>>(emptyList()) }
    var isProcessing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableIntStateOf(0) }
    var parseError by remember { mutableStateOf<String?>(null) }
    var pendingCommand by remember { mutableStateOf<AiParsedCommand?>(null) }

    fun addAttachment(uri: Uri?, kind: AiAttachmentKind) {
        if (uri == null) return
        val meta = FirebaseStorageUploadHelper.resolveAttachmentMeta(context, uri, kind)
        if (attachments.any { it.uri == uri }) return
        attachments = (attachments + meta).take(5)
        parseError = null
    }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> addAttachment(uri, AiAttachmentKind.DOCUMENT) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> addAttachment(uri, AiAttachmentKind.IMAGE) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> addAttachment(uri, AiAttachmentKind.AUDIO) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> addAttachment(uri, AiAttachmentKind.VIDEO) }

    val quickPrompts = listOf(
        "Update mock test popup for Sunday 10 AM",
        "Add 5 Sindhi grammar MCQs from attached file",
        "Update home banner with attached image",
        "Upload Word of the Day audio clip",
        "Upload attached video to Library Lectures",
        "Change 90%+ remark to congratulations message"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_ai_assistant_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Intro banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = EmeraldDark),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        EnglishText(
                            text = "Smart AI Command Box",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    EnglishText(
                        text = "Update MCQs, banners, audio clips, announcements, remarks, jobs, or notices using English, Roman Urdu, or Sindhi. Every update requires your confirmation first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    SindhiText(
                        text = "سنڌي، رومن اردو يا انگريزيءَ ۾ حڪم لکو — محفوظ ڪرڻ کان اڳ تصديق ضرور پڇي ويندي.",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright
                    )
                }
            }
        }

        // Prompt + attachments card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = promptText,
                        onValueChange = {
                            promptText = it
                            parseError = null
                        },
                        label = { Text("Command (English / Roman Urdu / سنڌي)") },
                        placeholder = { Text("e.g., Sunday 10 AM mock test ka popup update karo...") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_command_prompt_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickPrompts.forEach { sample ->
                            AssistChip(
                                onClick = { promptText = sample },
                                label = { Text(sample, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }

                    // Attachment buttons (zero-permission system pickers)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                documentPicker.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "application/json",
                                        "text/csv",
                                        "text/comma-separated-values",
                                        "text/plain"
                                    )
                                )
                            },
                            modifier = Modifier.testTag("ai_attach_document_button")
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = "Attach document", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Document")
                        }
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("ai_attach_image_button")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = "Attach image", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Image")
                        }
                        OutlinedButton(
                            onClick = {
                                audioPicker.launch(
                                    arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/mp4", "audio/*")
                                )
                            },
                            modifier = Modifier.testTag("ai_attach_audio_button")
                        ) {
                            Icon(Icons.Rounded.AudioFile, contentDescription = "Attach audio", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Audio")
                        }
                        OutlinedButton(
                            onClick = {
                                videoPicker.launch(
                                    arrayOf("video/mp4", "video/quicktime", "video/webm", "video/*")
                                )
                            },
                            modifier = Modifier.testTag("ai_attach_video_button")
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = "Attach video", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Video")
                        }
                    }

                    // Live preview chips for attached files
                    if (attachments.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            attachments.forEach { att ->
                                AttachmentPreviewChip(
                                    attachment = att,
                                    onRemove = { attachments = attachments.filterNot { it.uri == att.uri } }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (isProcessing || isSaving) return@Button
                            parseError = null
                            pendingCommand = null
                            isProcessing = true
                            scope.launch {
                                val res = AiAdminCommandParser.parseCommand(
                                    context = context,
                                    prompt = promptText,
                                    attachments = attachments,
                                    existingMcqs = existingMcqs
                                )
                                isProcessing = false
                                res.onSuccess { cmd ->
                                    pendingCommand = cmd
                                }.onFailure { err ->
                                    parseError = err.localizedMessage ?: "Failed to process command."
                                }
                            }
                        },
                        enabled = !isProcessing && !isSaving && (promptText.isNotBlank() || attachments.isNotEmpty()),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_process_command_button")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Processing with Firebase AI...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Process Command", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!parseError.isNullOrBlank()) {
                        Surface(
                            color = WrongRed.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, WrongRed.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = "Error", tint = WrongRed, modifier = Modifier.size(20.dp))
                                EnglishText(
                                    text = parseError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WrongRed
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mandatory Safety Confirmation Card
        pendingCommand?.let { cmd ->
            item {
                AiConfirmationCard(
                    command = cmd,
                    attachments = attachments,
                    isSaving = isSaving,
                    uploadProgress = uploadProgress,
                    onConfirm = {
                        if (isSaving) return@AiConfirmationCard
                        isSaving = true
                        uploadProgress = 0
                        scope.launch {
                            val res = onApplyAiCommand(
                                promptText,
                                cmd,
                                attachments,
                                signedInEmail.orEmpty()
                            ) { pct ->
                                uploadProgress = pct
                            }
                            isSaving = false
                            uploadProgress = 0
                            res.onSuccess { msg ->
                                pendingCommand = null
                                promptText = ""
                                attachments = emptyList()
                                onToast(msg)
                            }.onFailure { err ->
                                parseError = err.localizedMessage ?: "Failed to save changes."
                                onToast(parseError.orEmpty())
                            }
                        }
                    },
                    onCancel = {
                        if (!isSaving) {
                            pendingCommand = null
                            uploadProgress = 0
                            onToast("Cancelled — no changes were saved.")
                        }
                    }
                )
            }
        }

        // Active media overrides summary
        if (mediaOverrides.isNotEmpty()) {
            item {
                Surface(
                    color = GoldAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        EnglishText(
                            text = "Live Media Slots (${mediaOverrides.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark
                        )
                        EnglishText(
                            text = mediaOverrides.take(5).joinToString(" • ") { "${it.slot} (${it.kind})" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Action History header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                EnglishText(
                    text = "Action History / Logs (${aiActionLogs.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldPrimary
                )
            }
        }

        if (aiActionLogs.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EnglishText(
                        text = "No AI updates applied yet. Confirmed commands will appear here with timestamps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(aiActionLogs, key = { it.id.ifBlank { "${it.actionType}_${it.createdAt?.seconds ?: 0L}" } }) { log ->
                AiActionLogCard(log = log)
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun AttachmentPreviewChip(
    attachment: AiAttachment,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val icon = when (attachment.kind) {
        AiAttachmentKind.DOCUMENT -> Icons.Rounded.Description
        AiAttachmentKind.IMAGE -> Icons.Rounded.Image
        AiAttachmentKind.AUDIO -> Icons.Rounded.AudioFile
        AiAttachmentKind.VIDEO -> Icons.Rounded.Videocam
    }
    var videoThumb by remember(attachment.uri, attachment.kind) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(attachment.uri, attachment.kind) {
        if (attachment.kind == AiAttachmentKind.VIDEO) {
            videoThumb = withContext(Dispatchers.IO) {
                runCatching {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, attachment.uri)
                        retriever.getFrameAtTime(0)
                    } finally {
                        retriever.release()
                    }
                }.getOrNull()
            }
        }
    }
    val sizeLabel = remember(attachment.sizeBytes) {
        when {
            attachment.sizeBytes <= 0L -> ""
            attachment.sizeBytes < 1024L -> "${attachment.sizeBytes} B"
            attachment.sizeBytes < 1024L * 1024L -> "${attachment.sizeBytes / 1024L} KB"
            else -> String.format(Locale.US, "%.1f MB", attachment.sizeBytes / (1024.0 * 1024.0))
        }
    }
    Surface(
        color = EmeraldPrimary.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
        ) {
            if (videoThumb != null) {
                Image(
                    bitmap = videoThumb!!.asImageBitmap(),
                    contentDescription = "Video thumbnail for ${attachment.displayName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
            } else {
                Icon(icon, contentDescription = attachment.kind.label, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (sizeLabel.isNotBlank()) "${attachment.displayName} ($sizeLabel)" else attachment.displayName,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 2.dp)
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("ai_remove_attachment_${attachment.kind.name.lowercase()}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove ${attachment.displayName}",
                    tint = AjrakRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AiConfirmationCard(
    command: AiParsedCommand,
    attachments: List<AiAttachment>,
    isSaving: Boolean,
    uploadProgress: Int = 0,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val imageAtt = remember(attachments) { attachments.firstOrNull { it.kind == AiAttachmentKind.IMAGE } }
    val audioAtt = remember(attachments) { attachments.firstOrNull { it.kind == AiAttachmentKind.AUDIO } }
    val videoAtt = remember(attachments) { attachments.firstOrNull { it.kind == AiAttachmentKind.VIDEO } }
    var videoPreviewThumb by remember(videoAtt?.uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(videoAtt?.uri) {
        val vUri = videoAtt?.uri ?: return@LaunchedEffect
        videoPreviewThumb = withContext(Dispatchers.IO) {
            runCatching {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, vUri)
                    retriever.getFrameAtTime(0)
                } finally {
                    retriever.release()
                }
            }.getOrNull()
        }
    }
    var isPlayingAudio by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(audioAtt?.uri) {
        onDispose {
            runCatching {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            }
            mediaPlayer = null
            isPlayingAudio = false
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, GoldAccent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_confirm_changes_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Shield, contentDescription = "Confirmation required", tint = AjrakRed, modifier = Modifier.size(22.dp))
                EnglishText(
                    text = "Confirm & Apply Changes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldDark
                )
            }

            Surface(
                color = EmeraldPrimary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${command.actionType.label}  •  Target: ${command.targetSlot.ifBlank { command.contentType.ifBlank { "app_config" } }}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            EnglishText(
                text = command.summary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            // Type-specific previews
            when (command.actionType) {
                AiActionType.ADD_MCQS -> {
                    Text(
                        text = "Extracted: ${command.mcqs.size} new MCQ(s)" +
                            if (command.duplicateMcqsSkipped > 0) " (${command.duplicateMcqsSkipped} duplicate(s) skipped)" else "",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    command.mcqs.take(3).forEachIndexed { idx, mcq ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${idx + 1}. [${mcq.subjectId}] Answer: ${'A' + mcq.correctIndex.toInt().coerceIn(0, 3)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.Bold
                                )
                                if (mcq.questionEn.isNotBlank()) {
                                    EnglishText(text = mcq.questionEn, style = MaterialTheme.typography.bodySmall)
                                }
                                if (mcq.questionSd.isNotBlank()) {
                                    SindhiText(text = mcq.questionSd, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                AiActionType.UPDATE_IMAGE -> {
                    if (imageAtt != null) {
                        AsyncImage(
                            model = imageAtt.uri,
                            contentDescription = "Preview of ${imageAtt.displayName}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Text("No image attached yet — please attach an image before saving.", color = AjrakRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
                AiActionType.UPDATE_AUDIO -> {
                    if (audioAtt != null) {
                        OutlinedButton(
                            onClick = {
                                if (isPlayingAudio) {
                                    runCatching {
                                        mediaPlayer?.stop()
                                        mediaPlayer?.release()
                                    }
                                    mediaPlayer = null
                                    isPlayingAudio = false
                                } else {
                                    runCatching {
                                        val player = MediaPlayer().apply {
                                            setDataSource(context, audioAtt.uri)
                                            setOnCompletionListener {
                                                isPlayingAudio = false
                                                release()
                                                mediaPlayer = null
                                            }
                                            prepare()
                                            start()
                                        }
                                        mediaPlayer = player
                                        isPlayingAudio = true
                                    }.onFailure {
                                        isPlayingAudio = false
                                        mediaPlayer = null
                                    }
                                }
                            },
                            modifier = Modifier.testTag("ai_preview_audio_button")
                        ) {
                            Icon(
                                imageVector = if (isPlayingAudio) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlayingAudio) "Stop audio preview" else "Play audio preview"
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPlayingAudio) "Stop Preview" else "Play Audio Preview (${audioAtt.displayName})")
                        }
                    } else {
                        Text("No audio file attached yet — please attach an audio clip before saving.", color = AjrakRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
                AiActionType.UPLOAD_VIDEO -> {
                    val draft = command.videoDraft
                    if (videoPreviewThumb != null) {
                        Image(
                            bitmap = videoPreviewThumb!!.asImageBitmap(),
                            contentDescription = "Preview frame of attached video",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = draft?.title?.ifBlank { null } ?: videoAtt?.displayName ?: "Video Upload",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDark
                            )
                            Text(
                                text = "Category: ${draft?.category?.labelEn ?: "Study & Motivation"}  •  Creator: ${draft?.creator?.ifBlank { "Smart Sindh" } ?: "Smart Sindh"}  •  Duration: ${draft?.durationLabel?.ifBlank { "Video" } ?: "Video"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!draft?.description.isNullOrBlank()) {
                                EnglishText(text = draft!!.description, style = MaterialTheme.typography.bodySmall)
                            }
                            if (videoAtt != null) {
                                Text("File: ${videoAtt.displayName}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                            } else if (!draft?.effectivePlayableUrl().isNullOrBlank()) {
                                Text("URL: ${draft!!.effectivePlayableUrl()}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (isSaving && uploadProgress > 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = { (uploadProgress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = EmeraldPrimary
                            )
                            Text("Uploading $uploadProgress%...", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                AiActionType.UPDATE_ANNOUNCEMENT -> {
                    command.announcement?.let { a ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (a.titleEn.isNotBlank()) Text("Title (EN): ${a.titleEn}", style = MaterialTheme.typography.bodySmall)
                            if (a.titleSd.isNotBlank()) SindhiText(text = "عنوان: ${a.titleSd}", style = MaterialTheme.typography.bodySmall)
                            if (a.testDateTimeLabel.isNotBlank()) Text("Date/Time: ${a.testDateTimeLabel}", style = MaterialTheme.typography.bodySmall)
                            if (a.customMessage.isNotBlank()) Text("Message: ${a.customMessage}", style = MaterialTheme.typography.bodySmall)
                            Text("Popup enabled: ${a.announcePopupEnabled}  •  Test enabled: ${a.enabled}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                AiActionType.UPDATE_CONTENT -> {
                    Text("Content Type: ${command.contentType.ifBlank { "general" }}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    command.opportunity?.let { opp ->
                        Text("${opp.type}: ${opp.titleEn} — ${opp.organizationEn} (${opp.lastDate})", style = MaterialTheme.typography.bodySmall)
                    }
                    command.notice?.let { n ->
                        Text("[${n.badgeText}] ${n.titleEn}: ${n.bodyEn}", style = MaterialTheme.typography.bodySmall)
                    }
                    command.remarksConfig?.let { r ->
                        if (r.below40.isNotBlank()) Text("<40%: ${r.below40}", style = MaterialTheme.typography.bodySmall)
                        if (r.range90plus.isNotBlank()) Text("90%+: ${r.range90plus}", style = MaterialTheme.typography.bodySmall)
                    }
                    command.certificateConfig?.let { c ->
                        if (c.title1st.isNotBlank()) Text("1st: ${c.title1st}", style = MaterialTheme.typography.bodySmall)
                        if (c.signatoryName.isNotBlank()) Text("Signatory: ${c.signatoryName}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            HorizontalDivider()

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_cancel_changes_button")
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = onConfirm,
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_confirm_save_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Saving...")
                    } else {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Confirm & Save", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiActionLogCard(log: AiActionLogDoc) {
    val isSuccess = log.status == "applied"
    val timeLabel = remember(log.createdAt) {
        val ms = (log.createdAt?.seconds ?: 0L) * 1000L
        if (ms > 0L) SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(ms)) else "Just now"
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isSuccess) EmeraldPrimary.copy(alpha = 0.28f) else WrongRed.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isSuccess) EmeraldPrimary.copy(alpha = 0.14f) else WrongRed.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${log.actionType} • ${log.status.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSuccess) EmeraldPrimary else WrongRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (log.summary.isNotBlank()) {
                EnglishText(text = log.summary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
            if (log.prompt.isNotBlank()) {
                Text(
                    text = "\"${log.prompt}\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (log.attachmentNames.isNotEmpty() || log.itemsAffected > 0L) {
                Text(
                    text = buildString {
                        if (log.itemsAffected > 0L) append("Affected: ${log.itemsAffected}")
                        if (log.attachmentNames.isNotEmpty()) {
                            if (isNotEmpty()) append(" • ")
                            append("Files: ${log.attachmentNames.joinToString(", ")}")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldDark
                )
            }
        }
    }
}
