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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import android.content.Intent
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.VisualTransformation
import com.example.data.AdminAppUpdateInfo
import com.example.data.AdminConfigStorage
import com.example.data.AdminSyncUrls
import com.example.data.CropDiseaseDoc
import com.example.data.CropGuideDoc
import com.example.data.DailyWordDoc
import com.example.data.GrammarChapterDoc
import com.example.data.GrammarTopicDoc
import com.example.data.HeritageItemDoc
import com.example.data.HeritageSection
import com.example.data.MockScheduleDoc
import com.example.data.NoticeDoc
import com.example.data.OpportunityCatalog
import com.example.data.OpportunityDoc
import com.example.data.ScheduledMockItem
import com.example.data.ScheduledMockStorage
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun AdminGrammarTab(
    chapters: List<GrammarChapterDoc>,
    topics: List<GrammarTopicDoc>,
    onSaveChapter: (String?, GrammarChapterDoc) -> Unit,
    onDeleteChapter: (String) -> Unit,
    onSaveTopic: (String?, GrammarTopicDoc) -> Unit,
    onDeleteTopic: (String) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0=Chapter, 1=Topic
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("Chapters (${chapters.size})") }, modifier = Modifier.weight(1f))
        FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Topics (${topics.size})") }, modifier = Modifier.weight(1f))
    }

    if (mode == 0) {
        var chNum by remember { mutableStateOf("5") }
        var titleEn by remember { mutableStateOf("") }
        var titleSd by remember { mutableStateOf("") }
        var subEn by remember { mutableStateOf("") }
        var subSd by remember { mutableStateOf("") }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EnglishText("Add New Grammar Chapter", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                OutlinedTextField(value = chNum, onValueChange = { chNum = it.filter(Char::isDigit) }, label = { Text("Chapter #") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleSd, onValueChange = { titleSd = it }, label = { Text("عنوان (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subEn, onValueChange = { subEn = it }, label = { Text("Subtitle (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subSd, onValueChange = { subSd = it }, label = { Text("تفصيل (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (titleEn.isBlank() && titleSd.isBlank()) return@Button
                        onSaveChapter(
                            null,
                            GrammarChapterDoc(
                                number = chNum.toLongOrNull() ?: 5L,
                                titleEn = titleEn.trim().ifBlank { titleSd.trim() },
                                titleSd = titleSd.trim().ifBlank { titleEn.trim() },
                                subtitleEn = subEn.trim(),
                                subtitleSd = subSd.trim()
                            )
                        )
                        titleEn = ""; titleSd = ""; subEn = ""; subSd = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Publish Chapter Live", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        chapters.forEach { ch ->
            Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        EnglishText("Ch ${ch.number}: ${ch.titleEn}", fontWeight = FontWeight.Bold)
                        SindhiText(ch.titleSd, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteChapter(ch.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = WrongRed) }
                }
            }
        }
    } else {
        var chNum by remember { mutableStateOf("1") }
        var titleEn by remember { mutableStateOf("") }
        var titleSd by remember { mutableStateOf("") }
        var defEn by remember { mutableStateOf("") }
        var defSd by remember { mutableStateOf("") }
        var examplesRaw by remember { mutableStateOf("") }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EnglishText("Add Live Grammar Topic", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                OutlinedTextField(value = chNum, onValueChange = { chNum = it.filter(Char::isDigit) }, label = { Text("Chapter #") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Topic Title (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleSd, onValueChange = { titleSd = it }, label = { Text("موضوع (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = defEn, onValueChange = { defEn = it }, label = { Text("Definition (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = defSd, onValueChange = { defSd = it }, label = { Text("تعريف (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = examplesRaw, onValueChange = { examplesRaw = it }, label = { Text("Examples (one per line)") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (titleEn.isBlank() && titleSd.isBlank()) return@Button
                        onSaveTopic(
                            null,
                            GrammarTopicDoc(
                                chapterNumber = chNum.toLongOrNull() ?: 1L,
                                orderIndex = (topics.size + 1).toLong(),
                                titleEn = titleEn.trim().ifBlank { titleSd.trim() },
                                titleSd = titleSd.trim().ifBlank { titleEn.trim() },
                                definitionEn = defEn.trim(),
                                definitionSd = defSd.trim(),
                                examples = examplesRaw.lines().map { it.trim() }.filter { it.isNotBlank() }
                            )
                        )
                        titleEn = ""; titleSd = ""; defEn = ""; defSd = ""; examplesRaw = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Publish Topic Live", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        topics.forEach { t ->
            Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        EnglishText("Ch ${t.chapterNumber} • ${t.titleEn}", fontWeight = FontWeight.Bold)
                        SindhiText(t.titleSd, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteTopic(t.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = WrongRed) }
                }
            }
        }
    }
}

@Composable
internal fun AdminCropsTab(
    crops: List<CropGuideDoc>,
    diseases: List<CropDiseaseDoc>,
    onSaveCrop: (String?, CropGuideDoc) -> Unit,
    onDeleteCrop: (String) -> Unit,
    onSaveDisease: (String?, CropDiseaseDoc) -> Unit,
    onDeleteDisease: (String) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0=Crop Guide, 1=Disease Guide
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("Crops (${crops.size})") }, modifier = Modifier.weight(1f))
        FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Diseases (${diseases.size})") }, modifier = Modifier.weight(1f))
    }

    if (mode == 0) {
        var nameEn by remember { mutableStateOf("") }
        var nameSd by remember { mutableStateOf("") }
        var seasonEn by remember { mutableStateOf("") }
        var seasonSd by remember { mutableStateOf("") }
        var imgUrl by remember { mutableStateOf("") }
        var soilSd by remember { mutableStateOf("") }
        var waterSd by remember { mutableStateOf("") }
        var summarySd by remember { mutableStateOf("") }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EnglishText("Add Live Crop Guide", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Crop Name (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nameSd, onValueChange = { nameSd = it }, label = { Text("فصل جو نالو (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = seasonEn, onValueChange = { seasonEn = it }, label = { Text("Season (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = seasonSd, onValueChange = { seasonSd = it }, label = { Text("موسم (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = imgUrl, onValueChange = { imgUrl = it }, label = { Text("Photo HTTPS URL") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = soilSd, onValueChange = { soilSd = it }, label = { Text("مٽي (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = waterSd, onValueChange = { waterSd = it }, label = { Text("پاڻي (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summarySd, onValueChange = { summarySd = it }, label = { Text("مختصر معلومات (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (nameEn.isBlank() && nameSd.isBlank()) return@Button
                        onSaveCrop(
                            null,
                            CropGuideDoc(
                                nameEn = nameEn.trim().ifBlank { nameSd.trim() },
                                nameSd = nameSd.trim().ifBlank { nameEn.trim() },
                                seasonEn = seasonEn.trim(),
                                seasonSd = seasonSd.trim(),
                                imageUrl = imgUrl.trim(),
                                soilSd = soilSd.trim(),
                                waterSd = waterSd.trim(),
                                summarySd = summarySd.trim()
                            )
                        )
                        nameEn = ""; nameSd = ""; seasonEn = ""; seasonSd = ""; imgUrl = ""; soilSd = ""; waterSd = ""; summarySd = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Publish Crop Guide", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        crops.forEach { c ->
            Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        EnglishText(c.nameEn, fontWeight = FontWeight.Bold)
                        SindhiText(c.nameSd, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteCrop(c.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = WrongRed) }
                }
            }
        }
    } else {
        var cropId by remember { mutableStateOf("wheat") }
        var dNameEn by remember { mutableStateOf("") }
        var dNameSd by remember { mutableStateOf("") }
        var sympSd by remember { mutableStateOf("") }
        var causeSd by remember { mutableStateOf("") }
        var treatSd by remember { mutableStateOf("") }
        var organicSd by remember { mutableStateOf("") }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EnglishText("Add Crop Disease Guide", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                OutlinedTextField(value = cropId, onValueChange = { cropId = it }, label = { Text("Crop ID (e.g. wheat, okra, cotton)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dNameEn, onValueChange = { dNameEn = it }, label = { Text("Disease Name (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dNameSd, onValueChange = { dNameSd = it }, label = { Text("بيماري جو نالو (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sympSd, onValueChange = { sympSd = it }, label = { Text("نشانيون (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = causeSd, onValueChange = { causeSd = it }, label = { Text("سبب (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = treatSd, onValueChange = { treatSd = it }, label = { Text("دوا / علاج (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = organicSd, onValueChange = { organicSd = it }, label = { Text("بنا دوا بچاءُ (سنڌي)") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (dNameEn.isBlank() && dNameSd.isBlank()) return@Button
                        onSaveDisease(
                            null,
                            CropDiseaseDoc(
                                cropId = cropId.trim().lowercase().ifBlank { "wheat" },
                                nameEn = dNameEn.trim().ifBlank { dNameSd.trim() },
                                nameSd = dNameSd.trim().ifBlank { dNameEn.trim() },
                                symptomsSd = sympSd.trim(),
                                causeSd = causeSd.trim(),
                                treatmentSd = treatSd.trim(),
                                organicPreventionSd = organicSd.trim()
                            )
                        )
                        dNameEn = ""; dNameSd = ""; sympSd = ""; causeSd = ""; treatSd = ""; organicSd = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Publish Disease Guide", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
        diseases.forEach { d ->
            Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        EnglishText("${d.cropId} • ${d.nameEn}", fontWeight = FontWeight.Bold)
                        SindhiText(d.nameSd, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteDisease(d.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = WrongRed) }
                }
            }
        }
    }
}

@Composable
internal fun AdminMockAndWordTab(
    mockSchedule: MockScheduleDoc,
    dailyWord: DailyWordDoc?,
    onSaveMockSchedule: (MockScheduleDoc) -> Unit,
    onSaveDailyWord: (DailyWordDoc) -> Unit,
    scheduledMocks: List<ScheduledMockItem> = emptyList(),
    onSaveScheduledMock: (ScheduledMockItem) -> Unit = {},
    onDeleteScheduledMock: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }
    var enabled by remember(mockSchedule.enabled) { mutableStateOf(mockSchedule.enabled) }
    var titleEn by remember(mockSchedule.titleEn) { mutableStateOf(mockSchedule.titleEn) }
    var titleSd by remember(mockSchedule.titleSd) { mutableStateOf(mockSchedule.titleSd) }
    var dateTimeStr by remember(mockSchedule.scheduledStartEpochMs) {
        mutableStateOf(
            if (mockSchedule.scheduledStartEpochMs > 0L) sdf.format(Date(mockSchedule.scheduledStartEpochMs))
            else sdf.format(Date(System.currentTimeMillis() + 3_600_000L))
        )
    }
    var totalQ by remember(mockSchedule.totalQuestions) { mutableStateOf(mockSchedule.totalQuestions.toString()) }
    var perQSec by remember(mockSchedule.durationPerQuestionSec) { mutableStateOf(mockSchedule.durationPerQuestionSec.toString()) }

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText("Scheduled Mock Test (Auto-Start)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                EnglishText("Enable Scheduled Lock/Unlock Gate", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }
            OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Mock Title (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleSd, onValueChange = { titleSd = it }, label = { Text("موڪ ٽيسٽ عنوان (سنڌي)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = dateTimeStr,
                onValueChange = { dateTimeStr = it },
                label = { Text("Start Date & Time (yyyy-MM-dd HH:mm)") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { dateTimeStr = sdf.format(Date(System.currentTimeMillis() + 5 * 60_000L)) },
                    modifier = Modifier.weight(1f).height(44.dp)
                ) { Text("+5 min", maxLines = 1) }
                OutlinedButton(
                    onClick = { dateTimeStr = sdf.format(Date(System.currentTimeMillis() + 3_600_000L)) },
                    modifier = Modifier.weight(1f).height(44.dp)
                ) { Text("+1 hr", maxLines = 1) }
                OutlinedButton(
                    onClick = { dateTimeStr = sdf.format(Date(System.currentTimeMillis() - 60_000L)) },
                    modifier = Modifier.weight(1f).height(44.dp)
                ) { Text("Unlock Now", maxLines = 1) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = totalQ,
                    onValueChange = { totalQ = it.filter(Char::isDigit) },
                    label = { Text("MCQs (default 100)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = perQSec,
                    onValueChange = { perQSec = it.filter(Char::isDigit) },
                    label = { Text("Sec/Q (default 30)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    val epoch = runCatching { sdf.parse(dateTimeStr.trim())?.time }.getOrNull()
                        ?: (System.currentTimeMillis() + 3_600_000L)
                    onSaveMockSchedule(
                        MockScheduleDoc(
                            enabled = enabled,
                            titleEn = titleEn.trim().ifBlank { "Smart Sindh Scheduled Mock Test" },
                            titleSd = titleSd.trim().ifBlank { "سمارٽ سنڌ شيڊول ٿيل ماڪ ٽيسٽ" },
                            scheduledStartEpochMs = epoch,
                            totalQuestions = (totalQ.toLongOrNull() ?: 100L).coerceIn(10L, 150L),
                            durationPerQuestionSec = (perQSec.toLongOrNull() ?: 30L).coerceIn(10L, 90L)
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, tint = GoldBright)
                Spacer(Modifier.width(6.dp))
                Text("Save Mock Schedule Live", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }

    HorizontalDivider()

    // Schedule Mock Test (Multiple entries + WhatsApp/Social Share)
    var smTitle by remember { mutableStateOf("") }
    var smDateTime by remember { mutableStateOf(sdf.format(Date(System.currentTimeMillis() + 2 * 3_600_000L))) }
    var smSubject by remember { mutableStateOf("PST / JEST (All Subjects)") }
    var smCount by remember { mutableStateOf("50") }
    var smDurationMin by remember { mutableStateOf("30") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText(
                "Schedule Mock Test & Share",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
            EnglishText(
                "Saved to Firestore (scheduled_mocks) with offline cache. Shows inside Study & Tests.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = smTitle,
                onValueChange = { smTitle = it },
                label = { Text("Test Title (e.g. Sunday Mega PST Mock)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = smDateTime,
                onValueChange = { smDateTime = it },
                label = { Text("Date & Time (yyyy-MM-dd HH:mm)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = smSubject,
                onValueChange = { smSubject = it },
                label = { Text("Subject / Category") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = smCount,
                    onValueChange = { smCount = it.filter(Char::isDigit) },
                    label = { Text("Questions") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = smDurationMin,
                    onValueChange = { smDurationMin = it.filter(Char::isDigit) },
                    label = { Text("Duration (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    val cleanTitle = smTitle.trim()
                    if (cleanTitle.isBlank()) return@Button
                    val epoch = runCatching { sdf.parse(smDateTime.trim())?.time }.getOrNull()
                        ?: (System.currentTimeMillis() + 3_600_000L)
                    onSaveScheduledMock(
                        ScheduledMockItem(
                            title = cleanTitle,
                            dateTimeLabel = smDateTime.trim(),
                            startEpochMs = epoch,
                            subjectCategory = smSubject.trim().ifBlank { "All Subjects" },
                            questionCount = (smCount.toIntOrNull() ?: 50).coerceIn(5, 200),
                            durationMinutes = (smDurationMin.toIntOrNull() ?: 30).coerceIn(5, 180),
                            active = true
                        )
                    )
                    smTitle = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, tint = GoldBright)
                Spacer(Modifier.width(6.dp))
                Text("Save Scheduled Mock", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }

    scheduledMocks.forEach { item ->
        Card(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    EnglishText(item.title, fontWeight = FontWeight.Bold)
                    EnglishText(
                        "${item.subjectCategory} • ${item.dateTimeLabel} • ${item.questionCount} Qs / ${item.durationMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    try {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, item.title)
                            putExtra(Intent.EXTRA_TEXT, ScheduledMockStorage.buildShareText(item))
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Scheduled Mock Test"))
                    } catch (_: Exception) { }
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share Test", tint = EmeraldPrimary)
                }
                IconButton(onClick = { onDeleteScheduledMock(item.id) }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = WrongRed)
                }
            }
        }
    }

    HorizontalDivider()

    var word by remember(dailyWord?.word) { mutableStateOf(dailyWord?.word.orEmpty()) }
    var pron by remember(dailyWord?.pronunciation) { mutableStateOf(dailyWord?.pronunciation.orEmpty()) }
    var mEn by remember(dailyWord?.meaningEn) { mutableStateOf(dailyWord?.meaningEn.orEmpty()) }
    var mSd by remember(dailyWord?.meaningSd) { mutableStateOf(dailyWord?.meaningSd.orEmpty()) }
    var exEn by remember(dailyWord?.exampleEn) { mutableStateOf(dailyWord?.exampleEn.orEmpty()) }
    var exSd by remember(dailyWord?.exampleSd) { mutableStateOf(dailyWord?.exampleSd.orEmpty()) }

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText("Daily Word of the Day Override", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
            OutlinedTextField(value = word, onValueChange = { word = it }, label = { Text("Word") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = pron, onValueChange = { pron = it }, label = { Text("Pronunciation") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = mEn, onValueChange = { mEn = it }, label = { Text("Meaning (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = mSd, onValueChange = { mSd = it }, label = { Text("معنيٰ (سنڌي)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = exEn, onValueChange = { exEn = it }, label = { Text("Example (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = exSd, onValueChange = { exSd = it }, label = { Text("مثال (سنڌي)") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (word.isBlank()) return@Button
                    onSaveDailyWord(
                        DailyWordDoc(
                            word = word.trim(),
                            pronunciation = pron.trim(),
                            meaningEn = mEn.trim().ifBlank { mSd.trim() },
                            meaningSd = mSd.trim().ifBlank { mEn.trim() },
                            exampleEn = exEn.trim(),
                            exampleSd = exSd.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Update Daily Word Live", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
internal fun AdminNoticesAndKeyTab(
    notices: List<NoticeDoc>,
    geminiApiKey: String,
    onSaveNotice: (String?, NoticeDoc) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onSaveGeminiApiKey: (String) -> Unit
) {
    var titleEn by remember { mutableStateOf("") }
    var titleSd by remember { mutableStateOf("") }
    var badge by remember { mutableStateOf("UPDATE") }
    var active by remember { mutableStateOf(true) }

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText("Publish Live Home Notice", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
            OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleSd, onValueChange = { titleSd = it }, label = { Text("عنوان (سنڌي)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge (UPDATE / ALERT / EXAM)") }, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                EnglishText("Active on Home Screen", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = active, onCheckedChange = { active = it })
            }
            Button(
                onClick = {
                    if (titleEn.isBlank() && titleSd.isBlank()) return@Button
                    onSaveNotice(
                        null,
                        NoticeDoc(
                            titleEn = titleEn.trim().ifBlank { titleSd.trim() },
                            titleSd = titleSd.trim().ifBlank { titleEn.trim() },
                            badgeText = badge.trim().ifBlank { "INFO" },
                            active = active
                        )
                    )
                    titleEn = ""; titleSd = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Publish Notice Live", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }

    notices.forEach { n ->
        Card(shape = RoundedCornerShape(12.dp), border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    EnglishText("${n.badgeText}: ${n.titleEn}", fontWeight = FontWeight.Bold)
                    SindhiText(n.titleSd, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { onDeleteNotice(n.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = WrongRed) }
            }
        }
    }

    HorizontalDivider()

    val adminCtx = LocalContext.current
    var keyDraft by remember(geminiApiKey) { mutableStateOf(geminiApiKey) }
    var showKey by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText("AI Tutor / Gemini API Key (Admin Only)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
            EnglishText(
                "Hidden from regular users. Stored privately on this device to power AI Tutor and Crop Scanner.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = keyDraft,
                onValueChange = { keyDraft = it },
                label = { Text("Gemini API Key") },
                placeholder = { Text("AIza...") },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showKey) "Hide API key" else "Show API key",
                            tint = EmeraldPrimary
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { keyDraft = ""; onSaveGeminiApiKey("") }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Clear") }
                Button(
                    onClick = { onSaveGeminiApiKey(keyDraft.trim()) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Save Key", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }

    HorizontalDivider()

    // GitHub Raw JSON URLs Sync Config (Admin Only)
    val initialUrls = remember { AdminConfigStorage.loadUrls(adminCtx) }
    var mcqsUrl by remember { mutableStateOf(initialUrls.mcqsRawUrl) }
    var notesUrl by remember { mutableStateOf(initialUrls.notesRawUrl) }
    var pastPapersUrl by remember { mutableStateOf(initialUrls.pastPapersRawUrl) }
    var dailyWordsUrl by remember { mutableStateOf(initialUrls.dailyWordsRawUrl) }
    var urlsSavedMsg by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText("GitHub Raw JSON URLs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
            OutlinedTextField(value = mcqsUrl, onValueChange = { mcqsUrl = it }, label = { Text("MCQs Raw URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = notesUrl, onValueChange = { notesUrl = it }, label = { Text("Notes Raw URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = pastPapersUrl, onValueChange = { pastPapersUrl = it }, label = { Text("Past Papers Raw URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = dailyWordsUrl, onValueChange = { dailyWordsUrl = it }, label = { Text("Daily Words Raw URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    AdminConfigStorage.saveUrls(
                        adminCtx,
                        AdminSyncUrls(
                            mcqsRawUrl = mcqsUrl,
                            notesRawUrl = notesUrl,
                            pastPapersRawUrl = pastPapersUrl,
                            dailyWordsRawUrl = dailyWordsUrl
                        )
                    )
                    urlsSavedMsg = "GitHub Raw URLs saved ✓"
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Save GitHub URLs", color = Color.White, fontWeight = FontWeight.Bold) }
            if (!urlsSavedMsg.isNullOrBlank()) {
                EnglishText(urlsSavedMsg.orEmpty(), style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }

    HorizontalDivider()

    // App Update Config (Admin Only)
    val initialUpdate = remember { AdminConfigStorage.loadUpdateInfo(adminCtx) }
    var latestVer by remember { mutableStateOf(initialUpdate.latestVersionName) }
    var updateUrl by remember { mutableStateOf(initialUpdate.updateUrl) }
    var releaseNotes by remember { mutableStateOf(initialUpdate.releaseNotes) }
    var updateSavedMsg by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText("App Update Settings (Admin Only)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
            OutlinedTextField(value = latestVer, onValueChange = { latestVer = it }, label = { Text("Latest Version Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = updateUrl, onValueChange = { updateUrl = it }, label = { Text("APK / Download URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = releaseNotes, onValueChange = { releaseNotes = it }, label = { Text("Release Notes") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    AdminConfigStorage.saveUpdateInfo(
                        adminCtx,
                        AdminAppUpdateInfo(
                            latestVersionName = latestVer,
                            updateUrl = updateUrl,
                            releaseNotes = releaseNotes
                        )
                    )
                    updateSavedMsg = "App update settings saved ✓"
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Save Update Info", color = Color.White, fontWeight = FontWeight.Bold) }
            if (!updateSavedMsg.isNullOrBlank()) {
                EnglishText(updateSavedMsg.orEmpty(), style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AdminOpportunitiesTab(
    opportunities: List<OpportunityDoc>,
    onSaveOpportunity: (String?, OpportunityDoc) -> Unit,
    onDeleteOpportunity: (String) -> Unit
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var type by remember { mutableStateOf("JOB") }
    var category by remember { mutableStateOf("BPS / Govt") }
    var titleEn by remember { mutableStateOf("") }
    var titleSd by remember { mutableStateOf("") }
    var orgEn by remember { mutableStateOf("") }
    var orgSd by remember { mutableStateOf("") }
    var locEn by remember { mutableStateOf("") }
    var locSd by remember { mutableStateOf("") }
    var lastDate by remember { mutableStateOf("") }
    var applyUrl by remember { mutableStateOf("") }
    var detailsEn by remember { mutableStateOf("") }
    var detailsSd by remember { mutableStateOf("") }
    var featured by remember { mutableStateOf(true) }
    var active by remember { mutableStateOf(true) }

    val availableCategories = when (type) {
        "SCHOLARSHIP" -> OpportunityCatalog.scholarshipCategories.filter { it != "All" }
        "INTERNSHIP" -> OpportunityCatalog.internshipCategories.filter { it != "All" }
        else -> OpportunityCatalog.jobCategories.filter { it != "All" }
    }

    fun resetForm() {
        editingId = null
        titleEn = ""; titleSd = ""
        orgEn = ""; orgSd = ""
        locEn = ""; locSd = ""
        lastDate = ""; applyUrl = ""
        detailsEn = ""; detailsSd = ""
        featured = true; active = true
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText(
                text = if (editingId == null) "Publish Live Job / Scholarship / Internship" else "Edit Opportunity",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
            EnglishText(
                text = "Featured & active entries automatically scroll in the Home Screen Live Ticker Bar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("JOB", "SCHOLARSHIP", "INTERNSHIP").forEach { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = {
                            type = t
                            category = when (t) {
                                "SCHOLARSHIP" -> "HEC"
                                "INTERNSHIP" -> "Tech / IT"
                                else -> "BPS / Govt"
                            }
                        },
                        label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                availableCategories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat, maxLines = 1) }
                    )
                }
            }

            OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleSd, onValueChange = { titleSd = it }, label = { Text("عنوان (سنڌي)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = orgEn, onValueChange = { orgEn = it }, label = { Text("Department / Organization (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = orgSd, onValueChange = { orgSd = it }, label = { Text("ادارو / کاتو (سنڌي)") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = locEn, onValueChange = { locEn = it }, label = { Text("City / Location (EN)") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = lastDate, onValueChange = { lastDate = it }, label = { Text("Last Date") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(value = locSd, onValueChange = { locSd = it }, label = { Text("شهر / علائقو (سنڌي)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = applyUrl, onValueChange = { applyUrl = it }, label = { Text("Official Apply HTTPS URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = detailsEn, onValueChange = { detailsEn = it }, label = { Text("Details (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = detailsSd, onValueChange = { detailsSd = it }, label = { Text("تفصيل (سنڌي)") }, modifier = Modifier.fillMaxWidth())

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                EnglishText("Show in Home Live Ticker Bar", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = featured, onCheckedChange = { featured = it })
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                EnglishText("Active / Visible to Users", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = active, onCheckedChange = { active = it })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (titleEn.isBlank() && titleSd.isBlank()) return@Button
                        val doc = OpportunityDoc(
                            type = type,
                            category = category,
                            titleEn = titleEn.trim().ifBlank { titleSd.trim() },
                            titleSd = titleSd.trim().ifBlank { titleEn.trim() },
                            organizationEn = orgEn.trim().ifBlank { orgSd.trim() }.ifBlank { "Official Portal" },
                            organizationSd = orgSd.trim().ifBlank { orgEn.trim() }.ifBlank { "سرڪاري پورٽل" },
                            locationEn = locEn.trim().ifBlank { "Sindh" },
                            locationSd = locSd.trim().ifBlank { "سنڌ" },
                            lastDate = lastDate.trim().ifBlank { "Verify on portal" },
                            applyUrl = applyUrl.trim(),
                            detailsEn = detailsEn.trim(),
                            detailsSd = detailsSd.trim(),
                            featured = featured,
                            active = active
                        )
                        onSaveOpportunity(editingId, doc)
                        resetForm()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, tint = GoldBright)
                    Spacer(Modifier.width(6.dp))
                    Text(if (editingId == null) "Publish Live" else "Update Entry", color = Color.White, fontWeight = FontWeight.Bold)
                }
                if (editingId != null) {
                    OutlinedButton(onClick = { resetForm() }, modifier = Modifier.height(48.dp)) {
                        Text("Cancel")
                    }
                }
            }
        }
    }

    HorizontalDivider()
    EnglishText(
        text = "Published Live Opportunities (${opportunities.size})",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
    )

    opportunities.forEach { opp ->
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                width = if (opp.featured) 1.2.dp else 0.8.dp,
                color = if (opp.featured) GoldAccent.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    EnglishText(
                        text = "${opp.type} • ${opp.category}${if (opp.featured) " • TICKER" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (opp.featured) GoldDeep else EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (opp.titleEn.isNotBlank()) {
                        EnglishText(opp.titleEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    if (opp.titleSd.isNotBlank()) {
                        SindhiText(opp.titleSd, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                    EnglishText(
                        text = "${opp.organizationEn} • Due: ${opp.lastDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(onClick = {
                    editingId = opp.id
                    type = opp.type.uppercase().takeIf { it in setOf("JOB", "SCHOLARSHIP", "INTERNSHIP") } ?: "JOB"
                    category = opp.category
                    titleEn = opp.titleEn; titleSd = opp.titleSd
                    orgEn = opp.organizationEn; orgSd = opp.organizationSd
                    locEn = opp.locationEn; locSd = opp.locationSd
                    lastDate = opp.lastDate; applyUrl = opp.applyUrl
                    detailsEn = opp.detailsEn; detailsSd = opp.detailsSd
                    featured = opp.featured; active = opp.active
                }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Opportunity", tint = EmeraldPrimary)
                }
                IconButton(onClick = { onDeleteOpportunity(opp.id) }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete Opportunity", tint = WrongRed)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminHeritageTab(
    items: List<HeritageItemDoc>,
    onSaveHeritageItem: (String?, HeritageItemDoc) -> Unit,
    onDeleteHeritageItem: (String) -> Unit
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var section by remember { mutableStateOf(HeritageSection.ARTISAN) }
    var titleEn by remember { mutableStateOf("") }
    var titleSd by remember { mutableStateOf("") }
    var subtitleEn by remember { mutableStateOf("") }
    var subtitleSd by remember { mutableStateOf("") }
    var poetrySd by remember { mutableStateOf("") }
    var meaningEn by remember { mutableStateOf("") }
    var meaningSd by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var orderText by remember { mutableStateOf("1") }
    var active by remember { mutableStateOf(true) }

    fun resetForm() {
        editingId = null
        section = HeritageSection.ARTISAN
        titleEn = ""
        titleSd = ""
        subtitleEn = ""
        subtitleSd = ""
        poetrySd = ""
        meaningEn = ""
        meaningSd = ""
        imageUrl = ""
        orderText = "1"
        active = true
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            EnglishText(
                text = if (editingId == null) "Add Heritage Photo / Quote" else "Edit Heritage Item",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    HeritageSection.RISALO to "Shah Jo Risalo",
                    HeritageSection.ARTISAN to "Rilli & Artisans",
                    HeritageSection.TRADITION to "Old Traditions"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = section == key,
                        onClick = { section = key },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleSd, onValueChange = { titleSd = it }, label = { Text("Title (Sindhi / عنوان)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = subtitleEn, onValueChange = { subtitleEn = it }, label = { Text("Short Caption / Sur (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = subtitleSd, onValueChange = { subtitleSd = it }, label = { Text("Short Caption / Sur (SD)") }, modifier = Modifier.fillMaxWidth())

            if (section == HeritageSection.RISALO) {
                OutlinedTextField(
                    value = poetrySd,
                    onValueChange = { poetrySd = it },
                    label = { Text("Poetry Lines (Sindhi, 1–2 lines)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = meaningEn,
                onValueChange = { meaningEn = it },
                label = { Text("Meaning / Caption (EN)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = meaningSd,
                onValueChange = { meaningSd = it },
                label = { Text("Meaning / Caption (SD)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Photo HTTPS URL (optional — uses fallback art if blank)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = orderText,
                onValueChange = { orderText = it.filter(Char::isDigit) },
                label = { Text("Display Order") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Active (visible in app)", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = active, onCheckedChange = { active = it })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (titleEn.isBlank() && titleSd.isBlank()) return@Button
                        val doc = HeritageItemDoc(
                            id = editingId.orEmpty(),
                            section = section,
                            titleEn = titleEn.trim(),
                            titleSd = titleSd.trim(),
                            subtitleEn = subtitleEn.trim(),
                            subtitleSd = subtitleSd.trim(),
                            poetrySd = poetrySd.trim(),
                            meaningEn = meaningEn.trim(),
                            meaningSd = meaningSd.trim(),
                            imageUrl = imageUrl.trim(),
                            orderIndex = orderText.toLongOrNull() ?: 1L,
                            active = active
                        )
                        onSaveHeritageItem(editingId, doc)
                        resetForm()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, tint = GoldBright)
                    Spacer(Modifier.width(6.dp))
                    Text(if (editingId == null) "Publish Live" else "Update Item", color = Color.White, fontWeight = FontWeight.Bold)
                }
                if (editingId != null) {
                    OutlinedButton(onClick = { resetForm() }, modifier = Modifier.height(48.dp)) {
                        Text("Cancel")
                    }
                }
            }
        }
    }

    HorizontalDivider()
    EnglishText(
        text = "Live Heritage Items (${items.size})",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
    )

    items.forEach { item ->
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    EnglishText(
                        text = "${item.section} • #${item.orderIndex}${if (item.imageUrl.isNotBlank()) " • Photo URL" else " • Art Fallback"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (item.titleEn.isNotBlank()) {
                        EnglishText(item.titleEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    if (item.titleSd.isNotBlank()) {
                        SindhiText(item.titleSd, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
                IconButton(onClick = {
                    editingId = item.id
                    section = item.section.uppercase().takeIf {
                        it in setOf(HeritageSection.RISALO, HeritageSection.ARTISAN, HeritageSection.TRADITION)
                    } ?: HeritageSection.ARTISAN
                    titleEn = item.titleEn
                    titleSd = item.titleSd
                    subtitleEn = item.subtitleEn
                    subtitleSd = item.subtitleSd
                    poetrySd = item.poetrySd
                    meaningEn = item.meaningEn
                    meaningSd = item.meaningSd
                    imageUrl = item.imageUrl
                    orderText = item.orderIndex.toString()
                    active = item.active
                }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Heritage Item", tint = EmeraldPrimary)
                }
                IconButton(onClick = { onDeleteHeritageItem(item.id) }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete Heritage Item", tint = WrongRed)
                }
            }
        }
    }
}

