package com.example.provincial.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.provincial.data.ProvincialLang
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedSoft
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import java.util.Locale

@Composable
fun ProvincialRtlText(
    text: String,
    isRtl: Boolean,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Text(text = text, modifier = modifier, style = style, color = color)
    }
}

@Composable
fun ProvincialLangChips(
    selected: ProvincialLang,
    onSelect: (ProvincialLang) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ProvincialLang.entries.forEach { lang ->
            FilterChip(
                selected = selected == lang,
                onClick = { onSelect(lang) },
                label = { Text(lang.label, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldAccent.copy(alpha = 0.35f),
                    selectedLabelColor = EmeraldDark
                ),
                modifier = Modifier.height(48.dp)
            )
        }
    }
}

@Composable
fun ProvincialSourceBadge(isVerified: Boolean, label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isVerified) EmeraldLightContainer else Color(0xFFFFF8E1),
        border = BorderStroke(1.dp, if (isVerified) EmeraldPrimary.copy(alpha = 0.4f) else GoldAccent)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isVerified) Icons.Rounded.Verified else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = if (isVerified) EmeraldPrimary else Color(0xFF9A7712),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isVerified) EmeraldDark else Color(0xFF5D4300),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ProvincialDisclaimerBanner(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AjrakRedSoft,
        border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.38f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Rounded.Warning, contentDescription = null, tint = AjrakRed, modifier = Modifier.size(18.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, color = Color(0xFF5A1D17))
        }
    }
}

@Composable
fun ProvincialSkeleton(label: String) {
    val tr = rememberInfiniteTransition(label = "prov_skel")
    val a by tr.animateFloat(0.35f, 0.9f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "a")
    Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            listOf(1f, 0.8f, 0.6f).forEach { w ->
                Box(modifier = Modifier.fillMaxWidth(w).height(12.dp).alpha(a).clip(RoundedCornerShape(6.dp)).background(EmeraldLightContainer))
            }
        }
    }
}

@Composable
fun ProvincialRetryBanner(message: String, onRetry: () -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = AjrakRedSoft, border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = AjrakRed)
            Text(message, style = MaterialTheme.typography.bodySmall, color = Color(0xFF5A1D17), modifier = Modifier.weight(1f))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = AjrakRed), modifier = Modifier.height(48.dp)) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Retry", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Retry")
            }
        }
    }
}

@Composable
fun rememberProvincialTts(): (String, ProvincialLang) -> Unit {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    val tts = remember {
        var t: TextToSpeech? = null
        t = TextToSpeech(context) { status -> ready = status == TextToSpeech.SUCCESS }
        t
    }
    DisposableEffect(Unit) {
        onDispose { try { tts.stop(); tts.shutdown() } catch (_: Exception) {} }
    }
    return remember(ready) {
        { text: String, lang: ProvincialLang ->
            if (!ready) {
                Toast.makeText(context, "Voice engine initializing — try again.", Toast.LENGTH_SHORT).show()
            } else {
                val target = when (lang) {
                    ProvincialLang.SD -> Locale.forLanguageTag("sd-PK")
                    ProvincialLang.UR -> Locale.forLanguageTag("ur-PK")
                    ProvincialLang.EN -> Locale.US
                }
                var r = tts.setLanguage(target)
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    r = tts.setLanguage(Locale.forLanguageTag("ur-PK"))
                    if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts.setLanguage(Locale.US)
                    }
                }
                tts.speak(text.take(2500), TextToSpeech.QUEUE_FLUSH, null, "prov_tts_${System.currentTimeMillis()}")
            }
        }
    }
}

@Composable
fun ProvincialListenButton(label: String = "Listen", onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(50),
        modifier = Modifier.height(48.dp)
    ) {
        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = label, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun rememberVoiceInputLauncher(
    language: ProvincialLang,
    onResult: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) onResult(spoken)
    }
    fun launchIntent() {
        val localeTag = when (language) {
            ProvincialLang.SD -> "sd-PK"
            ProvincialLang.UR -> "ur-PK"
            ProvincialLang.EN -> "en-US"
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your question...")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Voice recognition unavailable on this device.", Toast.LENGTH_SHORT).show()
        }
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchIntent()
        else Toast.makeText(context, "Microphone permission is needed for voice input.", Toast.LENGTH_SHORT).show()
    }
    return {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) launchIntent() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
}
