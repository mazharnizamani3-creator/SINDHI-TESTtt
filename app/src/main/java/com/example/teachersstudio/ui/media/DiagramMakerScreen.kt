package com.example.teachersstudio.ui.media

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.data.StudioUiState
import com.example.teachersstudio.export.TeacherImageExporter
import com.example.teachersstudio.export.TeacherPdfExporter
import com.example.teachersstudio.ui.TeacherStudioViewModel
import com.example.teachersstudio.ui.components.StudioErrorCard
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary

@Composable
fun DiagramMakerScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.diagramState.collectAsStateWithLifecycle()

    var subject by remember { mutableStateOf("Biology") }
    var topic by remember { mutableStateOf("Labeled Plant Cell") }
    var styleType by remember { mutableStateOf("Labeled Diagram") }
    var details by remember { mutableStateOf("") }

    val styles = listOf("Labeled Diagram", "Biology Illustration", "Geography Map/Visual", "Infographic", "Flowchart")

    val generate: () -> Unit = {
        if (topic.isBlank()) {
            Toast.makeText(context, "Enter a diagram topic.", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.generateDiagram(subject, topic, styleType, details)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI Diagram & Infographic", onBackClick = onBack, roundedBottom = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(topic, { topic = it }, label = { Text("Diagram / Visual Topic") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        styles.forEach { st ->
                            FilterChip(selected = styleType == st, onClick = { styleType = st }, label = { Text(st) }, modifier = Modifier.height(48.dp))
                        }
                    }
                    OutlinedTextField(details, { details = it }, label = { Text("Extra Labels / Details (Optional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = generate,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("diagram_generate_btn")
                    ) { Text("Generate Educational Visual", fontWeight = FontWeight.Bold) }
                }
            }

            when (val s = state) {
                is StudioUiState.Idle -> Unit
                is StudioUiState.Loading -> {
                    Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                            Text(s.label, style = MaterialTheme.typography.bodyMedium, color = EmeraldDark, fontWeight = FontWeight.SemiBold)
                            Text("Powered by Gemini image generation (requires active Firebase Blaze plan).", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                is StudioUiState.Streaming -> Unit
                is StudioUiState.Error -> StudioErrorCard(message = s.message, onRetry = generate)
                is StudioUiState.Success -> {
                    Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                bitmap = s.data.asImageBitmap(),
                                contentDescription = "Generated diagram for $topic",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Button(
                                onClick = {
                                    TeacherImageExporter.saveBitmapToCache(context, s.data, topic)
                                        .onSuccess { file ->
                                            TeacherPdfExporter.shareFile(context, file, "image/png", topic)
                                        }
                                        .onFailure {
                                            Toast.makeText(context, "Save failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                        }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("diagram_share_btn")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Download / Share PNG", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
