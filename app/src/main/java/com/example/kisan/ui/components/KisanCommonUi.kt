package com.example.kisan.ui.components

import android.speech.tts.TextToSpeech
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.kisan.data.KisanDistrict
import com.example.kisan.data.KisanDistricts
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
fun KisanRtlText(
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

/**
 * Reusable accessible "Listen" TTS speaker button supporting Sindhi with automatic Urdu/system fallback.
 */
@Composable
fun rememberKisanSpeaker(): (String, Boolean) -> Unit {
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
        { text: String, preferSindhi: Boolean ->
            if (!ready) {
                Toast.makeText(context, "Voice engine starting — try again in a second.", Toast.LENGTH_SHORT).show()
            } else {
                val loc = if (preferSindhi) Locale.forLanguageTag("sd-PK") else Locale.forLanguageTag("ur-PK")
                var res = tts.setLanguage(loc)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    res = tts.setLanguage(Locale.forLanguageTag("ur-PK"))
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts.setLanguage(Locale.US)
                    }
                }
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kisan_tts_${System.currentTimeMillis()}")
            }
        }
    }
}

@Composable
fun KisanListenButton(
    label: String = "Listen",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(50),
        modifier = modifier.height(48.dp).testTag("kisan_listen_btn")
    ) {
        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = label, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, color = EmeraldPrimary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun KisanSourceBadge(isOfficialVerified: Boolean, label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isOfficialVerified) EmeraldLightContainer else Color(0xFFFFF8E1),
        border = BorderStroke(1.dp, if (isOfficialVerified) EmeraldPrimary.copy(alpha = 0.4f) else GoldAccent)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isOfficialVerified) Icons.Rounded.Verified else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = if (isOfficialVerified) EmeraldPrimary else Color(0xFF9A7712),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isOfficialVerified) EmeraldDark else Color(0xFF5D4300),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun KisanSkeletonCard(label: String) {
    val transition = rememberInfiniteTransition(label = "kisan_skel")
    val alpha by transition.animateFloat(0.35f, 0.9f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "a")
    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            listOf(1f, 0.85f, 0.65f).forEach { w ->
                Box(modifier = Modifier.fillMaxWidth(w).height(12.dp).alpha(alpha).clip(RoundedCornerShape(6.dp)).background(EmeraldLightContainer))
            }
        }
    }
}

@Composable
fun KisanRetryBanner(message: String, onRetry: () -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = AjrakRedSoft, border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = AjrakRed)
            Text(message, style = MaterialTheme.typography.bodySmall, color = Color(0xFF5A1D17), modifier = Modifier.weight(1f))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = AjrakRed),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Retry", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retry")
            }
        }
    }
}

@Composable
fun KisanDistrictDropdown(
    selected: KisanDistrict,
    isSindhi: Boolean,
    onSelect: (KisanDistrict) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, GoldAccent),
            onClick = { expanded = true },
            modifier = Modifier.height(48.dp).testTag("kisan_district_selector")
        ) {
            Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = "District", tint = GoldAccent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isSindhi) selected.nameSd else selected.nameEn,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            KisanDistricts.all.forEach { d ->
                DropdownMenuItem(
                    text = { Text("${d.nameEn} • ${d.nameSd}") },
                    onClick = {
                        expanded = false
                        onSelect(d)
                    }
                )
            }
        }
    }
}
