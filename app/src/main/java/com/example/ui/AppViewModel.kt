package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AnnouncementEntity
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.AppUpdatesBundle
import com.example.data.AttemptedMcqsStorage
import com.example.data.EcosystemService
import com.example.data.ExamCategoryId
import com.example.data.ExamTestItem
import com.example.data.FeatureAccessLevel
import com.example.data.FeaturePricingParser
import com.example.data.GeminiApiClient
import com.example.data.IslamicWeatherApiClient
import com.example.data.JestSolvedMcqsLoader
import com.example.data.LectureEntity
import com.example.data.LocalUserEntity
import com.example.data.LocationPlace
import com.example.data.MockQuizItem
import com.example.data.PastPaperMeta
import com.example.data.PendingPaymentSubmission
import com.example.data.PrayerTimingsData
import com.example.data.PreferencesRepository
import com.example.data.PricingCatalogUiState
import com.example.data.PricingFeatureItem
import com.example.data.QuestionEntity
import com.example.data.QuizzesCatalogBundle
import com.example.data.QuizDifficulty
import com.example.data.QuizMode
import com.example.data.QuizReviewItem
import com.example.data.QuizSessionConfig
import com.example.data.QuizzesCatalogUiState
import com.example.data.ScheduledExamSubmission
import com.example.data.ScienceNoteCategory
import com.example.data.ScienceNoteEntity
import com.example.data.SindhCity
import com.example.data.SindhQuickLocations
import com.example.data.SindhTestRepository
import com.example.data.StudySummary
import com.example.data.SubjectId
import com.example.data.SubjectMcqsBankLoader
import com.example.data.SupabaseAuthClient
import com.example.data.SupportReportItem
import com.example.data.TestAttemptEntity
import com.example.data.TestsCatalogUiState
import com.example.data.TextbookLinkEntity
import com.example.data.UserPreferences
import com.example.data.WeatherData
import com.example.notifications.PrayerScheduler
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveQuizState(
    val config: QuizSessionConfig? = null,
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(), // questionId -> optionIndex
    val remainingSeconds: Int = 1200,
    val totalDurationSeconds: Int = 1200,
    val perQuestionTimerEnabled: Boolean = true,
    val perQuestionDurationSeconds: Int = 30,
    val perQuestionSecondsLeft: Int = 30,
    val negativeMarkingEnabled: Boolean = false,
    val timedOutQuestionIds: Set<Int> = emptySet(),
    val isLoading: Boolean = false,
    val isFinished: Boolean = false,
    val resultAttempt: TestAttemptEntity? = null,
    val finalScore: Double = 0.0,
    val timedOutCount: Int = 0,
    val mistakesSavedCount: Int = 0,
    val reviewItems: List<QuizReviewItem> = emptyList(),
    val resultSaved: Boolean = false,
    val isScheduledExamMode: Boolean = false,
    val scheduledMockId: String = "",
    val scheduledResultDateLabel: String = "",
    val pendingExamSubmission: ScheduledExamSubmission? = null
) {
    val currentQuestion: QuestionEntity?
        get() = questions.getOrNull(currentIndex)
}

data class AuthFeedback(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class AiTutorUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isSending: Boolean = false,
    val errorMessage: String? = null
)

data class AiExplanationUiState(
    val explanations: Map<Int, String> = emptyMap(),
    val loadingQuestionId: Int? = null,
    val errors: Map<Int, String> = emptyMap()
)

