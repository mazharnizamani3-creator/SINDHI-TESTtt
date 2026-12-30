package com.example.provincial.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.provincial.data.ProvincialLang
import com.example.provincial.data.SindhAiMessage
import com.example.provincial.ui.components.ProvincialLangChips
import com.example.provincial.ui.components.ProvincialListenButton
import com.example.provincial.ui.components.ProvincialRtlText
import com.example.provincial.ui.components.ProvincialSkeleton
import com.example.provincial.ui.components.rememberProvincialTts
import com.example.provincial.ui.components.rememberVoiceInputLauncher
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun SindhAiAssistantTab(
    lang: ProvincialLang,
    messages: List<SindhAiMessage>,
    isBusy: Boolean,
    onSelectLang: (ProvincialLang) -> Unit,
    onSendMessage: (String, String) -> Unit
) {
    val speak = rememberProvincialTts()
    var input by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("General") }
    val domains = listOf("General", "Education", "Career", "Citizen Services", "Agriculture", "Business", "Health", "Legal")

    val launchVoice = rememberVoiceInputLauncher(lang) { spoken ->
        input = spoken
        onSendMessage(spoken, domain)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldAccent)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sindh AI — Multilingual Assistant", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Ask via text or voice in English, سنڌي, or اردو", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                    }
                }
            }
            ProvincialLangChips(selected = lang, onSelect = onSelectLang)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                domains.forEach { d ->
                    FilterChip(selected = domain == d, onClick = { domain = d }, label = { Text(d) }, modifier = Modifier.height(48.dp))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { m ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (m.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (m.isUser) EmeraldLightContainer else CreamCard,
                        border = BorderStroke(1.dp, if (m.isUser) EmeraldPrimary.copy(alpha = 0.3f) else CreamOutline),
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (!m.isUser) {
                                Text("Sindh AI • ${m.category}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            }
                            ProvincialRtlText(m.text, lang.isRtl || m.text.any { it in '\u0600'..'\u06FF' }, style = MaterialTheme.typography.bodyMedium)
                            if (!m.isUser && m.category != "Error") {
                                ProvincialListenButton("Listen") { speak(m.text, lang) }
                            }
                        }
                    }
                }
            }
            if (isBusy) {
                item { ProvincialSkeleton("Sindh AI is thinking...") }
            }
        }

        Surface(shadowElevation = 4.dp, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = launchVoice, modifier = Modifier.size(48.dp).testTag("sindh_ai_mic_btn")) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Voice input", tint = EmeraldPrimary)
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(when (lang) { ProvincialLang.SD -> "سوال لکو..."; ProvincialLang.UR -> "سوال لکھیں..."; else -> "Ask Sindh AI..." }) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("sindh_ai_input")
                )
                Button(
                    onClick = {
                        onSendMessage(input, domain)
                        input = ""
                    },
                    enabled = !isBusy && input.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.height(48.dp).testTag("sindh_ai_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = GoldAccent, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
