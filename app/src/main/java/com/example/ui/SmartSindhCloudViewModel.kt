package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdsConfig
import com.example.data.AdsConfigHolder
import com.example.data.AiActionLogDoc
import com.example.data.AiActionType
import com.example.data.AiAttachment
import com.example.data.AiAttachmentKind
import com.example.data.AiParsedCommand
import com.example.data.BloodDonor
import com.example.data.BloodDonorDoc
import com.example.data.CropDiseaseDoc
import com.example.data.CropGuideDoc
import com.example.data.DynamicRemarksConfigDoc
import com.example.data.FirebaseStorageUploadHelper
import com.example.data.MediaOverrideDoc
import com.example.data.PerformanceFeedbackHelper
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
import com.example.data.ScheduledExamSubmission
import com.example.data.SindhCropCatalog
import com.example.data.SindhCropInfo
import com.example.data.SmartSindhFirestoreRepository
import com.example.data.UserProfileDoc
import com.example.data.VideoCategory
import com.example.data.VideoItem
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

    val certificateConfig: StateFlow<com.example.data.CertificateConfigDoc> =
        repository.observeCertificateConfig()
            .map { it ?: com.example.data.CertificateConfigDoc() }
            .toSafeState(com.example.data.CertificateConfigDoc())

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
        .map { remote -> remote.filter { it.active } }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            emptyList()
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

    val allUsers: StateFlow<List<UserProfileDoc>> = if (isAdmin) {
        repository.observeAllUsers().toSafeState(emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    val allExamSubmissions: StateFlow<List<ScheduledExamSubmission>> = if (isAdmin) {
        repository.observeAllExamSubmissions().toSafeState(emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    val myExamSubmissions: StateFlow<List<ScheduledExamSubmission>> =
        repository.observeMyExamSubmissions(currentUserId).toSafeState(emptyList())

    val aiActionLogs: StateFlow<List<AiActionLogDoc>> = if (isAdmin) {
        repository.observeAiActionLogs().toSafeState(emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    val mediaOverrides: StateFlow<List<MediaOverrideDoc>> =
        repository.observeMediaOverrides().toSafeState(emptyList())

    val remarksConfig: StateFlow<DynamicRemarksConfigDoc?> =
        repository.observeRemarksConfig().toSafeState(null)

    val adsConfig: StateFlow<AdsConfig> =
        repository.observeAdsConfig()
            .map { remote ->
                val cfg = remote ?: AdsConfigHolder.config.value
                cfg
            }
            .toSafeState(AdsConfigHolder.config.value)

    val libraryVideos: StateFlow<List<VideoItem>> =
        repository.observeLibraryVideos().toSafeState(emptyList())

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun syncProfile(
        displayName: String,
        photoUrl: String?,
        langCode: String,
        email: String = "",
        phone: String = "",
        signupDateMillis: Long = 0L
    ) {
        viewModelScope.launch {
            repository.upsertUserProfile(
                displayName = displayName,
                photoUrl = photoUrl,
                languageCode = langCode,
                email = email,
                phone = phone,
                signupDateMillis = signupDateMillis
            )
        }
    }

    fun submitScheduledExam(
        submission: ScheduledExamSubmission,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.submitScheduledExam(submission)
                .onSuccess {
                    _statusMessage.value = "Exam submitted successfully!"
                    onResult(true)
                }
                .onFailure {
                    onResult(false)
                }
        }
    }

    fun publishAllExamResults(mockTestId: String? = null, onDone: (Int) -> Unit = {}) {
        viewModelScope.launch {
            repository.publishAllExamResults(mockTestId)
                .onSuccess { count ->
                    _statusMessage.value = if (count > 0) {
                        "Announced $count candidate result(s)!"
                    } else {
                        "All results are already announced."
                    }
                    onDone(count)
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to announce results."
                    onDone(0)
                }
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

    fun saveCertificateConfig(config: com.example.data.CertificateConfigDoc, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCertificateConfig(config)
                .onSuccess {
                    _statusMessage.value = "Certificate settings saved live!"
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to save certificate settings." }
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

    fun saveAdsConfig(context: Context, config: AdsConfig, onDone: () -> Unit = {}) {
        AdsConfig.saveLocal(context, config)
        AdsConfigHolder.update(config)
        viewModelScope.launch {
            repository.saveAdsConfig(config)
                .onSuccess {
                    _statusMessage.value = "AdMob settings saved live!"
                    onDone()
                }
                .onFailure {
                    _statusMessage.value = "Saved locally (cloud sync pending)."
                    onDone()
                }
        }
    }

    fun saveLibraryVideo(video: VideoItem, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveLibraryVideo(video)
                .onSuccess {
                    _statusMessage.value = "Video published to library live!"
                    onDone()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Saved locally (cloud sync pending)."
                    onDone()
                }
        }
    }

    fun deleteLibraryVideo(id: String) {
        viewModelScope.launch {
            repository.deleteLibraryVideo(id)
                .onSuccess { _statusMessage.value = "Video removed from cloud library." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to remove video from cloud." }
        }
    }

    suspend fun applyAiCommand(
        context: Context,
        prompt: String,
        command: AiParsedCommand,
        attachments: List<AiAttachment>,
        adminEmail: String,
        onUploadProgress: (Int) -> Unit = {}
    ): Result<String> {
        var mediaUrl = ""
        var itemsAffected = 0L
        val result: Result<String> = when (command.actionType) {
            AiActionType.ADD_MCQS -> {
                if (command.mcqs.isEmpty()) {
                    Result.failure(IllegalArgumentException("No valid MCQs were extracted to save."))
                } else {
                    repository.batchSaveMcqs(command.mcqs).map { count ->
                        itemsAffected = count.toLong()
                        "Added $count MCQ(s) to Firestore live!"
                    }
                }
            }
            AiActionType.UPDATE_IMAGE -> {
                val img = attachments.firstOrNull { it.kind == AiAttachmentKind.IMAGE }
                    ?: return Result.failure(IllegalArgumentException("Attach an image file before saving."))
                val slot = command.targetSlot.ifBlank { "home_banner" }
                val upload = FirebaseStorageUploadHelper.uploadAdminMedia(context, img, slot)
                upload.fold(
                    onSuccess = { url ->
                        mediaUrl = url
                        repository.saveMediaOverride(
                            MediaOverrideDoc(
                                slot = slot,
                                url = url,
                                kind = "image",
                                label = command.mediaLabel.ifBlank { img.displayName },
                                mimeType = img.mimeType,
                                updatedBy = adminEmail
                            )
                        ).map {
                            itemsAffected = 1L
                            "Uploaded image to '$slot' live!"
                        }
                    },
                    onFailure = { Result.failure(it) }
                )
            }
            AiActionType.UPDATE_AUDIO -> {
                val audio = attachments.firstOrNull { it.kind == AiAttachmentKind.AUDIO }
                    ?: return Result.failure(IllegalArgumentException("Attach an audio file before saving."))
                val slot = command.targetSlot.ifBlank { "word_of_day_audio" }
                val upload = FirebaseStorageUploadHelper.uploadAdminMedia(context, audio, slot)
                upload.fold(
                    onSuccess = { url ->
                        mediaUrl = url
                        repository.saveMediaOverride(
                            MediaOverrideDoc(
                                slot = slot,
                                url = url,
                                kind = "audio",
                                label = command.mediaLabel.ifBlank { audio.displayName },
                                mimeType = audio.mimeType,
                                updatedBy = adminEmail
                            )
                        ).map {
                            itemsAffected = 1L
                            "Uploaded audio to '$slot' live!"
                        }
                    },
                    onFailure = { Result.failure(it) }
                )
            }
            AiActionType.UPLOAD_VIDEO -> {
                val videoAtt = attachments.firstOrNull { it.kind == AiAttachmentKind.VIDEO }
                val draft = command.videoDraft
                if (videoAtt == null && draft?.effectivePlayableUrl().isNullOrBlank()) {
                    return Result.failure(IllegalArgumentException("Attach a video file or provide a valid video URL before saving."))
                }
                val finalUrlResult: Result<String> = if (videoAtt != null) {
                    FirebaseStorageUploadHelper.uploadVideoWithProgress(
                        context = context,
                        uri = videoAtt.uri,
                        displayName = videoAtt.displayName,
                        mimeType = videoAtt.mimeType,
                        folder = "videos",
                        onProgress = onUploadProgress
                    )
                } else {
                    Result.success(draft!!.effectivePlayableUrl())
                }
                finalUrlResult.fold(
                    onSuccess = { url ->
                        mediaUrl = url
                        val baseTitle = draft?.title?.ifBlank { null }
                            ?: command.mediaLabel.ifBlank { null }
                            ?: videoAtt?.displayName?.substringBeforeLast('.')?.replace('_', ' ')?.ifBlank { "Smart Sindh Video" }
                            ?: "Smart Sindh Video"
                        val videoItem = VideoItem(
                            id = draft?.id?.ifBlank { null } ?: "vid_ai_${System.currentTimeMillis()}",
                            title = baseTitle,
                            creator = draft?.creator?.ifBlank { "Smart Sindh" } ?: "Smart Sindh",
                            category = draft?.category ?: VideoCategory.MOTIVATIONAL,
                            youtubeUrl = url,
                            durationLabel = draft?.durationLabel?.ifBlank { "Video" } ?: "Video",
                            description = draft?.description?.ifBlank { command.summary } ?: command.summary,
                            isCustom = true,
                            videoUrl = url,
                            thumbnailUrl = draft?.thumbnailUrl.orEmpty(),
                            isDirectUpload = videoAtt != null
                        )
                        repository.saveLibraryVideo(videoItem).map {
                            itemsAffected = 1L
                            "Video '${videoItem.title}' uploaded & published live!"
                        }
                    },
                    onFailure = { Result.failure(it) }
                )
            }
            AiActionType.UPDATE_ANNOUNCEMENT -> {
                val draft = command.announcement
                    ?: return Result.failure(IllegalArgumentException("No announcement changes were parsed."))
                val current = mockSchedule.value
                val merged = current.copy(
                    titleEn = draft.titleEn.ifBlank { current.titleEn },
                    titleSd = draft.titleSd.ifBlank { current.titleSd },
                    testDateTimeLabel = draft.testDateTimeLabel.ifBlank { current.testDateTimeLabel },
                    customMessage = draft.customMessage.ifBlank { current.customMessage },
                    announcePopupEnabled = draft.announcePopupEnabled,
                    enabled = draft.enabled
                )
                repository.saveMockSchedule(merged).map {
                    itemsAffected = 1L
                    "Scheduled Mock Test announcement updated live!"
                }
            }
            AiActionType.UPDATE_CONTENT -> {
                when (command.contentType.trim().lowercase()) {
                    "remarks_config" -> {
                        val draft = command.remarksConfig
                            ?: return Result.failure(IllegalArgumentException("No remark updates found."))
                        val cur = remarksConfig.value
                        val merged = DynamicRemarksConfigDoc(
                            below40 = draft.below40.ifBlank { cur?.below40.orEmpty() },
                            range40to49 = draft.range40to49.ifBlank { cur?.range40to49.orEmpty() },
                            range50to59 = draft.range50to59.ifBlank { cur?.range50to59.orEmpty() },
                            range60to69 = draft.range60to69.ifBlank { cur?.range60to69.orEmpty() },
                            range70to79 = draft.range70to79.ifBlank { cur?.range70to79.orEmpty() },
                            range80to89 = draft.range80to89.ifBlank { cur?.range80to89.orEmpty() },
                            range90plus = draft.range90plus.ifBlank { cur?.range90plus.orEmpty() }
                        )
                        repository.saveRemarksConfig(merged).map {
                            PerformanceFeedbackHelper.applyDynamicRemarks(merged)
                            itemsAffected = 1L
                            "Motivational remarks updated live!"
                        }
                    }
                    "certificate_config" -> {
                        val draft = command.certificateConfig
                            ?: return Result.failure(IllegalArgumentException("No certificate config updates found."))
                        val cur = certificateConfig.value
                        val merged = cur.copy(
                            title1st = draft.title1st.ifBlank { cur.title1st },
                            message1st = draft.message1st.ifBlank { cur.message1st },
                            title2nd = draft.title2nd.ifBlank { cur.title2nd },
                            message2nd = draft.message2nd.ifBlank { cur.message2nd },
                            title3rd = draft.title3rd.ifBlank { cur.title3rd },
                            message3rd = draft.message3rd.ifBlank { cur.message3rd },
                            signatoryName = draft.signatoryName.ifBlank { cur.signatoryName },
                            certificateBaseUrl = draft.certificateBaseUrl.ifBlank { cur.certificateBaseUrl },
                            sendCertificateLinksInEmail = draft.sendCertificateLinksInEmail
                        )
                        repository.saveCertificateConfig(merged).map {
                            itemsAffected = 1L
                            "Certificate configuration updated live!"
                        }
                    }
                    "opportunity" -> {
                        val opp = command.opportunity
                            ?: return Result.failure(IllegalArgumentException("No job/opportunity details found."))
                        repository.saveOpportunity(null, opp).map {
                            itemsAffected = 1L
                            "Opportunity published live!"
                        }
                    }
                    "notice" -> {
                        val notice = command.notice
                            ?: return Result.failure(IllegalArgumentException("No notice details found."))
                        repository.saveNotice(null, notice).map {
                            itemsAffected = 1L
                            "Notice published live!"
                        }
                    }
                    else -> Result.failure(IllegalArgumentException("Unsupported content type: ${command.contentType}"))
                }
            }
        }

        val status = if (result.isSuccess) "applied" else "failed"
        val logSummary = result.getOrElse { it.localizedMessage ?: "Action failed" }
        repository.logAiAction(
            AiActionLogDoc(
                prompt = prompt,
                actionType = command.actionType.wireValue,
                summary = if (result.isSuccess) command.summary.ifBlank { logSummary } else logSummary,
                attachmentNames = attachments.map { it.displayName },
                status = status,
                adminEmail = adminEmail,
                mediaUrl = mediaUrl,
                itemsAffected = itemsAffected
            )
        )
        _statusMessage.value = logSummary
        return result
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
