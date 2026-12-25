package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
import com.example.ui.AppViewModel
import com.example.ui.components.NavRoutes
import com.example.ui.components.SindhBottomNavBar
import com.example.data.PricingFeatureItem
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminPinDialog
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
import com.example.ui.theme.SindhTestTayariTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            SindhTestTayariApp(viewModel = viewModel)
        }
    }
}

@Composable
fun SindhTestTayariApp(viewModel: AppViewModel) {
    val context = LocalContext.current
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val studySummary by viewModel.studySummary.collectAsStateWithLifecycle()
    val allAttempts by viewModel.allAttempts.collectAsStateWithLifecycle()
    val bookmarkedQuestions by viewModel.bookmarkedQuestions.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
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
    var activePaymentFeature by remember { mutableStateOf<PricingFeatureItem?>(null) }
    val bloodDonorRepository = remember(context) { BloodDonorRepository(context) }
    val bloodDonors by bloodDonorRepository.donors.collectAsStateWithLifecycle()
    val isGuestUser = currentUser?.isGuest == true

    val requireSignedIn: (String, () -> Unit) -> Unit = { message, action ->
        if (isGuestUser) {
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

    val questionCountsBySubject = remember(allQuestions, quizzesCatalogState.bundle.quizzes) {
        val fromQuizzes = quizzesCatalogState.bundle.quizzes.flatMap { it.questions }
        val extraRoom = allQuestions.filter { it.id !in 1..48 }
        val seen = mutableSetOf<String>()
        (fromQuizzes + extraRoom)
            .filter { q ->
                val key = q.questionEn.ifBlank { q.questionSd }.trim().lowercase()
                key.isNotBlank() && seen.add(key)
            }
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

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (showBottomBar) {
                    SindhBottomNavBar(
                        currentRoute = currentRoute,
                        language = preferences.language,
                        onNavigate = navigateTopLevel
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp)
            ) {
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
                            onLogin = { id, pass ->
                                viewModel.login(id, pass) {
                                    navController.navigate(NavRoutes.HOME) {
                                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                                    }
                                }
                            },
                            onRegister = { name, id, pass ->
                                viewModel.startEmailSignUpWithOtp(name, id, pass) {
                                    navController.navigate(NavRoutes.OTP_VERIFY)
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
                                viewModel.sendForgotPasswordEmail(email, done)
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
                            onOpenMcqs = { navigateTopLevel(NavRoutes.TOPICS) },
                            onOpenMockTest = {
                                viewModel.startModeQuiz(QuizMode.MOCK_TEST) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenPastPapers = {
                                viewModel.startModeQuiz(QuizMode.PAST_PAPERS) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenProgress = { navigateTopLevel(NavRoutes.PROFILE) },
                            onOpenLectures = { navController.navigate(NavRoutes.LECTURES) },
                            onOpenScienceNotes = { navController.navigate(NavRoutes.SCIENCE_NOTES) },
                            onOpenIslamicWeather = { navController.navigate(NavRoutes.ISLAMIC_WEATHER) },
                            onOpenCategory = { category ->
                                viewModel.startCategoryQuiz(category) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenAiTutor = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "AI استاد استعمال ڪرڻ لاءِ مهرباني ڪري مفت اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Please sign in or create a free account to chat with AI Ustad."
                                    }
                                ) { navController.navigate(NavRoutes.AI_TUTOR) }
                            },
                            onOpenAiGenerator = {
                                requireSignedIn(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "AI نوان سوال ٺاهڻ لاءِ مهرباني ڪري اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Please sign in or create a free account to generate custom AI MCQs."
                                    }
                                ) {
                                    viewModel.clearAiGeneratorError()
                                    showAiGeneratorDialog = true
                                }
                            },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) },
                            onToggleLanguage = {
                                val next = if (preferences.language == AppLanguage.SINDHI) {
                                    AppLanguage.ENGLISH
                                } else {
                                    AppLanguage.SINDHI
                                }
                                viewModel.setLanguage(next)
                            },
                            hijriDate = islamicWeatherState.prayers?.hijriDate,
                            sunrise = islamicWeatherState.prayers?.sunrise,
                            maghrib = islamicWeatherState.prayers?.maghrib,
                            weatherIsDay = islamicWeatherState.weather?.isDayTime,
                            onOpenSupport = { navController.navigate(NavRoutes.SUPPORT_CENTER) },
                            notifiedEcosystemIds = preferences.notifiedEcosystemIds,
                            onToggleEcosystemNotify = { viewModel.toggleEcosystemNotify(it) },
                            userName = currentUser?.name,
                            updatesBundle = updatesBundleState,
                            allAttempts = allAttempts,
                            allScienceNotes = allScienceNotes,
                            allLectures = allLectures,
                            onStartDailyQuiz = {
                                viewModel.startDailyQuiz {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenTestsHub = { navigateTopLevel(NavRoutes.TESTS) },
                            onOpenSubject = { subject ->
                                viewModel.startSubjectQuiz(subject) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenScienceNote = { note ->
                                viewModel.selectScienceNote(note)
                                navController.navigate(NavRoutes.SCIENCE_NOTE_DETAIL)
                            },
                            onOpenCalendar = { navController.navigate(NavRoutes.CALENDAR) },
                            onOpenDiscoverHub = { navController.navigate(NavRoutes.DISCOVER_HUB) },
                            onOpenCareerHub = { navController.navigate(NavRoutes.CAREER_HUB) },
                            onOpenVeterinary = { navController.navigate(NavRoutes.VETERINARY_INFO) },
                            onOpenPricingPlans = { navController.navigate(NavRoutes.PRICING_PLANS) },
                            onOpenAgriculture = { navController.navigate(NavRoutes.AGRICULTURE_HUB) },
                            onOpenGrammarNotes = { navController.navigate(NavRoutes.GRAMMAR_NOTES) },
                            onOpenBloodDonation = { navController.navigate(NavRoutes.BLOOD_DONATION) },
                            agricultureFeature = pricingCatalogState.bundle.features.firstOrNull { it.id == "agriculture_hub" },
                            novelFeature = pricingCatalogState.bundle.features.firstOrNull { it.id == "novel_reader" },
                            isSyncingData = quizzesCatalogState.isSyncing,
                            onSyncData = { viewModel.syncAllDataFromGitHub() },
                            onOpenAdmin = { showAdminPinDialog = true }
                        )
                    }

                    composable(NavRoutes.TESTS) {
                        TestsHubScreen(
                            language = preferences.language,
                            pastPapersCount = viewModel.pastPapers.size,
                            catalogState = testsCatalogState,
                            onRefreshCatalog = { viewModel.refreshTestsCatalog(showToastOnDone = true) },
                            onOpenTestDetail = { testItem ->
                                viewModel.selectExamTest(testItem)
                                navController.navigate(NavRoutes.TEST_DETAIL)
                            },
                            onStartDailyQuiz = {
                                viewModel.startDailyQuiz {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenMockTest = {
                                viewModel.startModeQuiz(QuizMode.MOCK_TEST) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
                            },
                            onOpenPastPapers = {
                                viewModel.startModeQuiz(QuizMode.PAST_PAPERS) {
                                    navController.navigate(NavRoutes.PRACTICE)
                                }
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
                        LibraryHubScreen(
                            language = preferences.language,
                            scienceNotesCount = allScienceNotes.size,
                            lecturesCount = allLectures.size,
                            bookmarkedCount = bookmarkedQuestions.size,
                            onOpenScienceNotes = { navController.navigate(NavRoutes.SCIENCE_NOTES) },
                            onOpenGrammarNotes = { navController.navigate(NavRoutes.GRAMMAR_NOTES) },
                            onOpenLectures = { navController.navigate(NavRoutes.LECTURES) },
                            onOpenBookmarks = { navController.navigate(NavRoutes.BOOKMARKS) },
                            onOpenIslamicWeather = { navController.navigate(NavRoutes.ISLAMIC_WEATHER) },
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
                            dailyHadiths = updatesBundleState.dailyHadiths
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
                                if (isGuestUser) {
                                    guestPromptMessage = if (preferences.language == AppLanguage.SINDHI) {
                                        "وٽرنري معلومات ان لاڪ ڪرڻ لاءِ پهرين مفت اڪائونٽ لاگ ان ڪريو."
                                    } else {
                                        "Please sign in or create a free account before requesting payment verification."
                                    }
                                } else {
                                    activePaymentFeature = vetFeature
                                }
                            }
                        )
                    }

                    composable(NavRoutes.AGRICULTURE_HUB) {
                        val agriFeature = pricingCatalogState.bundle.features.firstOrNull { it.id == "agriculture_hub" }
                        AgricultureHubScreen(
                            language = preferences.language,
                            feature = agriFeature,
                            onBack = { navController.popBackStack() },
                            onUpgradeClick = {}
                        )
                    }

                    composable(NavRoutes.GRAMMAR_NOTES) {
                        GrammarNotesScreen(
                            language = preferences.language,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.BLOOD_DONATION) {
                        BloodDonationScreen(
                            language = preferences.language,
                            donors = bloodDonors,
                            onRegisterDonor = { donor ->
                                bloodDonorRepository.addDonor(donor)
                                viewModel.showToast(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "بلڊ ڊونر پروفائيل محفوظ ٿي ويو!"
                                    } else {
                                        "Blood donor profile saved!"
                                    }
                                )
                            },
                            onDeleteDonor = { id ->
                                bloodDonorRepository.deleteDonor(id)
                                viewModel.showToast(
                                    if (preferences.language == AppLanguage.SINDHI) {
                                        "ڊونر پروفائيل هٽايو ويو."
                                    } else {
                                        "Donor profile removed."
                                    }
                                )
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.ADMIN_DASHBOARD) {
                        if (!isAdminUnlocked) {
                            LaunchedEffect(Unit) {
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(NavRoutes.ADMIN_DASHBOARD) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        } else {
                            AdminDashboardScreen(
                                language = preferences.language,
                                preferences = preferences,
                                totalUsers = totalUsersCount,
                                totalMcqs = allQuestions.size,
                                totalNotes = allScienceNotes.size,
                                announcements = allAnnouncements,
                                textbooks = allTextbooks,
                                onBack = {
                                    isAdminUnlocked = false
                                    navController.popBackStack()
                                },
                                onAddNote = { cat, ch, t, s, c, mt, ml, a, sc, cb ->
                                    viewModel.addAdminScienceNote(cat, ch, t, s, c, mt, ml, a, sc, cb)
                                },
                                onAddMcq = { subj, q, a, b, c, d, idx, exp, cb ->
                                    viewModel.addAdminMcq(subj, q, a, b, c, d, idx, exp, cb)
                                },
                                onAddLecture = { subj, t, teacher, dur, url, desc, cb ->
                                    viewModel.addAdminLecture(subj, t, teacher, dur, url, desc, cb)
                                },
                                onAddTextbook = { g, t, u, cb -> viewModel.addTextbookLink(g, t, u, cb) },
                                onDeleteTextbook = { viewModel.deleteTextbookLink(it) },
                                onAddAnnouncement = { t, b, badge, cb -> viewModel.addAnnouncement(t, b, badge, cb) },
                                onToggleAnnouncement = { id, active -> viewModel.toggleAnnouncement(id, active) },
                                onDeleteAnnouncement = { viewModel.deleteAnnouncement(it) },
                                onSyncNotes = { url, cb -> viewModel.syncRemoteNotes(url, cb) },
                                onSyncMcqs = { url, cb -> viewModel.syncRemoteMcqs(url, cb) },
                                onSyncConfig = { url, cb -> viewModel.syncRemoteConfig(url, cb) },
                                onExportNotesJson = { cb -> viewModel.exportScienceNotesJson(cb) },
                                onExportQuestionsJson = { cb -> viewModel.exportQuestionsJson(cb) },
                                onExportLecturesJson = { cb -> viewModel.exportLecturesJson(cb) },
                                onSaveConfig = { nUrl, mUrl, cUrl, sUrl, sKey, aEmail, vCode, vName, fUpd, maint, mMsg, dlUrl ->
                                    viewModel.saveRemoteConfig(
                                        nUrl, mUrl, cUrl, sUrl, sKey, aEmail, vCode, vName, fUpd, maint, mMsg, dlUrl
                                    ) {}
                                },
                                onShowToast = { viewModel.showToast(it) },
                                pricingFeatures = pricingCatalogState.bundle.features,
                                onUpdateFeaturePricing = { id, access, priceText ->
                                    viewModel.updateAndSaveFeaturePricing(id, access, priceText)
                                },
                                onExportPricingJson = { viewModel.exportUpdatedPricingJson() },
                                onSaveApiKey = { viewModel.saveGeminiApiKey(it) }
                            )
                        }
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
                            hasApiKey = preferences.geminiApiKey.isNotBlank(),
                            state = aiTutorState,
                            onBack = { navController.popBackStack() },
                            onSendMessage = { viewModel.sendTutorMessage(it) },
                            onClearChat = { viewModel.clearTutorChat() },
                            onOpenSettings = { navigateTopLevel(NavRoutes.SETTINGS) }
                        )
                    }

                    composable(NavRoutes.PRACTICE) {
                        LaunchedEffect(quizState.isFinished) {
                            if (quizState.isFinished &&
                                quizState.resultAttempt != null &&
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
                            onOpenAdmin = { showAdminPinDialog = true }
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
                            onOpenAdmin = { showAdminPinDialog = true },
                            onChangePassword = { curr, newP, cb ->
                                viewModel.changePassword(curr, newP) { ok, msg ->
                                    cb(ok, msg)
                                    viewModel.showToast(msg)
                                }
                            },
                            onLogout = {
                                isAdminUnlocked = false
                                viewModel.logout {
                                    navController.navigate(NavRoutes.AUTH) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            },
                            onOpenSupport = { navController.navigate(NavRoutes.SUPPORT_CENTER) }
                        )
                    }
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

            activePaymentFeature?.let { featureToPay ->
                ManualPaymentDialog(
                    language = preferences.language,
                    feature = featureToPay,
                    config = pricingCatalogState.bundle.paymentConfig,
                    userName = currentUser?.name ?: "Student",
                    onDismiss = { activePaymentFeature = null },
                    onSubmit = { method, txnId, done ->
                        viewModel.submitManualPayment(featureToPay, method, txnId) { ok ->
                            done(ok)
                            if (ok) activePaymentFeature = null
                        }
                    },
                    onShowToast = { viewModel.showToast(it) }
                )
            }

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
                        TextButton(onClick = { showAdminPinDialog = true }) {
                            Text("Admin Unlock")
                        }
                    }
                )
            } else if (!dismissUpdateDialog && preferences.latestVersionCode > 1 && currentRoute == NavRoutes.HOME) {
                AlertDialog(
                    onDismissRequest = { if (!preferences.forceUpdate) dismissUpdateDialog = true },
                    title = { Text("Update Available: v${preferences.latestVersionName}") },
                    text = {
                        Text("A newer version of Sindh Test Tayari is available. Please update for the latest notes, MCQs, and fixes.")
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
        }
    }
}
