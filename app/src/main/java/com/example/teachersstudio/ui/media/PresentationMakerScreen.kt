package com.example.teachersstudio.ui.media

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.data.StudioLanguage
import com.example.teachersstudio.data.StudioUiState
import com.example.teachersstudio.export.TeacherPdfExporter
import com.example.teachersstudio.export.TeacherPptxExporter
import com.example.teachersstudio.ui.TeacherStudioViewModel
import com.example.teachersstudio.ui.components.RtlAwareText
import com.example.teachersstudio.ui.components.StudioErrorCard
import com.example.teachersstudio.ui.components.StudioLanguageSelector
import com.example.teachersstudio.ui.components.StudioSkeletonLoader
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun PresentationMakerScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val state by viewModel.deckState.collectAsStateWithLifecycle()

    var topic by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("Class 8") }
    var slideCount by remember { mutableIntStateOf(6) }
    var notes by remember { mutableStateOf("") }

    val generate: () -> Unit = {
        val clean = topic.ifBlank { "Water Conservation in Sindh" }
        viewModel.generatePresentation(clean, grade, slideCount, notes)
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI Presentation Maker", onBackClick = onBack, roundedBottom = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StudioLanguageSelector(selected = language, onSelect = viewModel::setLanguage)
            Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(topic, { topic = it }, label = { Text("Presentation Topic") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(grade, { grade = it }, label = { Text("Class / Audience") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 6, 8, 10).forEach { count ->
                            FilterChip(
                                selected = slideCount == count,
                                onClick = { slideCount = count },
                                label = { Text("$count slides") },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                    OutlinedTextField(notes, { notes = it }, label = { Text("Focus Areas / Key Points (Optional)") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = generate,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("slides_generate_btn")
                    ) { Text("Generate Slide Deck", fontWeight = FontWeight.Bold) }
                }
            }

            when (val s = state) {
                is StudioUiState.Idle -> Unit
                is StudioUiState.Loading -> StudioSkeletonLoader(s.label)
                is StudioUiState.Streaming -> StudioSkeletonLoader("Building slide structure...")
                is StudioUiState.Error -> StudioErrorCard(message = s.message, onRetry = generate)
                is StudioUiState.Success -> {
                    val deck = s.data
                    val deckLang = StudioLanguage.fromCode(deck.languageCode)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                TeacherPptxExporter.exportSlideDeckPptx(context, deck)
                                    .onSuccess { file ->
                                        TeacherPdfExporter.shareFile(context, file, TeacherPptxExporter.MIME_PPTX, deck.title)
                                    }
                                    .onFailure {
                                        Toast.makeText(context, "PPTX export failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("slides_export_pptx_btn")
                        ) {
                            Icon(Icons.Rounded.Slideshow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PPTX")
                        }
                        OutlinedButton(
                            onClick = {
                                TeacherPdfExporter.exportSlideDeckPdf(context, deck)
                                    .onSuccess { file ->
                                        TeacherPdfExporter.shareFile(context, file, "application/pdf", deck.title)
                                    }
                                    .onFailure {
                                        Toast.makeText(context, "PDF export failed: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            border = BorderStroke(1.dp, EmeraldPrimary),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("slides_export_pdf_btn")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PDF", color = EmeraldPrimary)
                        }
                    }

                    // Cover preview
                    Surface(shape = RoundedCornerShape(18.dp), color = EmeraldDark, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RtlAwareText(deck.title, deckLang, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            RtlAwareText(deck.subtitle, deckLang, style = MaterialTheme.typography.bodyMedium, color = GoldAccent)
                        }
                    }

                    // Slides
                    deck.slides.forEachIndexed { idx, slide ->
                        Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                RtlAwareText("${idx + 1}. ${slide.title}", deckLang, style = MaterialTheme.typography.titleMedium, color = EmeraldDark)
                                slide.bullets.forEach { b ->
                                    RtlAwareText("• $b", deckLang, style = MaterialTheme.typography.bodyMedium)
                                }
                                if (slide.diagramSuggestion.isNotBlank()) {
                                    RtlAwareText(
                                        "Diagram Idea: ${slide.diagramSuggestion}",
                                        deckLang,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AjrakRed
                                    )
                                }
                                if (slide.speakerNotes.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = CreamBackground, modifier = Modifier.fillMaxWidth()) {
                                        RtlAwareText(
                                            "Speaker Notes: ${slide.speakerNotes}",
                                            deckLang,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
