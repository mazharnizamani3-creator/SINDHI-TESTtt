package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BloodDonor
import com.example.data.BloodDonorDoc
import com.example.data.CropDiseaseDoc
import com.example.data.CropGuideDoc
import com.example.data.DailyWordCatalog
import com.example.data.DailyWordDoc
import com.example.data.DailyWordItem
import com.example.data.DiseaseScanReport
import com.example.data.GrammarChapter
import com.example.data.GrammarChapterDoc
import com.example.data.GrammarNotesRepository
import com.example.data.GrammarTopicDoc
import com.example.data.HeritageCatalog
import com.example.data.HeritageItemDoc
import com.example.data.McqDoc
import com.example.data.MockScheduleDoc
import com.example.data.NoticeDoc
import com.example.data.OpportunityCatalog
import com.example.data.OpportunityDoc
import com.example.data.QuestionEntity
import com.example.data.SindhCropCatalog
import com.example.data.SindhCropInfo
import com.example.data.SmartSindhFirestoreRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Idle : CloudUiState<Nothing>
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class SmartSindhCloudViewModel(
    private val repository: SmartSindhFirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val isAdmin: Boolean = repository.isCurrentUserAdmin()

    private fun <T> Flow<T>.toSafeState(defaultValue: T): StateFlow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Cloud stream error: ${(fsError ?: error).message}")
            emit(defaultValue)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = defaultValue
        )

    val liveMcqDocs: StateFlow<List<McqDoc>> =
        repository.observeMcqs().toSafeState(emptyList())

    val liveMcqQuestions: StateFlow<List<QuestionEntity>> = liveMcqDocs
        .map { docs ->
            docs.mapIndexed { idx, doc -> doc.toQuestionEntity(90000 + idx) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val liveGrammarChapterDocs: StateFlow<List<GrammarChapterDoc>> =
        repository.observeGrammarChapters().toSafeState(emptyList())

    val liveGrammarTopicDocs: StateFlow<List<GrammarTopicDoc>> =
        repository.observeGrammarTopics().toSafeState(emptyList())

    val mergedGrammarChapters: StateFlow<List<GrammarChapter>> = combine(
        liveGrammarChapterDocs,
        liveGrammarTopicDocs
    ) { fsChapters, fsTopics ->
        val topicsByChapter = fsTopics.groupBy { it.chapterNumber.toInt() }
        val base = GrammarNotesRepository.grammarChapters.map { ch ->
            val extra = topicsByChapter[ch.number].orEmpty().map { it.toGrammarTopic() }
            if (extra.isEmpty()) ch else ch.copy(topics = ch.topics + extra)
        }
        val existingNums = base.map { it.number }.toSet()
        val addedChapters = fsChapters
            .filter { it.number.toInt() !in existingNums }
            .map { chDoc ->
                GrammarChapter(
                    number = chDoc.number.toInt(),
                    titleEn = chDoc.titleEn,
                    titleSd = chDoc.titleSd,
                    subtitleEn = chDoc.subtitleEn,
                    subtitleSd = chDoc.subtitleSd,
                    topics = topicsByChapter[chDoc.number.toInt()].orEmpty().map { it.toGrammarTopic() }
                )
            }
        (base + addedChapters).sortedBy { it.number }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        GrammarNotesRepository.grammarChapters
    )

    val liveCropDocs: StateFlow<List<CropGuideDoc>> =
        repository.observeCropGuides().toSafeState(emptyList())

    val liveDiseaseDocs: StateFlow<List<CropDiseaseDoc>> =
        repository.observeCropDiseases().toSafeState(emptyList())

    val mergedCrops: StateFlow<List<SindhCropInfo>> = combine(
        liveCropDocs,
        liveDiseaseDocs
    ) { fsCrops, fsDiseases ->
        val diseasesByCrop = fsDiseases.groupBy { it.cropId }
        val base = SindhCropCatalog.defaultCrops.map { crop ->
            val extra = diseasesByCrop[crop.id].orEmpty().map { it.toReport(crop.nameEn, crop.nameSd) }
            if (extra.isEmpty()) crop else crop.copy(commonDiseases = crop.commonDiseases + extra)
        }
        val existingIds = base.map { it.id }.toSet()
        val added = fsCrops
            .filter { it.id !in existingIds }
            .map { doc ->
                SindhCropInfo(
                    id = doc.id,
                    nameSd = doc.nameSd,
                    nameEn = doc.nameEn,
                    seasonSd = doc.seasonSd,
                    seasonEn = doc.seasonEn,
                    localDrawableRes = null,
                    imageUrl = doc.imageUrl,
                    soilSd = doc.soilSd,
                    soilEn = doc.soilEn,
                    waterSd = doc.waterSd,
                    waterEn = doc.waterEn,
                    summarySd = doc.summarySd,
                    summaryEn = doc.summaryEn,
                    accentColorHex = 0xFF0F766E,
                    commonDiseases = diseasesByCrop[doc.id].orEmpty().map { it.toReport(doc.nameEn, doc.nameSd) }
                )
            }
        base + added
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        SindhCropCatalog.defaultCrops
    )

    val mockSchedule: StateFlow<MockScheduleDoc> =
        repository.observeMockSchedule()
            .map { it ?: MockScheduleDoc() }
            .toSafeState(MockScheduleDoc())

    val liveDailyWordDoc: StateFlow<DailyWordDoc?> =
        repository.observeDailyWord().toSafeState(null)

    val activeDailyWord: StateFlow<DailyWordItem> = liveDailyWordDoc
        .map { DailyWordCatalog.getActiveWord(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            DailyWordCatalog.getActiveWord(null)
        )

    val liveNotices: StateFlow<List<NoticeDoc>> =
        repository.observeNotices().toSafeState(emptyList())

    val liveOpportunityDocs: StateFlow<List<OpportunityDoc>> =
        repository.observeOpportunities().toSafeState(emptyList())

    val mergedOpportunities: StateFlow<List<OpportunityDoc>> = liveOpportunityDocs
        .map { remote ->
            if (remote.isEmpty()) {
                OpportunityCatalog.defaultOpportunities
            } else {
                val remoteIds = remote.map { it.id }.toSet()
                remote + OpportunityCatalog.defaultOpportunities.filter { it.id !in remoteIds }
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            OpportunityCatalog.defaultOpportunities
        )

    val liveHeritageDocs: StateFlow<List<HeritageItemDoc>> =
        repository.observeHeritageItems().toSafeState(emptyList())

    val mergedHeritageItems: StateFlow<List<HeritageItemDoc>> = liveHeritageDocs
        .map { remote ->
            val merged = if (remote.isEmpty()) {
                HeritageCatalog.defaultItems
            } else {
                val remoteIds = remote.map { it.id }.toSet()
                (remote + HeritageCatalog.defaultItems.filter { it.id !in remoteIds })
                    .sortedWith(compareBy<HeritageItemDoc> { it.orderIndex }.thenBy { it.titleEn })
            }
            merged.filter { it.active }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            HeritageCatalog.defaultItems
        )

    val liveBloodDonors: StateFlow<List<BloodDonor>> =
        repository.observeBloodDonors()
            .map { docs ->
                docs.map { doc ->
                    BloodDonor(
                        id = doc.id,
                        fullName = doc.fullName,
                        bloodGroup = doc.bloodGroup,
                        phone = doc.phone,
                        email = doc.email,
                        area = doc.area,
                        nearestHospital = doc.nearestHospital,
                        createdAt = (doc.createdAt?.seconds ?: 0L) * 1000L
                    )
                }
            }
            .toSafeState(emptyList())

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun syncProfile(displayName: String, photoUrl: String?, langCode: String) {
        viewModelScope.launch {
            repository.upsertUserProfile(displayName, photoUrl, langCode)
        }
    }

    fun saveMcq(existingId: String?, doc: McqDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveMcq(existingId, doc)
                .onSuccess {
                    _statusMessage.value = "MCQ saved to Firestore live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save MCQ." }
        }
    }

    fun deleteMcq(id: String) {
        viewModelScope.launch {
            repository.deleteMcq(id)
                .onSuccess { _statusMessage.value = "MCQ deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete MCQ." }
        }
    }

    fun saveGrammarChapter(existingId: String?, doc: GrammarChapterDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveGrammarChapter(existingId, doc)
                .onSuccess {
                    _statusMessage.value = "Grammar chapter saved live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save chapter." }
        }
    }

    fun deleteGrammarChapter(id: String) {
        viewModelScope.launch {
            repository.deleteGrammarChapter(id)
                .onSuccess { _statusMessage.value = "Chapter deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete chapter." }
        }
    }

    fun saveGrammarTopic(existingId: String?, doc: GrammarTopicDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveGrammarTopic(existingId, doc)
                .onSuccess {
                    _statusMessage.value = "Grammar topic saved live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save topic." }
        }
    }

    fun deleteGrammarTopic(id: String) {
        viewModelScope.launch {
            repository.deleteGrammarTopic(id)
                .onSuccess { _statusMessage.value = "Topic deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete topic." }
        }
    }

    fun saveCropGuide(existingId: String?, doc: CropGuideDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCropGuide(existingId, doc)
                .onSuccess {
                    _statusMessage.value = "Crop guide saved live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save crop." }
        }
    }

    fun deleteCropGuide(id: String) {
        viewModelScope.launch {
            repository.deleteCropGuide(id)
                .onSuccess { _statusMessage.value = "Crop guide deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete crop." }
        }
    }

    fun saveCropDisease(existingId: String?, doc: CropDiseaseDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCropDisease(existingId, doc)
                .onSuccess {
                    _statusMessage.value = "Disease guide saved live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save disease guide." }
        }
    }

    fun deleteCropDisease(id: String) {
        viewModelScope.launch {
            repository.deleteCropDisease(id)
                .onSuccess { _statusMessage.value = "Disease guide deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete disease guide." }
        }
    }

    fun saveMockSchedule(schedule: MockScheduleDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveMockSchedule(schedule)
                .onSuccess {
                    _statusMessage.value = "Scheduled Mock Test updated live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update schedule." }
        }
    }

    fun saveDailyWord(word: DailyWordDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveDailyWord(word)
                .onSuccess {
                    _statusMessage.value = "Daily Word updated live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update Daily Word." }
        }
    }

    fun saveNotice(existingId: String?, notice: NoticeDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveNotice(existingId, notice)
                .onSuccess {
                    _statusMessage.value = "Notice published live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save notice." }
        }
    }

    fun deleteNotice(id: String) {
        viewModelScope.launch {
            repository.deleteNotice(id)
                .onSuccess { _statusMessage.value = "Notice deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete notice." }
        }
    }

    fun saveOpportunity(existingId: String?, doc: OpportunityDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveOpportunity(existingId, doc)
                .onSuccess {
                    _statusMessage.value = "${doc.type.lowercase().replaceFirstChar { it.uppercase() }} saved live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save opportunity." }
        }
    }

    fun deleteOpportunity(id: String) {
        viewModelScope.launch {
            repository.deleteOpportunity(id)
                .onSuccess { _statusMessage.value = "Opportunity deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete opportunity." }
        }
    }

    fun saveHeritageItem(existingId: String?, doc: HeritageItemDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveHeritageItem(existingId, doc)
                .onSuccess {
                    _statusMessage.value = "Heritage item published live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save heritage item." }
        }
    }

    fun deleteHeritageItem(id: String) {
        viewModelScope.launch {
            repository.deleteHeritageItem(id)
                .onSuccess { _statusMessage.value = "Heritage item deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete heritage item." }
        }
    }

    fun saveBloodDonor(donor: BloodDonor, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveBloodDonor(donor)
                .onSuccess {
                    _statusMessage.value = "Blood donor profile synced live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Saved locally (cloud sync pending)." }
        }
    }

    fun deleteBloodDonor(id: String) {
        viewModelScope.launch {
            repository.deleteBloodDonor(id)
                .onSuccess { _statusMessage.value = "Donor removed from live directory." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to delete donor." }
        }
    }

    private fun CropDiseaseDoc.toReport(cropEn: String, cropSd: String): DiseaseScanReport =
        DiseaseScanReport(
            diseaseNameSd = nameSd,
            diseaseNameEn = nameEn,
            similarDiseases = similarNames,
            identificationDetailsSd = symptomsSd,
            identificationDetailsEn = symptomsEn,
            impactLossSd = impactSd,
            impactLossEn = impactEn,
            mainCauseSd = causeSd,
            mainCauseEn = causeEn,
            treatmentPesticidesSd = treatmentSd,
            treatmentPesticidesEn = treatmentEn,
            organicPreventionSd = organicPreventionSd,
            organicPreventionEn = organicPreventionEn,
            cropNameEn = cropEn,
            cropNameSd = cropSd
        )

    private companion object {
        const val TAG = "SmartSindhCloudVM"
    }
}
