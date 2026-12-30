package com.example.kisan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.VideoItem
import com.example.kisan.data.KisanSectionTab
import com.example.kisan.data.MandiDateHelper
import com.example.kisan.ui.components.KisanDistrictDropdown
import com.example.kisan.ui.components.rememberKisanSpeaker
import com.example.kisan.ui.phase1.KisanCalculatorTab
import com.example.kisan.ui.phase1.KisanCalendarTab
import com.example.kisan.ui.phase1.KisanDashboardTab
import com.example.kisan.ui.phase1.KisanProfileAndQuizTab
import com.example.kisan.ui.phase1.KisanWeatherTab
import com.example.kisan.ui.phase2.KisanCropDoctorTab
import com.example.kisan.ui.phase2.KisanMandiRatesTab
import com.example.kisan.ui.phase2.KisanWaterManagementTab
import com.example.kisan.ui.phase3.KisanAcademyTab
import com.example.kisan.ui.phase3.KisanCommunityTab
import com.example.kisan.ui.phase3.KisanSupportTab
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmerald

@Composable
fun KisanZoneHostScreen(
    viewModel: KisanViewModel,
    academyVideos: List<VideoItem>,
    onBack: () -> Unit,
    onOpenLegacyDiseaseGuide: () -> Unit
) {
    BackHandler { onBack() }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val isSindhi by viewModel.isSindhi.collectAsStateWithLifecycle()
    val district by viewModel.district.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val allMandiRates by viewModel.allMandiRates.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val topFarmer by viewModel.topFarmer.collectAsStateWithLifecycle()
    val diagnosisState by viewModel.diagnosisState.collectAsStateWithLifecycle()
    val diagnosisHistory by viewModel.diagnosisHistory.collectAsStateWithLifecycle()
    val communityPosts by viewModel.communityPosts.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toast.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val speak = rememberKisanSpeaker()
    val activeDateKey = remember { MandiDateHelper.currentActiveDateKey() }
    val todayRates = remember(allMandiRates, activeDateKey) {
        allMandiRates.filter { it.dateKey == activeDateKey }
    }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .safeDrawingPadding()
            .testTag("kisan_zone_host_screen")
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("kisan_back_btn")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Agriculture,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                            Text(
                                text = if (isSindhi) "سمارٽ ڪسان زون" else "Digital Kisan Zone",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isSindhi) "فصل • موسم • منڊي • ڊاڪٽر" else "Sindh Farmer Assistant",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, GoldAccent),
                            onClick = { viewModel.toggleLanguage() },
                            modifier = Modifier.height(48.dp).testTag("kisan_lang_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    text = if (isSindhi) "EN" else "سنڌي",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.refreshAll() }, modifier = Modifier.testTag("kisan_refresh_btn")) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Kisan data", tint = GoldBright)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KisanDistrictDropdown(
                            selected = district,
                            isSindhi = isSindhi,
                            onSelect = { viewModel.selectDistrict(it) }
                        )
                        Text(
                            text = if (isSindhi) "اڄوڪو ڏينهن: $activeDateKey" else "Market Day: $activeDateKey",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    AjrakBorderStrip(height = 8.dp, backgroundColor = EmeraldDark, accentColor = GoldBright)
                }
            }

            // Section Navigation Tabs
            val allTabs = KisanSectionTab.entries
            ScrollableTabRow(
                selectedTabIndex = allTabs.indexOf(selectedTab).coerceAtLeast(0),
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                allTabs.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        text = {
                            Text(
                                text = if (isSindhi) tab.labelSd else tab.labelEn,
                                maxLines = 1,
                                fontWeight = if (selectedTab == tab) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            // Active Section Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    KisanSectionTab.DASHBOARD -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        KisanDashboardTab(
                            district = district,
                            isSindhi = isSindhi,
                            weatherState = weatherState,
                            todayRates = todayRates,
                            announcements = announcements,
                            topFarmerName = topFarmer?.fullName,
                            topFarmerPoints = topFarmer?.quizPoints ?: 0,
                            onRetryWeather = { viewModel.fetchWeatherForDistrict(district) },
                            onOpenTab = { viewModel.selectTab(it) },
                            onOpenLegacyDiseaseGuide = onOpenLegacyDiseaseGuide,
                            onSpeak = speak
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    KisanSectionTab.CALENDAR -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        KisanCalendarTab(
                            isSindhi = isSindhi,
                            personalCrops = profile.cultivatedCrops,
                            onSpeak = speak
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    KisanSectionTab.WEATHER -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        KisanWeatherTab(
                            district = district,
                            isSindhi = isSindhi,
                            weatherState = weatherState,
                            onRetry = { viewModel.fetchWeatherForDistrict(district) },
                            onSpeak = speak
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    KisanSectionTab.CALCULATOR -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        KisanCalculatorTab()
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    KisanSectionTab.CROP_DOCTOR -> KisanCropDoctorTab(
                        isSindhi = isSindhi,
                        diagnosisState = diagnosisState,
                        history = diagnosisHistory,
                        onAnalyze = { crop, symptoms, uri -> viewModel.diagnoseCrop(crop, symptoms, uri) }
                    )

                    KisanSectionTab.MANDI -> KisanMandiRatesTab(
                        selectedDistrict = district,
                        allMandiRates = allMandiRates,
                        isSindhi = isSindhi
                    )

                    KisanSectionTab.WATER -> KisanWaterManagementTab(
                        isSindhi = isSindhi,
                        announcements = announcements
                    )

                    KisanSectionTab.COMMUNITY -> KisanCommunityTab(
                        selectedDistrict = district,
                        currentUid = viewModel.currentUid,
                        isSindhi = isSindhi,
                        posts = communityPosts,
                        onCreatePost = { crop, q, uri -> viewModel.createPost(crop, q, uri) },
                        onToggleLike = { viewModel.toggleLikePost(it) },
                        onAddComment = { p, txt -> viewModel.addComment(p, txt) },
                        onMarkHelpful = { p, cid -> viewModel.markHelpful(p, cid) },
                        onReportPost = { viewModel.reportPost(it) }
                    )

                    KisanSectionTab.ACADEMY -> KisanAcademyTab(
                        isSindhi = isSindhi,
                        academyVideos = academyVideos
                    )

                    KisanSectionTab.SUPPORT -> KisanSupportTab(
                        selectedDistrict = district,
                        isSindhi = isSindhi,
                        announcements = announcements,
                        defaultFarmerName = profile.fullName,
                        onSubmitComplaint = { name, phone, cat, subj, det ->
                            viewModel.submitComplaint(name, phone, cat, subj, det)
                        }
                    )

                    KisanSectionTab.PROFILE -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        KisanProfileAndQuizTab(
                            profile = profile,
                            topFarmer = topFarmer,
                            isSindhi = isSindhi,
                            onSaveProfile = { viewModel.saveProfile(it) },
                            onCompleteQuiz = { viewModel.completeDailyQuiz(it) },
                            onCompleteWeeklyChallenge = { viewModel.toggleWeeklyChallengeDone() }
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
        )
    }
}
