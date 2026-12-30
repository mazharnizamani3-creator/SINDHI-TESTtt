package com.example.provincial.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SINDH_BLOOD_GROUPS
import com.example.provincial.data.ProvincialCatalog
import com.example.provincial.data.ProvincialLang
import com.example.provincial.data.UrgentBloodRequest
import com.example.provincial.ui.components.ProvincialDisclaimerBanner
import com.example.provincial.ui.components.ProvincialListenButton
import com.example.provincial.ui.components.ProvincialRtlText
import com.example.provincial.ui.components.ProvincialSkeleton
import com.example.provincial.ui.components.ProvincialSourceBadge
import com.example.provincial.ui.components.rememberProvincialTts
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.launch

@Composable
fun HealthAndBloodTab(
    userDistrict: String,
    lang: ProvincialLang,
    urgentRequests: List<UrgentBloodRequest>,
    onPostBloodRequest: (UrgentBloodRequest) -> Unit,
    onOpenFullBloodDonors: () -> Unit,
    onRunAi: suspend (domain: String, prompt: String) -> Result<String>
) {
    val speak = rememberProvincialTts()
    val scope = rememberCoroutineScope()

    var patient by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var hospital by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var healthQuery by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiAnswer by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = AjrakRed, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = GoldAccent)
                        Text("Health & Blood Donor Network", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("Verified Blood Donor search, Urgent Blood Requests, Hospitals, First Aid, Vaccination Reminders & AI Health Info.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.92f))
                }
            }
        }

        item {
            Button(
                onClick = onOpenFullBloodDonors,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.Bloodtype, contentDescription = null, tint = GoldAccent)
                Spacer(Modifier.width(8.dp))
                Text("Open Verified Blood Donor Search & Registration", fontWeight = FontWeight.Bold)
            }
        }

        // Urgent Blood Request Composer
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Post Urgent Blood Request ($userDistrict)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SINDH_BLOOD_GROUPS.forEach { g ->
                            FilterChip(selected = bloodGroup == g, onClick = { bloodGroup = g }, label = { Text(g) }, modifier = Modifier.height(48.dp))
                        }
                    }
                    OutlinedTextField(patient, { patient = it }, label = { Text("Patient / Contact Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(hospital, { hospital = it }, label = { Text("Hospital Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(city, { city = it }, label = { Text("City / Taluka") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(phone, { phone = it }, label = { Text("Contact Phone") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            onPostBloodRequest(
                                UrgentBloodRequest(
                                    patientOrContact = patient,
                                    bloodGroup = bloodGroup,
                                    district = userDistrict,
                                    cityTaluka = city,
                                    hospital = hospital,
                                    phone = phone
                                )
                            )
                            patient = ""; hospital = ""; phone = ""
                        },
                        enabled = patient.isNotBlank() && hospital.isNotBlank() && phone.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AjrakRed),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Post Urgent Request") }
                }
            }
        }

        if (urgentRequests.isNotEmpty()) {
            item { Text("Active Urgent Blood Requests (${urgentRequests.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AjrakRed) }
            items(urgentRequests.take(10), key = { it.id }) { req ->
                Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, AjrakRed), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(10.dp), color = AjrakRed) {
                            Text(req.bloodGroup, color = Color.White, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${req.patientOrContact} • ${req.hospital}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("${req.district} ${req.cityTaluka} • Call: ${req.phone}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // AI Health Information Assistant w/ Mandatory Disclaimer
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI Health Information Assistant", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    ProvincialDisclaimerBanner("Medical Disclaimer: Educational information only — NOT a diagnosis or prescription. For emergencies, call 1122 or visit your nearest Civil Hospital immediately.")
                    OutlinedTextField(healthQuery, { healthQuery = it }, label = { Text("Ask general health, hygiene, or prevention question...") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            scope.launch {
                                aiBusy = true
                                onRunAi("Health", healthQuery)
                                    .onSuccess { aiAnswer = it }
                                    .onFailure { aiAnswer = "Error: ${it.localizedMessage}" }
                                aiBusy = false
                            }
                        },
                        enabled = !aiBusy && healthQuery.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Ask Health Info AI") }
                    if (aiBusy) ProvincialSkeleton("Checking medical education guidance...")
                    if (aiAnswer.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            ProvincialSourceBadge(false, "AI Health Info")
                            ProvincialListenButton("Listen") { speak(aiAnswer, lang) }
                        }
                        ProvincialRtlText(aiAnswer, lang.isRtl, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // First Aid Education
        item { Text("First Aid Education Guides", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark) }
        items(ProvincialCatalog.firstAidGuides) { (title, body) ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AjrakRed)
                    Text(body, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Vaccination Reminders
        item { Text("Vaccination Schedule Reminders (Verify w/ EPI Sindh)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark) }
        items(ProvincialCatalog.vaccinationReminders) { (age, detail) ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(age, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    Text(detail, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                }
            }
        }

        // Hospitals Directory
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = EmeraldPrimary)
                Text("Government & Private Hospitals Directory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
            }
        }
        items(ProvincialCatalog.hospitalsDirectory) { h ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${h.name} (${h.type})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text("${h.district} • ${h.address} • ${h.phone}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun CitizenServicesTab(lang: ProvincialLang) {
    val context = LocalContext.current
    val speak = rememberProvincialTts()
    var openId by remember { mutableStateOf(ProvincialCatalog.citizenServices.first().id) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = GoldAccent)
                        Text("Government & Citizen Services", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("Step-by-step official guides, document checklists & verified .gov.pk / .gos.pk links (English & Sindhi).", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        items(ProvincialCatalog.citizenServices, key = { it.id }) { svc ->
            val isOpen = openId == svc.id
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, if (isOpen) EmeraldPrimary else CreamOutline),
                modifier = Modifier.fillMaxWidth().clickable { openId = if (isOpen) "" else svc.id }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            ProvincialRtlText(
                                text = if (lang == ProvincialLang.SD) "${svc.titleSd} (${svc.titleEn})" else svc.titleEn,
                                isRtl = lang == ProvincialLang.SD,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldDark
                            )
                            Text(svc.department, style = MaterialTheme.typography.labelSmall, color = AjrakRed)
                        }
                        Icon(if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                    }
                    if (isOpen) {
                        HorizontalDivider(color = CreamOutline)
                        val steps = if (lang == ProvincialLang.SD) svc.stepsSd else svc.stepsEn
                        Text(if (lang == ProvincialLang.SD) "قدم به قدم طريقو:" else "Step-by-Step Procedure:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        steps.forEachIndexed { idx, s ->
                            ProvincialRtlText("${idx + 1}. $s", lang == ProvincialLang.SD, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Required Documents Checklist:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        Surface(shape = RoundedCornerShape(10.dp), color = EmeraldLightContainer.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                svc.requiredDocs.forEach { d -> Text("☑ $d", style = MaterialTheme.typography.bodySmall, color = EmeraldDark) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProvincialListenButton("Listen") { speak(steps.joinToString(". "), lang) }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(svc.officialUrl)))
                                    } catch (_: Exception) {}
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open official site", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Official Portal")
                            }
                        }
                    }
                }
            }
        }
    }
}
