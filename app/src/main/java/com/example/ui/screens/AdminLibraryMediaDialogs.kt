package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AiAttachmentKind
import com.example.data.FirebaseStorageUploadHelper
import com.example.data.LitLanguage
import com.example.data.NovelChapter
import com.example.data.NovelItem
import com.example.data.StoryCategory
import com.example.data.StoryItem
import com.example.data.VideoCategory
import com.example.data.VideoItem
import com.example.data.isValidHttpUrl
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CharcoalMuted
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Reusable multi-chapter / multi-page editor with Add, Edit title & content, Move Up/Down, and Delete.
 */
@Composable
private fun MultiChapterEditorSection(
    itemLabel: String,
    items: MutableList<NovelChapter>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${itemLabel}s (${items.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = EmeraldDark
            )
            OutlinedButton(
                onClick = {
                    val nextNum = items.size + 1
                    items.add(NovelChapter(title = "$itemLabel $nextNum", content = ""))
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("admin_add_${itemLabel.lowercase()}_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add $itemLabel", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add $itemLabel", fontWeight = FontWeight.Bold)
            }
        }

        items.forEachIndexed { idx, entry ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, CreamOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$itemLabel ${idx + 1}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (idx > 0) {
                                    val prev = items[idx - 1]
                                    items[idx - 1] = items[idx]
                                    items[idx] = prev
                                }
                            },
                            enabled = idx > 0
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move $itemLabel up")
                        }
                        IconButton(
                            onClick = {
                                if (idx < items.lastIndex) {
                                    val next = items[idx + 1]
                                    items[idx + 1] = items[idx]
                                    items[idx] = next
                                }
                            },
                            enabled = idx < items.lastIndex
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move $itemLabel down")
                        }
                        IconButton(
                            onClick = { if (items.size > 1) items.removeAt(idx) },
                            enabled = items.size > 1
                        ) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Delete $itemLabel",
                                tint = if (items.size > 1) AjrakRed else CharcoalMuted
                            )
                        }
                    }
                    OutlinedTextField(
                        value = entry.title,
                        onValueChange = { items[idx] = entry.copy(title = it) },
                        label = { Text("$itemLabel ${idx + 1} Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = entry.content,
                        onValueChange = { items[idx] = entry.copy(content = it) },
                        label = { Text("$itemLabel ${idx + 1} Content") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
internal fun NovelEditorDialog(
    initial: NovelItem?,
    onDismiss: () -> Unit,
    onSave: (NovelItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var author by remember { mutableStateOf(initial?.author.orEmpty()) }
    var genre by remember { mutableStateOf(initial?.genre ?: "Fiction") }
    var summary by remember { mutableStateOf(initial?.summary.orEmpty()) }
    var lang by remember { mutableStateOf(initial?.language ?: LitLanguage.SINDHI) }
    val chapters = remember(initial?.id) {
        mutableStateListOf<NovelChapter>().apply {
            val seed = initial?.chapters?.ifEmpty { null }
                ?: listOf(NovelChapter("Chapter 1", ""))
            addAll(seed)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Novel" else "Edit Novel", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LitLanguage.entries.forEach { l ->
                        FilterChip(selected = lang == l, onClick = { lang = l }, label = { Text(l.labelEn) })
                    }
                }
                HorizontalDivider(color = CreamOutline)
                MultiChapterEditorSection(itemLabel = "Chapter", items = chapters)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleaned = chapters.mapIndexed { idx, ch ->
                        NovelChapter(
                            title = ch.title.trim().ifBlank { "Chapter ${idx + 1}" },
                            content = ch.content.trim()
                        )
                    }.filter { it.content.isNotBlank() || it.title.isNotBlank() }
                        .ifEmpty { listOf(NovelChapter("Chapter 1", summary.trim())) }

                    onSave(
                        NovelItem(
                            id = initial?.id ?: "novel_custom_${UUID.randomUUID().toString().take(8)}",
                            title = title.trim().ifBlank { "Untitled Novel" },
                            author = author.trim().ifBlank { "Smart Sindh" },
                            genre = genre.trim().ifBlank { "Literature" },
                            summary = summary.trim(),
                            language = lang,
                            coverColorHex = initial?.coverColorHex ?: 0xFF0B4F3A,
                            chapters = cleaned,
                            isCustom = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("admin_novel_save_button")
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun StoryEditorDialog(
    initial: StoryItem?,
    onDismiss: () -> Unit,
    onSave: (StoryItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var author by remember { mutableStateOf(initial?.author.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: StoryCategory.SINDHI_FOLK) }
    var lang by remember { mutableStateOf(initial?.language ?: LitLanguage.SINDHI) }
    val pages = remember(initial?.id) {
        mutableStateListOf<NovelChapter>().apply {
            val seed = initial?.resolvedPages()?.ifEmpty { null }
                ?: listOf(NovelChapter("Page 1", ""))
            addAll(seed)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Story" else "Edit Story", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LitLanguage.entries.forEach { l ->
                        FilterChip(selected = lang == l, onClick = { lang = l }, label = { Text(l.labelEn) })
                    }
                }
                StoryCategory.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.labelEn) })
                        }
                    }
                }
                HorizontalDivider(color = CreamOutline)
                MultiChapterEditorSection(itemLabel = "Page", items = pages)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleaned = pages.mapIndexed { idx, p ->
                        NovelChapter(
                            title = p.title.trim().ifBlank { "Page ${idx + 1}" },
                            content = p.content.trim()
                        )
                    }.ifEmpty { listOf(NovelChapter("Page 1", "")) }
                    val joinedContent = cleaned.joinToString("\n\n") { it.content }
                    val words = joinedContent.split(Regex("\\s+")).count { it.isNotBlank() }

                    onSave(
                        StoryItem(
                            id = initial?.id ?: "story_custom_${UUID.randomUUID().toString().take(8)}",
                            title = title.trim().ifBlank { "Untitled Story" },
                            author = author.trim().ifBlank { "Smart Sindh" },
                            category = category,
                            language = lang,
                            readTimeMinutes = (words / 140).coerceAtLeast(1),
                            content = joinedContent,
                            isCustom = true,
                            pages = cleaned
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("admin_story_save_button")
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun VideoEditorDialog(
    initial: VideoItem?,
    onDismiss: () -> Unit,
    onSave: (VideoItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var creator by remember { mutableStateOf(initial?.creator.orEmpty()) }
    var youtubeUrl by remember { mutableStateOf(initial?.youtubeUrl.orEmpty()) }
    var uploadedVideoUrl by remember { mutableStateOf(initial?.videoUrl.orEmpty()) }
    var thumbnailUrl by remember { mutableStateOf(initial?.thumbnailUrl.orEmpty()) }
    var duration by remember { mutableStateOf(initial?.durationLabel.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: VideoCategory.SINDH_HERITAGE) }
    var isDirectUpload by remember { mutableStateOf(initial?.isDirectUpload ?: false) }

    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pickedVideoName by remember { mutableStateOf("") }
    var pickedVideoMime by remember { mutableStateOf("video/mp4") }
    var pickedThumbUri by remember { mutableStateOf<Uri?>(null) }

    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableIntStateOf(0) }
    var statusLabel by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val meta = FirebaseStorageUploadHelper.resolveAttachmentMeta(context, uri, AiAttachmentKind.VIDEO)
            pickedVideoUri = uri
            pickedVideoName = meta.displayName
            pickedVideoMime = meta.mimeType
            if (title.isBlank()) {
                title = meta.displayName.substringBeforeLast('.').replace('_', ' ')
            }
            error = null
        }
    }

    val thumbPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedThumbUri = uri
            error = null
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isUploading) onDismiss() },
        title = {
            Text(
                if (initial == null) "Add / Upload Video" else "Edit Video",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Direct video upload section
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPrimary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Direct Video Upload (.mp4, .mov, .webm)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldDark
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { videoPicker.launch(arrayOf("video/mp4", "video/quicktime", "video/webm", "video/*")) },
                                enabled = !isUploading,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_video_pick_file")
                            ) {
                                Icon(Icons.Rounded.VideoFile, contentDescription = "Pick video file", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Video", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { thumbPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                enabled = !isUploading,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_video_pick_thumb")
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = "Pick thumbnail image", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Thumb", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (pickedVideoName.isNotBlank()) {
                            Text(
                                text = "Selected: $pickedVideoName",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldDark
                            )
                        }
                        if (pickedThumbUri != null) {
                            AsyncImage(
                                model = pickedThumbUri,
                                contentDescription = "Selected video thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                        if (isUploading) {
                            LinearProgressIndicator(
                                progress = { (uploadProgress.coerceIn(0, 100)) / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = if (statusLabel.isNotBlank()) "$statusLabel ($uploadProgress%)" else "Uploading... $uploadProgress%",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary
                            )
                        }
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Video Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = creator, onValueChange = { creator = it }, label = { Text("Channel / Creator") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = youtubeUrl,
                    onValueChange = { youtubeUrl = it; error = null },
                    label = { Text("Optional YouTube / HTTPS URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = thumbnailUrl,
                    onValueChange = { thumbnailUrl = it },
                    label = { Text("Optional Thumbnail Image URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration (e.g. 10:15)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                VideoCategory.entries.forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.labelEn) })
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                if (!error.isNullOrBlank()) {
                    Text(error!!, color = AjrakRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isUploading,
                onClick = {
                    val hasPickedFile = pickedVideoUri != null
                    val candidateUrl = uploadedVideoUrl.ifBlank { youtubeUrl }.trim()
                    if (!hasPickedFile && !isValidHttpUrl(candidateUrl)) {
                        error = "Upload a video file or enter a valid http:// or https:// URL."
                        return@Button
                    }
                    scope.launch {
                        isUploading = true
                        uploadProgress = 0
                        error = null
                        var finalVideoUrl = uploadedVideoUrl.trim()
                        var finalThumbUrl = thumbnailUrl.trim()
                        var finalIsDirect = isDirectUpload

                        if (pickedVideoUri != null) {
                            statusLabel = "Uploading video"
                            val res = FirebaseStorageUploadHelper.uploadVideoWithProgress(
                                context = context,
                                uri = pickedVideoUri!!,
                                displayName = pickedVideoName.ifBlank { "video.mp4" },
                                mimeType = pickedVideoMime,
                                folder = "videos",
                                onProgress = { pct -> uploadProgress = pct }
                            )
                            res.onSuccess { url ->
                                finalVideoUrl = url
                                finalIsDirect = true
                            }.onFailure { err ->
                                isUploading = false
                                error = err.localizedMessage ?: "Video upload failed."
                                return@launch
                            }
                        }

                        if (pickedThumbUri != null) {
                            statusLabel = "Uploading thumbnail"
                            val thumbMeta = FirebaseStorageUploadHelper.resolveAttachmentMeta(
                                context,
                                pickedThumbUri!!,
                                AiAttachmentKind.IMAGE
                            )
                            val tRes = FirebaseStorageUploadHelper.uploadAdminMedia(
                                context = context,
                                attachment = thumbMeta,
                                folder = "video_thumbnails"
                            )
                            tRes.onSuccess { tUrl ->
                                finalThumbUrl = tUrl
                            }.onFailure { err ->
                                isUploading = false
                                error = err.localizedMessage ?: "Thumbnail upload failed."
                                return@launch
                            }
                        }

                        val effectiveUrl = finalVideoUrl.ifBlank { youtubeUrl.trim() }
                        isUploading = false
                        onSave(
                            VideoItem(
                                id = initial?.id ?: "vid_custom_${UUID.randomUUID().toString().take(8)}",
                                title = title.trim().ifBlank { "Untitled Video" },
                                creator = creator.trim().ifBlank { "Smart Sindh" },
                                category = category,
                                youtubeUrl = youtubeUrl.trim().ifBlank { effectiveUrl },
                                durationLabel = duration.trim(),
                                description = desc.trim(),
                                isCustom = true,
                                videoUrl = finalVideoUrl.ifBlank { effectiveUrl },
                                thumbnailUrl = finalThumbUrl,
                                isDirectUpload = finalIsDirect
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("admin_video_save_button")
            ) {
                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isUploading) "Uploading..." else "Save")
            }
        },
        dismissButton = {
            TextButton(enabled = !isUploading, onClick = onDismiss) { Text("Cancel") }
        }
    )
}
