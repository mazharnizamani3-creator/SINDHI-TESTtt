package com.example.teachersstudio.ui.core

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.teachersstudio.data.StudioUiState
import com.example.teachersstudio.export.TeacherPdfExporter
import com.example.teachersstudio.ui.TeacherStudioViewModel
import com.example.teachersstudio.ui.components.RtlAwareText
import com.example.teachersstudio.ui.components.StudioDocumentExportBar
import com.example.teachersstudio.ui.components.StudioErrorCard
import com.example.teachersstudio.ui.components.StudioLanguageSelector
import com.example.teachersstudio.ui.components.StudioSkeletonLoader
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import java.io.File

@Composable
fun QuestionSolverScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.solverState.collectAsStateWithLifecycle()

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var extraNote by remember { mutableStateOf("") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedUri = uri
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok && pendingCameraUri != null) selectedUri = pendingCameraUri
    }

    val launchCamera: () -> Unit = {
        try {
            val dir = File(context.cacheDir, "teacher_exports").apply { mkdirs() }
            val file = File(dir, "question_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(context, "Camera unavailable: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI Question Solver", onBackClick = onBack, roundedBottom = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StudioLanguageSelector(selected = language, onSelect = viewModel::setLanguage)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, CreamOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Upload or capture a clear photo of a textbook or exam question.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("solver_pick_photo_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gallery")
                        }
                        OutlinedButton(
                            onClick = launchCamera,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("solver_camera_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Camera")
                        }
                    }

                    if (selectedUri != null) {
                        AsyncImage(
                            model = selectedUri,
                            contentDescription = "Selected question photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }

                    OutlinedTextField(
                        value = extraNote,
                        onValueChange = { extraNote = it },
                        label = { Text("Optional instruction (e.g. Solve Q3 only)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val uri = selectedUri
                            if (uri == null) {
                                Toast.makeText(context, "Select or capture a question photo first.", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.solveQuestionFromUri(uri, extraNote)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("solver_solve_btn")
                    ) {
                        Text("Solve Step-by-Step", fontWeight = FontWeight.Bold)
                    }
                }
            }

            when (val s = state) {
                is StudioUiState.Idle -> Unit
                is StudioUiState.Loading -> StudioSkeletonLoader(s.label)
                is StudioUiState.Streaming -> {
                    Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, GoldAccent)) {
                        RtlAwareText(s.partialText, language, modifier = Modifier.padding(14.dp))
                    }
                }
                is StudioUiState.Error -> StudioErrorCard(
                    message = s.message,
                    onRetry = selectedUri?.let { u -> { viewModel.solveQuestionFromUri(u, extraNote) } }
                )
                is StudioUiState.Success -> {
                    Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StudioDocumentExportBar(
                                onExportPdf = {
                                    TeacherPdfExporter.exportTextDocumentPdf(context, "Solved Question", "AI Question Solver", s.data, language)
                                        .onSuccess { TeacherPdfExporter.shareFile(context, it, "application/pdf", "Solved Question") }
                                },
                                onPrintPdf = {
                                    TeacherPdfExporter.exportTextDocumentPdf(context, "Solved Question", "AI Question Solver", s.data, language)
                                        .onSuccess { TeacherPdfExporter.printPdfFile(context, it, "Solved Question") }
                                },
                                onShareText = { TeacherPdfExporter.shareText(context, "Solved Question", s.data) }
                            )
                            RtlAwareText(s.data, language)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeachingAssistantChatScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val turns by viewModel.chatTurns.collectAsStateWithLifecycle()
    val streaming by viewModel.chatStreaming.collectAsStateWithLifecycle()
    val error by viewModel.chatError.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf("") }
    var showFavorites by remember { mutableStateOf(false) }

    val quickPrompts = listOf(
        "Explain photosynthesis with a simple activity",
        "Classroom game for fractions (Class 5)",
        "How to manage a noisy 60-student class?",
        "Short story moral question in Sindhi"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .navigationBarsPadding()
            .imePadding()
    ) {
        EmeraldHeaderBar(
            title = "AI Teaching Assistant",
            onBackClick = onBack,
            roundedBottom = false
        )

        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioLanguageSelector(selected = language, onSelect = viewModel::setLanguage)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !showFavorites, onClick = { showFavorites = false }, label = { Text("Chat") }, modifier = Modifier.height(48.dp))
                FilterChip(selected = showFavorites, onClick = { showFavorites = true }, label = { Text("Saved (${favorites.size})") }, modifier = Modifier.height(48.dp))
                Spacer(modifier = Modifier.weight(1f))
                if (!showFavorites && turns.isNotEmpty()) {
                    OutlinedButton(onClick = viewModel::clearChat, modifier = Modifier.height(48.dp)) {
                        Text("Clear")
                    }
                }
            }
        }

        if (showFavorites) {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (favorites.isEmpty()) {
                    item {
                        Text(
                            "Tap the bookmark icon on any assistant reply to save it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    items(favorites, key = { it.id }) { fav ->
                        Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(fav.prompt, style = MaterialTheme.typography.labelLarge, color = EmeraldDark, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { viewModel.deleteFavorite(fav.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete favorite", tint = AjrakRed)
                                    }
                                }
                                RtlAwareText(fav.text, com.example.teachersstudio.data.StudioLanguage.fromCode(fav.languageCode))
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (turns.isEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                            Text("Quick Pedagogy Prompts:", style = MaterialTheme.typography.labelLarge, color = EmeraldDark, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                quickPrompts.forEach { qp ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = EmeraldLightContainer,
                                        onClick = { viewModel.sendChatMessage(qp) },
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = qp,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldDark,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                items(turns, key = { it.id }) { turn ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (turn.isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (turn.isUser) EmeraldPrimary else CreamCard,
                            border = if (turn.isUser) null else BorderStroke(1.dp, CreamOutline),
                            modifier = Modifier.fillMaxWidth(if (turn.isUser) 0.85f else 0.94f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (turn.text.isBlank() && !turn.isUser) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    RtlAwareText(
                                        text = turn.text,
                                        language = language,
                                        color = if (turn.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (!turn.isUser && turn.text.isNotBlank()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        IconButton(onClick = { viewModel.saveFavoriteReply(turns.lastOrNull { it.isUser }?.text.orEmpty(), turn.text) }) {
                                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save favorite", tint = EmeraldPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (error != null) {
                    item { StudioErrorCard(message = error.orEmpty()) }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CreamCard)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask anything about teaching...") },
                    modifier = Modifier.weight(1f).testTag("studio_chat_input"),
                    maxLines = 3
                )
                Button(
                    onClick = {
                        val msg = input
                        input = ""
                        viewModel.sendChatMessage(msg)
                    },
                    enabled = !streaming && input.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(52.dp).testTag("studio_chat_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send")
                }
            }
        }
    }
}
