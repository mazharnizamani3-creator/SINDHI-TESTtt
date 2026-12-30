package com.example.provincial.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Diversity1
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.OpportunityDoc
import com.example.data.StudySummary
import com.example.provincial.data.ProvincialCatalog
import com.example.provincial.data.ProvincialLang
import com.example.provincial.data.ProvincialSection
import com.example.provincial.data.UserProfession
import com.example.provincial.ui.ProvincialViewModel
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmerald

@Composable
fun ProvincialHostScreen(
    viewModel: ProvincialViewModel,
    initialSection: ProvincialSection?,
    opportunities: List<OpportunityDoc>,
    studySummary: StudySummary,
    onBack: () -> Unit,
    onOpenKisanZone: () -> Unit,
    onOpenTeachersStudio: () -> Unit,
    onOpenHeritage: () -> Unit,
    onOpenLegacyJobs: () -> Unit,
    onOpenBloodDonors: () -> Unit,
    onOpenMcqs: () -> Unit,
    onOpenTestsHub: () -> Unit,
    onOpenPastPapers: () -> Unit,
    onOpenQuickQuiz: () -> Unit,
    onOpenMockTest: () -> Unit
) {
    BackHandler { onBack() }

    LaunchedEffect(initialSection) {
        if (initialSection != null) viewModel.selectSection(initialSection)
    }

    val activeSection by viewModel.activeSection.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val weather by viewModel.districtWeather.collectAsStateWithLifecycle()
    val weatherErr by viewModel.weatherError.collectAsStateWithLifecycle()
    val districtRes by viewModel.districtResources.collectAsStateWithLifecycle()
    val jobApps by viewModel.jobApplications.collectAsStateWithLifecycle()
    val bloodReqs by viewModel.urgentBloodRequests.collectAsStateWithLifecycle()
    val workers by viewModel.skilledWorkers.collectAsStateWithLifecycle()
    val workerJobs by viewModel.workerJobs.collectAsStateWithLifecycle()
    val aiChat by viewModel.aiChat.collectAsStateWithLifecycle()
    val aiBusy by viewModel.aiBusy.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toast.collectAsStateWithLifecycle()

    val lang = remember(profile.preferredLanguage) { ProvincialLang.fromCode(profile.preferredLanguage) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        val m = toastMsg ?: return@LaunchedEffect
        snackbar.showSnackbar(m)
        viewModel.clearToast()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .safeDrawingPadding()
            .testTag("provincial_host_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Branded Deep Emerald Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("provincial_back_btn")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                            Text(
                                text = "Smart Sindh Platform",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${profile.district} • ${UserProfession.fromName(profile.profession).label(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                        IconButton(onClick = { viewModel.refreshAll() }, modifier = Modifier.testTag("provincial_refresh_btn")) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = GoldBright)
                        }
                    }
                    AjrakBorderStrip(height = 8.dp, backgroundColor = EmeraldDark, accentColor = GoldBright)
                }
            }

            val tabs = ProvincialSection.entries
            ScrollableTabRow(
                selectedTabIndex = tabs.indexOf(activeSection).coerceAtLeast(0),
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEach { sec ->
                    Tab(
                        selected = activeSection == sec,
                        onClick = { viewModel.selectSection(sec) },
                        text = { Text(sec.title(lang), maxLines = 1, fontWeight = if (activeSection == sec) FontWeight.ExtraBold else FontWeight.Medium) }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeSection) {
                    ProvincialSection.EXPLORE_HUB -> ExploreAllServicesGrid(
                        lang = lang,
                        district = profile.district,
                        onSelectSection = { viewModel.selectSection(it) },
                        onOpenKisanZone = onOpenKisanZone,
                        onOpenTeachersStudio = onOpenTeachersStudio,
                        onOpenHeritage = onOpenHeritage
                    )
                    ProvincialSection.MY_SINDH -> MySindhProfileTab(
                        profile = profile,
                        lang = lang,
                        onSave = { viewModel.saveProfile(it) }
                    )
                    ProvincialSection.MY_DISTRICT -> MyDistrictHubTab(
                        profile = profile,
                        lang = lang,
                        weather = weather,
                        weatherError = weatherErr,
                        districtResources = districtRes,
                        opportunities = opportunities,
                        onRetryWeather = { viewModel.fetchWeather(profile.district) }
                    )
                    ProvincialSection.JOBS_PORTAL -> JobsCareerPortalTab(
                        userDistrict = profile.district,
                        lang = lang,
                        opportunities = opportunities,
                        applications = jobApps,
                        onSaveApplication = { viewModel.saveJobApplication(it) },
                        onDeleteApplication = { viewModel.deleteJobApplication(it) },
                        onRunAi = { d, p -> viewModel.runToolAi(d, p) },
                        onOpenLegacyJobs = onOpenLegacyJobs
                    )
                    ProvincialSection.STUDENT_ZONE -> StudentZoneUnifiedTab(
                        lang = lang,
                        studySummary = studySummary,
                        onOpenMcqs = onOpenMcqs,
                        onOpenTestsHub = onOpenTestsHub,
                        onOpenPastPapers = onOpenPastPapers,
                        onOpenQuickQuiz = onOpenQuickQuiz,
                        onOpenMockTest = onOpenMockTest,
                        onRunAi = { d, p -> viewModel.runToolAi(d, p) }
                    )
                    ProvincialSection.HEALTH_BLOOD -> HealthAndBloodTab(
                        userDistrict = profile.district,
                        lang = lang,
                        urgentRequests = bloodReqs,
                        onPostBloodRequest = { viewModel.postBloodRequest(it) },
                        onOpenFullBloodDonors = onOpenBloodDonors,
                        onRunAi = { d, p -> viewModel.runToolAi(d, p) }
                    )
                    ProvincialSection.CITIZEN_SERVICES -> CitizenServicesTab(lang = lang)
                    ProvincialSection.BUSINESS_HUB -> BusinessHubTab(
                        userDistrict = profile.district,
                        lang = lang,
                        onRunAi = { d, p -> viewModel.runToolAi(d, p) }
                    )
                    ProvincialSection.LABOUR_ZONE -> LabourWorkerZoneTab(
                        userDistrict = profile.district,
                        skilledWorkers = workers,
                        workerJobs = workerJobs,
                        onRegisterWorker = { viewModel.registerWorker(it) }
                    )
                    ProvincialSection.WOMEN_ZONE -> WomenEmpowermentTab(
                        lang = lang,
                        opportunities = opportunities
                    )
                    ProvincialSection.LIVESTOCK -> LivestockCareTab(
                        lang = lang,
                        onRunAi = { d, p -> viewModel.runToolAi(d, p) }
                    )
                    ProvincialSection.SINDH_AI -> SindhAiAssistantTab(
                        lang = lang,
                        messages = aiChat,
                        isBusy = aiBusy,
                        onSelectLang = { viewModel.setLanguage(it) },
                        onSendMessage = { txt, dom -> viewModel.sendSindhAiMessage(txt, dom) }
                    )
                    ProvincialSection.ALERTS -> SmartAlertsTab(
                        profile = profile,
                        weather = weather,
                        onSave = { viewModel.saveProfile(it) }
                    )
                }
            }
        }

        SnackbarHost(hostState = snackbar, modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp))
    }
}

