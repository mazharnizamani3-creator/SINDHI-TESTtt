package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import java.util.Calendar
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppLanguage
import com.example.data.AssetContentLoader
import com.example.data.BloodDonorRepository
import com.example.data.QuizMode
import com.example.data.SubjectMcqsBankLoader
import com.example.ui.AppViewModel
import com.example.ui.components.NavRoutes
import com.example.ui.components.SindhBottomNavBar
import com.example.data.PricingFeatureItem
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminPinDialog
import com.example.kisan.ui.KisanViewModel
import com.example.kisan.ui.KisanZoneHostScreen
import com.example.provincial.data.ProvincialSection
import com.example.provincial.ui.ProvincialViewModel
import com.example.provincial.ui.screens.ProvincialHostScreen
import com.example.ui.screens.AgricultureHubScreen
import com.example.ui.screens.AiMcqGeneratorDialog
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BloodDonationScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DiscoverCareerScreen
import com.example.ui.screens.GrammarNotesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicWeatherScreen
import com.example.ui.screens.LecturesScreen
import com.example.ui.screens.LibraryHubScreen
import com.example.ui.screens.ManualPaymentDialog
import com.example.ui.screens.McqPracticeScreen
import com.example.ui.screens.OtpVerificationScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.ScienceNoteDetailScreen
import com.example.ui.screens.ScienceNotesScreen
import com.example.ui.parseSupportReports
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportCenterScreen
import com.example.ui.screens.TestDetailScreen
import com.example.ui.screens.TestsHubScreen
import com.example.ui.screens.TopicsScreen
import com.example.ui.screens.VeterinaryInfoScreen
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import android.util.Log
import com.example.data.CertificateConfigDoc
import com.example.data.PerformanceFeedbackHelper
import com.example.data.CertificateConfigStorage
import com.example.data.CertificateRankingHelper
import com.example.data.DailyWordCatalog
import com.example.data.GeminiKeyStorage
import com.example.data.GitHubContentSyncRepository
import com.example.data.GrammarNotesRepository
import com.example.data.LibraryMediaStorage
import com.example.data.LocationStorage
import com.example.data.MockScheduleDoc
import com.example.data.ADMIN_EMAIL
import com.example.data.NovelItem
import com.example.data.OpportunityCatalog
import com.example.data.PoemItem
import com.example.data.RegisteredUserRecord
import com.example.data.ScheduledExamLocalStorage
import com.example.data.ScheduledExamSubmission
import com.example.data.ScheduledMockItem
import com.example.data.ScheduledMockStorage
import com.example.data.SindhCropCatalog
import com.example.data.SmartSindhFirestoreRepository
import com.example.data.StoryItem
import com.example.data.UserProfileStorage
import com.example.data.VideoItem
import com.example.data.WeatherAlertEngine
import com.example.data.WinnerCertificateRecord
import com.example.data.attemptAutoGoogleSignIn
import com.example.data.performGoogleSignOut
import com.example.data.safeCreateCredentialManager
import com.example.data.safeGetFirebaseAuth
import com.example.ui.screens.LibraryWorldScreen
import com.example.ui.screens.NovelReaderScreen
import com.example.ui.screens.StoryReaderScreen
import com.example.ui.screens.CertificateScreen
import com.example.notifications.WeatherAlertWorker
import com.example.ui.SmartSindhCloudViewModel
import com.example.ui.components.DrawerSection
import com.example.ui.components.ScheduledTestAnnouncementDialog
import com.example.ui.components.SmartSindhDrawerContent
import com.example.ui.components.announcementDisplayKey
import com.example.ui.components.shouldShowTestAnnouncement
import com.example.ui.screens.CropDiseaseGuideScreen
import com.example.ui.screens.FolkMusicScreen
import com.example.ui.screens.JobsScholarshipsScreen
import com.example.ui.screens.MandatoryLocationSetupDialog
import com.example.ui.screens.OtaqStoriesScreen
import com.example.ui.screens.PastPapersScreen
import com.example.ui.screens.SindhHeritageScreen
import com.example.ui.screens.SmartSindhAdminScreen
import com.example.ui.screens.WeatherPrecautionsSheet
import com.example.ui.theme.SindhTestTayariTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.example.data.AdsConfig
import com.example.data.AdsConfigHolder
import com.example.ui.screens.AboutAppScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.quran.QuranBroadcastScheduler
import com.example.quran.QuranBroadcastState
import com.example.quran.QuranPlaybackManager
import com.example.teachersstudio.ui.TeacherStudioHostScreen
import com.example.teachersstudio.ui.TeacherStudioViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_OPEN_LIVE_QURAN = "extra_open_live_quran"
    }

    private var pendingOpenLiveQuranIntent by mutableStateOf(false)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_LIVE_QURAN, false)) {
            pendingOpenLiveQuranIntent = true
            intent.removeExtra(EXTRA_OPEN_LIVE_QURAN)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase + App Check before Compose / ViewModels / AI calls
        configureAppCheck(this, intent)
        AdsConfigHolder.init(this)
        if (intent?.getBooleanExtra(EXTRA_OPEN_LIVE_QURAN, false) == true) {
            pendingOpenLiveQuranIntent = true
            intent?.removeExtra(EXTRA_OPEN_LIVE_QURAN)
        }
        try {
            QuranBroadcastScheduler.scheduleAll(this)
        } catch (e: Exception) {
            Log.w("SmartSindhStartup", "QuranBroadcastScheduler fallback: ${e.message}")
        }
        try {
            enableEdgeToEdge()
        } catch (e: Exception) {
            Log.w("SmartSindhStartup", "enableEdgeToEdge fallback: ${e.message}")
        }
        var startupError: String? = null
        val appViewModel: AppViewModel? = try {
            ViewModelProvider(this)[AppViewModel::class.java]
        } catch (e: Exception) {
            Log.e("SmartSindhStartup", "AppViewModel init error", e)
            startupError = e.localizedMessage ?: "Startup error"
            null
        }
        setContent {
            if (appViewModel != null) {
                SindhTestTayariApp(
                    viewModel = appViewModel,
                    openLiveQuranRequested = pendingOpenLiveQuranIntent,
                    onConsumeOpenLiveQuranIntent = { pendingOpenLiveQuranIntent = false }
                )
            } else {
                SindhTestTayariTheme(darkTheme = false) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0B4F3A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(
                                text = "Smart Sindh",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFD4AF37),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = startupError ?: "Unable to finish initializing app data. Please restart the app.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SindhTestTayariApp(
    viewModel: AppViewModel,
    openLiveQuranRequested: Boolean = false,
    onConsumeOpenLiveQuranIntent: () -> Unit = {}
) {
    val context = LocalContext.current
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val studySummary by viewModel.studySummary.collectAsStateWithLifecycle()
    val provincialVm: ProvincialViewModel = viewModel()
    val mySindhProfile by provincialVm.profile.collectAsStateWithLifecycle()
    var provincialInitialSection by remember { mutableStateOf<ProvincialSection?>(null) }
    val allAttempts by viewModel.allAttempts.collectAsStateWithLifecycle()
    val bookmarkedQuestions by viewModel.bookmarkedQuestions.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val assetBankQuestions by viewModel.assetBankQuestions.collectAsStateWithLifecycle()
    val allLectures by viewModel.allLectures.collectAsStateWithLifecycle()
    val allScienceNotes by viewModel.allScienceNotes.collectAsStateWithLifecycle()
    val allTextbooks by viewModel.allTextbooks.collectAsStateWithLifecycle()
    val allAnnouncements by viewModel.allAnnouncements.collectAsStateWithLifecycle()
    val activeAnnouncements by viewModel.activeAnnouncements.collectAsStateWithLifecycle()
    val totalUsersCount by viewModel.totalUsersCount.collectAsStateWithLifecycle()
    val selectedNote by viewModel.selectedNote.collectAsStateWithLifecycle()
    val testsCatalogState by viewModel.testsCatalogState.collectAsStateWithLifecycle()
    val selectedExamTest by viewModel.selectedExamTest.collectAsStateWithLifecycle()
    val quizzesCatalogState by viewModel.quizzesCatalogState.collectAsStateWithLifecycle()
    val mistakeNotebook by viewModel.mistakeNotebook.collectAsStateWithLifecycle()
    val updatesBundleState by viewModel.updatesBundleState.collectAsStateWithLifecycle()
    val pricingCatalogState by viewModel.pricingCatalogState.collectAsStateWithLifecycle()
    val pendingPayments by viewModel.pendingPayments.collectAsStateWithLifecycle()
    val noteAiState by viewModel.noteAiState.collectAsStateWithLifecycle()
    val islamicWeatherState by viewModel.islamicWeatherState.collectAsStateWithLifecycle()
    val selectedLocation by viewModel.selectedLocation.collectAsStateWithLifecycle()
    val locationSearchResults by viewModel.locationSearchResults.collectAsStateWithLifecycle()
    val isSearchingLocations by viewModel.isSearchingLocations.collectAsStateWithLifecycle()
    val otpSession by viewModel.otpSession.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val authFeedback by viewModel.authFeedback.collectAsStateWithLifecycle()
    val aiTutorState by viewModel.aiTutorState.collectAsStateWithLifecycle()
    val aiExplanationState by viewModel.aiExplanationState.collectAsStateWithLifecycle()
    val aiGeneratorState by viewModel.aiGeneratorState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    var showAiGeneratorDialog by remember { mutableStateOf(false) }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var isAdminUnlocked by remember { mutableStateOf(false) }
    var dismissUpdateDialog by remember { mutableStateOf(false) }
    var guestPromptMessage by remember { mutableStateOf<String?>(null) }
    var jobsInitialTab by remember { mutableIntStateOf(0) }
    var savedProfile by remember { mutableStateOf(UserProfileStorage.loadProfile(context)) }
    var localRegisteredUsers by remember { mutableStateOf(UserProfileStorage.loadAllRegisteredUsers(context)) }
    var localExamSubmissions by remember { mutableStateOf(ScheduledExamLocalStorage.loadAll(context)) }
    var dismissedAnnouncementKey by remember {
        mutableStateOf(ScheduledExamLocalStorage.getLastDismissedAnnouncementKey(context))
    }
    var scheduledMocks by remember { mutableStateOf(ScheduledMockStorage.loadAll(context)) }
    LaunchedEffect(Unit) {
        ScheduledMockStorage.fetchFromFirestoreSafe(context) { fetched ->
            scheduledMocks = fetched
        }
    }
    val bloodDonorRepository = remember(context) { BloodDonorRepository(context) }
    val bloodDonors by bloodDonorRepository.donors.collectAsStateWithLifecycle()
    val gitHubSyncRepo = remember(context) { GitHubContentSyncRepository(context) }
    val gitHubSyncState by gitHubSyncRepo.state.collectAsStateWithLifecycle()
    var showLocationDialog by remember {
        mutableStateOf(
            try {
                !LocationStorage.isLocationSet(context)
            } catch (_: Exception) {
                false
            }
        )
    }
    var isLocationMandatory by remember { mutableStateOf(showLocationDialog) }
    var showWeatherPrecautions by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    val isGuestUser = currentUser?.isGuest == true
    val coroutineScope = rememberCoroutineScope()

    // Entertainment & Literature World (Novels, Stories, Poetry, Videos) offline-first store
    val libraryStorage = remember(context) { LibraryMediaStorage(context) }
    var libraryUserState by remember { mutableStateOf(libraryStorage.loadUserState()) }
    var libraryOverrides by remember { mutableStateOf(libraryStorage.loadOverrides()) }
    val mergedNovels = remember(libraryOverrides) { LibraryMediaStorage.mergeNovels(libraryOverrides) }
    val mergedStories = remember(libraryOverrides) { LibraryMediaStorage.mergeStories(libraryOverrides) }
    val mergedPoems = remember(libraryOverrides) { LibraryMediaStorage.mergePoems(libraryOverrides) }
    val localMergedVideos = remember(libraryOverrides) { LibraryMediaStorage.mergeVideos(libraryOverrides) }
    val dailyPoem = remember(mergedPoems) {
        if (mergedPoems.isEmpty()) null
        else {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            mergedPoems[dayOfYear % mergedPoems.size]
        }
    }
    var libraryInitialTab by remember { mutableIntStateOf(0) }
    var activeNovelReader by remember { mutableStateOf<NovelItem?>(null) }
    var activeStoryReader by remember { mutableStateOf<StoryItem?>(null) }

    val copyTextToClipboard: (String, String) -> Unit = { text, msg ->
        try {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText("Smart Sindh", text))
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to copy right now.", Toast.LENGTH_SHORT).show()
        }
    }

    val shareTextWhatsApp: (String) -> Unit = { shareText ->
        try {
            val waIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
                setPackage("com.whatsapp")
            }
            if (waIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(waIntent)
            } else {
                val fallback = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(fallback, "Share via Smart Sindh"))
            }
        } catch (_: Exception) {
            try {
                val fallback = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(fallback, "Share via Smart Sindh"))
            } catch (_: Exception) {
                Toast.makeText(context, "No sharing app found.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val formatPoemForShare: (PoemItem) -> String = { poem ->
        buildString {
            append(poem.lines)
            if (poem.meaning.isNotBlank()) {
                append("\n\n")
                append(poem.meaning)
            }
            append("\n— ")
            append(poem.poet)
            append("\n\nShared via Smart Sindh App")
        }
    }

    // Reactive Firebase Auth state — strictly guarded so missing google-services.json never crashes launch
    var firebaseUser by remember { mutableStateOf<FirebaseUser?>(null) }
    DisposableEffect(context) {
        val auth = safeGetFirebaseAuth(context)
        if (auth != null) {
            try {
                firebaseUser = auth.currentUser
            } catch (_: Exception) {
                firebaseUser = null
            }
            val listener = FirebaseAuth.AuthStateListener { a ->
                try {
                    firebaseUser = a.currentUser
                } catch (_: Exception) {
                    firebaseUser = null
                }
            }
            try {
                auth.addAuthStateListener(listener)
            } catch (_: Exception) {
                // Ignored if auth fails to attach
            }
            onDispose {
                try {
                    auth.removeAuthStateListener(listener)
                } catch (_: Exception) {
                }
            }
        } else {
            onDispose {}
        }
    }

    val signedInUid = firebaseUser?.uid
    val cloudRepo = remember(signedInUid, context) {
        if (signedInUid != null) {
            try {
                SmartSindhFirestoreRepository(context.applicationContext)
            } catch (e: Exception) {
                Log.w("SmartSindhStartup", "Firestore repository unavailable: ${e.message}")
                null
            }
        } else null
    }
    val viewModelStoreOwner = androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner.current
    val cloudViewModel: SmartSindhCloudViewModel? = remember(signedInUid, cloudRepo, viewModelStoreOwner) {
        if (signedInUid != null && cloudRepo != null && viewModelStoreOwner != null) {
            try {
                ViewModelProvider(
                    viewModelStoreOwner,
                    viewModelFactory {
                        initializer {
                            SmartSindhCloudViewModel(
                                repository = cloudRepo,
                                currentUserId = signedInUid
                            )
                        }
                    }
                )["smart_sindh_cloud_$signedInUid", SmartSindhCloudViewModel::class.java]
            } catch (e: Exception) {
                Log.w("SmartSindhStartup", "CloudViewModel init skipped: ${e.message}")
                null
            }
        } else {
            null
        }
    }

    val liveMcqs by cloudViewModel?.liveMcqDocs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val liveMcqQuestions by cloudViewModel?.liveMcqQuestions?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val liveChapters by cloudViewModel?.liveGrammarChapterDocs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val liveTopics by cloudViewModel?.liveGrammarTopicDocs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val mergedGrammarChapters by cloudViewModel?.mergedGrammarChapters?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(GrammarNotesRepository.grammarChapters) }
    val liveCrops by cloudViewModel?.liveCropDocs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val liveDiseases by cloudViewModel?.liveDiseaseDocs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val mergedCrops by cloudViewModel?.mergedCrops?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(SindhCropCatalog.defaultCrops) }
    val mockSchedule by cloudViewModel?.mockSchedule?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(MockScheduleDoc()) }
    var localCertificateConfig by remember { mutableStateOf(CertificateConfigStorage.load(context)) }
    val cloudCertificateConfig by cloudViewModel?.certificateConfig?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(CertificateConfigDoc()) }
    val effectiveCertificateConfig = remember(cloudCertificateConfig, localCertificateConfig) {
        if (cloudCertificateConfig.updatedAt != null) cloudCertificateConfig else localCertificateConfig
    }
    var selectedCertificateRecord by remember { mutableStateOf<WinnerCertificateRecord?>(null) }
    var handledCertificateDeepLink by remember { mutableStateOf<String?>(null) }
    val liveDailyWordDoc by cloudViewModel?.liveDailyWordDoc?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val activeDailyWord by cloudViewModel?.activeDailyWord?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(DailyWordCatalog.getActiveWord(null)) }
    val liveNotices by cloudViewModel?.liveNotices?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val liveOpportunities by cloudViewModel?.liveOpportunityDocs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val mergedOpportunities by cloudViewModel?.mergedOpportunities?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(OpportunityCatalog.defaultOpportunities) }
    val liveHeritageItems by cloudViewModel?.liveHeritageDocs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val mergedHeritageItems by cloudViewModel?.mergedHeritageItems?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(com.example.data.HeritageCatalog.defaultItems) }
    val liveBloodDonors by cloudViewModel?.liveBloodDonors?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val cloudAllUsers by cloudViewModel?.allUsers?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val cloudAllExamSubmissions by cloudViewModel?.allExamSubmissions?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val cloudMyExamSubmissions by cloudViewModel?.myExamSubmissions?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val cloudStatusMessage by cloudViewModel?.statusMessage?.collectAsStateWithLifecycle() ?: remember { mutableStateOf<String?>(null) }
    val cloudAiActionLogs by cloudViewModel?.aiActionLogs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val cloudMediaOverrides by cloudViewModel?.mediaOverrides?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val cloudRemarksConfig by cloudViewModel?.remarksConfig?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val cloudAdsConfig by cloudViewModel?.adsConfig?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(AdsConfig()) }
    val cloudLibraryVideos by cloudViewModel?.libraryVideos?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    var localAdsConfig by remember(context) { mutableStateOf(AdsConfig.loadLocal(context)) }
    val effectiveAdsConfig = remember(cloudAdsConfig, localAdsConfig) {
        if (cloudAdsConfig.updatedAt >= localAdsConfig.updatedAt && cloudAdsConfig.updatedAt > 0L) cloudAdsConfig else localAdsConfig
    }
    LaunchedEffect(effectiveAdsConfig) {
        AdsConfigHolder.update(effectiveAdsConfig)
    }
    val mergedVideos = remember(localMergedVideos, cloudLibraryVideos, libraryOverrides.deletedVideoIds) {
        val byId = LinkedHashMap<String, VideoItem>()
        localMergedVideos.forEach { byId[it.id] = it }
        cloudLibraryVideos
            .filterNot { it.id in libraryOverrides.deletedVideoIds }
            .forEach { byId[it.id] = it }
        byId.values.toList()
    }
    val isCloudAdmin = cloudViewModel?.isAdmin == true

    // Quran & Daily Live Broadcast global state (offline-first SharedPreferences + Firestore sync)
    var quranBroadcastState by remember(context) {
        mutableStateOf(QuranBroadcastState.loadLocal(context))
    }
    var islamicHubInitialTab by remember { mutableIntStateOf(0) }
    var autoOpenLiveQuran by remember { mutableStateOf(false) }

    LaunchedEffect(cloudRepo, context) {
        val repo = cloudRepo ?: return@LaunchedEffect
        repo.observeQuranBroadcastState()
            .catch { /* keep local mirror when offline or rules deny */ }
            .collect { remote ->
                val normalized = remote.normalized()
                quranBroadcastState = normalized
                QuranBroadcastState.saveLocal(context, normalized)
            }
    }

    DisposableEffect(cloudRepo, coroutineScope, context) {
        val callback: (Int, Int) -> Unit = { surah, ayah ->
            val updated = quranBroadcastState.copy(
                currentSurah = surah,
                currentAyah = ayah,
                lastTimestamp = System.currentTimeMillis()
            ).normalized()
            quranBroadcastState = updated
            QuranBroadcastState.saveLocal(context, updated)
            val repo = cloudRepo
            if (repo != null) {
                coroutineScope.launch {
                    repo.saveQuranBroadcastCheckpoint(surah, ayah)
                }
            }
        }
        QuranPlaybackManager.onCheckpointPersist = callback
        onDispose {
            if (QuranPlaybackManager.onCheckpointPersist === callback) {
                QuranPlaybackManager.onCheckpointPersist = null
            }
        }
    }

    LaunchedEffect(cloudRemarksConfig) {
        PerformanceFeedbackHelper.applyDynamicRemarks(cloudRemarksConfig)
    }

    LaunchedEffect(cloudAllExamSubmissions) {
        if (cloudAllExamSubmissions.isNotEmpty()) {
            localExamSubmissions = ScheduledExamLocalStorage.mergeRemote(context, cloudAllExamSubmissions)
        }
    }

    LaunchedEffect(cloudMyExamSubmissions) {
        if (cloudMyExamSubmissions.isNotEmpty()) {
            localExamSubmissions = ScheduledExamLocalStorage.mergeRemote(context, cloudMyExamSubmissions)
        }
    }

    val mergedRegisteredUsers = remember(cloudAllUsers, localRegisteredUsers) {
        val byKey = linkedMapOf<String, RegisteredUserRecord>()
        cloudAllUsers.forEach { doc ->
            val email = doc.email.trim()
            val key = email.lowercase().ifBlank { doc.userId.ifBlank { doc.id } }
            byKey[key] = RegisteredUserRecord(
                id = doc.userId.ifBlank { doc.id },
                fullName = doc.displayName.ifBlank { email.substringBefore("@") },
                email = email,
                phone = doc.phone.trim(),
                signupDateMillis = if (doc.signupDateMillis > 0L) doc.signupDateMillis else (doc.createdAt?.seconds ?: 0L) * 1000L,
                role = doc.role.ifBlank { "student" }
            )
        }
        localRegisteredUsers.forEach { local ->
            val key = local.email.trim().lowercase().ifBlank { local.id }
            val existing = byKey[key]
            if (existing == null) {
                byKey[key] = local
            } else if (existing.phone.isBlank() && local.phone.isNotBlank()) {
                byKey[key] = existing.copy(phone = local.phone)
            }
        }
        byKey.values.sortedByDescending { it.signupDateMillis }
    }

    val mergedAdminExamSubmissions = remember(cloudAllExamSubmissions, localExamSubmissions) {
        val byId = linkedMapOf<String, ScheduledExamSubmission>()
        cloudAllExamSubmissions.forEach { if (it.id.isNotBlank()) byId[it.id] = it }
        localExamSubmissions.forEach { local ->
            val existing = byId[local.id]
            val localHasMore = (local.status == "published" && existing?.status != "published") ||
                (local.certificateId.isNotBlank() && existing?.certificateId.isNullOrBlank()) ||
                (local.rankPosition in 1..3 && (existing?.rankPosition ?: 0) !in 1..3)
            if (existing == null || localHasMore) {
                byId[local.id] = local
            }
        }
        CertificateRankingHelper.enrichWithRankings(
            byId.values.sortedByDescending { it.submittedAtEpochMs }
        )
    }

    val currentEffectiveUid = signedInUid ?: currentUser?.phoneOrEmail ?: savedProfile?.email.orEmpty()
    val currentEffectiveEmail = firebaseUser?.email?.ifBlank { null }
        ?: savedProfile?.email?.ifBlank { null }
        ?: currentUser?.phoneOrEmail.orEmpty()

    val myMergedExamSubmissions = remember(cloudMyExamSubmissions, localExamSubmissions, currentEffectiveUid, currentEffectiveEmail) {
        val byId = linkedMapOf<String, ScheduledExamSubmission>()
        cloudMyExamSubmissions.forEach { if (it.id.isNotBlank()) byId[it.id] = it }
        localExamSubmissions.filter { item ->
            (currentEffectiveUid.isNotBlank() && item.userId == currentEffectiveUid) ||
                (currentEffectiveEmail.isNotBlank() && item.email.equals(currentEffectiveEmail, ignoreCase = true))
        }.forEach { local ->
            val existing = byId[local.id]
            val localHasMore = (local.status == "published" && existing?.status != "published") ||
                (local.certificateId.isNotBlank() && existing?.certificateId.isNullOrBlank()) ||
                (local.rankPosition in 1..3 && (existing?.rankPosition ?: 0) !in 1..3)
            if (existing == null || localHasMore) {
                byId[local.id] = local
            }
        }
        CertificateRankingHelper.enrichWithRankings(
            byId.values.sortedByDescending { it.submittedAtEpochMs }
        )
    }

    LaunchedEffect(quizState.pendingExamSubmission) {
        val pending = quizState.pendingExamSubmission ?: return@LaunchedEffect
        val fullName = firebaseUser?.displayName?.takeIf { it.isNotBlank() }
            ?: savedProfile?.fullName?.takeIf { it.isNotBlank() }
            ?: currentUser?.name?.takeIf { it.isNotBlank() }
            ?: "Smart Sindh Candidate"
        val email = firebaseUser?.email?.takeIf { it.isNotBlank() }
            ?: savedProfile?.email?.takeIf { it.isNotBlank() }
            ?: currentUser?.phoneOrEmail.orEmpty()
        val phone = savedProfile?.phone.orEmpty()
        val enriched = pending.copy(
            userId = currentEffectiveUid.ifBlank { "local_candidate" },
            fullName = fullName,
            email = email,
            phone = phone
        )
        localExamSubmissions = ScheduledExamLocalStorage.saveSubmission(context, enriched)
        cloudViewModel?.submitScheduledExam(enriched)
        viewModel.clearPendingExamSubmission()
    }

    LaunchedEffect(signedInUid, preferences.language, savedProfile?.phone, savedProfile?.fullName) {
        val user = firebaseUser
        if (signedInUid != null && user != null && cloudViewModel != null) {
            cloudViewModel.syncProfile(
                displayName = user.displayName ?: savedProfile?.fullName?.takeIf { it.isNotBlank() } ?: currentUser?.name ?: "Smart Sindh User",
                photoUrl = user.photoUrl?.toString(),
                langCode = if (preferences.language == AppLanguage.SINDHI) "sd" else "en",
                email = user.email.orEmpty().ifBlank { savedProfile?.email.orEmpty() },
                phone = savedProfile?.phone.orEmpty(),
                signupDateMillis = savedProfile?.signupDateMillis ?: 0L
            )
        }
    }

    LaunchedEffect(cloudStatusMessage) {
        cloudStatusMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            cloudViewModel?.clearStatus()
        }
    }

    // Startup: GitHub content sync, saved location, periodic weather alerts, POST_NOTIFICATIONS, and silent Google sign-in
    LaunchedEffect(Unit) {
        try {
            LocationStorage.loadSavedLocation(context)?.let { saved ->
                viewModel.selectLocation(saved)
            }
        } catch (e: Exception) {
            Log.w("SmartSindhStartup", "Load saved location skipped: ${e.message}")
        }

        coroutineScope.launch {
            try {
                gitHubSyncRepo.syncNow(userInitiated = false)
            } catch (e: Exception) {
                Log.w("SmartSindhStartup", "GitHub sync skipped safely: ${e.message}")
            }
        }

        try {
            WeatherAlertWorker.schedulePeriodicCheck(context)
        } catch (e: Exception) {
            Log.w("SmartSindhStartup", "Weather worker scheduling skipped: ${e.message}")
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } catch (e: Exception) {
            Log.w("SmartSindhStartup", "Notification permission check skipped: ${e.message}")
        }

        try {
            val auth = safeGetFirebaseAuth(context)
            if (auth != null && auth.currentUser == null) {
                val cm = safeCreateCredentialManager(context)
                attemptAutoGoogleSignIn(
                    context = context,
                    credentialManager = cm,
                    scope = coroutineScope,
                    onAuthSuccess = { user -> firebaseUser = user },
                    onUnauthenticated = {}
                )
            }
        } catch (e: Exception) {
            Log.w("SmartSindhStartup", "Startup auto sign-in skipped safely: ${e.message}")
        }
    }

    val activeWeatherAlert = remember(islamicWeatherState.weather, selectedLocation) {
        try {
            WeatherAlertEngine.evaluate(
                weather = islamicWeatherState.weather,
                cityFallback = selectedLocation?.nameEn ?: "Sindh"
            )
        } catch (_: Exception) {
            null
        }
    }

    val mergedRemoteMcqs = remember(liveMcqQuestions, gitHubSyncState.remoteMcqs) {
        liveMcqQuestions + gitHubSyncState.remoteMcqs
    }

    val requireSignedIn: (String, () -> Unit) -> Unit = { message, action ->
        if (isGuestUser && firebaseUser == null) {
            guestPromptMessage = message
        } else {
            action()
        }
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val questionCountsBySubject = remember(
        allQuestions,
        assetBankQuestions,
        quizzesCatalogState.bundle.quizzes,
        mergedRemoteMcqs
    ) {
        val fromQuizzes = quizzesCatalogState.bundle.quizzes.flatMap { it.questions }
        val extraRoom = allQuestions.filter { it.id !in 1..48 }
        SubjectMcqsBankLoader.deduplicate(
            mergedRemoteMcqs + fromQuizzes + extraRoom + assetBankQuestions
        )
            .groupingBy { it.subjectId }
            .eachCount()
    }

    SindhTestTayariTheme(
        darkTheme = preferences.darkMode,
        isSindhi = preferences.language == AppLanguage.SINDHI
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: NavRoutes.SPLASH

        LaunchedEffect(mergedAdminExamSubmissions, myMergedExamSubmissions, effectiveCertificateConfig) {
            val intentUri = (context as? android.app.Activity)?.intent?.data ?: return@LaunchedEffect
            if (intentUri.scheme.equals("smartsindh", ignoreCase = true) &&
                intentUri.host.equals("certificate", ignoreCase = true)
            ) {
                val certId = intentUri.lastPathSegment?.takeIf { it.isNotBlank() }
                    ?: intentUri.pathSegments.firstOrNull().orEmpty()
                if (certId.isNotBlank() && handledCertificateDeepLink != certId) {
                    val combined = (mergedAdminExamSubmissions + myMergedExamSubmissions).distinctBy { it.id }
                    val found = CertificateRankingHelper.findCertificateById(certId, combined, effectiveCertificateConfig)
                    if (found != null || combined.isNotEmpty()) {
                        selectedCertificateRecord = found
                        handledCertificateDeepLink = certId
                        (context as? android.app.Activity)?.intent?.data = null
                        navController.navigate(NavRoutes.CERTIFICATE)
                    }
                }
            }
        }

        LaunchedEffect(openLiveQuranRequested, currentRoute) {
            if (openLiveQuranRequested && currentRoute != NavRoutes.SPLASH) {
                islamicHubInitialTab = 1
                autoOpenLiveQuran = true
                onConsumeOpenLiveQuranIntent()
                if (currentRoute != NavRoutes.ISLAMIC_WEATHER) {
                    navController.navigate(NavRoutes.ISLAMIC_WEATHER) {
                        launchSingleTop = true
                    }
                }
            }
        }

        val showBottomBar = currentRoute in setOf(
            NavRoutes.HOME,
            NavRoutes.TESTS,
            NavRoutes.LIBRARY,
            NavRoutes.TOPICS,
            NavRoutes.PROFILE
        )

        val navigateTopLevel: (String) -> Unit = { target ->
            if (currentRoute != target) {
                navController.navigate(target) {
                    popUpTo(NavRoutes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val activeDrawerSection = remember(currentRoute) {
            when (currentRoute) {
                NavRoutes.HOME -> DrawerSection.HOME
                NavRoutes.PROVINCIAL_PLATFORM -> DrawerSection.EXPLORE_SERVICES
                NavRoutes.HERITAGE_EXPLORER -> DrawerSection.HERITAGE
                NavRoutes.OTAQ_STORIES -> DrawerSection.OTAQ_STORIES
                NavRoutes.FOLK_MUSIC -> DrawerSection.FOLK_MUSIC
                NavRoutes.TOPICS, NavRoutes.TESTS, NavRoutes.PRACTICE -> DrawerSection.QUIZ_MCQS
                NavRoutes.KISAN_ZONE -> DrawerSection.KISAN_ZONE
                NavRoutes.CROP_DISEASE_GUIDE -> DrawerSection.CROP_DISEASE_GUIDE
                NavRoutes.JOBS_SCHOLARSHIPS -> DrawerSection.JOBS_ALERTS
                NavRoutes.BLOOD_DONATION -> DrawerSection.BLOOD_DONATION
                NavRoutes.AI_TUTOR -> DrawerSection.AI_TUTOR
                NavRoutes.TEACHERS_STUDIO -> DrawerSection.TEACHERS_STUDIO
                NavRoutes.PROFILE -> DrawerSection.PROFILE_LOCATION
                NavRoutes.SUPPORT_CENTER -> DrawerSection.HELP_SUPPORT
                else -> DrawerSection.HOME
            }
        }
        val effectiveApiKey = remember(preferences.geminiApiKey) {
            preferences.geminiApiKey.ifBlank { GeminiKeyStorage.loadApiKey(context) }
        }

        LaunchedEffect(effectiveApiKey) {
            if (preferences.geminiApiKey.isBlank() && effectiveApiKey.isNotBlank()) {
                viewModel.saveGeminiApiKey(effectiveApiKey)
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = currentRoute == NavRoutes.HOME,
            drawerContent = {
                SmartSindhDrawerContent(
                    userName = firebaseUser?.displayName ?: currentUser?.name ?: "Welcome Explorer",
                    selectedSection = activeDrawerSection,
                    onSelectSection = { section ->
                        coroutineScope.launch { drawerState.close() }
                        when (section) {
                            DrawerSection.HOME -> navigateTopLevel(NavRoutes.HOME)
                            DrawerSection.EXPLORE_SERVICES -> {
                                provincialInitialSection = ProvincialSection.EXPLORE_HUB
                                navController.navigate(NavRoutes.PROVINCIAL_PLATFORM)
                            }
                            DrawerSection.SINDH_AI -> {
                                provincialInitialSection = ProvincialSection.SINDH_AI
                                navController.navigate(NavRoutes.PROVINCIAL_PLATFORM)
                            }
                            DrawerSection.HERITAGE -> navController.navigate(NavRoutes.HERITAGE_EXPLORER)
                            DrawerSection.OTAQ_STORIES -> navController.navigate(NavRoutes.OTAQ_STORIES)
                            DrawerSection.FOLK_MUSIC -> navController.navigate(NavRoutes.FOLK_MUSIC)
                            DrawerSection.QUIZ_MCQS -> navigateTopLevel(NavRoutes.TOPICS)
                            DrawerSection.KISAN_ZONE -> navController.navigate(NavRoutes.KISAN_ZONE)
                            DrawerSection.CROP_DISEASE_GUIDE -> navController.navigate(NavRoutes.CROP_DISEASE_GUIDE)
                            DrawerSection.JOBS_ALERTS -> {
                                jobsInitialTab = 0
                                navController.navigate(NavRoutes.JOBS_SCHOLARSHIPS)
                            }
                            DrawerSection.BLOOD_DONATION -> navController.navigate(NavRoutes.BLOOD_DONATION)
                            DrawerSection.AI_TUTOR -> navController.navigate(NavRoutes.AI_TUTOR)
                            DrawerSection.TEACHERS_STUDIO -> navController.navigate(NavRoutes.TEACHERS_STUDIO)
                            DrawerSection.PROFILE_LOCATION -> navigateTopLevel(NavRoutes.PROFILE)
                            DrawerSection.HELP_SUPPORT -> navController.navigate(NavRoutes.SUPPORT_CENTER)
                        }
                    }
                )
            }
        ) {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.SPLASH,
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                    popExitTransition = { fadeOut(animationSpec = tween(180)) }
                ) {
                    composable(NavRoutes.SPLASH) {
                        SplashScreen(
                            language = preferences.language,
                            onTimeout = {
                                val target = if (preferences.isLoggedIn) NavRoutes.HOME else NavRoutes.AUTH
                                navController.navigate(target) {
                                    popUpTo(NavRoutes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.AUTH) {
                        AuthScreen(
                            language = preferences.language,
                            feedback = authFeedback,
                            onGoogleAuthSuccess = { user ->
                                firebaseUser = user
                                val gName = user.displayName?.takeIf { it.isNotBlank() }
                                    ?: user.email?.substringBefore("@").orEmpty()
                                val gEmail = user.email.orEmpty()
                                val gRole = if (gEmail.equals(ADMIN_EMAIL, ignoreCase = true)) "admin" else "student"
                                UserProfileStorage.saveProfile(
                                    context = context,
                                    fullName = gName,
                                    email = gEmail,
                                    role = gRole
                                )
                                savedProfile = UserProfileStorage.loadProfile(context)
                                localRegisteredUsers = UserProfileStorage.loadAllRegisteredUsers(context)
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(NavRoutes.AUTH) { inclusive = true }
                                }
                            },
                            onLogin = { id, pass ->
                                val cleanId = id.trim()
                                val auth = if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
                                    safeGetFirebaseAuth(context)
                                } else null
                                if (auth != null && android.util.Patterns.EMAIL_ADDRESS.matcher(cleanId).matches()) {
                                    viewModel.setAuthLoading(true)
                                    try {
                                        auth.signInWithEmailAndPassword(cleanId, pass)
                                            .addOnSuccessListener { result ->
                                                val user = result.user
                                                firebaseUser = user
                                                val resolvedName = user?.displayName?.takeIf { it.isNotBlank() }
                                                    ?: savedProfile?.fullName?.takeIf { it.isNotBlank() }
                                                    ?: cleanId.substringBefore("@")
                                                val role = if (cleanId.equals(ADMIN_EMAIL, ignoreCase = true)) "admin" else "student"
                                                UserProfileStorage.saveProfile(
                                                    context = context,
                                                    fullName = resolvedName,
                                                    email = cleanId,
                                                    role = role
                                                )
                                                savedProfile = UserProfileStorage.loadProfile(context)
                                                localRegisteredUsers = UserProfileStorage.loadAllRegisteredUsers(context)
                                                viewModel.setAuthLoading(false)
                                                navController.navigate(NavRoutes.HOME) {
                                                    popUpTo(NavRoutes.AUTH) { inclusive = true }
                                                }
                                            }
                                            .addOnFailureListener { fbErr ->
                                                viewModel.setAuthLoading(false)
                                                viewModel.login(cleanId, pass) {
                                                    val fallbackName = savedProfile?.fullName?.takeIf { it.isNotBlank() }
                                                        ?: cleanId.substringBefore("@")
                                                    val role = if (cleanId.equals(ADMIN_EMAIL, ignoreCase = true)) "admin" else "student"
                                                    UserProfileStorage.saveProfile(
                                                        context = context,
                                                        fullName = fallbackName,
                                                        email = cleanId,
                                                        role = role
                                                    )
                                                    savedProfile = UserProfileStorage.loadProfile(context)
                                                    localRegisteredUsers = UserProfileStorage.loadAllRegisteredUsers(context)
                                                    navController.navigate(NavRoutes.HOME) {
                                                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                                                    }
                                                }
                                                if (fbErr.localizedMessage?.isNotBlank() == true) {
                                                    Log.w("SmartSindhAuth", "Firebase sign-in fallback: ${fbErr.localizedMessage}")
                                                }
                                            }
                                    } catch (_: Exception) {
                                        viewModel.setAuthLoading(false)
                                        viewModel.login(cleanId, pass) {
                                            navController.navigate(NavRoutes.HOME) {
                                                popUpTo(NavRoutes.AUTH) { inclusive = true }
                                            }
                                        }
                                    }
                                } else {
                                    viewModel.login(cleanId, pass) {
                                        val fallbackName = savedProfile?.fullName?.takeIf { it.isNotBlank() }
                                            ?: cleanId.substringBefore("@")
                                        val role = if (cleanId.equals(ADMIN_EMAIL, ignoreCase = true)) "admin" else "student"
                                        UserProfileStorage.saveProfile(
                                            context = context,
                                            fullName = fallbackName,
                                            email = cleanId,
                                            role = role
                                        )
                                        savedProfile = UserProfileStorage.loadProfile(context)
                                        localRegisteredUsers = UserProfileStorage.loadAllRegisteredUsers(context)
                                        navController.navigate(NavRoutes.HOME) {
                                            popUpTo(NavRoutes.AUTH) { inclusive = true }
                                        }
                                    }
                                }
                            },
                            onRegister = { name, id, phone, pass ->
                                val cleanEmail = id.trim().lowercase()
                                val cleanPhone = phone.trim()
                                val cleanName = name.trim()
                                val signupNow = System.currentTimeMillis()
                                val role = if (cleanEmail.equals(ADMIN_EMAIL, ignoreCase = true)) "admin" else "student"
                                val auth = if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
                                    safeGetFirebaseAuth(context)
                                } else null
                                if (auth == null) {
                                    viewModel.register(cleanName, cleanEmail, pass) {
                                        UserProfileStorage.saveProfile(
                                            context = context,
                                            fullName = cleanName,
                                            email = cleanEmail,
                                            phone = cleanPhone,
                                            signupDateMillis = signupNow,
                                            role = role
                                        )
                                        savedProfile = UserProfileStorage.loadProfile(context)
                                        localRegisteredUsers = UserProfileStorage.loadAllRegisteredUsers(context)
                                    }
                                } else {
                                    viewModel.setAuthLoading(true)
                                    try {
                                        auth.createUserWithEmailAndPassword(cleanEmail, pass)
                                            .addOnSuccessListener { result ->
                                                val user = result.user
                                                if (user != null) {
                                                    try {
                                                        val profileUpdates = UserProfileChangeRequest.Builder()
                                                            .setDisplayName(cleanName)
                                                            .build()
                                                        user.updateProfile(profileUpdates)
                                                    } catch (_: Exception) { }
                                                    try {
                                                        user.sendEmailVerification()
                                                    } catch (_: Exception) { }
                                                    UserProfileStorage.saveProfile(
                                                        context = context,
                                                        fullName = cleanName,
                                                        email = cleanEmail,
                                                        phone = cleanPhone,
                                                        signupDateMillis = signupNow,
                                                        role = role
                                                    )
                                                    savedProfile = UserProfileStorage.loadProfile(context)
                                                    localRegisteredUsers = UserProfileStorage.loadAllRegisteredUsers(context)
                                                    try {
                                                        auth.signOut()
                                                    } catch (_: Exception) { }
                                                    firebaseUser = null
                                                    viewModel.setAuthLoading(false)
                                                    viewModel.setAuthSuccess("Account created successfully! Please log in.")
                                                    Toast.makeText(
                                                        context,
                                                        "Account created! Verification email sent to $cleanEmail.",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                } else {
                                                    viewModel.setAuthLoading(false)
                                                    viewModel.setAuthError("Unable to create account right now.")
                                                }
                                            }
                                            .addOnFailureListener { e ->
                                                viewModel.setAuthLoading(false)
                                                viewModel.setAuthError(e.localizedMessage ?: "Sign up failed. Please try again.")
                                            }
                                    } catch (e: Exception) {
                                        viewModel.setAuthLoading(false)
                                        viewModel.setAuthError(e.localizedMessage ?: "Unable to create account right now.")
                                    }
                                }
                            },
                            onGuestLogin = {
                                viewModel.loginAsGuest {
                                    navController.navigate(NavRoutes.HOME) {
                                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                                    }
                                }
                            },
                            onForgotPasswordEmail = { email, done ->
                                val cleanEmail = email.trim()
                                val auth = if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
                                    safeGetFirebaseAuth(context)
                                } else null
                                if (auth != null) {
                                    try {
                                        auth.sendPasswordResetEmail(cleanEmail)
                                            .addOnSuccessListener {
                                                done("Password reset email sent to $cleanEmail")
                                            }
                                            .addOnFailureListener { e ->
                                                done(e.localizedMessage ?: "Unable to send reset email.")
                                            }
                                    } catch (e: Exception) {
                                        done(e.localizedMessage ?: "Unable to send reset email.")
                                    }
                                } else {
                                    viewModel.sendForgotPasswordEmail(cleanEmail, done)
                                }
                            },
                            onToggleLanguage = {
                                val next = if (preferences.language == AppLanguage.SINDHI) {
                                    AppLanguage.ENGLISH
                                } else {
                                    AppLanguage.SINDHI
                                }
                                viewModel.setLanguage(next)
                            },
                            onClearError = { viewModel.clearAuthError() }
                        )
                    }

                    composable(NavRoutes.OTP_VERIFY) {
                        OtpVerificationScreen(
                            language = preferences.language,
                            session = otpSession,
                            onVerify = { code ->
                                viewModel.verifyOtpCode(code) {
                                    navController.navigate(NavRoutes.HOME) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            },
                            onResend = { viewModel.resendOtpCode() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.HOME) {
                        HomeScreen(
                            language = preferences.language,
                            studySummary = studySummary,
                            bookmarkedCount = bookmarkedQuestions.size,
                            lecturesCount = allLectures.size,
                            scienceNotesCount = allScienceNotes.size,
                            activeAnnouncements = activeAnnouncements,
                            liveNotices = liveNotices,
                            opportunities = mergedOpportunities,
                            dailyWord = activeDailyWord,
                            mockSchedule = mockSchedule,
                            islamicWeatherState = islamicWeatherState,
                            selectedLocation = selectedLocation,
                            isAdminUser = isCloudAdmin || isAdminUnlocked,
                            userName = firebaseUser?.displayName?.takeIf { it.isNotBlank() }
                                ?: savedProfile?.fullName?.takeIf { it.isNotBlank() }
                                ?: currentUser?.name?.takeIf { it.isNotBlank() && !it.equals("Guest", ignoreCase = true) },
                            isGuest = false,
                            grammarChaptersCount = mergedGrammarChapters.size,
                            totalMcqsCount = allQuestions.size + mergedRemoteMcqs.size,
                            activeWeatherAlert = activeWeatherAlert,
                            isGitHubSyncing = gitHubSyncState.isSyncing,
                            showTestAnnouncementBanner = shouldShowTestAnnouncement(mockSchedule, System.currentTimeMillis()),
                            myExamSubmissions = myMergedExamSubmissions,
                            onOpenScheduledTest = {
                                viewModel.startScheduledMockTest100(
                                    extraCloudQuestions = mergedRemoteMcqs,
                                    totalTarget = mockSchedule.totalQuestions.toInt(),
                                    perQuestionSec = mockSchedule.durationPerQuestionSec.toInt(),
                                    titleSd = mockSchedule.titleSd,
                                    titleEn = mockSchedule.titleEn,
                                    isScheduledExamMode = true,
                                    scheduledMockId = mockSchedule.id.ifBlank { "default_scheduled_mock" },
                                    scheduledResultDateLabel = mockSchedule.resultDateTimeLabel
                                ) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenCertificate = { certId ->
                                val combined = (myMergedExamSubmissions + mergedAdminExamSubmissions).distinctBy { it.id }
                                selectedCertificateRecord = CertificateRankingHelper.findCertificateById(
                                    certificateId = certId,
                                    submissions = combined,
                                    config = effectiveCertificateConfig
                                )
                                navController.navigate(NavRoutes.CERTIFICATE)
                            },
                            onSyncGitHub = {
                                coroutineScope.launch {
                                    try {
                                        val result = gitHubSyncRepo.syncNow(userInitiated = true)
                                        result.statusMessage?.let { msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Sync skipped — using cached study material.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            onOpenWeatherPrecautions = { showWeatherPrecautions = true },
                            onOpenLocationPicker = {
                                isLocationMandatory = false
                                showLocationDialog = true
                            },
                            onOpenMcqs = { navigateTopLevel(NavRoutes.TOPICS) },
                            onOpenQuickQuiz = {
                                viewModel.startQuickQuiz25(extraCloudQuestions = mergedRemoteMcqs) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenMockTest = {
                                viewModel.startScheduledMockTest100(
                                    extraCloudQuestions = mergedRemoteMcqs,
                                    totalTarget = mockSchedule.totalQuestions.toInt(),
                                    perQuestionSec = mockSchedule.durationPerQuestionSec.toInt(),
                                    titleSd = mockSchedule.titleSd,
                                    titleEn = mockSchedule.titleEn,
                                    isScheduledExamMode = true,
                                    scheduledMockId = mockSchedule.id.ifBlank { "default_scheduled_mock" },
                                    scheduledResultDateLabel = mockSchedule.resultDateTimeLabel
                                ) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenPastPapers = {
                                navController.navigate(NavRoutes.PAST_PAPERS)
                            },
                            onOpenTestsHub = { navigateTopLevel(NavRoutes.TESTS) },
                            onOpenJobsScholarships = { tab ->
                                jobsInitialTab = tab
                                navController.navigate(NavRoutes.JOBS_SCHOLARSHIPS)
                            },
                            onOpenHeritage = { navController.navigate(NavRoutes.HERITAGE_EXPLORER) },
                            onOpenGrammarNotes = { navController.navigate(NavRoutes.GRAMMAR_NOTES) },
                            onOpenAgriculture = { navController.navigate(NavRoutes.KISAN_ZONE) },
                            onOpenCropScanner = { navController.navigate(NavRoutes.CROP_SCANNER) },
                            onOpenIslamicWeather = {
                                islamicHubInitialTab = 0
                                autoOpenLiveQuran = false
                                navController.navigate(NavRoutes.ISLAMIC_WEATHER)
                            },
                            quranBroadcastState = quranBroadcastState,
                            onOpenLiveQuran = {
                                islamicHubInitialTab = 1
                                autoOpenLiveQuran = true
                                navController.navigate(NavRoutes.ISLAMIC_WEATHER)
                            },
                            onOpenCalendar = { navController.navigate(NavRoutes.CALENDAR) },
                            onOpenAiTutor = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "AI استاد استعمال ڪرڻ لاءِ مهرباني ڪري مفت اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Please sign in or create a free account to chat with AI Ustad."
                                    }
                                ) { navController.navigate(NavRoutes.AI_TUTOR) }
                            },
                            onOpenBloodDonation = { navController.navigate(NavRoutes.BLOOD_DONATION) },
                            onOpenTeachersStudio = { navController.navigate(NavRoutes.TEACHERS_STUDIO) },
                            userDistrict = mySindhProfile.district,
                            userProfession = mySindhProfile.profession,
                            onOpenProvincialPlatform = { sectionName ->
                                provincialInitialSection = ProvincialSection.entries.firstOrNull { it.name == sectionName } ?: ProvincialSection.EXPLORE_HUB
                                navController.navigate(NavRoutes.PROVINCIAL_PLATFORM)
                            },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) },
                            onOpenAdmin = { navController.navigate(NavRoutes.ADMIN_DASHBOARD) },
                            onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                            onToggleLanguage = {
                                val next = if (preferences.language == AppLanguage.SINDHI) {
                                    AppLanguage.ENGLISH
                                } else {
                                    AppLanguage.SINDHI
                                }
                                viewModel.setLanguage(next)
                            },
                            dailyPoem = dailyPoem,
                            isDailyPoemBookmarked = dailyPoem?.id in libraryUserState.bookmarkedPoemIds,
                            onToggleDailyPoemBookmark = { id ->
                                val nextSet = libraryUserState.bookmarkedPoemIds.toMutableSet().apply {
                                    if (!add(id)) remove(id)
                                }
                                val updated = libraryUserState.copy(bookmarkedPoemIds = nextSet)
                                libraryUserState = updated
                                libraryStorage.saveUserState(updated)
                            },
                            onCopyPoem = { poem ->
                                copyTextToClipboard(formatPoemForShare(poem), "Verse copied!")
                            },
                            onSharePoem = { poem ->
                                shareTextWhatsApp(formatPoemForShare(poem))
                            },
                            onOpenPoetryTab = {
                                libraryInitialTab = 2
                                navigateTopLevel(NavRoutes.LIBRARY)
                            }
                        )
                    }

                    composable(NavRoutes.TESTS) {
                        TestsHubScreen(
                            language = preferences.language,
                            pastPapersCount = viewModel.pastPapers.size,
                            catalogState = testsCatalogState,
                            scheduledMocks = scheduledMocks,
                            onJoinScheduledMock = { mockItem ->
                                val perQ = ((mockItem.durationMinutes * 60) / mockItem.questionCount.coerceAtLeast(1))
                                    .coerceIn(15, 90)
                                viewModel.startScheduledMockTest100(
                                    extraCloudQuestions = mergedRemoteMcqs,
                                    totalTarget = mockItem.questionCount,
                                    perQuestionSec = perQ,
                                    titleSd = mockItem.title,
                                    titleEn = mockItem.title,
                                    isScheduledExamMode = true,
                                    scheduledMockId = mockItem.id.ifBlank { "default_scheduled_mock" },
                                    scheduledResultDateLabel = mockSchedule.resultDateTimeLabel
                                ) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onRefreshCatalog = { viewModel.refreshTestsCatalog(showToastOnDone = true) },
                            onOpenTestDetail = { testItem ->
                                viewModel.selectExamTest(testItem)
                                navController.navigate(NavRoutes.TEST_DETAIL)
                            },
                            onStartDailyQuiz = {
                                viewModel.startQuickQuiz25(extraCloudQuestions = mergedRemoteMcqs) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenMockTest = {
                                viewModel.startScheduledMockTest100(
                                    extraCloudQuestions = mergedRemoteMcqs,
                                    totalTarget = mockSchedule.totalQuestions.toInt(),
                                    perQuestionSec = mockSchedule.durationPerQuestionSec.toInt(),
                                    titleSd = mockSchedule.titleSd,
                                    titleEn = mockSchedule.titleEn,
                                    isScheduledExamMode = true,
                                    scheduledMockId = mockSchedule.id.ifBlank { "default_scheduled_mock" },
                                    scheduledResultDateLabel = mockSchedule.resultDateTimeLabel
                                ) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenPastPapers = {
                                navController.navigate(NavRoutes.PAST_PAPERS)
                            },
                            onOpenAiGenerator = {
                                viewModel.clearAiGeneratorError()
                                showAiGeneratorDialog = true
                            },
                            onOpenCategory = { category ->
                                viewModel.startCategoryQuiz(category) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            }
                        )
                    }

                    composable(NavRoutes.TEST_DETAIL) {
                        val activeTest = selectedExamTest
                            ?: testsCatalogState.bundle.categories.firstOrNull()?.tests?.firstOrNull()
                        if (activeTest != null) {
                            TestDetailScreen(
                                language = preferences.language,
                                test = activeTest,
                                onBack = { navController.popBackStack() },
                                onStartCategoryQuiz = { category ->
                                    viewModel.startCategoryQuiz(category) {
                                        navController.navigate(NavRoutes.PRACTICE)
                                    }
                                },
                                onOpenSubjectQuiz = { subject ->
                                    viewModel.startSubjectQuiz(subject) {
                                        navController.navigate(NavRoutes.PRACTICE)
                                    }
                                },
                                onOpenScienceNotes = { navController.navigate(NavRoutes.SCIENCE_NOTES) },
                                onOpenPastPapersQuiz = {
                                    viewModel.startModeQuiz(QuizMode.PAST_PAPERS) {
                                        navController.navigate(NavRoutes.PRACTICE)
                                    }
                                },
                                allQuestions = allQuestions,
                                mockQuizzes = quizzesCatalogState.bundle.quizzes,
                                onToggleBookmark = { id, isBookmarked ->
                                    viewModel.toggleBookmarkById(id, isBookmarked)
                                },
                                isSyncing = quizzesCatalogState.isSyncing,
                                parseError = quizzesCatalogState.parseError,
                                onRefresh = { viewModel.refreshQuizzesCatalog(showToastOnDone = true, forceRefresh = true) }
                            )
                        }
                    }

                    composable(NavRoutes.LIBRARY) {
                        LibraryWorldScreen(
                            language = preferences.language,
                            initialTab = libraryInitialTab,
                            novels = mergedNovels,
                            stories = mergedStories,
                            poems = mergedPoems,
                            videos = mergedVideos,
                            userState = libraryUserState,
                            scienceNotesCount = allScienceNotes.size,
                            lecturesCount = allLectures.size,
                            bookmarkedMcqsCount = bookmarkedQuestions.size,
                            onOpenNovel = { novel -> activeNovelReader = novel },
                            onOpenStory = { story -> activeStoryReader = story },
                            onToggleNovelBookmark = { id ->
                                val nextSet = libraryUserState.bookmarkedNovelIds.toMutableSet().apply {
                                    if (!add(id)) remove(id)
                                }
                                val updated = libraryUserState.copy(bookmarkedNovelIds = nextSet)
                                libraryUserState = updated
                                libraryStorage.saveUserState(updated)
                            },
                            onToggleStoryBookmark = { id ->
                                val nextSet = libraryUserState.bookmarkedStoryIds.toMutableSet().apply {
                                    if (!add(id)) remove(id)
                                }
                                val updated = libraryUserState.copy(bookmarkedStoryIds = nextSet)
                                libraryUserState = updated
                                libraryStorage.saveUserState(updated)
                            },
                            onToggleStoryLike = { id ->
                                val nextSet = libraryUserState.likedStoryIds.toMutableSet().apply {
                                    if (!add(id)) remove(id)
                                }
                                val updated = libraryUserState.copy(likedStoryIds = nextSet)
                                libraryUserState = updated
                                libraryStorage.saveUserState(updated)
                            },
                            onTogglePoemBookmark = { id ->
                                val nextSet = libraryUserState.bookmarkedPoemIds.toMutableSet().apply {
                                    if (!add(id)) remove(id)
                                }
                                val updated = libraryUserState.copy(bookmarkedPoemIds = nextSet)
                                libraryUserState = updated
                                libraryStorage.saveUserState(updated)
                            },
                            onCopyPoem = { poem ->
                                copyTextToClipboard(formatPoemForShare(poem), "Verse copied!")
                            },
                            onSharePoemWhatsApp = { poem ->
                                shareTextWhatsApp(formatPoemForShare(poem))
                            },
                            onOpenScienceNotes = { navController.navigate(NavRoutes.SCIENCE_NOTES) },
                            onOpenGrammarNotes = { navController.navigate(NavRoutes.GRAMMAR_NOTES) },
                            onOpenLectures = { navController.navigate(NavRoutes.LECTURES) },
                            onOpenBookmarks = { navController.navigate(NavRoutes.BOOKMARKS) },
                            onOpenIslamicWeather = {
                                islamicHubInitialTab = 0
                                autoOpenLiveQuran = false
                                navController.navigate(NavRoutes.ISLAMIC_WEATHER)
                            },
                            onOpenAiTutor = { navController.navigate(NavRoutes.AI_TUTOR) }
                        )
                    }

                    composable(NavRoutes.SUPPORT_CENTER) {
                        val savedReports = remember(preferences.supportReportsJson) {
                            parseSupportReports(preferences.supportReportsJson)
                        }
                        SupportCenterScreen(
                            language = preferences.language,
                            supportEmail = preferences.supportEmail,
                            supportWhatsapp = preferences.supportWhatsapp,
                            savedReports = savedReports,
                            onBack = { navController.popBackStack() },
                            onSubmitReport = { category, reference, message ->
                                viewModel.submitSupportReport(category, reference, message)
                            },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    composable(NavRoutes.SCIENCE_NOTES) {
                        ScienceNotesScreen(
                            language = preferences.language,
                            notes = allScienceNotes,
                            textbooks = allTextbooks,
                            hasRemoteUrl = preferences.remoteNotesUrl.startsWith("https://"),
                            onBack = { navController.popBackStack() },
                            onSyncRemote = {
                                viewModel.syncRemoteNotes(preferences.remoteNotesUrl) { msg ->
                                    viewModel.showToast(msg)
                                }
                            },
                            onOpenNote = { note ->
                                viewModel.selectScienceNote(note)
                                navController.navigate(NavRoutes.SCIENCE_NOTE_DETAIL)
                            }
                        )
                    }

                    composable(NavRoutes.SCIENCE_NOTE_DETAIL) {
                        val note = selectedNote ?: allScienceNotes.firstOrNull()
                        if (note != null) {
                            ScienceNoteDetailScreen(
                                language = preferences.language,
                                note = note,
                                aiState = noteAiState,
                                hasApiKey = preferences.geminiApiKey.isNotBlank(),
                                onBack = { navController.popBackStack() },
                                onExplainWithAi = { viewModel.explainScienceNoteWithAi(it) },
                                onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) }
                            )
                        }
                    }

                    composable(NavRoutes.ISLAMIC_WEATHER) {
                        IslamicWeatherScreen(
                            language = preferences.language,
                            selectedCity = preferences.selectedCity,
                            state = islamicWeatherState,
                            onSelectCity = { viewModel.selectSindhCity(it) },
                            onRefresh = { viewModel.refreshIslamicWeather(preferences.selectedCity) },
                            onBack = { navController.popBackStack() },
                            selectedLocation = selectedLocation,
                            searchResults = locationSearchResults,
                            isSearchingLocations = isSearchingLocations,
                            onSearchLocations = { viewModel.searchLocations(it) },
                            onSelectLocation = { viewModel.selectLocation(it) },
                            onClearSearch = { viewModel.clearLocationSearchResults() },
                            dailyHadiths = updatesBundleState.dailyHadiths,
                            initialTabIndex = islamicHubInitialTab,
                            quranBroadcastState = quranBroadcastState,
                            autoOpenLiveQuran = autoOpenLiveQuran,
                            onConsumeAutoOpenLiveQuran = { autoOpenLiveQuran = false }
                        )
                    }

                    composable(NavRoutes.CALENDAR) {
                        CalendarScreen(
                            language = preferences.language,
                            hijriOverride = islamicWeatherState.prayers?.hijriDate,
                            events = updatesBundleState.calendarEvents,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.DISCOVER_HUB) {
                        DiscoverCareerScreen(
                            language = preferences.language,
                            initialTab = 0,
                            isGuest = isGuestUser,
                            userName = currentUser?.name,
                            updatesBundle = updatesBundleState,
                            pricingState = pricingCatalogState,
                            pendingPayments = pendingPayments,
                            onBack = { navController.popBackStack() },
                            onRefreshRemote = { viewModel.refreshUpdatesAndPricing(showToastOnDone = true) },
                            onOpenVeterinary = { navController.navigate(NavRoutes.VETERINARY_INFO) },
                            onOpenAgriculture = { navController.navigate(NavRoutes.AGRICULTURE_HUB) },
                            onRequireSignIn = { msg -> guestPromptMessage = msg },
                            onSubmitPayment = { feature, method, txnId, done ->
                                viewModel.submitManualPayment(feature, method, txnId, done)
                            },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    composable(NavRoutes.CAREER_HUB) {
                        DiscoverCareerScreen(
                            language = preferences.language,
                            initialTab = 1,
                            isGuest = isGuestUser,
                            userName = currentUser?.name,
                            updatesBundle = updatesBundleState,
                            pricingState = pricingCatalogState,
                            pendingPayments = pendingPayments,
                            onBack = { navController.popBackStack() },
                            onRefreshRemote = { viewModel.refreshUpdatesAndPricing(showToastOnDone = true) },
                            onOpenVeterinary = { navController.navigate(NavRoutes.VETERINARY_INFO) },
                            onOpenAgriculture = { navController.navigate(NavRoutes.AGRICULTURE_HUB) },
                            onRequireSignIn = { msg -> guestPromptMessage = msg },
                            onSubmitPayment = { feature, method, txnId, done ->
                                viewModel.submitManualPayment(feature, method, txnId, done)
                            },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    composable(NavRoutes.PRICING_PLANS) {
                        DiscoverCareerScreen(
                            language = preferences.language,
                            initialTab = 2,
                            isGuest = isGuestUser,
                            userName = currentUser?.name,
                            updatesBundle = updatesBundleState,
                            pricingState = pricingCatalogState,
                            pendingPayments = pendingPayments,
                            onBack = { navController.popBackStack() },
                            onRefreshRemote = { viewModel.refreshUpdatesAndPricing(showToastOnDone = true) },
                            onOpenVeterinary = { navController.navigate(NavRoutes.VETERINARY_INFO) },
                            onOpenAgriculture = { navController.navigate(NavRoutes.AGRICULTURE_HUB) },
                            onRequireSignIn = { msg -> guestPromptMessage = msg },
                            onSubmitPayment = { feature, method, txnId, done ->
                                viewModel.submitManualPayment(feature, method, txnId, done)
                            },
                            onShowToast = { viewModel.showToast(it) }
                        )
                    }

                    composable(NavRoutes.VETERINARY_INFO) {
                        val vetFeature = pricingCatalogState.bundle.features.firstOrNull { it.id == "veterinary_info" }
                        VeterinaryInfoScreen(
                            language = preferences.language,
                            feature = vetFeature,
                            onBack = { navController.popBackStack() },
                            onUnlockClick = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "سڀ مفت اوزار کولڻ لاءِ صرف مفت اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Sign up or log in for free to unlock all Smart Sindh tools."
                                    }
                                ) {}
                            }
                        )
                    }

                    composable(NavRoutes.AGRICULTURE_HUB) {
                        val agriFeature = pricingCatalogState.bundle.features.firstOrNull { it.id == "agriculture_hub" }
                        AgricultureHubScreen(
                            language = preferences.language,
                            feature = agriFeature,
                            crops = mergedCrops,
                            geminiApiKey = effectiveApiKey,
                            autoLaunchScanner = false,
                            onBack = { navController.popBackStack() },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) },
                            onOpenDiseaseGuide = { navController.navigate(NavRoutes.CROP_DISEASE_GUIDE) },
                            onUpgradeClick = {}
                        )
                    }

                    composable(NavRoutes.CROP_SCANNER) {
                        val agriFeature = pricingCatalogState.bundle.features.firstOrNull { it.id == "agriculture_hub" }
                        AgricultureHubScreen(
                            language = preferences.language,
                            feature = agriFeature,
                            crops = mergedCrops,
                            geminiApiKey = effectiveApiKey,
                            autoLaunchScanner = true,
                            onBack = { navController.popBackStack() },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) },
                            onOpenDiseaseGuide = { navController.navigate(NavRoutes.CROP_DISEASE_GUIDE) },
                            onUpgradeClick = {}
                        )
                    }

                    composable(NavRoutes.CROP_DISEASE_GUIDE) {
                        CropDiseaseGuideScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.OTAQ_STORIES) {
                        OtaqStoriesScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.FOLK_MUSIC) {
                        FolkMusicScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.GRAMMAR_NOTES) {
                        GrammarNotesScreen(
                            language = preferences.language,
                            chapters = mergedGrammarChapters,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.JOBS_SCHOLARSHIPS) {
                        JobsScholarshipsScreen(
                            language = preferences.language,
                            opportunities = mergedOpportunities,
                            initialTab = jobsInitialTab,
                            isLiveSynced = liveOpportunities.isNotEmpty(),
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.HERITAGE_EXPLORER) {
                        SindhHeritageScreen(
                            language = preferences.language,
                            items = mergedHeritageItems,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.BLOOD_DONATION) {
                        val combinedDonors = remember(liveBloodDonors, bloodDonors) {
                            val remoteIds = liveBloodDonors.map { it.id }.toSet()
                            liveBloodDonors + bloodDonors.filter { it.id !in remoteIds }
                        }
                        BloodDonationScreen(
                            language = preferences.language,
                            donors = combinedDonors,
                            isCloudSynced = cloudViewModel != null,
                            onRegisterDonor = { donor ->
                                bloodDonorRepository.addDonor(donor)
                                if (cloudViewModel != null) {
                                    cloudViewModel.saveBloodDonor(donor)
                                } else {
                                    viewModel.showToast(
                                        if (preferences.language == AppLanguage.SINDHI) {
                                            "بلڊ ڊونر پروفائيل محفوظ ٿي ويو! آن لائين سنڪ لاءِ لاگ ان ڪريو."
                                        } else {
                                            "Saved locally! Sign in to publish live to Firestore."
                                        }
                                    )
                                }
                            },
                            onDeleteDonor = { id ->
                                bloodDonorRepository.deleteDonor(id)
                                cloudViewModel?.deleteBloodDonor(id)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.PAST_PAPERS) {
                        PastPapersScreen(
                            language = preferences.language,
                            onBack = { navController.popBackStack() },
                            onStartPaperQuiz = { titleEn, titleSd, qs ->
                                viewModel.startCustomQuestionsQuiz(
                                    titleEn = titleEn,
                                    titleSd = titleSd,
                                    questions = qs,
                                    durationPerQuestionSec = 30,
                                    mode = QuizMode.PAST_PAPERS
                                ) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onShowToast = { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    composable(NavRoutes.ADMIN_DASHBOARD) {
                        SmartSindhAdminScreen(
                            language = preferences.language,
                            isAdminSignedIn = isCloudAdmin || isAdminUnlocked,
                            signedInEmail = firebaseUser?.email,
                            statusMessage = cloudStatusMessage,
                            geminiApiKey = preferences.geminiApiKey,
                            mcqs = liveMcqs,
                            chapters = liveChapters,
                            topics = liveTopics,
                            crops = liveCrops,
                            diseases = liveDiseases,
                            mockSchedule = mockSchedule,
                            dailyWord = liveDailyWordDoc,
                            notices = liveNotices,
                            opportunities = liveOpportunities,
                            heritageItems = liveHeritageItems,
                            scheduledMocks = scheduledMocks,
                            onSaveScheduledMock = { item ->
                                scheduledMocks = ScheduledMockStorage.saveItem(context, item)
                                Toast.makeText(context, "Scheduled mock test saved", Toast.LENGTH_SHORT).show()
                            },
                            onDeleteScheduledMock = { id ->
                                scheduledMocks = ScheduledMockStorage.deleteItem(context, id)
                            },
                            onBack = {
                                isAdminUnlocked = false
                                navController.popBackStack()
                            },
                            onGoToGoogleSignIn = {
                                navController.navigate(NavRoutes.AUTH)
                            },
                            onSaveMcq = { id, doc -> cloudViewModel?.saveMcq(id, doc) },
                            onDeleteMcq = { id -> cloudViewModel?.deleteMcq(id) },
                            onSaveChapter = { id, doc -> cloudViewModel?.saveGrammarChapter(id, doc) },
                            onDeleteChapter = { id -> cloudViewModel?.deleteGrammarChapter(id) },
                            onSaveTopic = { id, doc -> cloudViewModel?.saveGrammarTopic(id, doc) },
                            onDeleteTopic = { id -> cloudViewModel?.deleteGrammarTopic(id) },
                            onSaveCrop = { id, doc -> cloudViewModel?.saveCropGuide(id, doc) },
                            onDeleteCrop = { id -> cloudViewModel?.deleteCropGuide(id) },
                            onSaveDisease = { id, doc -> cloudViewModel?.saveCropDisease(id, doc) },
                            onDeleteDisease = { id -> cloudViewModel?.deleteCropDisease(id) },
                            onSaveMockSchedule = { schedule -> cloudViewModel?.saveMockSchedule(schedule) },
                            onSaveDailyWord = { word -> cloudViewModel?.saveDailyWord(word) },
                            onSaveNotice = { id, notice -> cloudViewModel?.saveNotice(id, notice) },
                            onDeleteNotice = { id -> cloudViewModel?.deleteNotice(id) },
                            onSaveOpportunity = { id, opp -> cloudViewModel?.saveOpportunity(id, opp) },
                            onDeleteOpportunity = { id -> cloudViewModel?.deleteOpportunity(id) },
                            onSaveHeritageItem = { id, item -> cloudViewModel?.saveHeritageItem(id, item) },
                            onDeleteHeritageItem = { id -> cloudViewModel?.deleteHeritageItem(id) },
                            onSaveGeminiApiKey = { key ->
                                GeminiKeyStorage.saveApiKey(context, key)
                                viewModel.saveGeminiApiKey(key)
                            },
                            registeredUsers = mergedRegisteredUsers,
                            examSubmissions = mergedAdminExamSubmissions,
                            onPublishAllResults = { mockId ->
                                localExamSubmissions = ScheduledExamLocalStorage.publishAllLocally(context, mockId)
                                cloudViewModel?.publishAllExamResults(mockId)
                                Toast.makeText(context, "All candidate results announced!", Toast.LENGTH_SHORT).show()
                            },
                            certificateConfig = effectiveCertificateConfig,
                            onSaveCertificateConfig = { cfg ->
                                localCertificateConfig = cfg
                                CertificateConfigStorage.save(context, cfg)
                                cloudViewModel?.saveCertificateConfig(cfg)
                            },
                            onPreviewCertificate = { rec ->
                                selectedCertificateRecord = rec
                                navController.navigate(NavRoutes.CERTIFICATE)
                            },
                            aiActionLogs = cloudAiActionLogs,
                            mediaOverrides = cloudMediaOverrides,
                            onApplyAiCommand = { prompt, cmd, atts, email, onProgress ->
                                val vm = cloudViewModel
                                if (vm == null || !isCloudAdmin) {
                                    Result.failure(IllegalStateException("Sign in with your verified admin Google account to apply live AI updates."))
                                } else {
                                    vm.applyAiCommand(context, prompt, cmd, atts, email, onProgress)
                                }
                            },
                            onToast = { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            libraryNovels = mergedNovels,
                            libraryStories = mergedStories,
                            libraryPoems = mergedPoems,
                            libraryVideos = mergedVideos,
                            onSaveNovel = { novel ->
                                val nextCustom = libraryOverrides.customNovels.filterNot { it.id == novel.id } + novel
                                val updated = libraryOverrides.copy(
                                    customNovels = nextCustom,
                                    deletedNovelIds = libraryOverrides.deletedNovelIds - novel.id
                                )
                                libraryOverrides = updated
                                libraryStorage.saveOverrides(updated)
                                Toast.makeText(context, "Novel saved", Toast.LENGTH_SHORT).show()
                            },
                            onDeleteNovel = { id ->
                                val updated = libraryOverrides.copy(
                                    customNovels = libraryOverrides.customNovels.filterNot { it.id == id },
                                    deletedNovelIds = libraryOverrides.deletedNovelIds + id
                                )
                                libraryOverrides = updated
                                libraryStorage.saveOverrides(updated)
                                Toast.makeText(context, "Novel removed", Toast.LENGTH_SHORT).show()
                            },
                            onSaveStory = { story ->
                                val nextCustom = libraryOverrides.customStories.filterNot { it.id == story.id } + story
                                val updated = libraryOverrides.copy(
                                    customStories = nextCustom,
                                    deletedStoryIds = libraryOverrides.deletedStoryIds - story.id
                                )
                                libraryOverrides = updated
                                libraryStorage.saveOverrides(updated)
                                Toast.makeText(context, "Story saved", Toast.LENGTH_SHORT).show()
                            },
                            onDeleteStory = { id ->
                                val updated = libraryOverrides.copy(
                                    customStories = libraryOverrides.customStories.filterNot { it.id == id },
                                    deletedStoryIds = libraryOverrides.deletedStoryIds + id
                                )
                                libraryOverrides = updated
                                libraryStorage.saveOverrides(updated)
                                Toast.makeText(context, "Story removed", Toast.LENGTH_SHORT).show()
                            },
                            onSavePoem = { poem ->
                                val nextCustom = libraryOverrides.customPoems.filterNot { it.id == poem.id } + poem
                                val updated = libraryOverrides.copy(
                                    customPoems = nextCustom,
                                    deletedPoemIds = libraryOverrides.deletedPoemIds - poem.id
                                )
                                libraryOverrides = updated
                                libraryStorage.saveOverrides(updated)
                                Toast.makeText(context, "Poem saved", Toast.LENGTH_SHORT).show()
                            },
                            onDeletePoem = { id ->
                                val updated = libraryOverrides.copy(
                                    customPoems = libraryOverrides.customPoems.filterNot { it.id == id },
                                    deletedPoemIds = libraryOverrides.deletedPoemIds + id
                                )
                                libraryOverrides = updated
                                libraryStorage.saveOverrides(updated)
                                Toast.makeText(context, "Poem removed", Toast.LENGTH_SHORT).show()
                            },
                            onSaveVideo = { video ->
                                val nextCustom = libraryOverrides.customVideos.filterNot { it.id == video.id } + video
                                val updated = libraryOverrides.copy(
                                    customVideos = nextCustom,
                                    deletedVideoIds = libraryOverrides.deletedVideoIds - video.id
                                )
                                libraryOverrides = updated
                                libraryStorage.saveOverrides(updated)
                                if (isCloudAdmin) {
                                    cloudViewModel?.saveLibraryVideo(video)
                                }
                                Toast.makeText(context, "Video saved", Toast.LENGTH_SHORT).show()
                            },
                            onDeleteVideo = { id ->
                                val updated = libraryOverrides.copy(
                                    customVideos = libraryOverrides.customVideos.filterNot { it.id == id },
                                    deletedVideoIds = libraryOverrides.deletedVideoIds + id
                                )
                                libraryOverrides = updated
                                libraryStorage.saveOverrides(updated)
                                if (isCloudAdmin) {
                                    cloudViewModel?.deleteLibraryVideo(id)
                                }
                                Toast.makeText(context, "Video removed", Toast.LENGTH_SHORT).show()
                            },
                            adsConfig = effectiveAdsConfig,
                            onSaveAdsConfig = { cfg ->
                                val stamped = cfg.copy(updatedAt = System.currentTimeMillis())
                                localAdsConfig = stamped
                                AdsConfig.saveLocal(context, stamped)
                                if (isCloudAdmin) {
                                    cloudViewModel?.saveAdsConfig(context, stamped)
                                }
                                Toast.makeText(context, "AdMob settings saved", Toast.LENGTH_SHORT).show()
                            },
                            quranBroadcastState = quranBroadcastState,
                            onSaveQuranBroadcastState = { next ->
                                val normalized = next.copy(
                                    lastTimestamp = System.currentTimeMillis(),
                                    updatedBy = firebaseUser?.email ?: savedProfile?.email ?: "admin"
                                ).normalized()
                                quranBroadcastState = normalized
                                QuranBroadcastState.saveLocal(context, normalized)
                                try {
                                    QuranBroadcastScheduler.scheduleAll(context)
                                } catch (_: Exception) {
                                }
                                val repo = cloudRepo
                                if (repo != null) {
                                    coroutineScope.launch {
                                        val res = repo.saveQuranBroadcastState(normalized)
                                        val msg = if (res.isSuccess) {
                                            "Live Quran Broadcast saved & synced!"
                                        } else {
                                            "Saved locally (cloud sync pending)."
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Saved locally (sign in to sync globally).", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onPreviewLiveQuran = {
                                islamicHubInitialTab = 1
                                autoOpenLiveQuran = true
                                navController.navigate(NavRoutes.ISLAMIC_WEATHER)
                            }
                        )
                    }

                    composable(NavRoutes.LECTURES) {
                        LecturesScreen(
                            language = preferences.language,
                            lectures = allLectures,
                            onBack = { navController.popBackStack() },
                            onToggleWatched = { id, watched ->
                                viewModel.toggleLectureWatched(id, watched)
                            }
                        )
                    }

                    composable(NavRoutes.TOPICS) {
                        TopicsScreen(
                            language = preferences.language,
                            questionCountsBySubject = questionCountsBySubject,
                            quizzesCatalogState = quizzesCatalogState,
                            mistakeCount = mistakeNotebook.size,
                            onRefreshQuizzes = { viewModel.refreshQuizzesCatalog(showToastOnDone = true, forceRefresh = true) },
                            onStartMockQuiz = { mockQuiz, negMarking ->
                                viewModel.startOnlineMockQuiz(mockQuiz, overrideNegativeMarking = negMarking) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onStartMistakes = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "غلطين جي نوٽ بڪ محفوظ رکڻ لاءِ اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Sign in to save and review your Mistake Notebook."
                                    }
                                ) {
                                    viewModel.startMistakePractice {
                                        navController.navigate(NavRoutes.PRACTICE)
                                    }
                                }
                            },
                            onClearMistakes = { viewModel.clearMistakeNotebook() },
                            onBack = { navigateTopLevel(NavRoutes.HOME) },
                            onSelectSubject = { subject, timerEnabled, negMarking, difficulty ->
                                viewModel.startSubjectQuiz(
                                    subject = subject,
                                    perQuestionTimerEnabled = timerEnabled,
                                    negativeMarkingEnabled = negMarking,
                                    difficultyFilter = difficulty
                                ) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onStartRandomPractice = { timerEnabled, negMarking ->
                                viewModel.startRandomPractice(
                                    perQuestionTimerEnabled = timerEnabled,
                                    negativeMarkingEnabled = negMarking
                                ) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onStartMockTest = {
                                viewModel.startModeQuiz(QuizMode.MOCK_TEST) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenAiGenerator = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "AI نوان سوال ٺاهڻ لاءِ اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Sign in to generate custom AI MCQs."
                                    }
                                ) {
                                    viewModel.clearAiGeneratorError()
                                    showAiGeneratorDialog = true
                                }
                            },
                            onOpenAiTutor = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "AI استاد استعمال ڪرڻ لاءِ اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Sign in to chat with AI Ustad."
                                    }
                                ) { navController.navigate(NavRoutes.AI_TUTOR) }
                            }
                        )
                    }

                    composable(NavRoutes.AI_TUTOR) {
                        AiTutorScreen(
                            language = preferences.language,
                            hasApiKey = effectiveApiKey.isNotBlank(),
                            state = aiTutorState,
                            onBack = { navController.popBackStack() },
                            onSendMessage = { viewModel.sendTutorMessage(it) },
                            onClearChat = { viewModel.clearTutorChat() },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) }
                        )
                    }

                    composable(NavRoutes.TEACHERS_STUDIO) {
                        val studioVm: TeacherStudioViewModel = viewModel()
                        TeacherStudioHostScreen(
                            viewModel = studioVm,
                            onExitStudio = { navController.popBackStack() },
                            onNavigateToAuth = {
                                navController.navigate(NavRoutes.AUTH)
                            }
                        )
                    }

                    composable(NavRoutes.KISAN_ZONE) {
                        val kisanVm: KisanViewModel = viewModel()
                        KisanZoneHostScreen(
                            viewModel = kisanVm,
                            academyVideos = mergedVideos,
                            onBack = { navController.popBackStack() },
                            onOpenLegacyDiseaseGuide = {
                                navController.navigate(NavRoutes.CROP_DISEASE_GUIDE)
                            }
                        )
                    }

                    composable(NavRoutes.PROVINCIAL_PLATFORM) {
                        ProvincialHostScreen(
                            viewModel = provincialVm,
                            initialSection = provincialInitialSection,
                            opportunities = mergedOpportunities,
                            studySummary = studySummary,
                            onBack = { navController.popBackStack() },
                            onOpenKisanZone = { navController.navigate(NavRoutes.KISAN_ZONE) },
                            onOpenTeachersStudio = { navController.navigate(NavRoutes.TEACHERS_STUDIO) },
                            onOpenHeritage = { navController.navigate(NavRoutes.HERITAGE_EXPLORER) },
                            onOpenLegacyJobs = {
                                jobsInitialTab = 0
                                navController.navigate(NavRoutes.JOBS_SCHOLARSHIPS)
                            },
                            onOpenBloodDonors = { navController.navigate(NavRoutes.BLOOD_DONATION) },
                            onOpenMcqs = { navigateTopLevel(NavRoutes.TOPICS) },
                            onOpenTestsHub = { navigateTopLevel(NavRoutes.TESTS) },
                            onOpenPastPapers = { navController.navigate(NavRoutes.PAST_PAPERS) },
                            onOpenQuickQuiz = {
                                viewModel.startQuickQuiz25(extraCloudQuestions = mergedRemoteMcqs) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenMockTest = {
                                viewModel.startScheduledMockTest100(
                                    extraCloudQuestions = mergedRemoteMcqs,
                                    totalTarget = mockSchedule.totalQuestions.toInt(),
                                    perQuestionSec = mockSchedule.durationPerQuestionSec.toInt(),
                                    titleSd = mockSchedule.titleSd,
                                    titleEn = mockSchedule.titleEn,
                                    isScheduledExamMode = true,
                                    scheduledMockId = mockSchedule.id.ifBlank { "default_scheduled_mock" },
                                    scheduledResultDateLabel = mockSchedule.resultDateTimeLabel
                                ) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            }
                        )
                    }

                    composable(NavRoutes.PRACTICE) {
                        LaunchedEffect(quizState.isFinished) {
                            if (quizState.isFinished &&
                                (quizState.resultAttempt != null || quizState.isScheduledExamMode) &&
                                navController.currentDestination?.route == NavRoutes.PRACTICE
                            ) {
                                navController.navigate(NavRoutes.RESULTS) {
                                    popUpTo(NavRoutes.PRACTICE) { inclusive = true }
                                }
                            }
                        }
                        McqPracticeScreen(
                            language = preferences.language,
                            darkTheme = preferences.darkMode,
                            quizState = quizState,
                            aiExplanationState = aiExplanationState,
                            onSelectOption = { idx -> viewModel.selectOption(idx) },
                            onPreviousQuestion = { viewModel.previousQuestion() },
                            onSkipQuestion = { viewModel.nextQuestion {} },
                            onNextQuestion = { viewModel.nextQuestion {} },
                            onToggleBookmark = { viewModel.toggleBookmarkCurrent() },
                            onExplainWithAi = { question, selectedIdx ->
                                viewModel.explainQuestionWithAi(question, selectedIdx)
                            },
                            onOpenSettings = {
                                viewModel.stopQuizTimer()
                                navigateTopLevel(NavRoutes.SETTINGS)
                            },
                            onExitConfirmed = {
                                viewModel.stopQuizTimer()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(NavRoutes.RESULTS) {
                        ResultsScreen(
                            language = preferences.language,
                            attempt = quizState.resultAttempt,
                            finalScore = quizState.finalScore,
                            timedOutCount = quizState.timedOutCount,
                            mistakesSavedCount = quizState.mistakesSavedCount,
                            reviewItems = quizState.reviewItems,
                            isScheduledExamMode = quizState.isScheduledExamMode,
                            resultAnnouncementLabel = quizState.scheduledResultDateLabel,
                            onTryAgain = {
                                viewModel.retryLastQuiz {
                                    navController.navigate(NavRoutes.PRACTICE) {
                                        popUpTo(NavRoutes.RESULTS) { inclusive = true }
                                    }
                                }
                            },
                            onOpenHistory = {
                                navController.navigate(NavRoutes.HISTORY) {
                                    popUpTo(NavRoutes.RESULTS) { inclusive = true }
                                }
                            },
                            onBackHome = {
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(NavRoutes.HOME) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.CERTIFICATE) {
                        CertificateScreen(
                            record = selectedCertificateRecord,
                            onBack = { navController.popBackStack() },
                            onToast = { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    composable(NavRoutes.PROFILE) {
                        ProfileScreen(
                            language = preferences.language,
                            user = currentUser,
                            summary = studySummary,
                            bookmarkedCount = bookmarkedQuestions.size,
                            onOpenHistory = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "ٽيسٽ هسٽري محفوظ ڪرڻ ۽ ڏسڻ لاءِ مهرباني ڪري اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Sign in to save and view your full test history."
                                    }
                                ) { navController.navigate(NavRoutes.HISTORY) }
                            },
                            onOpenBookmarks = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "بڪ مارڪس محفوظ ڪرڻ لاءِ مهرباني ڪري اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Sign in to save and access your bookmarked MCQs."
                                    }
                                ) { navController.navigate(NavRoutes.BOOKMARKS) }
                            },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) },
                            onOpenSupport = { navController.navigate(NavRoutes.SUPPORT_CENTER) },
                            onOpenAdmin = {
                                if (isCloudAdmin || isAdminUnlocked) {
                                    navController.navigate(NavRoutes.ADMIN_DASHBOARD)
                                } else {
                                    showAdminPinDialog = true
                                }
                            },
                            onStartDailyChallenge = {
                                viewModel.startModeQuiz(QuizMode.MCQS_PRACTICE) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            selectedLocationLabel = selectedLocation?.nameEn,
                            onOpenLocationPicker = {
                                isLocationMandatory = false
                                showLocationDialog = true
                            },
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onLogout = {
                                isAdminUnlocked = false
                                UserProfileStorage.clear(context)
                                savedProfile = null
                                performGoogleSignOut(
                                    credentialManager = safeCreateCredentialManager(context),
                                    scope = coroutineScope,
                                    onComplete = {
                                        firebaseUser = null
                                        viewModel.logout {
                                            navController.navigate(NavRoutes.AUTH) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            },
                            photoUrl = firebaseUser?.photoUrl?.toString(),
                            userEmail = firebaseUser?.email ?: savedProfile?.email?.takeIf { it.isNotBlank() } ?: currentUser?.phoneOrEmail,
                            userRole = savedProfile?.role?.takeIf { it.isNotBlank() }
                        )
                    }

                    composable(NavRoutes.BOOKMARKS) {
                        BookmarksScreen(
                            language = preferences.language,
                            bookmarkedQuestions = bookmarkedQuestions,
                            onBack = { navController.popBackStack() },
                            onRemoveBookmark = { q -> viewModel.toggleBookmarkById(q.id, q.isBookmarked) },
                            onPracticeBookmarks = {
                                viewModel.startModeQuiz(QuizMode.BOOKMARKS) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            }
                        )
                    }

                    composable(NavRoutes.HISTORY) {
                        HistoryScreen(
                            language = preferences.language,
                            attempts = allAttempts,
                            onBack = { navController.popBackStack() },
                            onClearHistory = { viewModel.clearHistory() }
                        )
                    }

                    composable(NavRoutes.SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            releaseInfo = viewModel.releaseInfo,
                            mcqsCount = allQuestions.size,
                            lecturesCount = allLectures.size,
                            pastPapersCount = viewModel.pastPapers.size,
                            onBack = { navigateTopLevel(NavRoutes.HOME) },
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onNotificationsToggle = { viewModel.setNotificationsEnabled(it) },
                            onDarkModeToggle = { viewModel.setDarkMode(it) },
                            onOfflineModeToggle = { viewModel.setOfflineModeEnabled(it) },
                            onSaveApiKey = { key ->
                                GeminiKeyStorage.saveApiKey(context, key)
                                viewModel.saveGeminiApiKey(key)
                            },
                            isAdminUser = isCloudAdmin || isAdminUnlocked,
                            onOpenAdmin = { navController.navigate(NavRoutes.ADMIN_DASHBOARD) },
                            onChangePassword = { curr, newP, cb ->
                                viewModel.changePassword(curr, newP) { ok, msg ->
                                    cb(ok, msg)
                                    viewModel.showToast(msg)
                                }
                            },
                            onLogout = {
                                isAdminUnlocked = false
                                UserProfileStorage.clear(context)
                                savedProfile = null
                                performGoogleSignOut(
                                    credentialManager = safeCreateCredentialManager(context),
                                    scope = coroutineScope,
                                    onComplete = {
                                        firebaseUser = null
                                        viewModel.logout {
                                            navController.navigate(NavRoutes.AUTH) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            },
                            onOpenSupport = { navController.navigate(NavRoutes.SUPPORT_CENTER) },
                            onOpenPrivacyPolicy = { navController.navigate(NavRoutes.PRIVACY_POLICY) },
                            onOpenAboutApp = { navController.navigate(NavRoutes.ABOUT_APP) }
                        )
                    }

                    composable(NavRoutes.PRIVACY_POLICY) {
                        PrivacyPolicyScreen(
                            language = preferences.language,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.ABOUT_APP) {
                        AboutAppScreen(
                            language = preferences.language,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                if (showBottomBar && activeNovelReader == null && activeStoryReader == null) {
                    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                        SindhBottomNavBar(
                            currentRoute = currentRoute,
                            language = preferences.language,
                            onNavigate = navigateTopLevel
                        )
                    }
                }

                // Full-screen distraction-free Novel Reader overlay
                activeNovelReader?.let { novel ->
                    NovelReaderScreen(
                        novel = novel,
                        uiLanguage = preferences.language,
                        initialChapterIndex = libraryUserState.resumeChapterByNovelId[novel.id] ?: 0,
                        isBookmarked = novel.id in libraryUserState.bookmarkedNovelIds,
                        onToggleBookmark = {
                            val nextSet = libraryUserState.bookmarkedNovelIds.toMutableSet().apply {
                                if (!add(novel.id)) remove(novel.id)
                            }
                            val updated = libraryUserState.copy(bookmarkedNovelIds = nextSet)
                            libraryUserState = updated
                            libraryStorage.saveUserState(updated)
                        },
                        onChapterChanged = { chapterIdx ->
                            val nextMap = libraryUserState.resumeChapterByNovelId.toMutableMap().apply {
                                put(novel.id, chapterIdx)
                            }
                            val updated = libraryUserState.copy(resumeChapterByNovelId = nextMap)
                            libraryUserState = updated
                            libraryStorage.saveUserState(updated)
                        },
                        onBack = { activeNovelReader = null }
                    )
                }

                // Full-screen distraction-free Story Reader overlay
                activeStoryReader?.let { story ->
                    StoryReaderScreen(
                        story = story,
                        uiLanguage = preferences.language,
                        initialPageIndex = libraryUserState.resumePageByStoryId[story.id] ?: 0,
                        isLiked = story.id in libraryUserState.likedStoryIds,
                        isBookmarked = story.id in libraryUserState.bookmarkedStoryIds,
                        onPageChanged = { pageIdx ->
                            val nextMap = libraryUserState.resumePageByStoryId.toMutableMap().apply {
                                put(story.id, pageIdx)
                            }
                            val updated = libraryUserState.copy(resumePageByStoryId = nextMap)
                            libraryUserState = updated
                            libraryStorage.saveUserState(updated)
                        },
                        onToggleLike = {
                            val nextSet = libraryUserState.likedStoryIds.toMutableSet().apply {
                                if (!add(story.id)) remove(story.id)
                            }
                            val updated = libraryUserState.copy(likedStoryIds = nextSet)
                            libraryUserState = updated
                            libraryStorage.saveUserState(updated)
                        },
                        onToggleBookmark = {
                            val nextSet = libraryUserState.bookmarkedStoryIds.toMutableSet().apply {
                                if (!add(story.id)) remove(story.id)
                            }
                            val updated = libraryUserState.copy(bookmarkedStoryIds = nextSet)
                            libraryUserState = updated
                            libraryStorage.saveUserState(updated)
                        },
                        onShare = {
                            shareTextWhatsApp("${story.title}\nBy ${story.author}\n\n${story.content.take(400)}...\n\nRead more on Smart Sindh App")
                        },
                        onBack = { activeStoryReader = null }
                    )
                }
            }

            if (showAiGeneratorDialog) {
                AiMcqGeneratorDialog(
                    language = preferences.language,
                    hasApiKey = preferences.geminiApiKey.isNotBlank(),
                    state = aiGeneratorState,
                    onDismiss = { showAiGeneratorDialog = false },
                    onGenerate = { subject, difficulty, count ->
                        viewModel.generateAiMcqQuiz(subject, difficulty, count) {
                            showAiGeneratorDialog = false
                            navController.navigate(NavRoutes.PRACTICE)
                        }
                    },
                    onOpenSettings = {
                        showAiGeneratorDialog = false
                        navigateTopLevel(NavRoutes.SETTINGS)
                    }
                )
            }

            if (showAdminPinDialog) {
                AdminPinDialog(
                    language = preferences.language,
                    authorizedAdminEmail = preferences.adminEmail,
                    onDismiss = { showAdminPinDialog = false },
                    onUnlocked = {
                        showAdminPinDialog = false
                        isAdminUnlocked = true
                        navController.navigate(NavRoutes.ADMIN_DASHBOARD)
                    }
                )
            }

            guestPromptMessage?.let { msg ->
                AlertDialog(
                    onDismissRequest = { guestPromptMessage = null },
                    title = {
                        Text(
                            if (preferences.language == AppLanguage.SINDHI) "اڪائونٽ گهربل آهي" else "Sign In Required"
                        )
                    },
                    text = { Text(msg) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                guestPromptMessage = null
                                navController.navigate(NavRoutes.AUTH) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        ) {
                            Text(if (preferences.language == AppLanguage.SINDHI) "لاگ ان / رجسٽر" else "Sign In / Register")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { guestPromptMessage = null }) {
                            Text(if (preferences.language == AppLanguage.SINDHI) "بطور مهمان جاري" else "Continue as Guest")
                        }
                    }
                )
            }

            // All Smart Sindh tools are 100% free — no payment dialog needed.

            if (preferences.maintenanceMode && currentRoute != NavRoutes.ADMIN_DASHBOARD) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Maintenance Mode") },
                    text = {
                        Text(
                            preferences.maintenanceMessage.ifBlank {
                                "The app is temporarily undergoing maintenance. Please check back shortly."
                            }
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { navController.navigate(NavRoutes.ADMIN_DASHBOARD) }) {
                            Text("Admin Panel")
                        }
                    }
                )
            } else if (!dismissUpdateDialog && preferences.latestVersionCode > 1 && currentRoute == NavRoutes.HOME) {
                AlertDialog(
                    onDismissRequest = { if (!preferences.forceUpdate) dismissUpdateDialog = true },
                    title = { Text("Update Available: v${preferences.latestVersionName}") },
                    text = {
                        Text("A newer version of Smart Sindh is available. Please update for the latest notes, MCQs, and fixes.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val dl = preferences.updateDownloadUrl
                                if (AssetContentLoader.isSafeHttpsUrl(dl)) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(dl))) }
                                }
                                if (!preferences.forceUpdate) dismissUpdateDialog = true
                            }
                        ) { Text("Update Now") }
                    },
                    dismissButton = if (!preferences.forceUpdate) {
                        {
                            TextButton(onClick = { dismissUpdateDialog = true }) {
                                Text("Later")
                            }
                        }
                    } else null
                )
            }

            if (showLocationDialog && currentRoute == NavRoutes.HOME) {
                MandatoryLocationSetupDialog(
                    isMandatory = isLocationMandatory,
                    onLocationSelected = { place ->
                        try {
                            LocationStorage.saveLocation(context, place)
                        } catch (_: Exception) { }
                        viewModel.selectLocation(place)
                        showLocationDialog = false
                        isLocationMandatory = false
                        Toast.makeText(
                            context,
                            "Weather location set to ${place.nameEn}",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onDismiss = {
                        if (!isLocationMandatory) showLocationDialog = false
                    }
                )
            }

            if (showWeatherPrecautions && activeWeatherAlert != null) {
                WeatherPrecautionsSheet(
                    alert = activeWeatherAlert,
                    onDismiss = { showWeatherPrecautions = false }
                )
            }

            val currentAnnouncementKey = remember(mockSchedule) { announcementDisplayKey(mockSchedule) }
            val shouldShowScheduledPopup = shouldShowTestAnnouncement(mockSchedule, System.currentTimeMillis()) &&
                dismissedAnnouncementKey != currentAnnouncementKey &&
                !showLocationDialog &&
                !showWeatherPrecautions &&
                !preferences.maintenanceMode &&
                currentRoute == NavRoutes.HOME

            if (shouldShowScheduledPopup) {
                ScheduledTestAnnouncementDialog(
                    schedule = mockSchedule,
                    onOpenScheduledTest = {
                        dismissedAnnouncementKey = currentAnnouncementKey
                        ScheduledExamLocalStorage.setLastDismissedAnnouncementKey(context, currentAnnouncementKey)
                        viewModel.startScheduledMockTest100(
                            extraCloudQuestions = mergedRemoteMcqs,
                            totalTarget = mockSchedule.totalQuestions.toInt(),
                            perQuestionSec = mockSchedule.durationPerQuestionSec.toInt(),
                            titleSd = mockSchedule.titleSd,
                            titleEn = mockSchedule.titleEn,
                            isScheduledExamMode = true,
                            scheduledMockId = mockSchedule.id.ifBlank { "default_scheduled_mock" },
                            scheduledResultDateLabel = mockSchedule.resultDateTimeLabel
                        ) {
                            navController.navigate(NavRoutes.PRACTICE)
                        }
                    },
                    onDismiss = {
                        dismissedAnnouncementKey = currentAnnouncementKey
                        ScheduledExamLocalStorage.setLastDismissedAnnouncementKey(context, currentAnnouncementKey)
                    }
                )
            }
        }
        }
    }
}
