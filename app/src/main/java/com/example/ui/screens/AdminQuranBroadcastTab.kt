package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.QuranCatalog
import com.example.quran.PktTimeWindowHelper
import com.example.quran.QuranBroadcastState
import com.example.quran.QuranTranslationLang
import com.example.ui.components.EnglishText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminQuranBroadcastTab(
    broadcastState: QuranBroadcastState,
    signedInEmail: String?,
    onSaveBroadcastState: (QuranBroadcastState) -> Unit,
    onPreviewLiveStream: () -> Unit,
    onToast: (String) -> Unit
) {
    var isActive by remember(broadcastState.isActive) { mutableStateOf(broadcastState.isActive) }
    var startTime by remember(broadcastState.startTime) { mutableStateOf(broadcastState.startTime) }
    var endTime by remember(broadcastState.endTime) { mutableStateOf(broadcastState.endTime) }
    var surahText by remember(broadcastState.currentSurah) { mutableStateOf(broadcastState.currentSurah.toString()) }
    var ayahText by remember(broadcastState.currentAyah) { mutableStateOf(broadcastState.currentAyah.toString()) }
    var selectedLang by remember(broadcastState.translationLang) {
        mutableStateOf(QuranTranslationLang.fromCode(broadcastState.translationLang))
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val parsedSurah = surahText.toIntOrNull()?.coerceIn(1, 114) ?: broadcastState.currentSurah
    val surahMeta = remember(parsedSurah) {
        QuranCatalog.allSurahs.firstOrNull { it.number == parsedSurah } ?: QuranCatalog.allSurahs.first()
    }
    val isLiveNow = remember(broadcastState, nowMs) {
        PktTimeWindowHelper.isInBroadcastWindow(broadcastState, nowMs)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_quran_broadcast_tab"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live Status Summary Banner
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmeraldDark,
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Radio,
                            contentDescription = "Live Quran Broadcast Status",
                            tint = if (isLiveNow) Color(0xFFFF6B6B) else GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        EnglishText(
                            text = "Daily Live Quran Broadcast",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isLiveNow) AjrakRed else GoldAccent.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = if (isLiveNow) "ON AIR" else if (broadcastState.isActive) "SCHEDULED" else "PAUSED",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "PKT Now: ${PktTimeWindowHelper.formatPktClock(nowMs)} • Window: ${PktTimeWindowHelper.windowLabel12h(broadcastState)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                val savedSurah = QuranCatalog.allSurahs.firstOrNull { it.number == broadcastState.currentSurah }
                    ?: QuranCatalog.allSurahs.first()
                Text(
                    text = "Global Bookmark: Surah ${savedSurah.number} (${savedSurah.englishName}) • Ayah ${broadcastState.currentAyah} • ${broadcastState.translation.labelEn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldBright
                )
            }
        }

        // Edit Form Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Broadcast Active",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Automatically opens during the daily PKT window",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldPrimary
                        ),
                        modifier = Modifier.testTag("admin_quran_active_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start (HH:mm PKT)") },
                        placeholder = { Text("05:00") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_quran_start_time_input")
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End (HH:mm PKT)") },
                        placeholder = { Text("07:00") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_quran_end_time_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = surahText,
                        onValueChange = { surahText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Surah (1–114)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_quran_surah_input")
                    )
                    OutlinedTextField(
                        value = ayahText,
                        onValueChange = { ayahText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Ayah (1–${surahMeta.ayahCount})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_quran_ayah_input")
                    )
                }

                Text(
                    text = "Selected: ${surahMeta.number}. ${surahMeta.englishName} (${surahMeta.arabicName}) — ${surahMeta.ayahCount} Ayahs",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Default Live Translation",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuranTranslationLang.entries.forEach { langOpt ->
                        FilterChip(
                            selected = selectedLang == langOpt,
                            onClick = { selectedLang = langOpt },
                            label = {
                                Text("${langOpt.labelEn} (${langOpt.labelNative})")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("admin_quran_lang_${langOpt.code}")
                        )
                    }
                }

                Button(
                    onClick = {
                        if (!PktTimeWindowHelper.isValidHhMm(startTime) || !PktTimeWindowHelper.isValidHhMm(endTime)) {
                            onToast("Enter valid 24-hour PKT times like 05:00 and 07:00.")
                            return@Button
                        }
                        val nextSurah = (surahText.toIntOrNull() ?: 1).coerceIn(1, 114)
                        val maxAyah = QuranCatalog.allSurahs.firstOrNull { it.number == nextSurah }?.ayahCount ?: 7
                        val nextAyah = (ayahText.toIntOrNull() ?: 1).coerceIn(1, maxAyah)
                        val updated = QuranBroadcastState(
                            currentSurah = nextSurah,
                            currentAyah = nextAyah,
                            lastTimestamp = System.currentTimeMillis(),
                            isActive = isActive,
                            startTime = startTime.trim(),
                            endTime = endTime.trim(),
                            translationLang = selectedLang.code,
                            updatedBy = signedInEmail.orEmpty()
                        ).normalized()
                        onSaveBroadcastState(updated)
                        onToast("Live Quran broadcast saved (${updated.startTime}–${updated.endTime} PKT).")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_quran_save_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Broadcast Settings", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            surahText = "1"
                            ayahText = "1"
                            val reset = broadcastState.copy(
                                currentSurah = 1,
                                currentAyah = 1,
                                lastTimestamp = System.currentTimeMillis(),
                                updatedBy = signedInEmail.orEmpty()
                            ).normalized()
                            onSaveBroadcastState(reset)
                            onToast("Broadcast reset to Surah 1 • Ayah 1.")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_quran_reset_button")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset 1:1", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onPreviewLiveStream,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_quran_preview_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Preview Live", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
