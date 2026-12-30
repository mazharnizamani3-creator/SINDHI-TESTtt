package com.example.provincial.ui.screens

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OpportunityDoc
import com.example.data.StudySummary
import com.example.provincial.data.JobApplicationRecord
import com.example.provincial.data.ProvincialCatalog
import com.example.provincial.data.ProvincialLang
import com.example.provincial.export.ProvincialPdfExporter
import com.example.provincial.ui.components.ProvincialListenButton
import com.example.provincial.ui.components.ProvincialRetryBanner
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
fun JobsCareerPortalTab(
    userDistrict: String,
    lang: ProvincialLang,
    opportunities: List<OpportunityDoc>,
    applications: List<JobApplicationRecord>,
    onSaveApplication: (JobApplicationRecord) -> Unit,
    onDeleteApplication: (String) -> Unit,
    onRunAi: suspend (domain: String, prompt: String) -> Result<String>,
    onOpenLegacyJobs: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speak = rememberProvincialTts()

    var section by remember { mutableStateOf("Listings") }
    var filterTab by remember { mutableStateOf("All") }
    var districtOnly by remember { mutableStateOf(false) }

    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var aiOutput by remember { mutableStateOf("") }

    var cvName by remember { mutableStateOf("") }
    var cvRole by remember { mutableStateOf("") }
    var cvSkills by remember { mutableStateOf("") }
    var cvEdu by remember { mutableStateOf("") }
    var coverCompany by remember { mutableStateOf("") }
    var interviewRole by remember { mutableStateOf("") }

    val filteredOpps = remember(opportunities, filterTab, districtOnly, userDistrict) {
        opportunities.filter { it.active }.filter { opp ->
            val matchType = when (filterTab) {
                "Government" -> opp.type == "JOB" && (opp.category.contains("Gov", true) || opp.organizationEn.contains("Sindh", true) || opp.organizationEn.contains("SPSC", true))
                "Private" -> opp.type == "JOB" && !opp.category.contains("Gov", true)
                "Internships" -> opp.type == "INTERNSHIP"
                "Scholarships" -> opp.type == "SCHOLARSHIP"
                "Fresh Grad" -> opp.titleEn.contains("Fresh", true) || opp.detailsEn.contains("Graduate", true) || opp.type == "INTERNSHIP"
                else -> true
            }
            val matchDist = !districtOnly || opp.locationEn.contains(userDistrict.substringBefore(" "), true) || opp.locationEn.contains("All Sindh", true)
            matchType && matchDist
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Work, contentDescription = null, tint = GoldAccent)
                        Text("Jobs & Career Portal", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("Listings, District Filter, AI CV/Cover Letter PDF Export, Interview Prep & Application Tracker.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Listings", "AI CV", "Cover Letter", "Interview", "Tracker (${applications.size})").forEach { s ->
                    FilterChip(selected = section == s || (s.startsWith("Tracker") && section.startsWith("Tracker")), onClick = { section = s; aiError = null }, label = { Text(s) }, modifier = Modifier.height(48.dp))
                }
            }
        }

        when {
            section == "Listings" -> {
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = districtOnly, onClick = { districtOnly = !districtOnly }, label = { Text(if (districtOnly) userDistrict else "All Sindh") }, modifier = Modifier.height(48.dp))
                        listOf("All", "Government", "Private", "Internships", "Scholarships", "Fresh Grad").forEach { f ->
                            FilterChip(selected = filterTab == f, onClick = { filterTab = f }, label = { Text(f) }, modifier = Modifier.height(48.dp))
                        }
                    }
                }
                item {
                    OutlinedButton(onClick = onOpenLegacyJobs, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Open Full Verified Opportunity Details & Apply Links")
                    }
                }
                if (filteredOpps.isEmpty()) {
                    item {
                        Text("No matching live listings in this filter right now. Check All Sindh or add verified vacancies from the Admin Panel.", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    items(filteredOpps, key = { it.id }) { opp ->
                        Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${opp.type} • ${opp.category}", style = MaterialTheme.typography.labelSmall, color = AjrakRed, fontWeight = FontWeight.Bold)
                                    ProvincialSourceBadge(true, "Verified Feed")
                                }
                                Text(opp.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text("${opp.organizationEn} • ${opp.locationEn} • Last Date: ${opp.lastDate}", style = MaterialTheme.typography.bodySmall)
                                OutlinedButton(
                                    onClick = {
                                        onSaveApplication(
                                            JobApplicationRecord(
                                                jobTitle = opp.titleEn,
                                                organization = opp.organizationEn,
                                                district = opp.locationEn,
                                                deadline = opp.lastDate,
                                                status = "Saved"
                                            )
                                        )
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Track Application")
                                }
                            }
                        }
                    }
                }
            }

            section == "AI CV" -> {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AI CV & Resume Builder (PDF Export)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            OutlinedTextField(cvName, { cvName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(cvRole, { cvRole = it }, label = { Text("Target Role / Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(cvEdu, { cvEdu = it }, label = { Text("Education & Degree") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(cvSkills, { cvSkills = it }, label = { Text("Skills & Experience Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    scope.launch {
                                        aiBusy = true; aiError = null
                                        onRunAi("Career", "Create a clean, ATS-friendly CV/Resume in plain structured text for $cvName applying for $cvRole in Sindh, Pakistan. Education: $cvEdu. Skills/Experience: $cvSkills. Include Career Objective, Education, Key Skills, Experience/Projects placeholders, and References.")
                                            .onSuccess { aiOutput = it }
                                            .onFailure { aiError = it.localizedMessage }
                                        aiBusy = false
                                    }
                                },
                                enabled = !aiBusy && cvName.isNotBlank() && cvRole.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldAccent)
                                Spacer(Modifier.width(6.dp))
                                Text("Generate CV with AI")
                            }
                        }
                    }
                }
            }

            section == "Cover Letter" -> {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AI Cover Letter Generator", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            OutlinedTextField(cvName, { cvName = it }, label = { Text("Your Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(cvRole, { cvRole = it }, label = { Text("Job Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(coverCompany, { coverCompany = it }, label = { Text("Organization / Department") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    scope.launch {
                                        aiBusy = true; aiError = null
                                        onRunAi("Career", "Write a concise, formal, persuasive cover letter for $cvName applying for $cvRole at $coverCompany (district: $userDistrict). Qualifications: $cvEdu $cvSkills.")
                                            .onSuccess { aiOutput = it }
                                            .onFailure { aiError = it.localizedMessage }
                                        aiBusy = false
                                    }
                                },
                                enabled = !aiBusy && cvRole.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Generate Cover Letter") }
                        }
                    }
                }
            }

            section == "Interview" -> {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AI Interview Prep Coach", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            OutlinedTextField(interviewRole, { interviewRole = it }, label = { Text("Target Job (e.g., PST Teacher, BPS-14 Clerk, IT Officer)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    scope.launch {
                                        aiBusy = true; aiError = null
                                        onRunAi("Career", "Give 8 likely interview questions with strong sample answers and 3 Sindh/Pakistan test-panel tips for the position: $interviewRole.")
                                            .onSuccess { aiOutput = it }
                                            .onFailure { aiError = it.localizedMessage }
                                        aiBusy = false
                                    }
                                },
                                enabled = !aiBusy && interviewRole.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Prepare Interview Questions") }
                        }
                    }
                }
            }

            else -> {
                if (applications.isEmpty()) {
                    item { Text("No tracked job applications yet. Tap 'Track Application' on any job listing.", style = MaterialTheme.typography.bodySmall) }
                } else {
                    items(applications, key = { it.id }) { app ->
                        Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(app.jobTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                        Text("${app.organization} • Deadline: ${app.deadline}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { onDeleteApplication(app.id) }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = AjrakRed)
                                    }
                                }
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("Saved", "Applied", "Interview", "Offer", "Closed").forEach { st ->
                                        FilterChip(selected = app.status == st, onClick = { onSaveApplication(app.copy(status = st)) }, label = { Text(st) }, modifier = Modifier.height(48.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (section != "Listings" && !section.startsWith("Tracker")) {
            item {
                when {
                    aiBusy -> ProvincialSkeleton("Generating with Sindh AI...")
                    aiError != null -> ProvincialRetryBanner(aiError.orEmpty()) { aiError = null }
                    aiOutput.isNotBlank() -> Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, GoldAccent), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                ProvincialSourceBadge(false, "AI Generated Draft")
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProvincialListenButton("Listen") { speak(aiOutput, lang) }
                                    Button(
                                        onClick = {
                                            ProvincialPdfExporter.exportAndSharePdf(
                                                context = context,
                                                fileNamePrefix = "SmartSindh_$section",
                                                title = "${cvName.ifBlank { "Candidate" }} — $section",
                                                subtitle = "$cvRole • $userDistrict, Sindh",
                                                bodyText = aiOutput
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("PDF")
                                    }
                                }
                            }
                            ProvincialRtlText(aiOutput, lang.isRtl, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentZoneUnifiedTab(
    lang: ProvincialLang,
    studySummary: StudySummary,
    onOpenMcqs: () -> Unit,
    onOpenTestsHub: () -> Unit,
    onOpenPastPapers: () -> Unit,
    onOpenQuickQuiz: () -> Unit,
    onOpenMockTest: () -> Unit,
    onRunAi: suspend (domain: String, prompt: String) -> Result<String>
) {
    val scope = rememberCoroutineScope()
    val speak = rememberProvincialTts()

    var studyPrompt by remember { mutableStateOf("") }
    var notesTopic by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiOutput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = GoldAccent)
                        Text("Unified Student Zone", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("PST • JEST • STS • SPSC • IBA Prep, Past Papers, Mock Tests, AI Study Tools & University Finder.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        // Academic Progress Tracker
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Academic Progress Tracker", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatMini("Tests", "${studySummary.completedTests}")
                        StatMini("Minutes", "${studySummary.totalMinutes}")
                        StatMini("Accuracy", "${studySummary.averagePercentage}%")
                    }
                }
            }
        }

        // Existing Prep Shortcuts
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudentShortcutCard("STS / PST / JEST Prep", "Tests Hub", onOpenTestsHub, Modifier.weight(1f))
                    StudentShortcutCard("Daily Quick Quiz", "25 MCQs", onOpenQuickQuiz, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudentShortcutCard("Past Papers", "Solved Archive", onOpenPastPapers, Modifier.weight(1f))
                    StudentShortcutCard("Mock Tests & Certs", "Scheduled Exam", onOpenMockTest, Modifier.weight(1f))
                }
                OutlinedButton(onClick = onOpenMcqs, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("Browse All Subject-Wise MCQs")
                }
            }
        }

        // AI Study Assistant & AI Notes Generator
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI Study Assistant & Notes Generator", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    OutlinedTextField(studyPrompt, { studyPrompt = it }, label = { Text("Ask any exam/study question...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(notesTopic, { notesTopic = it }, label = { Text("Or enter topic for crisp revision notes...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    aiBusy = true
                                    onRunAi("Education", "Explain clearly for a Sindh student preparing for STS/SPSC/IBA exams: $studyPrompt")
                                        .onSuccess { aiOutput = it }
                                        .onFailure { aiOutput = "Error: ${it.localizedMessage}" }
                                    aiBusy = false
                                }
                            },
                            enabled = !aiBusy && studyPrompt.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Ask Study AI") }
                        Button(
                            onClick = {
                                scope.launch {
                                    aiBusy = true
                                    onRunAi("Education", "Generate structured revision notes with bullet points, key dates/formulas, and 3 practice MCQs with answers on: $notesTopic")
                                        .onSuccess { aiOutput = it }
                                        .onFailure { aiOutput = "Error: ${it.localizedMessage}" }
                                    aiBusy = false
                                }
                            },
                            enabled = !aiBusy && notesTopic.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = AjrakRed),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Make Notes")
                        }
                    }
                    if (aiBusy) ProvincialSkeleton("Preparing study response...")
                    if (aiOutput.isNotBlank()) {
                        HorizontalDivider(color = CreamOutline)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            ProvincialSourceBadge(false, "AI Study Output")
                            ProvincialListenButton("Listen") { speak(aiOutput, lang) }
                        }
                        ProvincialRtlText(aiOutput, lang.isRtl, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // University Admission Finder
        item {
            Text("Sindh University Admission Finder", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
        }
        items(ProvincialCatalog.sindhUniversities) { (uni, info) ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(uni, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text(info, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = EmeraldLightContainer) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = EmeraldDark)
            Text(label, style = MaterialTheme.typography.labelSmall, color = EmeraldDark)
        }
    }
}

@Composable
private fun StudentShortcutCard(title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
        modifier = modifier.height(74.dp).clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.Center) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = AjrakRed)
        }
    }
}
