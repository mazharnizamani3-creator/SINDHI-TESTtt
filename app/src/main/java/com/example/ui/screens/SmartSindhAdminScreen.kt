package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AdsConfig
import com.example.data.AiActionLogDoc
import com.example.data.AiAttachment
import com.example.data.AiParsedCommand
import com.example.data.AppLanguage
import com.example.data.CertificateConfigDoc
import com.example.data.CropDiseaseDoc
import com.example.data.CropGuideDoc
import com.example.data.DailyWordDoc
import com.example.data.ExamCategoryId
import com.example.data.GrammarChapterDoc
import com.example.data.GrammarTopicDoc
import com.example.data.HeritageItemDoc
import com.example.data.McqDoc
import com.example.data.MediaOverrideDoc
import com.example.data.MockScheduleDoc
import com.example.data.NoticeDoc
import com.example.data.OpportunityDoc
import com.example.data.RegisteredUserRecord
import com.example.data.ScheduledExamSubmission
import com.example.data.NovelItem
import com.example.data.PoemItem
import com.example.data.StoryItem
import com.example.data.SubjectId
import com.example.data.VideoItem
import com.example.data.WinnerCertificateRecord
import com.example.quran.QuranBroadcastState
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.WrongRed

@Composable
fun SmartSindhAdminScreen(
    language: AppLanguage,
    isAdminSignedIn: Boolean,
    signedInEmail: String?,
    statusMessage: String?,
    geminiApiKey: String,
    mcqs: List<McqDoc>,
    chapters: List<GrammarChapterDoc>,
    topics: List<GrammarTopicDoc>,
    crops: List<CropGuideDoc>,
    diseases: List<CropDiseaseDoc>,
    mockSchedule: MockScheduleDoc,
    dailyWord: DailyWordDoc?,
    notices: List<NoticeDoc>,
    opportunities: List<OpportunityDoc> = emptyList(),
    heritageItems: List<HeritageItemDoc> = emptyList(),
    onBack: () -> Unit,
    onGoToGoogleSignIn: () -> Unit,
    onSaveMcq: (String?, McqDoc) -> Unit,
    onDeleteMcq: (String) -> Unit,
    onSaveChapter: (String?, GrammarChapterDoc) -> Unit,
    onDeleteChapter: (String) -> Unit,
    onSaveTopic: (String?, GrammarTopicDoc) -> Unit,
    onDeleteTopic: (String) -> Unit,
    onSaveCrop: (String?, CropGuideDoc) -> Unit,
    onDeleteCrop: (String) -> Unit,
    onSaveDisease: (String?, CropDiseaseDoc) -> Unit,
    onDeleteDisease: (String) -> Unit,
    onSaveMockSchedule: (MockScheduleDoc) -> Unit,
    onSaveDailyWord: (DailyWordDoc) -> Unit,
    onSaveNotice: (String?, NoticeDoc) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onSaveOpportunity: (String?, OpportunityDoc) -> Unit = { _, _ -> },
    onDeleteOpportunity: (String) -> Unit = {},
    onSaveHeritageItem: (String?, HeritageItemDoc) -> Unit = { _, _ -> },
    onDeleteHeritageItem: (String) -> Unit = {},
    onSaveGeminiApiKey: (String) -> Unit,
    scheduledMocks: List<com.example.data.ScheduledMockItem> = emptyList(),
    onSaveScheduledMock: (com.example.data.ScheduledMockItem) -> Unit = {},
    onDeleteScheduledMock: (String) -> Unit = {},
    registeredUsers: List<RegisteredUserRecord> = emptyList(),
    examSubmissions: List<ScheduledExamSubmission> = emptyList(),
    onPublishAllResults: (String) -> Unit = {},
    certificateConfig: CertificateConfigDoc = CertificateConfigDoc(),
    onSaveCertificateConfig: (CertificateConfigDoc) -> Unit = {},
    onPreviewCertificate: (WinnerCertificateRecord) -> Unit = {},
    aiActionLogs: List<AiActionLogDoc> = emptyList(),
    mediaOverrides: List<MediaOverrideDoc> = emptyList(),
    onApplyAiCommand: suspend (
        prompt: String,
        command: AiParsedCommand,
        attachments: List<AiAttachment>,
        adminEmail: String,
        onProgress: (Int) -> Unit
    ) -> Result<String> = { _, _, _, _, _ ->
        Result.failure(IllegalStateException("Sign in with your verified admin Google account to apply live AI updates."))
    },
    onToast: (String) -> Unit = {},
    libraryNovels: List<NovelItem> = emptyList(),
    libraryStories: List<StoryItem> = emptyList(),
    libraryPoems: List<PoemItem> = emptyList(),
    libraryVideos: List<VideoItem> = emptyList(),
    onSaveNovel: (NovelItem) -> Unit = {},
    onDeleteNovel: (String) -> Unit = {},
    onSaveStory: (StoryItem) -> Unit = {},
    onDeleteStory: (String) -> Unit = {},
    onSavePoem: (PoemItem) -> Unit = {},
    onDeletePoem: (String) -> Unit = {},
    onSaveVideo: (VideoItem) -> Unit = {},
    onDeleteVideo: (String) -> Unit = {},
    quranBroadcastState: QuranBroadcastState = QuranBroadcastState(),
    onSaveQuranBroadcastState: (QuranBroadcastState) -> Unit = {},
    onPreviewLiveQuran: () -> Unit = {},
    adsConfig: AdsConfig = AdsConfig(),
    onSaveAdsConfig: (AdsConfig) -> Unit = {}
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .testTag("smart_sindh_admin_screen")
    ) {
        // Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary)))
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        EnglishText(
                            text = "Smart Sindh Admin Panel",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        SindhiText(
                            text = "لائيو فائير بيس ايڊمن پينل",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                AjrakBorderStrip(height = 8.dp, backgroundColor = EmeraldDark, accentColor = GoldBright)
            }
        }

        if (!isAdminSignedIn) {
            AdminAuthGateCard(
                signedInEmail = signedInEmail,
                onGoToGoogleSignIn = onGoToGoogleSignIn,
                onBack = onBack
            )
            return@Column
        }

        if (!statusMessage.isNullOrBlank()) {
            Surface(
                color = EmeraldPrimary.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                EnglishText(
                    text = statusMessage,
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        var selectedTab by remember { mutableIntStateOf(0) }
        val tabs = listOf(
            "Jobs (${opportunities.size})",
            "Heritage (${heritageItems.size})",
            "MCQs (${mcqs.size})",
            "Grammar",
            "Crops (${crops.size})",
            "Mock & Word",
            "Notices & Key",
            "Users (${registeredUsers.size})",
            "Scheduled Tests",
            "AI Assistant",
            "Library",
            "Quran & Ads",
            "Kisan Zone",
            "RSS & Queue"
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                7 -> AdminUsersTab(
                    users = registeredUsers,
                    onToast = onToast
                )
                8 -> AdminScheduledTestsTab(
                    mockSchedule = mockSchedule,
                    submissions = examSubmissions,
                    certificateConfig = certificateConfig,
                    onSaveSchedule = onSaveMockSchedule,
                    onPublishAllResults = onPublishAllResults,
                    onSaveCertificateConfig = onSaveCertificateConfig,
                    onPreviewCertificate = onPreviewCertificate,
                    onToast = onToast
                )
                9 -> AdminAiAssistantTab(
                    existingMcqs = mcqs,
                    aiActionLogs = aiActionLogs,
                    mediaOverrides = mediaOverrides,
                    signedInEmail = signedInEmail,
                    onApplyAiCommand = onApplyAiCommand,
                    onToast = onToast
                )
                10 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    AdminLibraryManagerTab(
                        novels = libraryNovels,
                        stories = libraryStories,
                        poems = libraryPoems,
                        videos = libraryVideos,
                        onSaveNovel = onSaveNovel,
                        onDeleteNovel = onDeleteNovel,
                        onSaveStory = onSaveStory,
                        onDeleteStory = onDeleteStory,
                        onSavePoem = onSavePoem,
                        onDeletePoem = onDeletePoem,
                        onSaveVideo = onSaveVideo,
                        onDeleteVideo = onDeleteVideo
                    )
                    Spacer(Modifier.height(24.dp))
                }
                11 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    AdminQuranBroadcastTab(
                        broadcastState = quranBroadcastState,
                        signedInEmail = signedInEmail,
                        onSaveBroadcastState = onSaveQuranBroadcastState,
                        onPreviewLiveStream = onPreviewLiveQuran,
                        onToast = onToast
                    )
                    Spacer(Modifier.height(16.dp))
                    AdminAdMobReadinessCard(
                        adsConfig = adsConfig,
                        onSaveAdsConfig = onSaveAdsConfig,
                        onToast = onToast
                    )
                    Spacer(Modifier.height(24.dp))
                }
                12 -> AdminKisanZoneTab(onToast = onToast)
                13 -> AdminProvincialFeedsTab(
                    onSaveNotice = onSaveNotice,
                    onSaveOpportunity = onSaveOpportunity,
                    onToast = onToast
                )
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (selectedTab) {
                            0 -> AdminOpportunitiesTab(
                                opportunities = opportunities,
                                onSaveOpportunity = onSaveOpportunity,
                                onDeleteOpportunity = onDeleteOpportunity
                            )
                            1 -> AdminHeritageTab(
                                items = heritageItems,
                                onSaveHeritageItem = onSaveHeritageItem,
                                onDeleteHeritageItem = onDeleteHeritageItem
                            )
                            2 -> AdminMcqsTab(mcqs = mcqs, onSave = onSaveMcq, onDelete = onDeleteMcq)
                            3 -> AdminGrammarTab(
                                chapters = chapters,
                                topics = topics,
                                onSaveChapter = onSaveChapter,
                                onDeleteChapter = onDeleteChapter,
                                onSaveTopic = onSaveTopic,
                                onDeleteTopic = onDeleteTopic
                            )
                            4 -> AdminCropsTab(
                                crops = crops,
                                diseases = diseases,
                                onSaveCrop = onSaveCrop,
                                onDeleteCrop = onDeleteCrop,
                                onSaveDisease = onSaveDisease,
                                onDeleteDisease = onDeleteDisease
                            )
                            5 -> AdminMockAndWordTab(
                                mockSchedule = mockSchedule,
                                dailyWord = dailyWord,
                                onSaveMockSchedule = onSaveMockSchedule,
                                onSaveDailyWord = onSaveDailyWord,
                                scheduledMocks = scheduledMocks,
                                onSaveScheduledMock = onSaveScheduledMock,
                                onDeleteScheduledMock = onDeleteScheduledMock
                            )
                            else -> AdminNoticesAndKeyTab(
                                notices = notices,
                                geminiApiKey = geminiApiKey,
                                onSaveNotice = onSaveNotice,
                                onDeleteNotice = onDeleteNotice,
                                onSaveGeminiApiKey = onSaveGeminiApiKey
                            )
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAuthGateCard(
    signedInEmail: String?,
    onGoToGoogleSignIn: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.7f)),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(EmeraldPrimary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Admin Locked",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }
                EnglishText(
                    text = "Verified Admin Sign-In Required",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                SindhiText(
                    text = "فائير بيس لائيو اپڊيٽ لاءِ مهرباني ڪري پنهنجي ايڊمن گوگل اڪائونٽ سان لاگ ان ڪريو",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                EnglishText(
                    text = if (signedInEmail.isNullOrBlank()) {
                        "Currently browsing as Guest. Live Firestore writes require an authorized verified Google account."
                    } else {
                        "Signed in as $signedInEmail (not authorized for admin writes)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onGoToGoogleSignIn,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_gate_sign_in_button")
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null, tint = GoldBright)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign In with Admin Google Account", color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Back to Smart Sindh")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminMcqsTab(
    mcqs: List<McqDoc>,
    onSave: (String?, McqDoc) -> Unit,
    onDelete: (String) -> Unit
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var subject by remember { mutableStateOf(SubjectId.GENERAL_KNOWLEDGE) }
    var category by remember { mutableStateOf(ExamCategoryId.TEACHING) }
    var qEn by remember { mutableStateOf("") }
    var qSd by remember { mutableStateOf("") }
    var aEn by remember { mutableStateOf("") }
    var bEn by remember { mutableStateOf("") }
    var cEn by remember { mutableStateOf("") }
    var dEn by remember { mutableStateOf("") }
    var aSd by remember { mutableStateOf("") }
    var bSd by remember { mutableStateOf("") }
    var cSd by remember { mutableStateOf("") }
    var dSd by remember { mutableStateOf("") }
    var corrIdx by remember { mutableIntStateOf(0) }
    var expEn by remember { mutableStateOf("") }
    var expSd by remember { mutableStateOf("") }
    var isPastPaper by remember { mutableStateOf(false) }
    var pastYear by remember { mutableStateOf("") }

    fun resetForm() {
        editingId = null
        qEn = ""; qSd = ""
        aEn = ""; bEn = ""; cEn = ""; dEn = ""
        aSd = ""; bSd = ""; cSd = ""; dSd = ""
        corrIdx = 0; expEn = ""; expSd = ""
        isPastPaper = false; pastYear = ""
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EnglishText(
                text = if (editingId == null) "Add Live Firestore MCQ" else "Edit MCQ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SubjectId.entries.forEach { s ->
                    FilterChip(
                        selected = subject == s,
                        onClick = { subject = s },
                        label = { Text(s.titleEn, maxLines = 1) }
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ExamCategoryId.entries.forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(c.name, maxLines = 1) }
                    )
                }
            }
            OutlinedTextField(value = qEn, onValueChange = { qEn = it }, label = { Text("Question (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = qSd, onValueChange = { qSd = it }, label = { Text("سوال (سنڌي)") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = aEn, onValueChange = { aEn = it }, label = { Text("A (EN)") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = bEn, onValueChange = { bEn = it }, label = { Text("B (EN)") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = cEn, onValueChange = { cEn = it }, label = { Text("C (EN)") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = dEn, onValueChange = { dEn = it }, label = { Text("D (EN)") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = aSd, onValueChange = { aSd = it }, label = { Text("A (SD)") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = bSd, onValueChange = { bSd = it }, label = { Text("B (SD)") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = cSd, onValueChange = { cSd = it }, label = { Text("C (SD)") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = dSd, onValueChange = { dSd = it }, label = { Text("D (SD)") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("A", "B", "C", "D").forEachIndexed { idx, l ->
                    FilterChip(selected = corrIdx == idx, onClick = { corrIdx = idx }, label = { Text("Correct: $l") }, modifier = Modifier.weight(1f))
                }
            }
            OutlinedTextField(value = expEn, onValueChange = { expEn = it }, label = { Text("Explanation (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = expSd, onValueChange = { expSd = it }, label = { Text("وضاحت (سنڌي)") }, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = isPastPaper, onClick = { isPastPaper = !isPastPaper }, label = { Text("Past Paper") })
                if (isPastPaper) {
                    OutlinedTextField(
                        value = pastYear,
                        onValueChange = { pastYear = it.filter(Char::isDigit).take(4) },
                        label = { Text("Year") },
                        singleLine = true,
                        modifier = Modifier.width(100.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (qEn.isBlank() && qSd.isBlank()) return@Button
                        val doc = McqDoc(
                            subjectId = subject.name,
                            categoryId = category.name,
                            questionEn = qEn.trim(),
                            questionSd = qSd.trim().ifBlank { qEn.trim() },
                            optionAEn = aEn.trim(),
                            optionBEn = bEn.trim(),
                            optionCEn = cEn.trim(),
                            optionDEn = dEn.trim(),
                            optionASd = aSd.trim().ifBlank { aEn.trim() },
                            optionBSd = bSd.trim().ifBlank { bEn.trim() },
                            optionCSd = cSd.trim().ifBlank { cEn.trim() },
                            optionDSd = dSd.trim().ifBlank { dEn.trim() },
                            correctIndex = corrIdx.toLong(),
                            explanationEn = expEn.trim(),
                            explanationSd = expSd.trim(),
                            pastPaper = isPastPaper,
                            pastPaperYear = pastYear.toLongOrNull()
                        )
                        onSave(editingId, doc)
                        resetForm()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, tint = GoldBright)
                    Spacer(Modifier.width(6.dp))
                    Text(if (editingId == null) "Publish MCQ Live" else "Update MCQ", color = Color.White, fontWeight = FontWeight.Bold)
                }
                if (editingId != null) {
                    OutlinedButton(onClick = { resetForm() }, modifier = Modifier.height(48.dp)) { Text("Cancel") }
                }
            }
        }
    }

    HorizontalDivider()
    EnglishText(text = "Published Live MCQs (${mcqs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

    mcqs.forEach { m ->
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    EnglishText(text = "${m.subjectId} • ${m.categoryId}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    if (m.questionEn.isNotBlank()) EnglishText(text = m.questionEn, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                    if (m.questionSd.isNotBlank()) SindhiText(text = m.questionSd, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                }
                IconButton(onClick = {
                    editingId = m.id
                    subject = runCatching { SubjectId.valueOf(m.subjectId) }.getOrDefault(SubjectId.GENERAL_KNOWLEDGE)
                    category = runCatching { ExamCategoryId.valueOf(m.categoryId) }.getOrDefault(ExamCategoryId.TEACHING)
                    qEn = m.questionEn; qSd = m.questionSd
                    aEn = m.optionAEn; bEn = m.optionBEn; cEn = m.optionCEn; dEn = m.optionDEn
                    aSd = m.optionASd; bSd = m.optionBSd; cSd = m.optionCSd; dSd = m.optionDSd
                    corrIdx = m.correctIndex.toInt().coerceIn(0, 3)
                    expEn = m.explanationEn; expSd = m.explanationSd
                    isPastPaper = m.pastPaper; pastYear = m.pastPaperYear?.toString().orEmpty()
                }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit MCQ", tint = EmeraldPrimary)
                }
                IconButton(onClick = { onDelete(m.id) }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete MCQ", tint = WrongRed)
                }
            }
        }
    }
}

@Composable
private fun AdminAdMobReadinessCard(
    adsConfig: AdsConfig,
    onSaveAdsConfig: (AdsConfig) -> Unit,
    onToast: (String) -> Unit
) {
    var adsEnabled by remember(adsConfig.updatedAt, adsConfig.adsEnabled) { mutableStateOf(adsConfig.adsEnabled) }
    var bannerEnabled by remember(adsConfig.updatedAt, adsConfig.bannerEnabled) { mutableStateOf(adsConfig.bannerEnabled) }
    var nativeEnabled by remember(adsConfig.updatedAt, adsConfig.nativeEnabled) { mutableStateOf(adsConfig.nativeEnabled) }
    var bannerUnitId by remember(adsConfig.updatedAt, adsConfig.bannerAdUnitId) { mutableStateOf(adsConfig.bannerAdUnitId) }
    var nativeUnitId by remember(adsConfig.updatedAt, adsConfig.nativeAdUnitId) { mutableStateOf(adsConfig.nativeAdUnitId) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_admob_readiness_card")
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            EnglishText(
                text = "Google AdMob Readiness",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = EmeraldPrimary
            )
            EnglishText(
                text = "Disabled by default (ADS_ENABLED=false). Toggle on and paste your real AdMob Ad Unit IDs once your app is approved.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enable Ads Slots", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Switch(
                    checked = adsEnabled,
                    onCheckedChange = { adsEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary),
                    modifier = Modifier.testTag("admin_ads_enabled_switch")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Banner Slots (Library)", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = bannerEnabled,
                    onCheckedChange = { bannerEnabled = it },
                    enabled = adsEnabled,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Native Card Slots", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = nativeEnabled,
                    onCheckedChange = { nativeEnabled = it },
                    enabled = adsEnabled,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary)
                )
            }
            OutlinedTextField(
                value = bannerUnitId,
                onValueChange = { bannerUnitId = it },
                label = { Text("Banner Ad Unit ID (optional)") },
                placeholder = { Text("ca-app-pub-xxxxxxxxxxxxxxxx/xxxxxxxxxx") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nativeUnitId,
                onValueChange = { nativeUnitId = it },
                label = { Text("Native Ad Unit ID (optional)") },
                placeholder = { Text("ca-app-pub-xxxxxxxxxxxxxxxx/xxxxxxxxxx") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val updated = AdsConfig(
                        adsEnabled = adsEnabled,
                        bannerEnabled = bannerEnabled,
                        nativeEnabled = nativeEnabled,
                        bannerAdUnitId = bannerUnitId.trim(),
                        nativeAdUnitId = nativeUnitId.trim(),
                        updatedAt = System.currentTimeMillis()
                    )
                    onSaveAdsConfig(updated)
                    onToast(if (adsEnabled) "AdMob slots enabled." else "AdMob slots hidden (default).")
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_save_ads_config_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save AdMob Settings", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