data class AiGeneratorUiState(
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

data class NoteAiExplanationState(
    val explanations: Map<Int, String> = emptyMap(),
    val loadingNoteId: Int? = null,
    val errors: Map<Int, String> = emptyMap()
)

data class IslamicWeatherUiState(
    val isLoading: Boolean = false,
    val weather: WeatherData? = null,
    val prayers: PrayerTimingsData? = null,
    val errorMessage: String? = null
)

data class PendingOtpSession(
    val email: String = "",
    val fullName: String = "",
    val password: String = "",
    val isRemoteSupabase: Boolean = false,
    val localDemoCode: String = "",
    val secondsUntilResend: Int = 0,
    val isVerifying: Boolean = false,
    val errorMessage: String? = null,
    val isResetMode: Boolean = false
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SindhTestRepository(
        context = application.applicationContext,
        database = AppDatabase.getDatabase(application),
        prefsRepo = PreferencesRepository(application)
    )
    private val geminiClient = GeminiApiClient()
    private val islamicApi = IslamicWeatherApiClient()
    private val supabaseAuth = SupabaseAuthClient()

    val pastPapers: List<PastPaperMeta> = repository.pastPapers
    val releaseInfo = repository.releaseInfo
    val updatesBundle = repository.updatesBundle

    val preferences: StateFlow<UserPreferences> = repository.userPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val allAttempts: StateFlow<List<TestAttemptEntity>> = repository.allAttempts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bookmarkedQuestions: StateFlow<List<QuestionEntity>> = repository.bookmarkedQuestions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allQuestions: StateFlow<List<QuestionEntity>> = repository.allQuestions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allLectures: StateFlow<List<LectureEntity>> = repository.allLectures.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allScienceNotes: StateFlow<List<ScienceNoteEntity>> = repository.allScienceNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allTextbooks: StateFlow<List<TextbookLinkEntity>> = repository.allTextbooks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.allAnnouncements.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activeAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.activeAnnouncements.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val totalUsersCount: StateFlow<Int> = repository.totalUsersCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1
    )

    val studySummary: StateFlow<StudySummary> = repository.studySummary.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudySummary()
    )

    @Suppress("OPT_IN_USAGE")
    val currentUser: StateFlow<LocalUserEntity?> = preferences
        .flatMapLatest { prefs ->
            val id = prefs.loggedInUserId
            if (id != null && prefs.isLoggedIn) repository.observeUser(id) else flowOf(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _quizState = MutableStateFlow(ActiveQuizState())
    val quizState: StateFlow<ActiveQuizState> = _quizState.asStateFlow()

    private val _assetBankQuestions = MutableStateFlow<List<QuestionEntity>>(emptyList())
    val assetBankQuestions: StateFlow<List<QuestionEntity>> = _assetBankQuestions.asStateFlow()

    private val _authFeedback = MutableStateFlow(AuthFeedback())
    val authFeedback: StateFlow<AuthFeedback> = _authFeedback.asStateFlow()

    private val _aiTutorState = MutableStateFlow(AiTutorUiState())
    val aiTutorState: StateFlow<AiTutorUiState> = _aiTutorState.asStateFlow()

    private val _aiExplanationState = MutableStateFlow(AiExplanationUiState())
    val aiExplanationState: StateFlow<AiExplanationUiState> = _aiExplanationState.asStateFlow()

    private val _aiGeneratorState = MutableStateFlow(AiGeneratorUiState())
    val aiGeneratorState: StateFlow<AiGeneratorUiState> = _aiGeneratorState.asStateFlow()

    private val _noteAiState = MutableStateFlow(NoteAiExplanationState())
    val noteAiState: StateFlow<NoteAiExplanationState> = _noteAiState.asStateFlow()

    private val _selectedNote = MutableStateFlow<ScienceNoteEntity?>(null)
    val selectedNote: StateFlow<ScienceNoteEntity?> = _selectedNote.asStateFlow()

    private val _testsCatalogState = MutableStateFlow(TestsCatalogUiState(isSyncing = true))
    val testsCatalogState: StateFlow<TestsCatalogUiState> = _testsCatalogState.asStateFlow()

    private val _selectedExamTest = MutableStateFlow<ExamTestItem?>(null)
    val selectedExamTest: StateFlow<ExamTestItem?> = _selectedExamTest.asStateFlow()

    private val _quizzesCatalogState = MutableStateFlow(QuizzesCatalogUiState(isSyncing = true))
    val quizzesCatalogState: StateFlow<QuizzesCatalogUiState> = _quizzesCatalogState.asStateFlow()

    private val _mistakeNotebook = MutableStateFlow<List<QuestionEntity>>(emptyList())
    val mistakeNotebook: StateFlow<List<QuestionEntity>> = _mistakeNotebook.asStateFlow()

    private val _updatesBundleState = MutableStateFlow(repository.updatesBundle)
    val updatesBundleState: StateFlow<AppUpdatesBundle> = _updatesBundleState.asStateFlow()

    private val _pricingCatalogState = MutableStateFlow(PricingCatalogUiState(isSyncing = true))
    val pricingCatalogState: StateFlow<PricingCatalogUiState> = _pricingCatalogState.asStateFlow()

    private val _pendingPayments = MutableStateFlow<List<PendingPaymentSubmission>>(emptyList())
    val pendingPayments: StateFlow<List<PendingPaymentSubmission>> = _pendingPayments.asStateFlow()

    private val _islamicWeatherState = MutableStateFlow(IslamicWeatherUiState())
    val islamicWeatherState: StateFlow<IslamicWeatherUiState> = _islamicWeatherState.asStateFlow()

    private val _selectedLocation = MutableStateFlow(SindhQuickLocations.defaultLocation)
    val selectedLocation: StateFlow<LocationPlace> = _selectedLocation.asStateFlow()

    private val _locationSearchResults = MutableStateFlow<List<LocationPlace>>(emptyList())
    val locationSearchResults: StateFlow<List<LocationPlace>> = _locationSearchResults.asStateFlow()

    private val _isSearchingLocations = MutableStateFlow(false)
    val isSearchingLocations: StateFlow<Boolean> = _isSearchingLocations.asStateFlow()

    private val _otpSession = MutableStateFlow(PendingOtpSession())
    val otpSession: StateFlow<PendingOtpSession> = _otpSession.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var timerJob: Job? = null
    private var otpCountdownJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            // Automatically fetch latest notes.json from GitHub when online; falls back to cache/assets offline
            repository.autoUpdateNotesFromGitHub()
        }
        viewModelScope.launch {
            val localBundle = repository.loadCachedOrBundledTests()
            _testsCatalogState.value = TestsCatalogUiState(
                bundle = localBundle,
                isSyncing = true,
                isOfflineFallback = true
            )
            refreshTestsCatalog(showToastOnDone = false)
        }
        viewModelScope.launch {
            _mistakeNotebook.value = repository.loadMistakeNotebook()
            val localResult = repository.loadCachedOrBundledQuizzesStrict()
            localResult.fold(
                onSuccess = { localQuizzes ->
                    _quizzesCatalogState.value = QuizzesCatalogUiState(
                        bundle = localQuizzes,
                        isSyncing = true,
                        isOfflineFallback = true,
                        parseError = null
                    )
                },
                onFailure = { err ->
                    val errMsg = "quizzes.json parse error: ${err.localizedMessage ?: err.message ?: err}"
                    _quizzesCatalogState.value = QuizzesCatalogUiState(
                        bundle = QuizzesCatalogBundle(),
                        isSyncing = true,
                        isOfflineFallback = true,
                        parseError = errMsg
                    )
                    _toastMessage.value = errMsg
                }
            )
            refreshQuizzesCatalog(showToastOnDone = false, forceRefresh = false)
        }
        viewModelScope.launch {
            _pendingPayments.value = repository.loadPendingPayments()
            _updatesBundleState.value = repository.loadCachedOrBundledUpdates()
            val localPricing = repository.loadCachedOrBundledPricing()
            _pricingCatalogState.value = PricingCatalogUiState(
                bundle = localPricing,
                isSyncing = true,
                isOfflineFallback = true
            )
            refreshUpdatesAndPricing(showToastOnDone = false)
        }
        viewModelScope.launch {
            val savedLoc = repository.loadSelectedLocation()
            _selectedLocation.value = savedLoc
            val cachedW = repository.loadCachedWeather()
            val cachedP = repository.loadCachedPrayers()
            if (cachedW != null || cachedP != null) {
                _islamicWeatherState.value = IslamicWeatherUiState(
                    isLoading = false,
                    weather = cachedW,
                    prayers = cachedP
                )
            }
        }
        viewModelScope.launch {
            runCatching {
                val jest = JestSolvedMcqsLoader.loadQuestionsFromAssets(getApplication())
                val subjectBank = SubjectMcqsBankLoader.loadAllQuestions(getApplication())
                _assetBankQuestions.value = SubjectMcqsBankLoader.deduplicate(jest + subjectBank)
            }
        }
    }

    fun refreshUpdatesAndPricing(showToastOnDone: Boolean = true) {
        viewModelScope.launch {
            _pricingCatalogState.update { it.copy(isSyncing = true) }
            val updResult = repository.autoUpdateUpdatesFromGitHub()
            updResult.onSuccess { remote ->
                _updatesBundleState.value = remote
            }
            val priceResult = repository.autoUpdatePricingFromGitHub()
            priceResult.fold(
                onSuccess = { remote ->
                    _pricingCatalogState.value = PricingCatalogUiState(
                        bundle = remote,
                        isSyncing = false,
                        isSyncedRemote = true,
                        isOfflineFallback = false
                    )
                    if (showToastOnDone) {
                        _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                            "اپڊيٽس ۽ قيمتون GitHub مان اپڊيٽ ٿي ويون!"
                        } else {
                            "Updates & pricing synced from GitHub!"
                        }
                    }
                },
                onFailure = {
                    val fallback = _pricingCatalogState.value.bundle.takeIf { it.features.isNotEmpty() }
                        ?: repository.loadCachedOrBundledPricing()
                    _pricingCatalogState.value = PricingCatalogUiState(
                        bundle = fallback,
                        isSyncing = false,
                        isSyncedRemote = false,
                        isOfflineFallback = true
                    )
                    if (showToastOnDone) {
                        _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                            "آف لائين / محفوظ ٿيل قيمتون ڏيکاريل آهن"
                        } else {
                            "Showing cached/offline pricing & updates"
                        }
                    }
                }
            )
        }
    }

    fun submitManualPayment(
        feature: PricingFeatureItem,
        method: String,
        transactionId: String,
        onRecorded: (Boolean) -> Unit
    ) {
        val cleanTxn = transactionId.trim()
        if (cleanTxn.length < 4) {
            _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                "مهرباني ڪري صحيح ٽرانزيڪشن ID داخل ڪريو"
            } else {
                "Please enter a valid Transaction ID"
            }
            onRecorded(false)
            return
        }
        viewModelScope.launch {
            val submission = PendingPaymentSubmission(
                featureId = feature.id,
                featureTitle = feature.titleEn,
                amountPkr = feature.pricePkr,
                method = method,
                transactionId = cleanTxn,
                submittedAt = System.currentTimeMillis(),
                status = "PENDING_VERIFICATION"
            )
            _pendingPayments.value = repository.recordPendingPayment(submission)
            _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                "درخواست محفوظ ٿي وئي — تصديق لاءِ اسڪرين شاٽ واٽس ايپ تي موڪليو"
            } else {
                "Request saved — send screenshot on WhatsApp for verification"
            }
            onRecorded(true)
        }
    }

    fun updateAndSaveFeaturePricing(
        featureId: String,
        access: FeatureAccessLevel,
        priceText: String
    ) {
        viewModelScope.launch {
            val currentBundle = _pricingCatalogState.value.bundle
            val updatedFeatures = currentBundle.features.map { item ->
                if (item.id == featureId) {
                    val cleanPrice = priceText.trim().ifBlank {
                        when (access) {
                            FeatureAccessLevel.FREE -> "Free"
                            FeatureAccessLevel.LOCKED -> "Coming Soon"
                            FeatureAccessLevel.UPGRADE -> "$5 / month"
                        }
                    }
                    item.copy(
                        access = access,
                        priceText = cleanPrice,
                        badge = access.name
                    )
                } else {
                    item
                }
            }
            val updatedBundle = currentBundle.copy(features = updatedFeatures)
            repository.savePricingBundle(updatedBundle)
            _pricingCatalogState.update {
                it.copy(
                    bundle = updatedBundle,
                    isSyncedRemote = false,
                    isOfflineFallback = false
                )
            }
            _toastMessage.value = "Saved ${featureId.replace('_', ' ')} (${access.name})"
        }
    }

    fun exportUpdatedPricingJson(): String =
        FeaturePricingParser.exportPricingJson(_pricingCatalogState.value.bundle)

    fun refreshQuizzesCatalog(
        showToastOnDone: Boolean = true,
        forceRefresh: Boolean = showToastOnDone
    ) {
        viewModelScope.launch {
            val currentBundle = _quizzesCatalogState.value.bundle
            _quizzesCatalogState.update { it.copy(isSyncing = true) }
            if (showToastOnDone) delay(250)
            repository.autoUpdateQuizzesFromGitHub(forceRefresh = forceRefresh).fold(
                onSuccess = { remote ->
                    _quizzesCatalogState.value = QuizzesCatalogUiState(
                        bundle = remote,
                        isSyncing = false,
                        isSyncedRemote = true,
                        isOfflineFallback = false,
                        parseError = null
                    )
                    if (showToastOnDone) {
                        _toastMessage.value = "Synced successfully! Latest MCQs loaded."
                    }
                },
                onFailure = { err ->
                    val errDetail = err.localizedMessage ?: err.message ?: "Sync failed"
                    val fallbackResult = if (currentBundle.quizzes.isNotEmpty()) {
                        Result.success(currentBundle)
                    } else {
                        repository.loadCachedOrBundledQuizzesStrict()
                    }
                    fallbackResult.fold(
                        onSuccess = { fallback ->
                            _quizzesCatalogState.value = QuizzesCatalogUiState(
                                bundle = fallback,
                                isSyncing = false,
                                isSyncedRemote = false,
                                isOfflineFallback = true,
                                parseError = if (fallback.quizzes.isEmpty()) errDetail else null
                            )
                            if (showToastOnDone) {
                                _toastMessage.value = "Sync failed ($errDetail). Keeping cached data."
                            }
                        },
                        onFailure = { parseErr ->
                            val parseMsg = "quizzes.json parse error: ${parseErr.localizedMessage ?: parseErr.message ?: parseErr}"
                            _quizzesCatalogState.value = QuizzesCatalogUiState(
                                bundle = QuizzesCatalogBundle(),
                                isSyncing = false,
                                isSyncedRemote = false,
                                isOfflineFallback = true,
                                parseError = parseMsg
                            )
                            _toastMessage.value = parseMsg
                        }
                    )
                }
            )
        }
    }

    fun syncAllDataFromGitHub() {
        viewModelScope.launch {
            _quizzesCatalogState.update { it.copy(isSyncing = true) }
            val updRes = repository.autoUpdateUpdatesFromGitHub(forceRefresh = true)
            updRes.onSuccess { remoteUpd ->
                _updatesBundleState.value = remoteUpd
            }
            val currentBundle = _quizzesCatalogState.value.bundle
            val quizRes = repository.autoUpdateQuizzesFromGitHub(forceRefresh = true)
            quizRes.fold(
                onSuccess = { remote ->
                    _quizzesCatalogState.value = QuizzesCatalogUiState(
                        bundle = remote,
                        isSyncing = false,
                        isSyncedRemote = true,
                        isOfflineFallback = false,
                        parseError = null
                    )
                    _toastMessage.value = "Synced successfully! Latest MCQs loaded."
                },
                onFailure = { err ->
                    val errDetail = err.localizedMessage ?: err.message ?: "Network error"
                    val fallback = if (currentBundle.quizzes.isNotEmpty()) {
                        currentBundle
                    } else {
                        repository.loadCachedOrBundledQuizzes()
                    }
                    _quizzesCatalogState.value = QuizzesCatalogUiState(
                        bundle = fallback,
                        isSyncing = false,
                        isSyncedRemote = false,
                        isOfflineFallback = true,
                        parseError = if (fallback.quizzes.isEmpty()) errDetail else null
                    )
                    _toastMessage.value = "Sync error ($errDetail). Keeping cached data."
                }
            )
        }
    }

    fun clearMistakeNotebook() {
        viewModelScope.launch {
            repository.clearMistakeNotebook()
            _mistakeNotebook.value = emptyList()
            _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                "غلطين جي نوٽ بڪ صاف ڪئي وئي"
            } else {
                "Mistake Notebook cleared"
            }
        }
    }

    fun selectExamTest(test: ExamTestItem) {
        _selectedExamTest.value = test
    }

    fun refreshTestsCatalog(showToastOnDone: Boolean = true) {
        viewModelScope.launch {
            val currentBundle = _testsCatalogState.value.bundle
            _testsCatalogState.update { it.copy(isSyncing = true, errorMessage = null) }
            if (showToastOnDone) {
                delay(450)
            }
            val res = repository.autoUpdateTestsFromGitHub()
            res.fold(
                onSuccess = { remoteBundle ->
                    _testsCatalogState.value = TestsCatalogUiState(
                        bundle = remoteBundle,
                        isSyncing = false,
                        isSyncedRemote = true,
                        isOfflineFallback = false
                    )
                    if (showToastOnDone) {
                        _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                            "امتحانن جو ڊيٽا آن لائين اپڊيٽ ٿي ويو!"
                        } else {
                            "Exam catalog synced from GitHub!"
                        }
                    }
                },
                onFailure = {
                    val fallback = if (currentBundle.categories.isNotEmpty()) {
                        currentBundle
                    } else {
                        repository.loadCachedOrBundledTests()
                    }
                    _testsCatalogState.value = TestsCatalogUiState(
                        bundle = fallback,
                        isSyncing = false,
                        isSyncedRemote = false,
                        isOfflineFallback = true,
                        errorMessage = null
                    )
                    if (showToastOnDone) {
                        _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                            "آف لائين / محفوظ ٿيل امتحانن جو ڊيٽا ڏيکاريو پيو وڃي"
                        } else {
                            "Showing offline / cached exam catalog"
                        }
                    }
                }
            )
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearAuthError() {
        _authFeedback.update { it.copy(errorMessage = null) }
    }

    fun clearAuthSuccess() {
        _authFeedback.update { it.copy(successMessage = null) }
    }

    fun setAuthLoading(loading: Boolean) {
        _authFeedback.update { it.copy(isLoading = loading, errorMessage = if (loading) null else it.errorMessage) }
    }

    fun setAuthError(message: String) {
        _authFeedback.value = AuthFeedback(isLoading = false, errorMessage = message)
    }

    fun setAuthSuccess(message: String) {
        _authFeedback.value = AuthFeedback(isLoading = false, errorMessage = null, successMessage = message)
    }

    fun login(identifier: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authFeedback.value = AuthFeedback(isLoading = true)
            val result = repository.loginLocalUser(identifier, password)
            result.fold(
                onSuccess = {
                    _authFeedback.value = AuthFeedback()
                    onSuccess()
                },
                onFailure = { err ->
                    _authFeedback.value = AuthFeedback(errorMessage = err.message ?: "Login failed")
                }
            )
        }
    }

    fun register(name: String, identifier: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authFeedback.value = AuthFeedback(isLoading = true)
            val result = repository.registerLocalUser(name, identifier, password)
            result.fold(
                onSuccess = {
                    _authFeedback.value = AuthFeedback(
                        isLoading = false,
                        successMessage = "Account created successfully! Please log in."
                    )
                    onSuccess()
                },
                onFailure = { err ->
                    _authFeedback.value = AuthFeedback(errorMessage = err.message ?: "Registration failed")
                }
            )
        }
    }

    fun loginAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authFeedback.value = AuthFeedback(isLoading = true)
            repository.continueAsGuest()
            _authFeedback.value = AuthFeedback()
            onSuccess()
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            timerJob?.cancel()
            repository.logout()
            onDone()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setOfflineModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setOfflineModeEnabled(enabled)
            if (enabled) {
                repository.ensureSeeded()
                val lang = preferences.value.language
                _toastMessage.value = if (lang == AppLanguage.SINDHI) {
                    "سمورا 48 سوال آف لائين محفوظ آهن"
                } else {
                    "All 48 exam questions synced for offline use"
                }
            }
        }
    }

    fun saveGeminiApiKey(apiKey: String) {
        viewModelScope.launch {
            repository.setGeminiApiKey(apiKey.trim())
            val lang = preferences.value.language
            _toastMessage.value = if (apiKey.trim().isEmpty()) {
                if (lang == AppLanguage.SINDHI) "API Key صاف ڪئي وئي" else "API Key cleared"
            } else {
                if (lang == AppLanguage.SINDHI) "Gemini API Key محفوظ ٿي وئي" else "Gemini API Key saved locally"
            }
            _aiGeneratorState.update { it.copy(errorMessage = null) }
            _aiTutorState.update { it.copy(errorMessage = null) }
        }
    }

    fun sendTutorMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _aiTutorState.value.isSending) return

        val userMsg = AiChatMessage(isUser = true, text = text)
        val historySnapshot = _aiTutorState.value.messages
        _aiTutorState.update {
            it.copy(
                messages = it.messages + userMsg,
                isSending = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val prefs = preferences.value
            try {
                val reply = geminiClient.askTutor(
                    apiKey = prefs.geminiApiKey,
                    history = historySnapshot,
                    userMessage = text,
                    language = prefs.language
                )
                val botMsg = AiChatMessage(isUser = false, text = reply)
                _aiTutorState.update {
                    it.copy(
                        messages = it.messages + botMsg,
                        isSending = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message ?: "Unable to get response"
                _aiTutorState.update {
                    it.copy(
                        messages = it.messages + AiChatMessage(isUser = false, text = msg, isError = true),
                        isSending = false,
                        errorMessage = msg
                    )
                }
            }
        }
    }

    fun clearTutorChat() {
        _aiTutorState.value = AiTutorUiState()
    }

    fun explainQuestionWithAi(question: QuestionEntity, selectedIndex: Int?) {
        if (_aiExplanationState.value.loadingQuestionId == question.id) return
        _aiExplanationState.update {
            it.copy(
                loadingQuestionId = question.id,
                errors = it.errors - question.id
            )
        }

        viewModelScope.launch {
            val prefs = preferences.value
            try {
                val explanation = geminiClient.explainQuestion(
                    apiKey = prefs.geminiApiKey,
                    question = question,
                    selectedOptionIndex = selectedIndex,
                    language = prefs.language
                )
                _aiExplanationState.update {
                    it.copy(
                        explanations = it.explanations + (question.id to explanation),
                        loadingQuestionId = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val err = e.message ?: "Failed to load AI explanation"
                _aiExplanationState.update {
                    it.copy(
                        loadingQuestionId = null,
                        errors = it.errors + (question.id to err)
                    )
                }
            }
        }
    }

    fun clearAiGeneratorError() {
        _aiGeneratorState.update { it.copy(errorMessage = null) }
    }

    fun generateAiMcqQuiz(
        subject: SubjectId,
        difficulty: QuizDifficulty,
        count: Int,
        onReady: () -> Unit
    ) {
        if (_aiGeneratorState.value.isGenerating) return
        _aiGeneratorState.value = AiGeneratorUiState(isGenerating = true)

        viewModelScope.launch {
            val prefs = preferences.value
            try {
                val generated = geminiClient.generateMcqs(
                    apiKey = prefs.geminiApiKey,
                    subject = subject,
                    difficulty = difficulty,
                    count = count,
                    language = prefs.language
                )
                timerJob?.cancel()
                val duration = (generated.size * 50).coerceIn(300, 1800)
                val config = QuizSessionConfig(
                    titleSd = "AI ${subject.titleSd} (${difficulty.labelSd})",
                    titleEn = "AI ${subject.titleEn} (${difficulty.labelEn})",
                    mode = QuizMode.AI_GENERATED,
                    subjectId = subject,
                    durationSeconds = duration
                )
                _quizState.value = ActiveQuizState(
                    config = config,
                    questions = generated,
                    currentIndex = 0,
                    selectedAnswers = emptyMap(),
                    remainingSeconds = duration,
                    totalDurationSeconds = duration,
                    isLoading = false
                )
                _aiGeneratorState.value = AiGeneratorUiState(isGenerating = false)
                startTimer()
                onReady()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiGeneratorState.value = AiGeneratorUiState(
                    isGenerating = false,
                    errorMessage = e.message ?: "Failed to generate MCQs"
                )
            }
        }
    }

    fun toggleLectureWatched(lectureId: Int, watched: Boolean) {
        viewModelScope.launch {
            repository.toggleLectureWatched(lectureId, watched)
        }
    }

    fun addAdminLecture(
        subject: SubjectId,
        title: String,
        teacherName: String,
        duration: String,
        youtubeUrl: String,
        description: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.addAdminLecture(subject, title, teacherName, duration, youtubeUrl, description)
            res.fold(
                onSuccess = {
                    val msg = if (preferences.value.language == AppLanguage.SINDHI) {
                        "نئون ليڪچر محفوظ ٿي ويو"
                    } else {
                        "Lecture added successfully"
                    }
                    _toastMessage.value = msg
                    onResult(true, msg)
                },
                onFailure = { onResult(false, it.message ?: "Unable to add lecture") }
            )
        }
    }

    fun addAdminMcq(
        subject: SubjectId,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanation: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.addAdminMcq(
                subject, questionText, optionA, optionB, optionC, optionD, correctIndex, explanation
            )
            res.fold(
                onSuccess = {
                    val msg = if (preferences.value.language == AppLanguage.SINDHI) {
                        "نئون MCQ محفوظ ٿي ويو"
                    } else {
                        "MCQ added successfully"
                    }
                    _toastMessage.value = msg
                    onResult(true, msg)
                },
                onFailure = { onResult(false, it.message ?: "Unable to add MCQ") }
            )
        }
    }

    fun exportLecturesJson(onReady: (String) -> Unit) {
        viewModelScope.launch { onReady(repository.exportLecturesJson()) }
    }

    fun exportQuestionsJson(onReady: (String) -> Unit) {
        viewModelScope.launch { onReady(repository.exportQuestionsJson()) }
    }

    fun exportScienceNotesJson(onReady: (String) -> Unit) {
        viewModelScope.launch { onReady(repository.exportScienceNotesJson()) }
    }

    // ---- Science Notes Module ----
    fun selectScienceNote(note: ScienceNoteEntity) {
        _selectedNote.value = note
    }

    fun explainScienceNoteWithAi(note: ScienceNoteEntity) {
        if (_noteAiState.value.loadingNoteId == note.id) return
        _noteAiState.update {
            it.copy(loadingNoteId = note.id, errors = it.errors - note.id)
        }
        viewModelScope.launch {
            val prefs = preferences.value
            try {
                val explanation = geminiClient.explainScienceNote(
                    apiKey = prefs.geminiApiKey,
                    note = note,
                    language = prefs.language
                )
                _noteAiState.update {
                    it.copy(
                        explanations = it.explanations + (note.id to explanation),
                        loadingNoteId = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _noteAiState.update {
                    it.copy(
                        loadingNoteId = null,
                        errors = it.errors + (note.id to (e.message ?: "Unable to fetch AI explanation"))
                    )
                }
            }
        }
    }

    // ---- Islamic Corner & Live Weather ----
    fun selectSindhCity(city: SindhCity) {
        viewModelScope.launch {
            repository.setSelectedCity(city)
            selectLocation(SindhQuickLocations.fromCity(city))
        }
    }

    fun selectLocation(place: LocationPlace) {
        viewModelScope.launch {
            _selectedLocation.value = place
            _locationSearchResults.value = emptyList()
            repository.saveSelectedLocation(place)
            refreshIslamicWeatherForCoords(place.lat, place.lon, place.nameEn)
        }
    }

    fun searchLocations(query: String) {
        val clean = query.trim()
        if (clean.length < 2) {
            _locationSearchResults.value = emptyList()
            _isSearchingLocations.value = false
            return
        }
        viewModelScope.launch {
            _isSearchingLocations.value = true
            islamicApi.searchLocations(clean).fold(
                onSuccess = { results ->
                    _locationSearchResults.value = results
                },
                onFailure = {
                    val localMatches = SindhQuickLocations.all.filter {
                        it.nameEn.contains(clean, ignoreCase = true) ||
                            it.nameSd.contains(clean, ignoreCase = true) ||
                            it.region.contains(clean, ignoreCase = true)
                    }
                    _locationSearchResults.value = localMatches
                }
            )
            _isSearchingLocations.value = false
        }
    }

    fun clearLocationSearchResults() {
        _locationSearchResults.value = emptyList()
    }

    fun refreshIslamicWeather(city: SindhCity = preferences.value.selectedCity) {
        val loc = _selectedLocation.value
        refreshIslamicWeatherForCoords(loc.lat, loc.lon, loc.nameEn)
    }

    fun refreshIslamicWeatherForCoords(lat: Double, lon: Double, label: String) {
        viewModelScope.launch {
            _islamicWeatherState.update { it.copy(isLoading = true, errorMessage = null) }
            val weatherResult = islamicApi.fetchWeatherByCoords(lat, lon, label)
            val prayerResult = islamicApi.fetchPrayerTimingsByCoords(lat, lon)

            val cachedW = repository.loadCachedWeather()
            val cachedP = repository.loadCachedPrayers()

            val weather = weatherResult.getOrNull()?.also {
                repository.saveCachedWeather(it)
            } ?: cachedW?.copy(cityName = label, isOfflineFallback = true) ?: WeatherData(
                cityName = label,
                temperatureC = 29.0,
                humidityPercent = 45,
                windSpeedKmh = 12.0,
                weatherCode = 0,
                isDayTime = true,
                tempMaxC = 33.0,
                tempMinC = 21.0,
                isOfflineFallback = true
            )

            val prayers = prayerResult.getOrNull()?.also {
                repository.saveCachedPrayers(it)
                PrayerScheduler.saveAndSchedule(
                    getApplication(),
                    PrayerScheduler.loadPrefs(getApplication()),
                    it
                )
            } ?: cachedP ?: PrayerTimingsData(
                fajr = "05:35",
                sunrise = "06:58",
                dhuhr = "12:25",
                asr = "15:40",
                maghrib = "17:52",
                isha = "19:15",
                hijriDate = if (preferences.value.language == AppLanguage.SINDHI) "آف لائين تاريخ" else "Offline Mode",
                gregorianDate = com.example.data.SindhiDateHelper.formatGregorian(),
                isOfflineFallback = true
            )

            val err = if (weatherResult.isFailure && prayerResult.isFailure) {
                if (preferences.value.language == AppLanguage.SINDHI) {
                    "انٽرنيٽ نه آهي — محفوظ / آف لائين ڊيٽا ڏيکاري پئي وڃي."
                } else {
                    "Offline — showing saved / approximate timings."
                }
            } else {
                null
            }
            _islamicWeatherState.value = IslamicWeatherUiState(
                isLoading = false,
                weather = weather,
                prayers = prayers,
                errorMessage = err
            )
        }
    }

    // ---- Email Sign-Up with OTP & Password Reset ----
    fun startEmailSignUpWithOtp(
        name: String,
        email: String,
        password: String,
        onNavigateToOtp: () -> Unit
    ) {
        val cleanEmail = email.trim()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            _authFeedback.value = AuthFeedback(
                errorMessage = if (preferences.value.language == AppLanguage.SINDHI) {
                    "مهرباني ڪري صحيح اي ميل داخل ڪريو"
                } else {
                    "Please enter a valid email address"
                }
            )
            return
        }
        if (password.length < 6) {
            _authFeedback.value = AuthFeedback(
                errorMessage = if (preferences.value.language == AppLanguage.SINDHI) {
                    "پاسورڊ گهٽ ۾ گهٽ 6 اکرن جو هجڻ گهرجي"
                } else {
                    "Password must be at least 6 characters"
                }
            )
            return
        }
        viewModelScope.launch {
            _authFeedback.value = AuthFeedback(isLoading = true)
            val prefs = preferences.value
            val useSupabase = supabaseAuth.isConfigured(prefs.supabaseUrl, prefs.supabaseAnonKey)
            if (useSupabase) {
                val res = supabaseAuth.signUpWithEmailOtp(
                    supabaseUrl = prefs.supabaseUrl,
                    anonKey = prefs.supabaseAnonKey,
                    email = cleanEmail,
                    password = password,
                    fullName = name
                )
                res.fold(
                    onSuccess = {
                        _otpSession.value = PendingOtpSession(
                            email = cleanEmail,
                            fullName = name.trim().ifBlank { "Student" },
                            password = password,
                            isRemoteSupabase = true,
                            secondsUntilResend = 60
                        )
                        startOtpCountdown()
                        _authFeedback.value = AuthFeedback()
                        onNavigateToOtp()
                    },
                    onFailure = { err ->
                        _authFeedback.value = AuthFeedback(errorMessage = err.message ?: "Sign-up failed")
                    }
                )
            } else {
                // Offline / unconfigured Supabase fallback with transparent local demo OTP
                val code = (100000..999999).random().toString()
                _otpSession.value = PendingOtpSession(
                    email = cleanEmail,
                    fullName = name.trim().ifBlank { "Student" },
                    password = password,
                    isRemoteSupabase = false,
                    localDemoCode = code,
                    secondsUntilResend = 45
                )
                startOtpCountdown()
                _authFeedback.value = AuthFeedback()
                onNavigateToOtp()
            }
        }
    }

    fun verifyOtpCode(codeInput: String, onVerified: () -> Unit) {
        val session = _otpSession.value
        val code = codeInput.trim()
        if (code.length < 6) {
            _otpSession.update { it.copy(errorMessage = "Enter the 6-digit verification code") }
            return
        }
        viewModelScope.launch {
            _otpSession.update { it.copy(isVerifying = true, errorMessage = null) }
            val prefs = preferences.value
            if (session.isRemoteSupabase) {
                val res = supabaseAuth.verifyEmailOtp(
                    supabaseUrl = prefs.supabaseUrl,
                    anonKey = prefs.supabaseAnonKey,
                    email = session.email,
                    code = code
                )
                if (res.isFailure) {
                    _otpSession.update {
                        it.copy(
                            isVerifying = false,
                            errorMessage = res.exceptionOrNull()?.message ?: "Invalid verification code"
                        )
                    }
                    return@launch
                }
            } else {
                if (code != session.localDemoCode) {
                    _otpSession.update {
                        it.copy(isVerifying = false, errorMessage = "Invalid code. Check the displayed code.")
                    }
                    return@launch
                }
            }
            val reg = repository.registerLocalUser(session.fullName, session.email, session.password)
            reg.fold(
                onSuccess = { user ->
                    repository.setUserEmailVerified(user.id, true)
                    otpCountdownJob?.cancel()
                    _otpSession.value = PendingOtpSession()
                    _toastMessage.value = if (prefs.language == AppLanguage.SINDHI) {
                        "اي ميل تصديق ٿي وئي!"
                    } else {
                        "Email verified & account created!"
                    }
                    onVerified()
                },
                onFailure = { err ->
                    _otpSession.update {
                        it.copy(isVerifying = false, errorMessage = err.message ?: "Account creation failed")
                    }
                }
            )
        }
    }

    fun resendOtpCode() {
        val session = _otpSession.value
        if (session.secondsUntilResend > 0 || session.email.isBlank()) return
        viewModelScope.launch {
            val prefs = preferences.value
            if (session.isRemoteSupabase) {
                val res = supabaseAuth.resendEmailOtp(prefs.supabaseUrl, prefs.supabaseAnonKey, session.email)
                res.fold(
                    onSuccess = {
                        _otpSession.update { it.copy(secondsUntilResend = 60, errorMessage = null) }
                        startOtpCountdown()
                        _toastMessage.value = "Verification code resent to ${session.email}"
                    },
                    onFailure = { err ->
                        _otpSession.update { it.copy(errorMessage = err.message ?: "Could not resend code") }
                    }
                )
            } else {
                val newCode = (100000..999999).random().toString()
                _otpSession.update {
                    it.copy(localDemoCode = newCode, secondsUntilResend = 45, errorMessage = null)
                }
                startOtpCountdown()
            }
        }
    }

    fun sendForgotPasswordEmail(email: String, onDone: (String) -> Unit) {
        val clean = email.trim()
        if (!clean.contains("@")) {
            onDone("Please enter a valid email address")
            return
        }
        viewModelScope.launch {
            val prefs = preferences.value
            if (supabaseAuth.isConfigured(prefs.supabaseUrl, prefs.supabaseAnonKey)) {
                val res = supabaseAuth.sendPasswordResetEmail(prefs.supabaseUrl, prefs.supabaseAnonKey, clean)
                res.fold(
                    onSuccess = { onDone("Password reset link sent to $clean") },
                    onFailure = { onDone(it.message ?: "Could not send reset email") }
                )
            } else {
                onDone("Configure Supabase URL & Anon Key in Admin Panel to send live email reset links. For local testing, register a new account or continue as Guest.")
            }
        }
    }

    private fun startOtpCountdown() {
        otpCountdownJob?.cancel()
        otpCountdownJob = viewModelScope.launch {
            while (_otpSession.value.secondsUntilResend > 0) {
                delay(1000)
                _otpSession.update { it.copy(secondsUntilResend = (it.secondsUntilResend - 1).coerceAtLeast(0)) }
            }
        }
    }

    // ---- Admin Panel Actions & Remote Content Sync ----
    fun addAdminScienceNote(
        category: ScienceNoteCategory,
        chapterNumber: Int,
        title: String,
        summary: String,
        coreIdeas: String,
        modelTitle: String,
        modelLabels: String,
        activity: String,
        selfCheck: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.addScienceNote(
                category, chapterNumber, title, summary, coreIdeas, modelTitle, modelLabels, activity, selfCheck
            )
            res.fold(
                onSuccess = {
                    val msg = "Science chapter saved"
                    _toastMessage.value = msg
                    onResult(true, msg)
                },
                onFailure = { onResult(false, it.message ?: "Unable to save chapter") }
            )
        }
    }

    fun deleteScienceNote(id: Int) {
        viewModelScope.launch { repository.deleteScienceNote(id) }
    }

    fun addTextbookLink(grade: String, title: String, url: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            repository.addTextbookLink(grade, title, url).fold(
                onSuccess = {
                    _toastMessage.value = "Textbook link added"
                    onResult(true, "Textbook link added")
                },
                onFailure = { onResult(false, it.message ?: "Invalid link") }
            )
        }
    }

    fun deleteTextbookLink(id: Int) {
        viewModelScope.launch { repository.deleteTextbookLink(id) }
    }

    fun addAnnouncement(title: String, body: String, badge: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            repository.addAnnouncement(title, body, badge).fold(
                onSuccess = {
                    _toastMessage.value = "Announcement published"
                    onResult(true, "Announcement published")
                },
                onFailure = { onResult(false, it.message ?: "Error publishing announcement") }
            )
        }
    }

    fun toggleAnnouncement(id: Int, active: Boolean) {
        viewModelScope.launch { repository.toggleAnnouncement(id, active) }
    }

    fun deleteAnnouncement(id: Int) {
        viewModelScope.launch { repository.deleteAnnouncement(id) }
    }

    fun syncRemoteNotes(url: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            repository.syncRemoteNotes(url.trim()).fold(
                onSuccess = { count -> onResult("Synced $count Science Notes chapters!") },
                onFailure = { onResult("Sync failed: ${it.message}") }
            )
        }
    }

    fun syncRemoteMcqs(url: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            repository.syncRemoteMcqs(url.trim()).fold(
                onSuccess = { count -> onResult("Synced $count MCQs!") },
                onFailure = { onResult("Sync failed: ${it.message}") }
            )
        }
    }

    fun syncRemoteConfig(url: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            repository.syncRemoteConfig(url.trim(), preferences.value).fold(
                onSuccess = { cfg -> onResult("Synced v${cfg.latestVersionName} (${cfg.announcements.size} banners, ${cfg.textbooks.size} books)") },
                onFailure = { onResult("Config sync failed: ${it.message}") }
            )
        }
    }

    fun saveRemoteConfig(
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
        updateDownloadUrl: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            repository.updateRemoteConfigSettings(
                remoteNotesUrl, remoteMcqsUrl, remoteConfigUrl, supabaseUrl, supabaseAnonKey,
                adminEmail, latestVersionCode, latestVersionName, forceUpdate,
                maintenanceMode, maintenanceMessage, updateDownloadUrl
            )
            _toastMessage.value = "Remote config & update settings saved"
            onSaved()
        }
    }

    fun changePassword(current: String, newPassword: String, onResult: (Boolean, String) -> Unit) {
        val userId = currentUser.value?.id
        if (userId == null) {
            onResult(false, "Please sign in first")
            return
        }
        viewModelScope.launch {
            val result = repository.changePassword(userId, current, newPassword)
            result.fold(
                onSuccess = { onResult(true, "Password updated successfully") },
                onFailure = { onResult(false, it.message ?: "Unable to update password") }
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                "نتيجن جي تاريخ صاف ڪئي وئي"
            } else {
                "Attempt history cleared"
            }
        }
    }

    fun startSubjectQuiz(
        subject: SubjectId,
        perQuestionTimerEnabled: Boolean = false,
        negativeMarkingEnabled: Boolean = false,
        difficultyFilter: QuizDifficulty? = null,
        onReady: () -> Unit
    ) {
        startQuiz(
            config = QuizSessionConfig(
                titleSd = subject.titleSd,
                titleEn = subject.titleEn,
                mode = QuizMode.MCQS_PRACTICE,
                subjectId = subject,
                durationSeconds = 600
            ),
            perQuestionTimerEnabled = perQuestionTimerEnabled,
            negativeMarkingEnabled = negativeMarkingEnabled,
            shuffleQuestions = false,
            onReady = onReady
        )
    }

    fun startRandomPractice(
        perQuestionTimerEnabled: Boolean = true,
        negativeMarkingEnabled: Boolean = false,
        onReady: () -> Unit
    ) {
        startQuiz(
            config = QuizSessionConfig(
                titleSd = "مکس مشق (Random)",
                titleEn = "Random Practice",
                mode = QuizMode.MCQS_PRACTICE,
                durationSeconds = 900
            ),
            perQuestionTimerEnabled = perQuestionTimerEnabled,
            negativeMarkingEnabled = negativeMarkingEnabled,
            shuffleQuestions = true,
            limitCount = 15,
            onReady = onReady
        )
    }

    fun startMistakePractice(onReady: () -> Unit) {
        val mistakes = _mistakeNotebook.value
        if (mistakes.isEmpty()) {
            _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                "غلطين جي نوٽ بڪ خالي آهي!"
            } else {
                "Your Mistake Notebook is empty!"
            }
            return
        }
        timerJob?.cancel()
        val cfg = QuizSessionConfig(
            titleSd = "غلطين جي دہرائي",
            titleEn = "Mistake Notebook Review",
            mode = QuizMode.BOOKMARKS,
            durationSeconds = (mistakes.size * 20).coerceAtLeast(180)
        )
        _quizState.value = ActiveQuizState(
            config = cfg,
            questions = mistakes,
            currentIndex = 0,
            remainingSeconds = cfg.durationSeconds,
            totalDurationSeconds = cfg.durationSeconds,
            perQuestionTimerEnabled = false,
            perQuestionSecondsLeft = 15,
            negativeMarkingEnabled = false,
            isLoading = false
        )
        startTimer()
        onReady()
    }

    fun startOnlineMockQuiz(
        mockQuiz: MockQuizItem,
        overrideNegativeMarking: Boolean? = null,
        onReady: () -> Unit
    ) {
        timerJob?.cancel()
        val neg = overrideNegativeMarking ?: mockQuiz.negativeMarking
        val questions = mockQuiz.questions
        if (questions.isEmpty()) {
            startModeQuiz(QuizMode.MOCK_TEST, onReady)
            return
        }
        val perQSec = mockQuiz.timePerQuestionSeconds.coerceIn(5, 180)
        val totalSec = questions.size * perQSec
        val cfg = QuizSessionConfig(
            titleSd = mockQuiz.titleSd,
            titleEn = mockQuiz.titleEn,
            mode = QuizMode.MOCK_TEST,
            durationSeconds = totalSec
        )
        _quizState.value = ActiveQuizState(
            config = cfg,
            questions = questions,
            currentIndex = 0,
            selectedAnswers = emptyMap(),
            remainingSeconds = totalSec,
            totalDurationSeconds = totalSec,
            perQuestionTimerEnabled = true, // Strictly ON by default in Mock Test Mode
            perQuestionSecondsLeft = perQSec,
            negativeMarkingEnabled = neg,
            isLoading = false
        )
        startTimer()
        onReady()
    }

    fun startCategoryQuiz(category: ExamCategoryId, onReady: () -> Unit) {
        startQuiz(
            config = QuizSessionConfig(
                titleSd = category.titleSd,
                titleEn = category.titleEn,
                mode = QuizMode.MOCK_TEST,
                categoryId = category,
                durationSeconds = 900
            ),
            perQuestionTimerEnabled = true,
            negativeMarkingEnabled = (category == ExamCategoryId.SPSC),
            onReady = onReady
        )
    }

    fun startModeQuiz(mode: QuizMode, onReady: () -> Unit) {
        val config = when (mode) {
            QuizMode.MCQS_PRACTICE -> QuizSessionConfig(
                titleSd = "MCQs مشق",
                titleEn = "MCQs Practice",
                mode = mode,
                durationSeconds = 1200
            )
            QuizMode.MOCK_TEST -> QuizSessionConfig(
                titleSd = "مڪمل Mock Test",
                titleEn = "Full Mock Test",
                mode = mode,
                durationSeconds = 1200
            )
            QuizMode.PAST_PAPERS -> QuizSessionConfig(
                titleSd = "گذريل پيپرز",
                titleEn = "Past Papers",
                mode = mode,
                durationSeconds = 1200
            )
            QuizMode.BOOKMARKS -> QuizSessionConfig(
                titleSd = "پسنديده سوال",
                titleEn = "Saved Questions",
                mode = mode,
                durationSeconds = 900
            )
            QuizMode.AI_GENERATED -> QuizSessionConfig(
                titleSd = "AI نوان سوال",
                titleEn = "AI Generated Quiz",
                mode = mode,
                durationSeconds = 900
            )
        }
        startQuiz(
            config = config,
            perQuestionTimerEnabled = (mode == QuizMode.MOCK_TEST),
            negativeMarkingEnabled = false,
            onReady = onReady
        )
    }

    fun retryLastQuiz(onReady: () -> Unit) {
        val current = _quizState.value
        val cfg = current.config ?: return
        val perQ = current.perQuestionDurationSeconds.coerceAtLeast(10)
        if (current.questions.isNotEmpty()) {
            timerJob?.cancel()
            val duration = if (current.perQuestionTimerEnabled) {
                current.questions.size * perQ
            } else {
                (current.questions.size * 45).coerceIn(180, 3600)
            }
            _quizState.value = ActiveQuizState(
                config = cfg,
                questions = current.questions.shuffled(),
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                remainingSeconds = duration,
                totalDurationSeconds = duration,
                perQuestionTimerEnabled = current.perQuestionTimerEnabled,
                perQuestionDurationSeconds = perQ,
                perQuestionSecondsLeft = perQ,
                negativeMarkingEnabled = current.negativeMarkingEnabled,
                isLoading = false,
                isFinished = false,
                resultAttempt = null,
                resultSaved = false
            )
            startTimer()
            onReady()
        } else {
            startQuiz(cfg, onReady = onReady)
        }
    }

    /**
     * Collects a deduplicated pool from Room DB, online/bundled mock quizzes catalog,
     * and live Firestore MCQs, then draws [targetCount] MCQs distributed as equally
     * as possible across all subjects, shuffled freshly on every invocation.
     */
    private suspend fun buildBalancedShuffledPool(
        targetCount: Int,
        extraCloudQuestions: List<QuestionEntity>
    ): List<QuestionEntity> {
        val baseCfg = QuizSessionConfig(
            titleSd = "مڪمل امتحان",
            titleEn = "Balanced Exam Pool",
            mode = QuizMode.MOCK_TEST,
            durationSeconds = targetCount * 30
        )
        val localRoom = runCatching { repository.loadQuestions(baseCfg) }.getOrDefault(emptyList())
        val catalogMcqs = _quizzesCatalogState.value.bundle.quizzes.flatMap { it.questions }
        val assetSolvedMcqs = JestSolvedMcqsLoader.loadQuestionsFromAssets(getApplication())
        val subjectBankMcqs = SubjectMcqsBankLoader.loadAllQuestions(getApplication())
        val mergedRemoteAndAssets = JestSolvedMcqsLoader.mergeWithRemote(
            assetItems = assetSolvedMcqs,
            remoteMcqs = extraCloudQuestions
        )
        val combined = SubjectMcqsBankLoader.deduplicate(
            mergedRemoteAndAssets + subjectBankMcqs + catalogMcqs + localRoom
        )
        if (combined.isEmpty()) return emptyList()

        val bySubject = combined.groupBy { it.subjectId }
            .mapValues { (_, list) ->
                AttemptedMcqsStorage.orderUnseenFirst(getApplication(), list).toMutableList()
            }
            .toMutableMap()
        val subjectsOrder = SubjectId.entries.shuffled()
        val picked = mutableListOf<QuestionEntity>()

        // Round-robin pick from every subject so distribution stays balanced
        while (picked.size < targetCount) {
            var addedInRound = false
            for (subj in subjectsOrder) {
                val bucket = bySubject[subj.name]
                if (!bucket.isNullOrEmpty()) {
                    picked.add(bucket.removeAt(0))
                    addedInRound = true
                    if (picked.size >= targetCount) break
                }
            }
            if (!addedInRound) break
        }
        val finalSelection = picked.shuffled()
        AttemptedMcqsStorage.markAttempted(getApplication(), finalSelection, combined.size)
        return finalSelection
    }

    fun startCustomQuestionsQuiz(
        titleEn: String,
        titleSd: String,
        questions: List<QuestionEntity>,
        durationPerQuestionSec: Int = 30,
        mode: QuizMode = QuizMode.PAST_PAPERS,
        onReady: () -> Unit
    ) {
        if (questions.isEmpty()) return
        timerJob?.cancel()
        val perQ = durationPerQuestionSec.coerceIn(10, 120)
        val duration = questions.size * perQ
        val cfg = QuizSessionConfig(
            titleSd = titleSd,
            titleEn = titleEn,
            mode = mode,
            durationSeconds = duration
        )
        _quizState.value = ActiveQuizState(
            config = cfg,
            questions = questions,
            currentIndex = 0,
            selectedAnswers = emptyMap(),
            remainingSeconds = duration,
            totalDurationSeconds = duration,
            perQuestionTimerEnabled = true,
            perQuestionDurationSeconds = perQ,
            perQuestionSecondsLeft = perQ,
            negativeMarkingEnabled = false,
            isLoading = false
        )
        startTimer()
        onReady()
    }

    fun startQuickQuiz25(
        extraCloudQuestions: List<QuestionEntity> = emptyList(),
        onReady: () -> Unit
    ) {
        timerJob?.cancel()
        viewModelScope.launch {
            val target = 25
            val perQ = 30
            val cfg = QuizSessionConfig(
                titleSd = "تيز ڪوئز (25 سوال • 30 سيڪنڊ)",
                titleEn = "Quick Quiz (25 MCQs • 30s/Q)",
                mode = QuizMode.MOCK_TEST,
                durationSeconds = target * perQ
            )
            _quizState.value = ActiveQuizState(config = cfg, isLoading = true)
            val loaded = buildBalancedShuffledPool(targetCount = target, extraCloudQuestions = extraCloudQuestions)
            if (loaded.isEmpty()) {
                _quizState.value = ActiveQuizState(isLoading = false)
                _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                    "هن وقت ڪوئز سوال موجود نه آهن"
                } else {
                    "No quiz questions available right now"
                }
                return@launch
            }
            val duration = loaded.size * perQ
            _quizState.value = ActiveQuizState(
                config = cfg,
                questions = loaded,
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                remainingSeconds = duration,
                totalDurationSeconds = duration,
                perQuestionTimerEnabled = true,
                perQuestionDurationSeconds = perQ,
                perQuestionSecondsLeft = perQ,
                negativeMarkingEnabled = false,
                isLoading = false
            )
            startTimer()
            onReady()
        }
    }

    fun startScheduledMockTest100(
        extraCloudQuestions: List<QuestionEntity> = emptyList(),
        totalTarget: Int = 100,
        perQuestionSec: Int = 30,
        titleSd: String = "شيڊول ٿيل ماڪ ٽيسٽ (100 سوال)",
        titleEn: String = "Scheduled Mock Test (100 MCQs)",
        isScheduledExamMode: Boolean = false,
        scheduledMockId: String = "default_scheduled_mock",
        scheduledResultDateLabel: String = "",
        onReady: () -> Unit
    ) {
        timerJob?.cancel()
        viewModelScope.launch {
            val target = totalTarget.coerceIn(10, 150)
            val perQ = perQuestionSec.coerceIn(10, 90)
            val cfg = QuizSessionConfig(
                titleSd = titleSd,
                titleEn = titleEn,
                mode = QuizMode.MOCK_TEST,
                durationSeconds = target * perQ,
                isScheduledExamMode = isScheduledExamMode,
                scheduledMockId = scheduledMockId,
                scheduledResultDateLabel = scheduledResultDateLabel
            )
            _quizState.value = ActiveQuizState(
                config = cfg,
                isLoading = true,
                isScheduledExamMode = isScheduledExamMode,
                scheduledMockId = scheduledMockId,
                scheduledResultDateLabel = scheduledResultDateLabel
            )
            val loaded = buildBalancedShuffledPool(targetCount = target, extraCloudQuestions = extraCloudQuestions)
            if (loaded.isEmpty()) {
                _quizState.value = ActiveQuizState(isLoading = false)
                _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                    "ماڪ ٽيسٽ لاءِ سوال موجود نه آهن"
                } else {
                    "No mock test questions available"
                }
                return@launch
            }
            val duration = loaded.size * perQ
            _quizState.value = ActiveQuizState(
                config = cfg,
                questions = loaded,
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                remainingSeconds = duration,
                totalDurationSeconds = duration,
                perQuestionTimerEnabled = !isScheduledExamMode,
                perQuestionDurationSeconds = perQ,
                perQuestionSecondsLeft = perQ,
                negativeMarkingEnabled = false,
                isLoading = false,
                isScheduledExamMode = isScheduledExamMode,
                scheduledMockId = scheduledMockId,
                scheduledResultDateLabel = scheduledResultDateLabel,
                pendingExamSubmission = null
            )
            startTimer()
            onReady()
        }
    }

    private fun startQuiz(
        config: QuizSessionConfig,
        perQuestionTimerEnabled: Boolean = false,
        perQuestionDurationSeconds: Int = 30,
        negativeMarkingEnabled: Boolean = false,
        shuffleQuestions: Boolean = false,
        limitCount: Int? = null,
        onReady: () -> Unit
    ) {
        timerJob?.cancel()
        viewModelScope.launch {
            _quizState.value = ActiveQuizState(config = config, isLoading = true)
            var loaded = repository.loadQuestions(config)
            if (config.mode == QuizMode.PAST_PAPERS) {
                val assetSolved = JestSolvedMcqsLoader.loadQuestionsFromAssets(getApplication())
                loaded = SubjectMcqsBankLoader.deduplicate(assetSolved + loaded)
            } else if (config.mode == QuizMode.MCQS_PRACTICE && config.subjectId != null) {
                val jestMatching = JestSolvedMcqsLoader.loadQuestionsFromAssets(getApplication())
                    .filter { it.subjectId == config.subjectId.name }
                val subjectBank = SubjectMcqsBankLoader.loadBySubject(getApplication(), config.subjectId)
                loaded = SubjectMcqsBankLoader.deduplicate(jestMatching + subjectBank + loaded)
            } else if (config.mode == QuizMode.MCQS_PRACTICE && config.subjectId == null) {
                val assetSolved = JestSolvedMcqsLoader.loadQuestionsFromAssets(getApplication())
                val subjectBank = SubjectMcqsBankLoader.loadAllQuestions(getApplication())
                loaded = SubjectMcqsBankLoader.deduplicate(assetSolved + subjectBank + loaded)
            }
            val poolSizeBeforeLimit = loaded.size
            if (shuffleQuestions) {
                loaded = if (config.mode == QuizMode.MCQS_PRACTICE) {
                    AttemptedMcqsStorage.orderUnseenFirst(getApplication(), loaded)
                } else {
                    loaded.shuffled()
                }
            }
            if (limitCount != null && loaded.size > limitCount) loaded = loaded.take(limitCount)
            if (shuffleQuestions && config.mode == QuizMode.MCQS_PRACTICE && loaded.isNotEmpty()) {
                AttemptedMcqsStorage.markAttempted(getApplication(), loaded, poolSizeBeforeLimit)
            }
            if (loaded.isEmpty()) {
                _quizState.value = ActiveQuizState(isLoading = false)
                _toastMessage.value = if (preferences.value.language == AppLanguage.SINDHI) {
                    "هن سيڪشن ۾ اڃا سوال موجود نه آهن"
                } else {
                    "No questions saved in this section yet"
                }
                return@launch
            }
            val perQ = perQuestionDurationSeconds.coerceAtLeast(10)
            val duration = if (perQuestionTimerEnabled) {
                loaded.size * perQ
            } else {
                (loaded.size * 45).coerceIn(300, 1800)
            }
            _quizState.value = ActiveQuizState(
                config = config,
                questions = loaded,
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                remainingSeconds = duration,
                totalDurationSeconds = duration,
                perQuestionTimerEnabled = perQuestionTimerEnabled,
                perQuestionDurationSeconds = perQ,
                perQuestionSecondsLeft = perQ,
                negativeMarkingEnabled = negativeMarkingEnabled,
                isLoading = false
            )
            startTimer()
            onReady()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _quizState.value
                if (current.isFinished || current.questions.isEmpty()) break
                val q = current.currentQuestion
                val answeredCurrent = q != null && current.selectedAnswers.containsKey(q.id)
                val perQ = current.perQuestionDurationSeconds.coerceAtLeast(10)

                if (current.perQuestionTimerEnabled && !answeredCurrent && q != null) {
                    if (current.perQuestionSecondsLeft <= 1) {
                        val nextTimedOut = current.timedOutQuestionIds + q.id
                        if (current.currentIndex < current.questions.lastIndex) {
                            _quizState.update {
                                it.copy(
                                    timedOutQuestionIds = nextTimedOut,
                                    currentIndex = it.currentIndex + 1,
                                    perQuestionSecondsLeft = perQ,
                                    remainingSeconds = (it.remainingSeconds - 1).coerceAtLeast(1)
                                )
                            }
                        } else {
                            _quizState.update { it.copy(timedOutQuestionIds = nextTimedOut) }
                            finishQuiz()
                            break
                        }
                        continue
                    } else {
                        _quizState.update {
                            it.copy(
                                perQuestionSecondsLeft = it.perQuestionSecondsLeft - 1,
                                remainingSeconds = (it.remainingSeconds - 1).coerceAtLeast(0)
                            )
                        }
                    }
                } else {
                    if (current.remainingSeconds <= 1) {
                        finishQuiz()
                        break
                    } else {
                        _quizState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                    }
                }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        val current = _quizState.value
        val question = current.currentQuestion ?: return
        // Normal mock/practice locks after answering for instant feedback; Exam mode allows changing options freely.
        if (!current.isScheduledExamMode && current.selectedAnswers.containsKey(question.id)) return
        _quizState.update {
            it.copy(selectedAnswers = it.selectedAnswers + (question.id to optionIndex))
        }
    }

    fun nextQuestion(onFinished: () -> Unit) {
        val current = _quizState.value
        val perQ = current.perQuestionDurationSeconds.coerceAtLeast(10)
        if (current.currentIndex < current.questions.lastIndex) {
            _quizState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    perQuestionSecondsLeft = perQ
                )
            }
        } else {
            finishQuiz()
            onFinished()
        }
    }

    fun previousQuestion() {
        _quizState.update {
            val perQ = it.perQuestionDurationSeconds.coerceAtLeast(10)
            if (it.currentIndex > 0) {
                it.copy(currentIndex = it.currentIndex - 1, perQuestionSecondsLeft = perQ)
            } else it
        }
    }

    fun toggleBookmarkCurrent() {
        val current = _quizState.value
        val question = current.currentQuestion ?: return
        val newValue = !question.isBookmarked
        viewModelScope.launch {
            repository.toggleBookmark(question.id, newValue)
            _quizState.update { state ->
                state.copy(
                    questions = state.questions.map { q ->
                        if (q.id == question.id) q.copy(isBookmarked = newValue) else q
                    }
                )
            }
        }
    }

    fun toggleBookmarkById(questionId: Int, currentBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(questionId, !currentBookmarked)
        }
    }

    fun clearPendingExamSubmission() {
        _quizState.update { it.copy(pendingExamSubmission = null) }
    }

    fun finishQuiz() {
        timerJob?.cancel()
        val state = _quizState.value
        if (state.questions.isEmpty() || state.isFinished) return
        val cfg = state.config ?: return
        val total = state.questions.size

        if (state.isScheduledExamMode) {
            var correct = 0
            val answerMap = linkedMapOf<String, Int>()
            state.questions.forEach { q ->
                val selected = state.selectedAnswers[q.id]
                if (selected != null) {
                    answerMap[q.id.toString()] = selected
                    if (selected == q.correctIndex) correct++
                }
            }
            val nowMs = System.currentTimeMillis()
            val pending = ScheduledExamSubmission(
                id = "sub_${nowMs}_${(1000..9999).random()}",
                mockTestId = state.scheduledMockId.ifBlank { "default_scheduled_mock" },
                mockTitle = cfg.titleEn.ifBlank { "Smart Sindh Scheduled Mock Test" },
                selectedAnswers = answerMap,
                score = correct,
                totalQuestions = total,
                submittedAtEpochMs = nowMs,
                resultAnnouncementLabel = state.scheduledResultDateLabel,
                status = "pending",
                resultPublishedAtEpochMs = 0L
            )
            _quizState.update {
                it.copy(
                    isFinished = true,
                    resultAttempt = null,
                    finalScore = 0.0,
                    timedOutCount = 0,
                    mistakesSavedCount = 0,
                    reviewItems = emptyList(),
                    resultSaved = true,
                    pendingExamSubmission = pending
                )
            }
            return
        }

        var correct = 0
        var wrong = 0
        var timedOut = 0
        val mistakesToSave = mutableListOf<QuestionEntity>()
        val review = state.questions.map { q ->
            val selected = state.selectedAnswers[q.id]
            val wasTimedOut = selected == null && state.timedOutQuestionIds.contains(q.id)
            val isCorrect = selected == q.correctIndex
            when {
                isCorrect -> correct++
                wasTimedOut -> {
                    timedOut++
                    mistakesToSave.add(q)
                }
                selected != null -> {
                    wrong++
                    mistakesToSave.add(q)
                }
                else -> timedOut++
            }
            QuizReviewItem(
                question = q,
                selectedOptionIndex = selected,
                isTimedOut = wasTimedOut,
                isCorrect = isCorrect
            )
        }

        val rawScore = if (state.negativeMarkingEnabled) {
            (correct - (wrong * 0.25)).coerceAtLeast(0.0)
        } else {
            correct.toDouble()
        }
        val percentage = if (total > 0) ((rawScore * 100.0) / total).toInt().coerceIn(0, 100) else 0
        val elapsed = (state.totalDurationSeconds - state.remainingSeconds).coerceAtLeast(5)

        val attempt = TestAttemptEntity(
            titleSd = cfg.titleSd,
            titleEn = cfg.titleEn,
            subjectId = cfg.subjectId?.name,
            categoryId = cfg.categoryId?.name,
            mode = cfg.mode.name,
            totalQuestions = total,
            correctCount = correct,
            wrongCount = wrong,
            percentage = percentage,
            durationSeconds = elapsed
        )

        _quizState.update {
            it.copy(
                isFinished = true,
                resultAttempt = attempt,
                finalScore = rawScore,
                timedOutCount = timedOut,
                mistakesSavedCount = mistakesToSave.size,
                reviewItems = review,
                resultSaved = true
            )
        }

        viewModelScope.launch {
            repository.saveAttempt(attempt)
            if (mistakesToSave.isNotEmpty()) {
                val updated = repository.addMistakesToNotebook(mistakesToSave)
                _mistakeNotebook.value = updated
            }
        }
    }

    fun stopQuizTimer() {
        timerJob?.cancel()
    }

    fun startDailyQuiz(onReady: () -> Unit) {
        timerJob?.cancel()
        viewModelScope.launch {
            val cfg = QuizSessionConfig(
                titleSd = "روزانو ڪوئز (10 سوال)",
                titleEn = "Daily Quiz (10 MCQs)",
                mode = QuizMode.MOCK_TEST,
                durationSeconds = 450
            )
            _quizState.value = ActiveQuizState(config = cfg, isLoading = true)
            val localRoom = runCatching { repository.loadQuestions(cfg) }.getOrDefault(emptyList())
            val catalogMcqs = _quizzesCatalogState.value.bundle.quizzes.flatMap { it.questions }
            val assetSolved = JestSolvedMcqsLoader.loadQuestionsFromAssets(getApplication())
            val subjectBank = SubjectMcqsBankLoader.loadAllQuestions(getApplication())
            val combined = SubjectMcqsBankLoader.deduplicate(
                assetSolved + subjectBank + catalogMcqs + localRoom
            )
            val loaded = AttemptedMcqsStorage.pickUnseenShuffled(getApplication(), combined, 10)
            if (loaded.isEmpty()) {
                _quizState.value = ActiveQuizState(isLoading = false)
                return@launch
            }
            _quizState.value = ActiveQuizState(
                config = cfg,
                questions = loaded,
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                remainingSeconds = 450,
                totalDurationSeconds = 450,
                isLoading = false
            )
            startTimer()
            onReady()
        }
    }

    fun toggleEcosystemNotify(service: EcosystemService) {
        viewModelScope.launch {
            val enabled = repository.toggleEcosystemNotify(service.id)
            val lang = preferences.value.language
            _toastMessage.value = if (enabled) {
                if (lang == AppLanguage.SINDHI) {
                    "${service.titleSd} لاءِ اطلاع فعال ڪيو ويو ✓"
                } else {
                    "You'll be notified when ${service.titleEn} launches!"
                }
            } else {
                if (lang == AppLanguage.SINDHI) {
                    "${service.titleSd} جو اطلاع بند ڪيو ويو"
                } else {
                    "Notification alert removed for ${service.titleEn}"
                }
            }
        }
    }

    fun submitSupportReport(
        category: String,
        reference: String,
        message: String,
        onSaved: (SupportReportItem) -> Unit = {}
    ) {
        val cleanMsg = message.trim()
        if (cleanMsg.isEmpty()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(now))
            val newItem = SupportReportItem(
                id = now,
                category = category.trim().ifBlank { "Bug" },
                reference = reference.trim(),
                message = cleanMsg,
                timestampLabel = fmt
            )
            val existing = parseSupportReports(preferences.value.supportReportsJson)
            val updated = (listOf(newItem) + existing).take(25)
            val arr = JSONArray()
            updated.forEach { item ->
                arr.put(
                    JSONObject()
                        .put("id", item.id)
                        .put("category", item.category)
                        .put("reference", item.reference)
                        .put("message", item.message)
                        .put("timestamp", item.timestampLabel)
                )
            }
            repository.saveSupportReportsJson(arr.toString())
            val lang = preferences.value.language
            _toastMessage.value = if (lang == AppLanguage.SINDHI) {
                "توهان جي رپورٽ محفوظ ٿي وئي، مهرباني! ✓"
            } else {
                "Report saved locally. Thank you for helping improve the app!"
            }
            onSaved(newItem)
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        otpCountdownJob?.cancel()
        super.onCleared()
    }
}

fun parseSupportReports(json: String): List<SupportReportItem> = runCatching {
    val arr = JSONArray(json)
    buildList {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            add(
                SupportReportItem(
                    id = o.optLong("id", i.toLong()),
                    category = o.optString("category", "Bug"),
                    reference = o.optString("reference", ""),
                    message = o.optString("message", ""),
                    timestampLabel = o.optString("timestamp", "")
                )
            )
        }
    }
}.getOrDefault(emptyList())
