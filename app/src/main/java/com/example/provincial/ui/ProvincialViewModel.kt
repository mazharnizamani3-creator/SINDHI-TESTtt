package com.example.provincial.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.IslamicWeatherApiClient
import com.example.data.WeatherData
import com.example.provincial.ai.SindhAiEngine
import com.example.provincial.data.DistrictResource
import com.example.provincial.data.JobApplicationRecord
import com.example.provincial.data.MySindhProfile
import com.example.provincial.data.ProvincialCatalog
import com.example.provincial.data.ProvincialLang
import com.example.provincial.data.ProvincialRepository
import com.example.provincial.data.ProvincialSection
import com.example.provincial.data.SindhAiMessage
import com.example.provincial.data.SkilledWorkerEntry
import com.example.provincial.data.UrgentBloodRequest
import com.example.provincial.data.WorkerJobEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProvincialViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ProvincialRepository(application)
    private val weatherApi = IslamicWeatherApiClient()

    private val _profile = MutableStateFlow(repo.loadCachedProfile())
    val profile: StateFlow<MySindhProfile> = _profile.asStateFlow()

    private val _activeSection = MutableStateFlow(ProvincialSection.EXPLORE_HUB)
    val activeSection: StateFlow<ProvincialSection> = _activeSection.asStateFlow()

    private val _districtWeather = MutableStateFlow<WeatherData?>(null)
    val districtWeather: StateFlow<WeatherData?> = _districtWeather.asStateFlow()

    private val _weatherError = MutableStateFlow<String?>(null)
    val weatherError: StateFlow<String?> = _weatherError.asStateFlow()

    private val _districtResources = MutableStateFlow<List<DistrictResource>>(emptyList())
    val districtResources: StateFlow<List<DistrictResource>> = _districtResources.asStateFlow()

    private val _jobApplications = MutableStateFlow<List<JobApplicationRecord>>(emptyList())
    val jobApplications: StateFlow<List<JobApplicationRecord>> = _jobApplications.asStateFlow()

    private val _urgentBloodRequests = MutableStateFlow<List<UrgentBloodRequest>>(emptyList())
    val urgentBloodRequests: StateFlow<List<UrgentBloodRequest>> = _urgentBloodRequests.asStateFlow()

    private val _skilledWorkers = MutableStateFlow<List<SkilledWorkerEntry>>(emptyList())
    val skilledWorkers: StateFlow<List<SkilledWorkerEntry>> = _skilledWorkers.asStateFlow()

    private val _workerJobs = MutableStateFlow<List<WorkerJobEntry>>(emptyList())
    val workerJobs: StateFlow<List<WorkerJobEntry>> = _workerJobs.asStateFlow()

    private val _aiChat = MutableStateFlow<List<SindhAiMessage>>(
        listOf(
            SindhAiMessage(
                isUser = false,
                text = "Salam! I am Sindh AI — ask me anything in English, سنڌي, or اردو about education, jobs, citizen services, agriculture, business, or general info."
            )
        )
    )
    val aiChat: StateFlow<List<SindhAiMessage>> = _aiChat.asStateFlow()

    private val _aiBusy = MutableStateFlow(false)
    val aiBusy: StateFlow<Boolean> = _aiBusy.asStateFlow()

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    val isSignedIn: Boolean get() = repo.isSignedIn()
    val currentLanguage: ProvincialLang get() = ProvincialLang.fromCode(_profile.value.preferredLanguage)

    init {
        refreshAll()
    }

    fun clearToast() { _toast.value = null }
    fun selectSection(section: ProvincialSection) { _activeSection.value = section }

    fun setLanguage(lang: ProvincialLang) {
        val next = _profile.value.copy(preferredLanguage = lang.code)
        _profile.value = next
        viewModelScope.launch { repo.saveProfile(next) }
    }

    fun refreshAll() {
        viewModelScope.launch {
            val prof = repo.loadProfile()
            _profile.value = prof
            fetchWeather(prof.district)
            _districtResources.value = repo.loadDistrictResources(prof.district)
            _jobApplications.value = repo.loadJobApplications()
            _urgentBloodRequests.value = repo.loadUrgentBloodRequests()
            _skilledWorkers.value = repo.loadSkilledWorkers()
            _workerJobs.value = repo.loadWorkerJobs()
        }
    }

    fun fetchWeather(districtName: String = _profile.value.district) {
        viewModelScope.launch {
            _weatherError.value = null
            val info = ProvincialCatalog.findDistrict(districtName)
            weatherApi.fetchWeatherByCoords(info.lat, info.lon, info.nameEn)
                .onSuccess { _districtWeather.value = it }
                .onFailure { _weatherError.value = it.localizedMessage ?: "No internet — weather unavailable." }
        }
    }

    fun saveProfile(updated: MySindhProfile) {
        viewModelScope.launch {
            _profile.value = updated
            val synced = repo.saveProfile(updated)
            fetchWeather(updated.district)
            _districtResources.value = repo.loadDistrictResources(updated.district)
            _toast.value = if (synced) "My Sindh profile synced to cloud." else "Saved locally (sign in to sync across devices)."
        }
    }

    fun saveJobApplication(rec: JobApplicationRecord) {
        viewModelScope.launch {
            repo.saveJobApplication(rec)
                .onSuccess {
                    _jobApplications.value = repo.loadJobApplications()
                    _toast.value = "Application saved to tracker."
                }
                .onFailure { _toast.value = it.localizedMessage ?: "Unable to save." }
        }
    }

    fun deleteJobApplication(id: String) {
        viewModelScope.launch {
            repo.deleteJobApplication(id)
            _jobApplications.value = repo.loadJobApplications()
            _toast.value = "Removed from tracker."
        }
    }

    fun postBloodRequest(req: UrgentBloodRequest) {
        viewModelScope.launch {
            repo.postUrgentBloodRequest(req)
                .onSuccess {
                    _urgentBloodRequests.value = repo.loadUrgentBloodRequests()
                    _toast.value = "Urgent blood request published."
                }
                .onFailure { _toast.value = it.localizedMessage ?: "Unable to post request." }
        }
    }

    fun registerWorker(entry: SkilledWorkerEntry) {
        viewModelScope.launch {
            repo.registerSkilledWorker(entry)
                .onSuccess {
                    _skilledWorkers.value = repo.loadSkilledWorkers()
                    _toast.value = "Added to Skilled Worker Directory."
                }
                .onFailure { _toast.value = it.localizedMessage ?: "Registration failed." }
        }
    }

    fun sendSindhAiMessage(text: String, domain: String = "General") {
        val clean = text.trim()
        if (clean.isBlank() || _aiBusy.value) return
        _aiChat.value = _aiChat.value + SindhAiMessage(isUser = true, text = clean, category = domain)
        viewModelScope.launch {
            _aiBusy.value = true
            SindhAiEngine.generate(
                domain = domain,
                prompt = clean,
                language = currentLanguage,
                district = _profile.value.district
            ).onSuccess { reply ->
                _aiChat.value = _aiChat.value + SindhAiMessage(isUser = false, text = reply, category = domain)
            }.onFailure { err ->
                _aiChat.value = _aiChat.value + SindhAiMessage(
                    isUser = false,
                    text = "Error: ${err.localizedMessage ?: "Could not reach AI. Please retry."}",
                    category = "Error"
                )
            }
            _aiBusy.value = false
        }
    }

    suspend fun runToolAi(domain: String, prompt: String): Result<String> =
        SindhAiEngine.generate(
            domain = domain,
            prompt = prompt,
            language = currentLanguage,
            district = _profile.value.district
        )
}
