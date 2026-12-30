package com.example.teachersstudio.ui.media

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teachersstudio.data.StudioLanguage
import com.example.teachersstudio.data.StudioUiState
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
import java.util.Locale

@Composable
fun VoiceTeacherScreen(
    viewModel: TeacherStudioViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val replyState by viewModel.voiceReplyState.collectAsStateWithLifecycle()

    var transcript by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var ttsStatusNote by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
        instance
    }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            try { recognizer?.destroy() } catch (_: Exception) {}
            try { tts.stop(); tts.shutdown() } catch (_: Exception) {}
        }
    }

    val speakText: (String) -> Unit = { text ->
        if (!ttsReady) {
            Toast.makeText(context, "Text-to-Speech is not ready on this device.", Toast.LENGTH_SHORT).show()
        } else {
            val preferredLocale = when (language) {
                StudioLanguage.SINDHI -> Locale.forLanguageTag("sd-PK")
                StudioLanguage.URDU -> Locale.forLanguageTag("ur-PK")
                StudioLanguage.ENGLISH -> Locale.US
            }
            val result = tts.setLanguage(preferredLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                if (language == StudioLanguage.SINDHI) {
                    val urRes = tts.setLanguage(Locale.forLanguageTag("ur-PK"))
                    if (urRes == TextToSpeech.LANG_MISSING_DATA || urRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts.setLanguage(Locale.US)
                        ttsStatusNote = "Device lacks Sindhi/Urdu voice packs — reading with default system voice."
                    } else {
                        ttsStatusNote = "Native Sindhi TTS voice pack not installed — using closest Urdu voice."
                    }
                } else {
                    tts.setLanguage(Locale.US)
                    ttsStatusNote = "Voice pack for ${language.label} not installed — using default system voice."
                }
            } else {
                ttsStatusNote = null
            }
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voice_teacher_utt")
        }
    }

    val startListening: () -> Unit = {
        val sr = recognizer
        if (sr == null) {
            Toast.makeText(context, "Speech recognition service unavailable on this device.", Toast.LENGTH_SHORT).show()
        } else {
            val langTag = when (language) {
                StudioLanguage.SINDHI -> "sd-PK"
                StudioLanguage.URDU -> "ur-PK"
                StudioLanguage.ENGLISH -> "en-US"
            }
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { isListening = true }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { isListening = false }
                override fun onError(error: Int) {
                    isListening = false
                    Toast.makeText(context, "Could not hear speech clearly. Try again or type below.", Toast.LENGTH_SHORT).show()
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (spoken.isNotBlank()) {
                        transcript = spoken
                        viewModel.askVoiceTeacher(spoken)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val p = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!p.isNullOrBlank()) transcript = p
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            try {
                sr.startListening(intent)
            } catch (e: Exception) {
                isListening = false
                Toast.makeText(context, "Unable to start microphone: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening()
        else Toast.makeText(context, "Microphone permission is required for voice input.", Toast.LENGTH_SHORT).show()
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        EmeraldHeaderBar(title = "AI Voice Teacher", onBackClick = onBack, roundedBottom = false)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StudioLanguageSelector(selected = language, onSelect = viewModel::setLanguage)

            Surface(
                shape = CircleShape,
                color = if (isListening) AjrakRed else EmeraldPrimary,
                shadowElevation = 6.dp,
                onClick = {
                    if (isListening) {
                        recognizer?.stopListening()
                        isListening = false
                    } else {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) startListening()
                        else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier.size(104.dp).testTag("voice_teacher_mic_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Speak question",
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
            Text(
                text = if (isListening) "Listening... Speak your question" else "Tap mic to ask aloud (${language.label})",
                style = MaterialTheme.typography.titleSmall,
                color = if (isListening) AjrakRed else EmeraldDark,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = transcript,
                onValueChange = { transcript = it },
                label = { Text("Spoken / Typed Question") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.askVoiceTeacher(transcript) },
                enabled = transcript.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("voice_teacher_ask_btn")
            ) { Text("Get Spoken Explanation", fontWeight = FontWeight.Bold) }

            if (ttsStatusNote != null) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFFF8E1), border = BorderStroke(1.dp, GoldAccent), modifier = Modifier.fillMaxWidth()) {
                    Text(ttsStatusNote.orEmpty(), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                }
            }

            when (val s = replyState) {
                is StudioUiState.Idle -> Unit
                is StudioUiState.Loading -> StudioSkeletonLoader(s.label)
                is StudioUiState.Streaming -> {
                    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, GoldAccent), modifier = Modifier.fillMaxWidth()) {
                        RtlAwareText(s.partialText, language, modifier = Modifier.padding(14.dp))
                    }
                }
                is StudioUiState.Error -> StudioErrorCard(s.message, onRetry = { viewModel.askVoiceTeacher(transcript) })
                is StudioUiState.Success -> {
                    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            RtlAwareText(s.data, language)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { speakText(s.data) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("voice_teacher_speak_btn")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play Voice")
                                }
                                OutlinedButton(
                                    onClick = { tts.stop() },
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Stop") }
                            }
                        }
                    }
                }
            }
        }
    }
}
