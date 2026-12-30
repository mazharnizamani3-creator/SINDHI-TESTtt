package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LitLanguage
import com.example.data.NovelChapter
import com.example.data.NovelItem
import com.example.data.PoemItem
import com.example.data.PoetryCategory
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
import java.util.UUID

@Composable
fun AdminLibraryManagerTab(
    novels: List<NovelItem>,
    stories: List<StoryItem>,
    poems: List<PoemItem>,
    videos: List<VideoItem>,
    onSaveNovel: (NovelItem) -> Unit,
    onDeleteNovel: (String) -> Unit,
    onSaveStory: (StoryItem) -> Unit,
    onDeleteStory: (String) -> Unit,
    onSavePoem: (PoemItem) -> Unit,
    onDeletePoem: (String) -> Unit,
    onSaveVideo: (VideoItem) -> Unit,
    onDeleteVideo: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0=Novels, 1=Stories, 2=Poems, 3=Videos

    var editingNovel by remember { mutableStateOf<NovelItem?>(null) }
    var showNovelDialog by remember { mutableStateOf(false) }

    var editingStory by remember { mutableStateOf<StoryItem?>(null) }
    var showStoryDialog by remember { mutableStateOf(false) }

    var editingPoem by remember { mutableStateOf<PoemItem?>(null) }
    var showPoemDialog by remember { mutableStateOf(false) }

    var editingVideo by remember { mutableStateOf<VideoItem?>(null) }
    var showVideoDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Literature & Media Manager",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = EmeraldDark
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Novels", "Stories", "Poems", "Videos").forEachIndexed { idx, label ->
                FilterChip(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    label = { Text(label, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Button(
            onClick = {
                when (subTab) {
                    0 -> { editingNovel = null; showNovelDialog = true }
                    1 -> { editingStory = null; showStoryDialog = true }
                    2 -> { editingPoem = null; showPoemDialog = true }
                    else -> { editingVideo = null; showVideoDialog = true }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("admin_library_add_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                when (subTab) {
                    0 -> "Add Novel"
                    1 -> "Add Story"
                    2 -> "Add Poem / Quote"
                    else -> "Add Video Link"
                },
                fontWeight = FontWeight.Bold
            )
        }

        when (subTab) {
            0 -> novels.forEach { item ->
                AdminLibraryRow(
                    title = item.title,
                    subtitle = "${item.language.labelEn} • ${item.author} • ${item.chapters.size} ch",
                    onEdit = { editingNovel = item; showNovelDialog = true },
                    onDelete = { onDeleteNovel(item.id) }
                )
            }
            1 -> stories.forEach { item ->
                AdminLibraryRow(
                    title = item.title,
                    subtitle = "${item.category.labelEn} • ${item.language.labelEn} • ${item.resolvedPages().size} pg",
                    onEdit = { editingStory = item; showStoryDialog = true },
                    onDelete = { onDeleteStory(item.id) }
                )
            }
            2 -> poems.forEach { item ->
                AdminLibraryRow(
                    title = item.title.ifBlank { item.lines.take(28) },
                    subtitle = "${item.poet} • ${item.category.labelEn}",
                    onEdit = { editingPoem = item; showPoemDialog = true },
                    onDelete = { onDeletePoem(item.id) }
                )
            }
            3 -> videos.forEach { item ->
                val tag = if (item.isDirectUpload) "Uploaded" else "Link"
                AdminLibraryRow(
                    title = item.title,
                    subtitle = "${item.category.labelEn} • $tag • ${item.effectivePlayableUrl()}",
                    onEdit = { editingVideo = item; showVideoDialog = true },
                    onDelete = { onDeleteVideo(item.id) }
                )
            }
        }
    }

    if (showNovelDialog) {
        NovelEditorDialog(
            initial = editingNovel,
            onDismiss = { showNovelDialog = false },
            onSave = {
                onSaveNovel(it)
                showNovelDialog = false
            }
        )
    }
    if (showStoryDialog) {
        StoryEditorDialog(
            initial = editingStory,
            onDismiss = { showStoryDialog = false },
            onSave = {
                onSaveStory(it)
                showStoryDialog = false
            }
        )
    }
    if (showPoemDialog) {
        PoemEditorDialog(
            initial = editingPoem,
            onDismiss = { showPoemDialog = false },
            onSave = {
                onSavePoem(it)
                showPoemDialog = false
            }
        )
    }
    if (showVideoDialog) {
        VideoEditorDialog(
            initial = editingVideo,
            onDismiss = { showVideoDialog = false },
            onSave = {
                onSaveVideo(it)
                showVideoDialog = false
            }
        )
    }
}

@Composable
private fun AdminLibraryRow(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CharcoalMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = EmeraldPrimary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = AjrakRed)
            }
        }
    }
}

@Composable
private fun PoemEditorDialog(
    initial: PoemItem?,
    onDismiss: () -> Unit,
    onSave: (PoemItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var poet by remember { mutableStateOf(initial?.poet.orEmpty()) }
    var lines by remember { mutableStateOf(initial?.lines.orEmpty()) }
    var meaning by remember { mutableStateOf(initial?.meaning.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: PoetryCategory.SHAH_LATIF) }
    var lang by remember { mutableStateOf(initial?.language ?: LitLanguage.SINDHI) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Poem / Quote" else "Edit Poem / Quote", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(value = poet, onValueChange = { poet = it }, label = { Text("Poet / Author") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LitLanguage.entries.forEach { l ->
                        FilterChip(selected = lang == l, onClick = { lang = l }, label = { Text(l.labelEn) })
                    }
                }
                PoetryCategory.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.labelEn) })
                        }
                    }
                }
                OutlinedTextField(value = lines, onValueChange = { lines = it }, label = { Text("Verse / Quote") }, minLines = 3)
                OutlinedTextField(value = meaning, onValueChange = { meaning = it }, label = { Text("Translation / Meaning (optional)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        PoemItem(
                            id = initial?.id ?: "poem_custom_${UUID.randomUUID().toString().take(8)}",
                            title = title.trim(),
                            poet = poet.trim().ifBlank { "Smart Sindh" },
                            category = category,
                            language = lang,
                            lines = lines.trim(),
                            meaning = meaning.trim(),
                            isCustom = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