private data class ServiceCardTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
private fun ExploreAllServicesGrid(
    lang: ProvincialLang,
    district: String,
    onSelectSection: (ProvincialSection) -> Unit,
    onOpenKisanZone: () -> Unit,
    onOpenTeachersStudio: () -> Unit,
    onOpenHeritage: () -> Unit
) {
    val activeTiles = listOf(
        ServiceCardTile("My Sindh Profile", "District & Role", Icons.Rounded.Person, EmeraldPrimary) { onSelectSection(ProvincialSection.MY_SINDH) },
        ServiceCardTile("My District Hub", district, Icons.Rounded.LocationCity, EmeraldDark) { onSelectSection(ProvincialSection.MY_DISTRICT) },
        ServiceCardTile("Jobs & Career", "CV • Tracker • Jobs", Icons.Rounded.Work, AjrakRed) { onSelectSection(ProvincialSection.JOBS_PORTAL) },
        ServiceCardTile("Student Zone", "STS • SPSC • AI Notes", Icons.Rounded.School, Color(0xFF1D4E89)) { onSelectSection(ProvincialSection.STUDENT_ZONE) },
        ServiceCardTile("Health & Blood", "Donors • Hospitals", Icons.Rounded.HealthAndSafety, AjrakRed) { onSelectSection(ProvincialSection.HEALTH_BLOOD) },
        ServiceCardTile("Govt Services", "CNIC • Domicile • Land", Icons.Rounded.AccountBalance, EmeraldPrimary) { onSelectSection(ProvincialSection.CITIZEN_SERVICES) },
        ServiceCardTile("Kisan Zone", "Mandi • Crop Doctor", Icons.Rounded.Agriculture, Color(0xFF9A7712), onOpenKisanZone),
        ServiceCardTile("AI Teachers Studio", "Papers • Lessons", Icons.Rounded.School, EmeraldDark, onOpenTeachersStudio),
        ServiceCardTile("Business Hub", "Invoice • P&L • AI", Icons.Rounded.BusinessCenter, Color(0xFF5D4300)) { onSelectSection(ProvincialSection.BUSINESS_HUB) },
        ServiceCardTile("Labour Zone", "Skilled Dir • Rights", Icons.Rounded.Construction, Color(0xFF6B3FA0)) { onSelectSection(ProvincialSection.LABOUR_ZONE) },
        ServiceCardTile("Women Zone", "Skills • Rights • Jobs", Icons.Rounded.Diversity1, AjrakRed) { onSelectSection(ProvincialSection.WOMEN_ZONE) },
        ServiceCardTile("Livestock Care", "Vet AI • Dairy Calc", Icons.Rounded.Pets, EmeraldPrimary) { onSelectSection(ProvincialSection.LIVESTOCK) },
        ServiceCardTile("Sindh AI Assistant", "EN | سنڌي | اردو Voice", Icons.Rounded.AutoAwesome, Color(0xFF9A7712)) { onSelectSection(ProvincialSection.SINDH_AI) },
        ServiceCardTile("Smart Alerts", "Weather & Topics", Icons.Rounded.NotificationsActive, AjrakRed) { onSelectSection(ProvincialSection.ALERTS) }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = if (lang == ProvincialLang.SD) "سڀ سنڌ جون ڊجيٽل سهولتون" else "Explore All Services (Live Modules)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = EmeraldDark
            )
        }
        activeTiles.chunked(2).forEach { pair ->
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { tile ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CreamCard,
                            border = BorderStroke(1.dp, CreamOutline),
                            modifier = Modifier.weight(1f).height(94.dp).clickable(onClick = tile.onClick)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Icon(tile.icon, contentDescription = tile.title, tint = tile.tint, modifier = Modifier.size(26.dp))
                                Column {
                                    Text(tile.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(tile.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            Text("Phase 3 Expansion Slots", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
        }
        ProvincialCatalog.phase3UpcomingModules.chunked(2).forEach { pair ->
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { (en, sd, status) ->
                        val clickableAction: (() -> Unit)? = when (en) {
                            "Culture & Heritage" -> onOpenHeritage
                            "Community Forum" -> onOpenKisanZone
                            else -> null
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (clickableAction != null) EmeraldLightContainer.copy(alpha = 0.65f) else CreamCard.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, CreamOutline),
                            modifier = Modifier.weight(1f).let { m -> if (clickableAction != null) m.clickable(onClick = clickableAction) else m }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(if (lang == ProvincialLang.SD) sd else en, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text(status, style = MaterialTheme.typography.labelSmall, color = if (clickableAction != null) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
