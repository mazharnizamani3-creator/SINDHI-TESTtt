package com.example.kisan.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.IslamicWeatherApiClient
import com.example.data.WeatherData
import com.example.kisan.ai.KisanCropDoctorClient
import com.example.kisan.data.CropDiagnosisRecord
import com.example.kisan.data.FarmerProfile
import com.example.kisan.data.KisanAnnouncement
import com.example.kisan.data.KisanComment
import com.example.kisan.data.KisanCommunityPost
import com.example.kisan.data.KisanComplaint
import com.example.kisan.data.KisanDistrict
import com.example.kisan.data.KisanDistricts
import com.example.kisan.data.KisanRepository
import com.example.kisan.data.KisanSectionTab
import com.example.kisan.data.MandiDateHelper
import com.example.kisan.data.MandiRateRecord
import com.example.teachersstudio.ai.TeacherMediaCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface KisanAsyncState<out T> {
    data object Idle : KisanAsyncState<Nothing>
    data class Loading(val label: String = "Loading...") : KisanAsyncState<Nothing>
    data class Success<T>(val data: T) : KisanAsyncState<T>
    data class Error(val message: String) : KisanAsyncState<Nothing>
}

class KisanViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = KisanRepository(application)
    private val weatherClient = IslamicWeatherApiClient()

    private val _selectedTab = MutableStateFlow(KisanSectionTab.DASHBOARD)
    val selectedTab: StateFlow<KisanSectionTab> = _selectedTab.asStateFlow()

    private val _isSindhi = MutableStateFlow(repo.loadSindhiMode())
    val isSindhi: StateFlow<Boolean> = _isSindhi.asStateFlow()

    private val _district = MutableStateFlow(KisanDistricts.findByName(repo.loadSelectedDistrict()))
    val district: StateFlow<KisanDistrict> = _district.asStateFlow()

    private val _weatherState = MutableStateFlow<KisanAsyncState<WeatherData>>(KisanAsyncState.Idle)
    val weatherState: StateFlow<KisanAsyncState<WeatherData>> = _weatherState.asStateFlow()

    private val _allMandiRates = MutableStateFlow<List<MandiRateRecord>>(emptyList())
    val allMandiRates: StateFlow<List<MandiRateRecord>> = _allMandiRates.asStateFlow()

    private val _announcements = MutableStateFlow<List<KisanAnnouncement>>(emptyList())
    val announcements: StateFlow<List<KisanAnnouncement>> = _announcements.asStateFlow()

    private val _profile = MutableStateFlow(FarmerProfile(district = repo.loadSelectedDistrict()))
    val profile: StateFlow<FarmerProfile> = _profile.asStateFlow()

    private val _topFarmer = MutableStateFlow<FarmerProfile?>(null)
    val topFarmer: StateFlow<FarmerProfile?> = _topFarmer.asStateFlow()

    private val _diagnosisState = MutableStateFlow<KisanAsyncState<CropDiagnosisRecord>>(KisanAsyncState.Idle)
    val diagnosisState: StateFlow<KisanAsyncState<CropDiagnosisRecord>> = _diagnosisState.asStateFlow()

    private val _diagnosisHistory = MutableStateFlow<List<CropDiagnosisRecord>>(emptyList())
    val diagnosisHistory: StateFlow<List<CropDiagnosisRecord>> = _diagnosisHistory.asStateFlow()

    private val _communityPosts = MutableStateFlow<List<KisanCommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<KisanCommunityPost>> = _communityPosts.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    val isSignedIn: Boolean get() = repo.isSignedIn()
    val currentUid: String? get() = repo.currentUid()

    init {
        refreshAll()
    }

    fun clearToast() { _toast.value = null }
    fun selectTab(tab: KisanSectionTab) { _selectedTab.value = tab }

    fun toggleLanguage() {
        val next = !_isSindhi.value
        _isSindhi.value = next
        repo.saveSindhiMode(next)
    }

    fun selectDistrict(d: KisanDistrict) {
        _district.value = d
        repo.saveSelectedDistrict(d.nameEn)
        viewModelScope.launch {
            fetchWeatherForDistrict(d)
            val updated = _profile.value.copy(district = d.nameEn)
            _profile.value = updated
            repo.saveFarmerProfile(updated)
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isRefreshing.value = true
            fetchWeatherForDistrict(_district.value)
            _allMandiRates.value = repo.loadMandiRates()
            _announcements.value = repo.loadAnnouncements()
            _profile.value = repo.loadFarmerProfile()
            _topFarmer.value = repo.loadTopFarmerOfWeek()
            _diagnosisHistory.value = repo.loadDiagnoses()
            _communityPosts.value = repo.loadCommunityPosts()
            _isRefreshing.value = false
        }
    }

    fun fetchWeatherForDistrict(d: KisanDistrict = _district.value) {
        viewModelScope.launch {
            _weatherState.value = KisanAsyncState.Loading("Fetching live weather for ${d.nameEn}...")
            weatherClient.fetchWeatherByCoords(d.lat, d.lon, d.nameEn)
                .onSuccess { data ->
                    _weatherState.value = KisanAsyncState.Success(data)
                }
                .onFailure { err ->
                    _weatherState.value = KisanAsyncState.Error(err.localizedMessage ?: "No internet — unable to load weather.")
                }
        }
    }

    fun activeTodayMandiRates(): List<MandiRateRecord> {
        val activeKey = MandiDateHelper.currentActiveDateKey()
        return _allMandiRates.value.filter { it.dateKey == activeKey }
    }

    // -------- Crop Doctor --------
    fun diagnoseCrop(cropType: String, symptoms: String, photoUri: Uri?) {
        viewModelScope.launch {
            _diagnosisState.value = KisanAsyncState.Loading("Compressing photo & analyzing with AI Crop Doctor...")
            var bytes: ByteArray? = null
            var uploadedUrl = ""
            if (photoUri != null) {
                val comp = TeacherMediaCompressor.compressImageUri(getApplication(), photoUri, maxDimension = 1280, quality = 74)
                comp.onSuccess {
                    bytes = it.bytes
                    if (repo.isSignedIn()) {
                        uploadedUrl = repo.uploadCropPhoto(it.bytes, "doctor_$cropType").orEmpty()
                    }
                }.onFailure {
                    _diagnosisState.value = KisanAsyncState.Error(it.localizedMessage ?: "Unable to read photo.")
                    return@launch
                }
            }
            val result = KisanCropDoctorClient.analyzeCrop(cropType, symptoms, bytes)
            result.onSuccess { rec ->
                val finalRec = rec.copy(photoUrl = uploadedUrl)
                _diagnosisState.value = KisanAsyncState.Success(finalRec)
                repo.saveDiagnosis(finalRec)
                _diagnosisHistory.value = repo.loadDiagnoses()
            }.onFailure { err ->
                _diagnosisState.value = KisanAsyncState.Error(err.localizedMessage ?: "AI analysis failed.")
            }
        }
    }

    // -------- Farmer Profile & Daily Engagement --------
    fun saveProfile(updated: FarmerProfile) {
        viewModelScope.launch {
            val synced = repo.saveFarmerProfile(updated)
            _profile.value = repo.loadFarmerProfile()
            _district.value = KisanDistricts.findByName(updated.district)
            _toast.value = if (synced) "Farmer profile saved to cloud." else "Saved locally (sign in to sync)."
        }
    }

    fun completeDailyQuiz(correctCount: Int) {
        viewModelScope.launch {
            val todayKey = MandiDateHelper.currentActiveDateKey()
            val cur = _profile.value
            if (cur.lastQuizDateKey == todayKey) {
                _toast.value = "You already earned today's quiz points!"
                return@launch
            }
            val earned = correctCount * 10
            val nextPoints = cur.quizPoints + earned
            val badges = cur.badges.toMutableSet()
            if (nextPoints >= 30) badges.add("Smart Kisan Starter")
            if (nextPoints >= 100) badges.add("Water Saver Pro")
            if (nextPoints >= 250) badges.add("Master Sindhi Farmer")
            val next = cur.copy(
                quizPoints = nextPoints,
                badges = badges.toList(),
                lastQuizDateKey = todayKey
            )
            _profile.value = next
            repo.saveFarmerProfile(next)
            _topFarmer.value = repo.loadTopFarmerOfWeek()
            _toast.value = "Earned +$earned points! Total: $nextPoints pts."
        }
    }

    fun toggleWeeklyChallengeDone() {
        viewModelScope.launch {
            val cur = _profile.value
            if (cur.weeklyChallengeDone) return@launch
            val next = cur.copy(
                weeklyChallengeDone = true,
                quizPoints = cur.quizPoints + 25,
                badges = (cur.badges + "Weekly Champion").distinct()
            )
            _profile.value = next
            repo.saveFarmerProfile(next)
            _toast.value = "Weekly challenge completed! +25 bonus points."
        }
    }

    // -------- Community Q&A --------
    fun createPost(cropType: String, question: String, photoUri: Uri?) {
        viewModelScope.launch {
            if (!repo.isSignedIn()) {
                _toast.value = "Please sign in to post in Kisan Community."
                return@launch
            }
            var photoUrl = ""
            if (photoUri != null) {
                TeacherMediaCompressor.compressImageUri(getApplication(), photoUri, maxDimension = 1080, quality = 72)
                    .onSuccess { photoUrl = repo.uploadCropPhoto(it.bytes, "comm").orEmpty() }
            }
            val post = KisanCommunityPost(
                authorName = _profile.value.fullName.ifBlank { "Sindh Farmer" },
                district = _district.value.nameEn,
                cropType = cropType,
                questionText = question,
                photoUrl = photoUrl
            )
            repo.createCommunityPost(post)
                .onSuccess {
                    _communityPosts.value = repo.loadCommunityPosts()
                    _toast.value = "Question posted to Kisan Community."
                }
                .onFailure { _toast.value = it.localizedMessage ?: "Post failed." }
        }
    }

    fun toggleLikePost(post: KisanCommunityPost) {
        val uid = repo.currentUid() ?: run { _toast.value = "Sign in to like posts."; return }
        viewModelScope.launch {
            val likes = post.likedBy.toMutableSet()
            if (!likes.add(uid)) likes.remove(uid)
            val updated = post.copy(likedBy = likes.toList(), likesCount = likes.size)
            repo.updateCommunityPostInteraction(updated)
            _communityPosts.value = _communityPosts.value.map { if (it.id == post.id) updated else it }
        }
    }

    fun addComment(post: KisanCommunityPost, text: String) {
        if (!repo.isSignedIn()) { _toast.value = "Sign in to reply."; return }
        val clean = text.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val newComment = KisanComment(
                id = "c_${System.currentTimeMillis()}",
                authorName = _profile.value.fullName.ifBlank { "Sindh Farmer" },
                isVerifiedExpert = false,
                text = clean
            )
            val updated = post.copy(comments = post.comments + newComment)
            repo.updateCommunityPostInteraction(updated)
            _communityPosts.value = _communityPosts.value.map { if (it.id == post.id) updated else it }
        }
    }

    fun markHelpful(post: KisanCommunityPost, commentId: String) {
        viewModelScope.launch {
            val updated = post.copy(helpfulCommentId = commentId)
            repo.updateCommunityPostInteraction(updated)
            _communityPosts.value = _communityPosts.value.map { if (it.id == post.id) updated else it }
            _toast.value = "Marked answer as helpful!"
        }
    }

    fun reportPost(post: KisanCommunityPost) {
        val uid = repo.currentUid() ?: return
        viewModelScope.launch {
            val reps = post.reportedBy.toMutableSet().apply { add(uid) }
            val updated = post.copy(reportedBy = reps.toList(), reportsCount = reps.size)
            repo.updateCommunityPostInteraction(updated)
            _communityPosts.value = _communityPosts.value.map { if (it.id == post.id) updated else it }
            _toast.value = "Post flagged for admin review."
        }
    }

    fun submitComplaint(name: String, phone: String, category: String, subject: String, details: String) {
        viewModelScope.launch {
            repo.submitComplaint(
                KisanComplaint(
                    farmerName = name,
                    district = _district.value.nameEn,
                    contactPhone = phone,
                    category = category,
                    subject = subject,
                    details = details
                )
            ).onSuccess {
                _toast.value = "Complaint submitted. Official team will review it."
            }.onFailure {
                _toast.value = it.localizedMessage ?: "Failed to submit complaint."
            }
        }
    }
}
