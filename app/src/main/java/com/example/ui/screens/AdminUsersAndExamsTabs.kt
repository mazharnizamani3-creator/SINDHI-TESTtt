package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.foundation.layout.heightIn
import com.example.data.CertificateConfigDoc
import com.example.data.CertificateConfigStorage
import com.example.data.CertificateExporter
import com.example.data.CertificateRankingHelper
import com.example.data.CsvExportHelper
import com.example.data.MockScheduleDoc
import com.example.data.PerformanceFeedbackHelper
import com.example.data.RegisteredUserRecord
import com.example.data.ResultEmailConfig
import com.example.data.ResultEmailSender
import com.example.data.ScheduledExamSubmission
import com.example.data.WinnerCertificateRecord
import com.example.ui.components.EnglishText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AdminUsersTab(
    users: List<RegisteredUserRecord>,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    val filteredUsers = remember(users, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) users
        else users.filter {
            it.fullName.lowercase().contains(q) ||
                it.email.lowercase().contains(q) ||
                it.phone.lowercase().contains(q) ||
                it.role.lowercase().contains(q)
        }
    }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val csv = CsvExportHelper.buildUsersCsv(filteredUsers)
            val ok = CsvExportHelper.writeCsvToUri(context, uri, csv)
            onToast(if (ok) "Users CSV exported (${filteredUsers.size} accounts)." else "Could not write CSV file.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_users_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldDark),
                border = BorderStroke(1.2.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        EnglishText(
                            text = "Registered Accounts",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        EnglishText(
                            text = "${users.size} Total Users",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { EnglishText("Search by name, email, or phone") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = EmeraldPrimary)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_users_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        csvLauncher.launch("smart_sindh_users_${System.currentTimeMillis() / 1000}.csv")
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_export_users_csv_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    EnglishText("Export to CSV", color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        CsvExportHelper.shareCsvTextFallback(
                            context = context,
                            title = "Smart Sindh Registered Users CSV",
                            csvContent = CsvExportHelper.buildUsersCsv(filteredUsers)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_share_users_csv_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share CSV", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EnglishText(
                        text = if (searchQuery.isBlank()) "No registered users yet." else "No users match \"$searchQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(filteredUsers, key = { it.id.ifBlank { it.email + it.signupDateMillis } }) { user ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CreamOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EnglishText(
                                text = user.fullName.ifBlank { "Smart Sindh User" },
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (user.role.equals("admin", ignoreCase = true)) GoldAccent.copy(alpha = 0.22f)
                                else EmeraldPrimary.copy(alpha = 0.12f)
                            ) {
                                EnglishText(
                                    text = user.role.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (user.role.equals("admin", ignoreCase = true)) GoldDeep else EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (user.email.isNotBlank()) {
                            EnglishText(
                                text = "Email: ${user.email}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3E4A45)
                            )
                        }
                        EnglishText(
                            text = "Phone: ${user.phone.ifBlank { "Not provided" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF3E4A45)
                        )
                        EnglishText(
                            text = "Joined: ${CsvExportHelper.formatTimestamp(user.signupDateMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6B7772)
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun AdminScheduledTestsTab(
    mockSchedule: MockScheduleDoc?,
    submissions: List<ScheduledExamSubmission>,
    certificateConfig: CertificateConfigDoc = CertificateConfigDoc(),
    onSaveSchedule: (MockScheduleDoc) -> Unit,
    onPublishAllResults: (String) -> Unit,
    onSaveCertificateConfig: (CertificateConfigDoc) -> Unit = {},
    onPreviewCertificate: (WinnerCertificateRecord) -> Unit = {},
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var titleEn by remember(mockSchedule?.titleEn) {
        mutableStateOf(mockSchedule?.titleEn.orEmpty().ifBlank { "Smart Sindh Scheduled Mock Test" })
    }
    var testDateTimeLabel by remember(mockSchedule?.testDateTimeLabel) {
        mutableStateOf(mockSchedule?.testDateTimeLabel.orEmpty())
    }
    var resultDateTimeLabel by remember(mockSchedule?.resultDateTimeLabel) {
        mutableStateOf(mockSchedule?.resultDateTimeLabel.orEmpty())
    }
    var customMessage by remember(mockSchedule?.customMessage) {
        mutableStateOf(mockSchedule?.customMessage.orEmpty())
    }
    var announcePopupEnabled by remember(mockSchedule?.announcePopupEnabled) {
        mutableStateOf(mockSchedule?.announcePopupEnabled ?: false)
    }
    var totalQuestionsText by remember(mockSchedule?.totalQuestions) {
        mutableStateOf((mockSchedule?.totalQuestions ?: 100L).toString())
    }
    var perQuestionSecText by remember(mockSchedule?.durationPerQuestionSec) {
        mutableStateOf((mockSchedule?.durationPerQuestionSec ?: 30L).toString())
    }
    var enabled by remember(mockSchedule?.enabled) {
        mutableStateOf(mockSchedule?.enabled ?: true)
    }

    var emailConfig by remember { mutableStateOf(ResultEmailSender.loadConfig(context)) }
    var isSendingEmails by remember { mutableStateOf(false) }
    var emailProgressText by remember { mutableStateOf("") }
    var emailProgressFraction by remember { mutableFloatStateOf(0f) }
    var lastEmailSummary by remember { mutableStateOf("") }

    var certDraft by remember(
        certificateConfig.title1st,
        certificateConfig.message1st,
        certificateConfig.title2nd,
        certificateConfig.message2nd,
        certificateConfig.title3rd,
        certificateConfig.message3rd,
        certificateConfig.signatoryName,
        certificateConfig.sendCertificateLinksInEmail,
        certificateConfig.certificateBaseUrl
    ) { mutableStateOf(certificateConfig) }

    var pendingExportCert by remember { mutableStateOf<WinnerCertificateRecord?>(null) }

    val rankedSubmissions = remember(submissions) {
        CertificateRankingHelper.enrichWithRankings(submissions)
    }
    val winnerCertificates = remember(rankedSubmissions, certDraft) {
        CertificateRankingHelper.buildWinnerCertificates(rankedSubmissions, certDraft)
    }

    val pendingCount = remember(rankedSubmissions) { rankedSubmissions.count { it.status != "published" } }
    val publishedCount = remember(rankedSubmissions) { rankedSubmissions.count { it.status == "published" } }

    val resultsCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val csv = CsvExportHelper.buildResultsCsv(rankedSubmissions)
            val ok = CsvExportHelper.writeCsvToUri(context, uri, csv)
            onToast(if (ok) "Results CSV exported (${rankedSubmissions.size} candidates)." else "Could not write results CSV.")
        }
    }

    val pngExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        val target = pendingExportCert
        pendingExportCert = null
        if (uri != null && target != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    CertificateExporter.exportPngToUri(context, uri, target)
                }
                onToast(if (ok) "Saved PNG for ${target.candidateName}!" else "Could not save certificate PNG.")
            }
        }
    }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val target = pendingExportCert
        pendingExportCert = null
        if (uri != null && target != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    CertificateExporter.exportPdfToUri(context, uri, target)
                }
                onToast(if (ok) "Saved PDF for ${target.candidateName}!" else "Could not save certificate PDF.")
            }
        }
    }

    fun triggerBulkEmail(targets: List<ScheduledExamSubmission>) {
        if (isSendingEmails) return
        ResultEmailSender.saveConfig(context, emailConfig)
        isSendingEmails = true
        emailProgressFraction = 0f
        emailProgressText = "Preparing emails..."
        scope.launch {
            val res = ResultEmailSender.sendBatchResults(
                context = context,
                submissions = targets,
                certificateConfig = certDraft,
                delayMs = 250L,
                onProgress = { _, _, current, total ->
                    val safeTotal = total.coerceAtLeast(1)
                    emailProgressFraction = current.toFloat() / safeTotal.toFloat()
                    emailProgressText = "Sending $current/$total emails..."
                }
            )
            isSendingEmails = false
            emailProgressFraction = 1f
            emailProgressText = ""
            lastEmailSummary = res.summary
            onToast(res.summary)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_scheduled_tests_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = EmeraldPrimary)
                        EnglishText(
                            text = "Schedule & Announcement Control",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    OutlinedTextField(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = { EnglishText("Test Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = testDateTimeLabel,
                        onValueChange = { testDateTimeLabel = it },
                        label = { EnglishText("Scheduled Test Date & Time (e.g. Sun, 10 Jan 2027 • 10:00 AM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = resultDateTimeLabel,
                        onValueChange = { resultDateTimeLabel = it },
                        label = { EnglishText("Result Announcement Date & Time") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customMessage,
                        onValueChange = { customMessage = it },
                        label = { EnglishText("Custom Announcement Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = totalQuestionsText,
                            onValueChange = { totalQuestionsText = it.filter(Char::isDigit).take(3) },
                            label = { EnglishText("MCQs") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = perQuestionSecText,
                            onValueChange = { perQuestionSecText = it.filter(Char::isDigit).take(2) },
                            label = { EnglishText("Sec / Q") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            EnglishText(
                                text = "Announce Test Time Popup",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                            EnglishText(
                                text = "Shows modal & reminder banner until test time passes",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5D6B65)
                            )
                        }
                        Switch(
                            checked = announcePopupEnabled,
                            onCheckedChange = { announcePopupEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary
                            ),
                            modifier = Modifier.testTag("admin_announce_popup_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EnglishText(
                            text = "Scheduled Exam Active",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldDark,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary
                            )
                        )
                    }
                    Button(
                        onClick = {
                            val updated = (mockSchedule ?: MockScheduleDoc()).copy(
                                titleEn = titleEn.trim().ifBlank { "Smart Sindh Scheduled Mock Test" },
                                testDateTimeLabel = testDateTimeLabel.trim(),
                                resultDateTimeLabel = resultDateTimeLabel.trim(),
                                customMessage = customMessage.trim(),
                                announcePopupEnabled = announcePopupEnabled,
                                totalQuestions = (totalQuestionsText.toLongOrNull() ?: 100L).coerceIn(10L, 150L),
                                durationPerQuestionSec = (perQuestionSecText.toLongOrNull() ?: 30L).coerceIn(10L, 90L),
                                enabled = enabled
                            )
                            onSaveSchedule(updated)
                            onToast("Scheduled test settings saved & synced.")
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_save_schedule_button")
                    ) {
                        EnglishText("Save Schedule & Announcement", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldDark),
                border = BorderStroke(1.2.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EnglishText(
                        text = "Submissions: ${rankedSubmissions.size}  •  Pending: $pendingCount  •  Published: $publishedCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Button(
                        onClick = {
                            val targetMockId = mockSchedule?.id?.ifBlank { "default_scheduled_mock" }
                                ?: "default_scheduled_mock"
                            onPublishAllResults(targetMockId)
                            ResultEmailSender.saveConfig(context, emailConfig)
                            if (emailConfig.isConfigured() && rankedSubmissions.isNotEmpty()) {
                                triggerBulkEmail(rankedSubmissions)
                            } else {
                                onToast("All results announced! Configure EmailJS below to send result emails.")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_announce_all_results_button")
                    ) {
                        EnglishText("Announce All Results", color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                resultsCsvLauncher.launch("smart_sindh_results_${System.currentTimeMillis() / 1000}.csv")
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldBright),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_export_results_csv_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            EnglishText("Export Results CSV", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = {
                                CsvExportHelper.shareCsvTextFallback(
                                    context = context,
                                    title = "Smart Sindh Exam Results CSV",
                                    csvContent = CsvExportHelper.buildResultsCsv(rankedSubmissions)
                                )
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share Results CSV", tint = GoldBright)
                        }
                    }
                }
            }
        }

        // Optional EmailJS / Resend integration hook (zero hardcoded secrets)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CreamOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, tint = EmeraldPrimary)
                        EnglishText(
                            text = "Result Email Dispatch (EmailJS / Resend)",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("EMAILJS", "RESEND").forEach { provider ->
                            val selected = emailConfig.provider.equals(provider, ignoreCase = true)
                            OutlinedButton(
                                onClick = { emailConfig = emailConfig.copy(provider = provider) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) EmeraldPrimary else CreamOutline),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                EnglishText(
                                    text = provider,
                                    color = if (selected) EmeraldPrimary else Color(0xFF5D6B65),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (emailConfig.provider.equals("RESEND", ignoreCase = true)) {
                        OutlinedTextField(
                            value = emailConfig.resendApiKey,
                            onValueChange = { emailConfig = emailConfig.copy(resendApiKey = it) },
                            label = { EnglishText("Resend API Key") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = emailConfig.resendFromEmail,
                            onValueChange = { emailConfig = emailConfig.copy(resendFromEmail = it) },
                            label = { EnglishText("From Email (verified domain)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        OutlinedTextField(
                            value = emailConfig.emailJsServiceId,
                            onValueChange = { emailConfig = emailConfig.copy(emailJsServiceId = it) },
                            label = { EnglishText("EmailJS Service ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = emailConfig.emailJsTemplateId,
                            onValueChange = { emailConfig = emailConfig.copy(emailJsTemplateId = it) },
                            label = { EnglishText("EmailJS Template ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = emailConfig.emailJsPublicKey,
                            onValueChange = { emailConfig = emailConfig.copy(emailJsPublicKey = it) },
                            label = { EnglishText("EmailJS Public Key") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldPrimary.copy(alpha = 0.07f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            EnglishText(
                                text = "EmailJS Template Variables: {{to_name}}, {{to_email}}, {{test_title}}, {{score}}, {{total}}, {{percentage}}, {{performance_remark}}, {{position}}, {{certificate_url}}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (isSendingEmails) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            EnglishText(
                                text = emailProgressText.ifBlank { "Sending emails..." },
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            LinearProgressIndicator(
                                progress = { emailProgressFraction.coerceIn(0f, 1f) },
                                color = EmeraldPrimary,
                                trackColor = EmeraldPrimary.copy(alpha = 0.16f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (lastEmailSummary.isNotBlank() && !isSendingEmails) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAccent.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            EnglishText(
                                text = lastEmailSummary,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                ResultEmailSender.saveConfig(context, emailConfig)
                                onToast("Email settings saved locally on this Admin device.")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_save_email_hook_button")
                        ) {
                            EnglishText("Save Keys", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            enabled = !isSendingEmails && rankedSubmissions.isNotEmpty(),
                            onClick = { triggerBulkEmail(rankedSubmissions) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_send_bulk_emails_button")
                        ) {
                            if (isSendingEmails) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                EnglishText("Send All Emails", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Top-3 Winners Certificate Control Panel
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.3.dp, GoldAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_certificates_panel")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldDeep)
                        EnglishText(
                            text = "Top-3 Winner Certificates (Gold / Silver / Bronze)",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    OutlinedTextField(
                        value = certDraft.title1st,
                        onValueChange = { certDraft = certDraft.copy(title1st = it) },
                        label = { EnglishText("1st Place (Gold) Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = certDraft.message1st,
                        onValueChange = { certDraft = certDraft.copy(message1st = it) },
                        label = { EnglishText("1st Place Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = certDraft.title2nd,
                        onValueChange = { certDraft = certDraft.copy(title2nd = it) },
                        label = { EnglishText("2nd Place (Silver) Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = certDraft.message2nd,
                        onValueChange = { certDraft = certDraft.copy(message2nd = it) },
                        label = { EnglishText("2nd Place Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = certDraft.title3rd,
                        onValueChange = { certDraft = certDraft.copy(title3rd = it) },
                        label = { EnglishText("3rd Place (Bronze) Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = certDraft.message3rd,
                        onValueChange = { certDraft = certDraft.copy(message3rd = it) },
                        label = { EnglishText("3rd Place Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = certDraft.signatoryName,
                        onValueChange = { certDraft = certDraft.copy(signatoryName = it) },
                        label = { EnglishText("Signatory Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = certDraft.certificateBaseUrl,
                        onValueChange = { certDraft = certDraft.copy(certificateBaseUrl = it) },
                        label = { EnglishText("Certificate Base URL (for email links)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            EnglishText(
                                text = "Send certificate links in announcement emails",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                            EnglishText(
                                text = "Automatically attaches {{certificate_url}} for Top-3 winners",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5D6B65)
                            )
                        }
                        Switch(
                            checked = certDraft.sendCertificateLinksInEmail,
                            onCheckedChange = { certDraft = certDraft.copy(sendCertificateLinksInEmail = it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary
                            ),
                            modifier = Modifier.testTag("admin_send_cert_links_switch")
                        )
                    }
                    Button(
                        onClick = {
                            CertificateConfigStorage.save(context, certDraft)
                            onSaveCertificateConfig(certDraft)
                            onToast("Certificate settings saved & synced!")
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_certificate_settings_button")
                    ) {
                        EnglishText("Save Certificate Settings", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }

                    HorizontalDivider(color = CreamOutline)
                    EnglishText(
                        text = "Top-3 Winners (${winnerCertificates.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (winnerCertificates.isEmpty()) {
                        EnglishText(
                            text = "Winners will appear automatically once candidates submit scheduled mock tests.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF6B7772)
                        )
                    } else {
                        winnerCertificates.forEach { cert ->
                            val badgeColor = when (cert.position) {
                                1 -> Color(0xFFD4AF37)
                                2 -> Color(0xFF8F99A3)
                                else -> Color(0xFFA97142)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = badgeColor.copy(alpha = 0.09f),
                                border = BorderStroke(1.2.dp, badgeColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            EnglishText(
                                                text = cert.candidateName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldDark,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            EnglishText(
                                                text = "${cert.score}/${cert.totalQuestions} (${cert.percentage}%) • ${cert.mockTitle}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF47544F)
                                            )
                                            EnglishText(
                                                text = "ID: ${cert.certificateId}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AjrakRed,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = badgeColor
                                        ) {
                                            EnglishText(
                                                text = cert.positionLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (cert.position == 1) EmeraldDark else Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onPreviewCertificate(cert) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_preview_cert_${cert.position}")
                                        ) {
                                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            EnglishText("Preview", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                pendingExportCert = cert
                                                pngExportLauncher.launch("${cert.certificateId}.png")
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, EmeraldPrimary),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_png_cert_${cert.position}")
                                        ) {
                                            Icon(Icons.Rounded.Image, contentDescription = "Export PNG", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            EnglishText("PNG", color = EmeraldPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                pendingExportCert = cert
                                                pdfExportLauncher.launch("${cert.certificateId}.pdf")
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, GoldDeep),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_pdf_cert_${cert.position}")
                                        ) {
                                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF", tint = GoldDeep, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            EnglishText("PDF", color = GoldDeep, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (rankedSubmissions.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EnglishText(
                        text = "No candidate submissions recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(rankedSubmissions, key = { it.id }) { sub ->
                val isPublished = sub.status == "published"
                val pct = if (sub.percentage > 0 || sub.score == 0) {
                    sub.percentage.takeIf { it > 0 } ?: PerformanceFeedbackHelper.calculatePercentage(sub.score, sub.totalQuestions)
                } else {
                    PerformanceFeedbackHelper.calculatePercentage(sub.score, sub.totalQuestions)
                }
                val remark = sub.performanceRemark.ifBlank { PerformanceFeedbackHelper.getRemark(pct) }
                val rankColor = when (sub.rankPosition) {
                    1 -> Color(0xFFD4AF37)
                    2 -> Color(0xFF8F99A3)
                    3 -> Color(0xFFA97142)
                    else -> null
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (rankColor != null) 1.5.dp else 1.dp,
                        color = rankColor ?: if (isPublished) EmeraldPrimary.copy(alpha = 0.45f) else CreamOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                EnglishText(
                                    text = sub.fullName.ifBlank { "Candidate" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (rankColor != null) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = rankColor
                                    ) {
                                        EnglishText(
                                            text = sub.positionLabel.ifBlank { "#${sub.rankPosition}" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (sub.rankPosition == 1) EmeraldDark else Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isPublished) EmeraldPrimary else AjrakRed.copy(alpha = 0.14f)
                            ) {
                                EnglishText(
                                    text = if (isPublished) "Published" else "Pending",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPublished) Color.White else AjrakRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        EnglishText(
                            text = "Score: ${sub.score} / ${sub.totalQuestions} ($pct%)  •  ${sub.mockTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        EnglishText(
                            text = remark,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF47544F)
                        )
                        EnglishText(
                            text = "Email: ${sub.email.ifBlank { "N/A" }}  •  Phone: ${sub.phone.ifBlank { "N/A" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF47544F)
                        )
                        EnglishText(
                            text = "Submitted: ${CsvExportHelper.formatTimestamp(sub.submittedAtEpochMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6B7772)
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
