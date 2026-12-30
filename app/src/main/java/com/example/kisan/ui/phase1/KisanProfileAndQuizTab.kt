package com.example.kisan.ui.phase1

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kisan.data.FarmerProfile
import com.example.kisan.data.KisanCatalog
import com.example.kisan.data.MandiDateHelper
import com.example.kisan.ui.components.KisanRtlText
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KisanProfileAndQuizTab(
    profile: FarmerProfile,
    topFarmer: FarmerProfile?,
    isSindhi: Boolean,
    onSaveProfile: (FarmerProfile) -> Unit,
    onCompleteQuiz: (Int) -> Unit,
    onCompleteWeeklyChallenge: () -> Unit
) {
    var name by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var district by remember(profile.district) { mutableStateOf(profile.district) }
    var village by remember(profile.village) { mutableStateOf(profile.village) }
    var expYears by remember(profile.experienceYears) { mutableStateOf(if (profile.experienceYears == 0) "" else profile.experienceYears.toString()) }
    var landAcres by remember(profile.landAreaAcres) { mutableStateOf(if (profile.landAreaAcres == 0.0) "" else profile.landAreaAcres.toString()) }
    var notify by remember(profile.cropNotificationsEnabled) { mutableStateOf(profile.cropNotificationsEnabled) }
    var selectedCrops by remember(profile.cultivatedCrops) { mutableStateOf(profile.cultivatedCrops.toSet()) }

    val todayQuiz = remember { KisanCatalog.dailyQuizForToday() }
    val chosenAnswers = remember { mutableStateMapOf<Int, Int>() }
    val alreadyDoneToday = profile.lastQuizDateKey == MandiDateHelper.currentActiveDateKey()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Points & Badges Header
        Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldAccent)
                    Spacer(Modifier.width(8.dp))
                    Text("Points: ${profile.quizPoints} pts", color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                }
                if (profile.badges.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        profile.badges.forEach { badge ->
                            Surface(shape = RoundedCornerShape(50), color = GoldAccent) {
                                Text(badge, style = MaterialTheme.typography.labelSmall, color = EmeraldDark, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
                if (topFarmer != null) {
                    Text("Kisan of the Week: ${topFarmer.fullName} (${topFarmer.district}) — ${topFarmer.quizPoints} pts", color = GoldAccent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Daily 3-MCQ Agriculture Quiz
        Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, GoldAccent), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Daily 3-MCQ Agriculture Quiz (+30 pts)", style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                if (alreadyDoneToday) {
                    Text("Completed for today! Come back tomorrow for 3 fresh questions.", color = EmeraldPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                } else {
                    todayQuiz.forEachIndexed { qIdx, q ->
                        Text("${qIdx + 1}. ${q.questionEn}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        if (isSindhi) KisanRtlText(q.questionSd, true, style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
                        q.options.forEachIndexed { oIdx, opt ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { chosenAnswers[qIdx] = oIdx }) {
                                RadioButton(selected = chosenAnswers[qIdx] == oIdx, onClick = { chosenAnswers[qIdx] = oIdx })
                                Text(opt, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val score = todayQuiz.indices.count { chosenAnswers[it] == todayQuiz[it].correctIndex }
                            onCompleteQuiz(score)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("kisan_submit_daily_quiz_btn")
                    ) { Text("Submit Daily Quiz", fontWeight = FontWeight.Bold) }
                }
            }
        }

        // Weekly Challenge
        Surface(shape = RoundedCornerShape(16.dp), color = EmeraldLightContainer, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Weekly Farming Challenge (+25 pts)", fontWeight = FontWeight.ExtraBold, color = EmeraldDark)
                    Text("Inspect one crop field for early pests or check soil moisture before irrigating.", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = onCompleteWeeklyChallenge,
                    enabled = !profile.weeklyChallengeDone,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.height(48.dp)
                ) { Text(if (profile.weeklyChallengeDone) "Done ✓" else "Complete") }
            }
        }

        // Farmer Profile Form
        Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Personalized Farmer Profile", style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(name, { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(district, { district = it }, label = { Text("District") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(village, { village = it }, label = { Text("Village / Goth") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(expYears, { expYears = it.filter(Char::isDigit).take(2) }, label = { Text("Exp. (Years)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(landAcres, { landAcres = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Land (Acres)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Text("Cultivated Crops (for personalized calendar)", style = MaterialTheme.typography.labelLarge, color = EmeraldDark, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    KisanCatalog.cropCalendars.forEach { crop ->
                        val active = crop.nameEn in selectedCrops
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedCrops = if (active) selectedCrops - crop.nameEn else selectedCrops + crop.nameEn
                            },
                            label = { Text(crop.nameEn) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Crop & Weather Reminders", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = notify, onCheckedChange = { notify = it })
                }
                Button(
                    onClick = {
                        onSaveProfile(
                            profile.copy(
                                fullName = name.trim(),
                                district = district.trim().ifBlank { "Badin" },
                                village = village.trim(),
                                experienceYears = expYears.toIntOrNull() ?: 0,
                                landAreaAcres = landAcres.toDoubleOrNull() ?: 0.0,
                                cultivatedCrops = selectedCrops.toList(),
                                preferredLanguage = if (isSindhi) "sd" else "en",
                                cropNotificationsEnabled = notify
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("kisan_save_profile_btn")
                ) { Text("Save Farmer Profile", fontWeight = FontWeight.Bold) }
            }
        }
    }
}
