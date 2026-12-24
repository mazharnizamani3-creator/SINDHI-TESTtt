package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AnnouncementEntity
import com.example.data.AppLanguage
import com.example.data.FeatureAccessLevel
import com.example.data.PricingFeatureItem
import com.example.data.ScienceNoteCategory
import com.example.data.SubjectId
import com.example.data.TextbookLinkEntity
import com.example.data.UserPreferences
import com.example.ui.AppText
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    language: AppLanguage,
    preferences: UserPreferences,
    totalUsers: Int,
    totalMcqs: Int,
    totalNotes: Int,
    announcements: List<AnnouncementEntity>,
    textbooks: List<TextbookLinkEntity>,
    onBack: () -> Unit,
    onAddNote: (
        ScienceNoteCategory, Int, String, String, String, String, String, String, String, (Boolean, String) -> Unit
    ) -> Unit,
    onAddMcq: (SubjectId, String, String, String, String, String, Int, String, (Boolean, String) -> Unit) -> Unit,
    onAddLecture: (SubjectId, String, String, String, String, String, (Boolean, String) -> Unit) -> Unit,
    onAddTextbook: (String, String, String, (Boolean, String) -> Unit) -> Unit,
    onDeleteTextbook: (Int) -> Unit,
    onAddAnnouncement: (String, String, String, (Boolean, String) -> Unit) -> Unit,
    onToggleAnnouncement: (Int, Boolean) -> Unit,
    onDeleteAnnouncement: (Int) -> Unit,
    onSyncNotes: (String, (String) -> Unit) -> Unit,
    onSyncMcqs: (String, (String) -> Unit) -> Unit,
    onSyncConfig: (String, (String) -> Unit) -> Unit,
    onExportNotesJson: ((String) -> Unit) -> Unit,
    onExportQuestionsJson: ((String) -> Unit) -> Unit,
    onExportLecturesJson: ((String) -> Unit) -> Unit,
    onSaveConfig: (
        remoteNotesUrl: String,
        remoteMcqsUrl: String,
        remoteConfigUrl: String,
        supabaseUrl: String,
        supabaseAnonKey: String,
        adminEmail: String,
        latestVersionCode: Int,
        latestVersionName: String,
        forceUpdate: Boolean,
        maintenanceMode: Boolean,
        maintenanceMessage: String,
        updateDownloadUrl: String
    ) -> Unit,
    onShowToast: (String) -> Unit,
    pricingFeatures: List<PricingFeatureItem> = emptyList(),
    onUpdateFeaturePricing: (String, FeatureAccessLevel, String) -> Unit = { _, _, _ -> },
    onExportPricingJson: () -> String = { "{}" },
    onSaveApiKey: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val activeAnnouncementsCount = announcements.count { it.isActive }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Add Content", "Banners", "Updates", "Pricing", "Auth Keys")

    // Remote config drafts
    var notesUrl by remember(preferences.remoteNotesUrl) { mutableStateOf(preferences.remoteNotesUrl) }
    var mcqsUrl by remember(preferences.remoteMcqsUrl) { mutableStateOf(preferences.remoteMcqsUrl) }
    var configUrl by remember(preferences.remoteConfigUrl) { mutableStateOf(preferences.remoteConfigUrl) }
    var supabaseUrl by remember(preferences.supabaseUrl) { mutableStateOf(preferences.supabaseUrl) }
    var supabaseKey by remember(preferences.supabaseAnonKey) { mutableStateOf(preferences.supabaseAnonKey) }
    var adminEmail by remember(preferences.adminEmail) { mutableStateOf(preferences.adminEmail) }
    var versionCodeStr by remember(preferences.latestVersionCode) { mutableStateOf(preferences.latestVersionCode.toString()) }
    var versionName by remember(preferences.latestVersionName) { mutableStateOf(preferences.latestVersionName) }
    var forceUpdate by remember(preferences.forceUpdate) { mutableStateOf(preferences.forceUpdate) }
    var maintenanceMode by remember(preferences.maintenanceMode) { mutableStateOf(preferences.maintenanceMode) }
    var maintenanceMsg by remember(preferences.maintenanceMessage) { mutableStateOf(preferences.maintenanceMessage) }
    var downloadUrl by remember(preferences.updateDownloadUrl) { mutableStateOf(preferences.updateDownloadUrl) }

    var syncStatus by remember { mutableStateOf<String?>(null) }
    var exportedJson by remember { mutableStateOf("") }
    var exportedLabel by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("admin_dashboard_screen")
    ) {
        EmeraldHeaderBar(
            title = AppText.adminDashboardTitle(language),
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            // 2x2 KPI Summary Cards
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminStatCard("Total Users", totalUsers.toString(), Icons.Filled.People, Modifier.weight(1f))
                    AdminStatCard("Total MCQs", totalMcqs.toString(), Icons.Filled.Quiz, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminStatCard("Notes Chapters", totalNotes.toString(), Icons.Filled.MenuBook, Modifier.weight(1f))
                    AdminStatCard("Active Banners", activeAnnouncementsCount.toString(), Icons.Filled.Campaign, Modifier.weight(1f))
                }
            }

            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        Text(
                            "Remote JSON Sync (No APK Rebuild Needed)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        OutlinedTextField(
                            value = notesUrl,
                            onValueChange = { notesUrl = it },
                            label = { Text("Science Notes Raw JSON URL (https://...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mcqsUrl,
                            onValueChange = { mcqsUrl = it },
                            label = { Text("MCQs Raw JSON URL (https://...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = configUrl,
                            onValueChange = { configUrl = it },
                            label = { Text("Config/Banners/Books JSON URL (https://...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSyncNotes(notesUrl) { syncStatus = it } },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Notes", color = Color.White, maxLines = 1)
                            }
                            Button(
                                onClick = { onSyncMcqs(mcqsUrl) { syncStatus = it } },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("MCQs", color = Color.White, maxLines = 1)
                            }
                            Button(
                                onClick = { onSyncConfig(configUrl) { syncStatus = it } },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Config", color = Color.White, maxLines = 1)
                            }
                        }
                        if (syncStatus != null) {
                            Text(syncStatus.orEmpty(), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                        }

                        Spacer(Modifier.height(6.dp))
                        Text("Export JSON for GitHub", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onExportNotesJson { exportedLabel = "notes.json"; exportedJson = it } },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("notes.json", maxLines = 1) }
                            OutlinedButton(
                                onClick = { onExportQuestionsJson { exportedLabel = "questions.json"; exportedJson = it } },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("questions", maxLines = 1) }
                            OutlinedButton(
                                onClick = { onExportLecturesJson { exportedLabel = "lectures.json"; exportedJson = it } },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("lectures", maxLines = 1) }
                        }
                        if (exportedJson.isNotBlank()) {
                            Text(exportedLabel, style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary))
                            OutlinedTextField(
                                value = exportedJson,
                                onValueChange = {},
                                readOnly = true,
                                maxLines = 6,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText(exportedLabel, exportedJson))
                                        onShowToast("Copied $exportedLabel")
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy")
                                }
                                Button(
                                    onClick = {
                                        val i = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/json"
                                            putExtra(Intent.EXTRA_SUBJECT, exportedLabel)
                                            putExtra(Intent.EXTRA_TEXT, exportedJson)
                                        }
                                        runCatching { context.startActivity(Intent.createChooser(i, "Share $exportedLabel")) }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Share, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share", color = Color.White)
                                }
                            }
                        }
                    }

                    1 -> {
                        var contentType by remember { mutableIntStateOf(0) } // 0=Note, 1=MCQ, 2=Lecture, 3=Book
                        var addMsg by remember { mutableStateOf<String?>(null) }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Science Note", "MCQ", "Lecture", "STBB Book").forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = contentType == idx,
                                    onClick = { contentType = idx; addMsg = null },
                                    label = { Text(label) }
                                )
                            }
                        }

                        when (contentType) {
                            0 -> {
                                var noteCat by remember { mutableStateOf(ScienceNoteCategory.GENERAL_SCIENCE) }
                                var chNum by remember { mutableStateOf("3") }
                                var chTitle by remember { mutableStateOf("") }
                                var chSummary by remember { mutableStateOf("") }
                                var chCore by remember { mutableStateOf("") }
                                var chModelTitle by remember { mutableStateOf("") }
                                var chModelLabels by remember { mutableStateOf("") }
                                var chActivity by remember { mutableStateOf("") }
                                var chSelfCheck by remember { mutableStateOf("") }

                                Text("Add Science Notes Chapter", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ScienceNoteCategory.entries.forEach { cat ->
                                        FilterChip(
                                            selected = cat == noteCat,
                                            onClick = { noteCat = cat },
                                            label = { Text(cat.title(language)) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = chNum,
                                        onValueChange = { chNum = it.filter(Char::isDigit) },
                                        label = { Text("Ch #") },
                                        modifier = Modifier.width(84.dp)
                                    )
                                    OutlinedTextField(
                                        value = chTitle,
                                        onValueChange = { chTitle = it },
                                        label = { Text("Chapter Title") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(value = chSummary, onValueChange = { chSummary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chCore, onValueChange = { chCore = it }, label = { Text("Core Ideas (one per line)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chModelTitle, onValueChange = { chModelTitle = it }, label = { Text("Labelled Model Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chModelLabels, onValueChange = { chModelLabels = it }, label = { Text("Model Parts (one per line)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chActivity, onValueChange = { chActivity = it }, label = { Text("Classroom Activity") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chSelfCheck, onValueChange = { chSelfCheck = it }, label = { Text("Self-Check Q&A") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onAddNote(
                                            noteCat, chNum.toIntOrNull() ?: 1, chTitle, chSummary, chCore,
                                            chModelTitle, chModelLabels, chActivity, chSelfCheck
                                        ) { ok, msg ->
                                            addMsg = msg
                                            if (ok) {
                                                chTitle = ""; chSummary = ""; chCore = ""; chModelTitle = ""
                                                chModelLabels = ""; chActivity = ""; chSelfCheck = ""
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Save Science Note", color = Color.White, fontWeight = FontWeight.Bold) }
                            }
                            1 -> {
                                var mcqSubj by remember { mutableStateOf(SubjectId.GENERAL_KNOWLEDGE) }
                                var qText by remember { mutableStateOf("") }
                                var oA by remember { mutableStateOf("") }
                                var oB by remember { mutableStateOf("") }
                                var oC by remember { mutableStateOf("") }
                                var oD by remember { mutableStateOf("") }
                                var corrIdx by remember { mutableIntStateOf(0) }
                                var exp by remember { mutableStateOf("") }

                                Text("Add New MCQ", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SubjectId.entries.forEach { s ->
                                        FilterChip(selected = s == mcqSubj, onClick = { mcqSubj = s }, label = { Text(s.title(language)) })
                                    }
                                }
                                OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = oA, onValueChange = { oA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = oB, onValueChange = { oB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = oC, onValueChange = { oC = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = oD, onValueChange = { oD = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("A", "B", "C", "D").forEachIndexed { idx, l ->
                                        FilterChip(selected = corrIdx == idx, onClick = { corrIdx = idx }, label = { Text(l) }, modifier = Modifier.weight(1f))
                                    }
                                }
                                OutlinedTextField(value = exp, onValueChange = { exp = it }, label = { Text("Explanation (optional)") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onAddMcq(mcqSubj, qText, oA, oB, oC, oD, corrIdx, exp) { ok, msg ->
                                            addMsg = msg
                                            if (ok) { qText = ""; oA = ""; oB = ""; oC = ""; oD = ""; exp = "" }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Save MCQ", color = Color.White, fontWeight = FontWeight.Bold) }
                            }
                            2 -> {
                                var lecSubj by remember { mutableStateOf(SubjectId.SINDHI) }
                                var lecTitle by remember { mutableStateOf("") }
                                var lecTeacher by remember { mutableStateOf("") }
                                var lecDur by remember { mutableStateOf("15:00") }
                                var lecUrl by remember { mutableStateOf("") }
                                var lecDesc by remember { mutableStateOf("") }

                                Text("Add Video Lecture", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SubjectId.entries.forEach { s ->
                                        FilterChip(selected = s == lecSubj, onClick = { lecSubj = s }, label = { Text(s.title(language)) })
                                    }
                                }
                                OutlinedTextField(value = lecTitle, onValueChange = { lecTitle = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = lecTeacher, onValueChange = { lecTeacher = it }, label = { Text("Teacher / Channel") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = lecDur, onValueChange = { lecDur = it }, label = { Text("Duration (e.g. 18:30)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = lecUrl, onValueChange = { lecUrl = it }, label = { Text("YouTube URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = lecDesc, onValueChange = { lecDesc = it }, label = { Text("Description (optional)") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onAddLecture(lecSubj, lecTitle, lecTeacher, lecDur, lecUrl, lecDesc) { ok, msg ->
                                            addMsg = msg
                                            if (ok) { lecTitle = ""; lecTeacher = ""; lecUrl = ""; lecDesc = "" }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Save Lecture", color = Color.White, fontWeight = FontWeight.Bold) }
                            }
                            else -> {
                                var bookGrade by remember { mutableStateOf("9–10") }
                                var bookTitle by remember { mutableStateOf("") }
                                var bookUrl by remember { mutableStateOf("https://ebooks.stbb.edu.pk/") }
                                Text("Sindh Textbook Board (STBB) Links", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                OutlinedTextField(value = bookGrade, onValueChange = { bookGrade = it }, label = { Text("Grade") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = bookTitle, onValueChange = { bookTitle = it }, label = { Text("Book Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = bookUrl, onValueChange = { bookUrl = it }, label = { Text("HTTPS Link") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        onAddTextbook(bookGrade, bookTitle, bookUrl) { ok, msg ->
                                            addMsg = msg
                                            if (ok) bookTitle = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Add Textbook Link", color = Color.White) }

                                textbooks.forEach { book ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${book.title(language)} (${book.grade})", modifier = Modifier.weight(1f))
                                        IconButton(onClick = { onDeleteTextbook(book.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = WrongRed)
                                        }
                                    }
                                }
                            }
                        }

                        if (addMsg != null) {
                            Text(addMsg.orEmpty(), color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    2 -> {
                        var bannerTitle by remember { mutableStateOf("") }
                        var bannerBody by remember { mutableStateOf("") }
                        var bannerBadge by remember { mutableStateOf("NEW") }
                        Text("Publish Home Screen Banner", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        OutlinedTextField(value = bannerTitle, onValueChange = { bannerTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bannerBody, onValueChange = { bannerBody = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bannerBadge, onValueChange = { bannerBadge = it }, label = { Text("Badge (NEW / UPDATE / ALERT)") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onAddAnnouncement(bannerTitle, bannerBody, bannerBadge) { ok, _ ->
                                    if (ok) { bannerTitle = ""; bannerBody = "" }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Publish Banner", color = Color.White, fontWeight = FontWeight.Bold) }

                        Spacer(Modifier.height(6.dp))
                        announcements.forEach { item ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${item.badgeText}: ${item.title(language)}", fontWeight = FontWeight.Bold)
                                        Text(item.body(language), style = MaterialTheme.typography.bodySmall)
                                    }
                                    Switch(checked = item.isActive, onCheckedChange = { onToggleAnnouncement(item.id, it) })
                                    IconButton(onClick = { onDeleteAnnouncement(item.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = WrongRed)
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        Text("In-App Update & Maintenance Control", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = versionCodeStr,
                                onValueChange = { versionCodeStr = it.filter(Char::isDigit) },
                                label = { Text("Latest Version Code") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = versionName,
                                onValueChange = { versionName = it },
                                label = { Text("Version Name") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = downloadUrl,
                            onValueChange = { downloadUrl = it },
                            label = { Text("APK / Play Store Download URL (https://...)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Force Update Toggle")
                            Switch(checked = forceUpdate, onCheckedChange = { forceUpdate = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Maintenance Mode")
                            Switch(checked = maintenanceMode, onCheckedChange = { maintenanceMode = it })
                        }
                        OutlinedTextField(
                            value = maintenanceMsg,
                            onValueChange = { maintenanceMsg = it },
                            label = { Text("Maintenance Mode Message") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveConfig(
                                    notesUrl, mcqsUrl, configUrl, supabaseUrl, supabaseKey, adminEmail,
                                    versionCodeStr.toIntOrNull() ?: 1, versionName, forceUpdate,
                                    maintenanceMode, maintenanceMsg, downloadUrl
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Save Update Config", color = Color.White, fontWeight = FontWeight.Bold) }
                    }

                    4 -> {
                        Text(
                            "Manage Features & Pricing",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "Toggle any feature between FREE, UPGRADE, or LOCKED and customize price text. Changes save locally immediately. Use 'Copy Updated JSON' to update GitHub pricing.json.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        var copiedPricingJson by remember { mutableStateOf("") }
                        pricingFeatures.forEach { feature ->
                            var selectedAccess by remember(feature.id, feature.access) {
                                mutableStateOf(feature.access)
                            }
                            var priceDraft by remember(feature.id, feature.priceText) {
                                mutableStateOf(feature.resolvedPriceText())
                            }
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    1.dp,
                                    when (selectedAccess) {
                                        FeatureAccessLevel.UPGRADE -> GoldAccent
                                        FeatureAccessLevel.LOCKED -> WrongRed.copy(alpha = 0.55f)
                                        FeatureAccessLevel.FREE -> EmeraldPrimary.copy(alpha = 0.55f)
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${feature.titleEn} (${feature.id})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FeatureAccessLevel.entries.forEach { level ->
                                            FilterChip(
                                                selected = selectedAccess == level,
                                                onClick = {
                                                    selectedAccess = level
                                                    if (level == FeatureAccessLevel.FREE && priceDraft == "Coming Soon") {
                                                        priceDraft = "Free"
                                                    } else if (level == FeatureAccessLevel.LOCKED && priceDraft == "Free") {
                                                        priceDraft = "Coming Soon"
                                                    }
                                                },
                                                label = { Text(level.name, maxLines = 1) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = priceDraft,
                                        onValueChange = { priceDraft = it },
                                        label = { Text("Price / Badge Text (e.g. \$5 / month, Rs. 500 / mo, Free)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = { onUpdateFeaturePricing(feature.id, selectedAccess, priceDraft) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                    ) {
                                        Text("Save ${feature.titleEn}", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val json = onExportPricingJson()
                                copiedPricingJson = json
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("pricing.json", json))
                                onShowToast("Updated pricing JSON copied to clipboard!")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldDeep),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_copy_pricing_json")
                        ) {
                            Icon(Icons.Filled.ContentCopy, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Copy Updated JSON", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        if (copiedPricingJson.isNotBlank()) {
                            OutlinedTextField(
                                value = copiedPricingJson,
                                onValueChange = {},
                                readOnly = true,
                                maxLines = 6,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    else -> {
                        var adminGeminiKey by remember(preferences.geminiApiKey) {
                            mutableStateOf(preferences.geminiApiKey)
                        }
                        Text("Gemini AI API Key (Admin Only)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "Stored privately on this device. Hidden completely from guests and regular users.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        OutlinedTextField(
                            value = adminGeminiKey,
                            onValueChange = { adminGeminiKey = it },
                            label = { Text("Gemini API Key") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_gemini_key_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    adminGeminiKey = ""
                                    onSaveApiKey("")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) { Text("Clear Key") }
                            Button(
                                onClick = { onSaveApiKey(adminGeminiKey) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_save_gemini_key_btn")
                            ) { Text("Save AI Key", color = Color.White, fontWeight = FontWeight.Bold) }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("Admin Role & Supabase Email OTP Config", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "Leave Supabase fields blank to use transparent offline OTP demo mode. Plug in your Supabase Project URL and public Anon Key to enable real Email OTP verification & password reset emails.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        OutlinedTextField(
                            value = adminEmail,
                            onValueChange = { adminEmail = it },
                            label = { Text("Authorized Admin Email") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = supabaseUrl,
                            onValueChange = { supabaseUrl = it },
                            label = { Text("Supabase Project URL (https://xxx.supabase.co)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = supabaseKey,
                            onValueChange = { supabaseKey = it },
                            label = { Text("Supabase Public Anon Key") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveConfig(
                                    notesUrl, mcqsUrl, configUrl, supabaseUrl, supabaseKey, adminEmail,
                                    versionCodeStr.toIntOrNull() ?: 1, versionName, forceUpdate,
                                    maintenanceMode, maintenanceMsg, downloadUrl
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Save Auth Configuration", color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }
    }
}
