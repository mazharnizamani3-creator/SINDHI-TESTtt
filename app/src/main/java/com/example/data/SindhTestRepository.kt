package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom

class SindhTestRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val prefsRepo: PreferencesRepository
) {
    private val questionDao = database.questionDao()
    private val attemptDao = database.testAttemptDao()
    private val userDao = database.userDao()
    private val lectureDao = database.lectureDao()
    private val noteDao = database.scienceNoteDao()
    private val textbookDao = database.textbookLinkDao()
    private val announcementDao = database.announcementDao()
    private val remoteApi = IslamicWeatherApiClient()

    val userPreferences: Flow<UserPreferences> = prefsRepo.preferences
    val allAttempts: Flow<List<TestAttemptEntity>> = attemptDao.observeAllAttempts()
    val bookmarkedQuestions: Flow<List<QuestionEntity>> = questionDao.observeBookmarkedQuestions()
    val allQuestions: Flow<List<QuestionEntity>> = questionDao.getAllQuestions()
    val allLectures: Flow<List<LectureEntity>> = lectureDao.observeAllLectures()
    val allScienceNotes: Flow<List<ScienceNoteEntity>> = noteDao.observeAllNotes()
    val allTextbooks: Flow<List<TextbookLinkEntity>> = textbookDao.observeAllBooks()
    val allAnnouncements: Flow<List<AnnouncementEntity>> = announcementDao.observeAllAnnouncements()
    val activeAnnouncements: Flow<List<AnnouncementEntity>> = announcementDao.observeActiveAnnouncements()
    val totalUsersCount: Flow<Int> = userDao.observeUserCount()

    val pastPapers: List<PastPaperMeta> by lazy { AssetContentLoader.loadPastPapersFromAssets(context) }
    val releaseInfo: AppReleaseInfo by lazy { AssetContentLoader.loadReleaseInfo(context) }
    val updatesBundle: AppUpdatesBundle by lazy { AssetContentLoader.loadUpdatesFromAssets(context) }

    val studySummary: Flow<StudySummary> = allAttempts.map { attempts ->
        if (attempts.isEmpty()) {
            StudySummary()
        } else {
            val totalSeconds = attempts.sumOf { it.durationSeconds }
            val avg = attempts.map { it.percentage }.average().toInt()
            StudySummary(
                completedTests = attempts.size,
                totalMinutes = (totalSeconds / 60).coerceAtLeast(1),
                averagePercentage = avg
            )
        }
    }

    fun observeUser(userId: Int): Flow<LocalUserEntity?> = userDao.observeUserById(userId)

    suspend fun ensureSeeded() {
        // Remove legacy 6-per-subject hardcoded sample rows (ids 1..48) so quizzes.json is the primary source
        questionDao.deleteLegacySampleQuestions()
        val localQuizzesResult = loadCachedOrBundledQuizzesStrict()
        localQuizzesResult.onSuccess { bundle ->
            syncQuizQuestionsIntoRoom(bundle)
        }
        val extraQuestions = AssetContentLoader.loadExtraQuestionsFromAssets(context)
        if (extraQuestions.isNotEmpty()) {
            questionDao.insertQuestions(extraQuestions)
        }
        if (lectureDao.getLectureCount() == 0) {
            val lectures = AssetContentLoader.loadLecturesFromAssets(context)
            if (lectures.isNotEmpty()) {
                lectureDao.insertLectures(lectures)
            }
        }
        if (noteDao.getNotesCount() == 0) {
            val localNotes = loadCachedOrBundledNotes()
            if (localNotes.isNotEmpty()) {
                noteDao.insertNotes(localNotes)
            }
        }
        if (textbookDao.getBookCount() == 0) {
            textbookDao.insertBooks(
                listOf(
                    TextbookLinkEntity(
                        subjectId = "SCIENCE",
                        grade = "6–8",
                        titleSd = "سنڌ ٽيڪسٽ بڪ بورڊ — جنرل سائنس (6–8)",
                        titleEn = "STBB General Science Textbooks (6–8)",
                        url = "https://ebooks.stbb.edu.pk/"
                    ),
                    TextbookLinkEntity(
                        subjectId = "SCIENCE",
                        grade = "9–10",
                        titleSd = "سنڌ ٽيڪسٽ بڪ بورڊ — بائيولاجي، ڪيميا، فزڪس (9–10)",
                        titleEn = "STBB Biology, Chemistry & Physics (9–10)",
                        url = "https://ebooks.stbb.edu.pk/"
                    )
                )
            )
        }
        if (announcementDao.getAnnouncementCount() == 0) {
            announcementDao.insertAnnouncement(
                AnnouncementEntity(
                    titleSd = "سائنس نوٽس (6–10) ۽ اسلامي سيڪشن شامل!",
                    titleEn = "New Science Notes (6–10) & Islamic Corner!",
                    bodySd = "آف لائين سائنس نوٽس، زنده موسم، نماز جا وقت ۽ قبلو ڪمپاس هاڻي هوم اسڪرين تي دستياب آهن.",
                    bodyEn = "Offline Science Notes, live Sindh weather, Aladhan prayer times, and Qibla Compass are now live.",
                    badgeText = "NEW",
                    isActive = true
                )
            )
        }
    }

    suspend fun toggleLectureWatched(lectureId: Int, watched: Boolean) {
        lectureDao.setWatched(lectureId, watched)
    }

    suspend fun addAdminLecture(
        subject: SubjectId,
        title: String,
        teacherName: String,
        duration: String,
        youtubeUrl: String,
        description: String
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanUrl = youtubeUrl.trim()
        if (cleanTitle.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter lecture title"))
        }
        if (!AssetContentLoader.isSafeYouTubeUrl(cleanUrl)) {
            return Result.failure(IllegalArgumentException("Please enter a valid https:// YouTube URL"))
        }
        val entity = LectureEntity(
            subjectId = subject.name,
            titleSd = cleanTitle,
            titleEn = cleanTitle,
            teacherName = teacherName.trim().ifBlank { "Sindh Education" },
            duration = duration.trim().ifBlank { "15:00" },
            youtubeUrl = cleanUrl,
            descriptionSd = description.trim(),
            descriptionEn = description.trim()
        )
        lectureDao.insertLecture(entity)
        return Result.success(Unit)
    }

    suspend fun deleteLecture(lectureId: Int) {
        lectureDao.deleteLecture(lectureId)
    }

    suspend fun addAdminMcq(
        subject: SubjectId,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanation: String
    ): Result<Unit> {
        if (questionText.isBlank() || optionA.isBlank() || optionB.isBlank() || optionC.isBlank() || optionD.isBlank()) {
            return Result.failure(IllegalArgumentException("Please fill question and all 4 options"))
        }
        val nextId = (questionDao.getMaxQuestionId() + 1).coerceAtLeast(2000)
        val q = QuestionEntity(
            id = nextId,
            subjectId = subject.name,
            categoryId = ExamCategoryId.STS.name,
            questionSd = questionText.trim(),
            questionEn = questionText.trim(),
            optionASd = optionA.trim(),
            optionBSd = optionB.trim(),
            optionCSd = optionC.trim(),
            optionDSd = optionD.trim(),
            optionAEn = optionA.trim(),
            optionBEn = optionB.trim(),
            optionCEn = optionC.trim(),
            optionDEn = optionD.trim(),
            correctIndex = correctIndex.coerceIn(0, 3),
            explanationSd = explanation.trim().ifBlank { "Correct answer: ${listOf(optionA, optionB, optionC, optionD)[correctIndex.coerceIn(0, 3)]}" },
            explanationEn = explanation.trim().ifBlank { "Correct answer: ${listOf(optionA, optionB, optionC, optionD)[correctIndex.coerceIn(0, 3)]}" },
            isPastPaper = false
        )
        questionDao.insertQuestion(q)
        return Result.success(Unit)
    }

    suspend fun addScienceNote(
        category: ScienceNoteCategory,
        chapterNumber: Int,
        title: String,
        summary: String,
        coreIdeas: String,
        modelTitle: String,
        modelLabels: String,
        activity: String,
        selfCheck: String
    ): Result<Unit> {
        if (title.isBlank() || summary.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter chapter title and summary"))
        }
        val nextId = (noteDao.getMaxNoteId() + 1).coerceAtLeast(1000)
        noteDao.insertNote(
            ScienceNoteEntity(
                id = nextId,
                categoryId = category.name,
                grade = category.gradeLabel,
                chapterNumber = chapterNumber.coerceAtLeast(1),
                titleSd = title.trim(),
                titleEn = title.trim(),
                summarySd = summary.trim(),
                summaryEn = summary.trim(),
                coreIdeasSd = coreIdeas.trim(),
                coreIdeasEn = coreIdeas.trim(),
                labelledModelTitleSd = modelTitle.trim().ifBlank { title.trim() },
                labelledModelTitleEn = modelTitle.trim().ifBlank { title.trim() },
                labelledModelLabelsSd = modelLabels.trim(),
                labelledModelLabelsEn = modelLabels.trim(),
                activitySd = activity.trim(),
                activityEn = activity.trim(),
                selfCheckSd = selfCheck.trim(),
                selfCheckEn = selfCheck.trim()
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteScienceNote(id: Int) = noteDao.deleteNote(id)

    suspend fun addTextbookLink(grade: String, title: String, url: String): Result<Unit> {
        if (title.isBlank() || !AssetContentLoader.isSafeHttpsUrl(url)) {
            return Result.failure(IllegalArgumentException("Enter a title and valid https:// URL"))
        }
        textbookDao.insertBook(
            TextbookLinkEntity(
                subjectId = "SCIENCE",
                grade = grade.trim().ifBlank { "9–10" },
                titleSd = title.trim(),
                titleEn = title.trim(),
                url = url.trim()
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteTextbookLink(id: Int) = textbookDao.deleteBook(id)

    suspend fun addAnnouncement(title: String, body: String, badge: String): Result<Unit> {
        if (title.isBlank() || body.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter announcement title and message"))
        }
        announcementDao.insertAnnouncement(
            AnnouncementEntity(
                titleSd = title.trim(),
                titleEn = title.trim(),
                bodySd = body.trim(),
                bodyEn = body.trim(),
                badgeText = badge.trim().ifBlank { "UPDATE" }.take(10),
                isActive = true
            )
        )
        return Result.success(Unit)
    }

    suspend fun toggleAnnouncement(id: Int, active: Boolean) = announcementDao.setActive(id, active)
    suspend fun deleteAnnouncement(id: Int) = announcementDao.deleteAnnouncement(id)

    private fun cachedNotesFile(): File = File(context.filesDir, "cached_notes.json")

    private suspend fun loadCachedOrBundledNotes(): List<ScienceNoteEntity> = withContext(Dispatchers.IO) {
        val cached = runCatching {
            val file = cachedNotesFile()
            if (file.exists() && file.length() > 2L) {
                AssetContentLoader.parseScienceNotesJson(file.readText())
            } else {
                emptyList()
            }
        }.getOrDefault(emptyList())
        if (cached.isNotEmpty()) cached else AssetContentLoader.loadScienceNotesFromAssets(context)
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Automatically fetches the latest notes.json from GitHub Raw URL whenever internet is available,
     * caches it in internal storage for offline reuse, and falls back gracefully to cached JSON
     * or bundled assets/notes.json if offline or if the remote fetch fails.
     */
    suspend fun autoUpdateNotesFromGitHub(): Result<Int> {
        val prefs = prefsRepo.preferences.first()
        val url = prefs.remoteNotesUrl.trim().ifBlank { DEFAULT_REMOTE_NOTES_URL }
        if (!isNetworkAvailable()) {
            val fallback = loadCachedOrBundledNotes()
            if (fallback.isNotEmpty()) {
                noteDao.deleteNotesBelowId(1000)
                noteDao.insertNotes(fallback)
            }
            return Result.failure(IllegalStateException("Offline — using cached/bundled notes"))
        }
        return syncRemoteNotes(url).onFailure {
            if (noteDao.getNotesCount() == 0) {
                val fallback = loadCachedOrBundledNotes()
                if (fallback.isNotEmpty()) noteDao.insertNotes(fallback)
            }
        }
    }

    suspend fun syncRemoteNotes(url: String): Result<Int> {
        val targetUrl = url.trim().ifBlank { DEFAULT_REMOTE_NOTES_URL }
        val result = remoteApi.fetchRemoteNotesRaw(targetUrl)
        return result.map { (rawJson, notes) ->
            withContext(Dispatchers.IO) {
                runCatching { cachedNotesFile().writeText(rawJson) }
            }
            noteDao.deleteNotesBelowId(1000)
            noteDao.insertNotes(notes)
            prefsRepo.setNotesLastSyncAt(System.currentTimeMillis())
            notes.size
        }
    }

    private fun cachedTestsFile(): File = File(context.filesDir, "cached_tests.json")

    suspend fun loadCachedOrBundledTests(): TestsCatalogBundle = withContext(Dispatchers.IO) {
        val cached = runCatching {
            val file = cachedTestsFile()
            if (file.exists() && file.length() > 2L) {
                TestCatalogParser.parse(file.readText())
            } else {
                TestsCatalogBundle()
            }
        }.getOrDefault(TestsCatalogBundle())
        if (cached.categories.isNotEmpty()) cached else TestCatalogParser.loadFromAssets(context)
    }

    /**
     * Automatically fetches the latest tests.json from GitHub Raw URL whenever internet is available,
     * caches it locally for offline use, and falls back gracefully to cached JSON or bundled assets/tests.json.
     */
    suspend fun autoUpdateTestsFromGitHub(url: String = DEFAULT_REMOTE_TESTS_URL): Result<TestsCatalogBundle> {
        val targetUrl = url.trim().ifBlank { DEFAULT_REMOTE_TESTS_URL }
        if (!isNetworkAvailable()) {
            return Result.failure(IllegalStateException("Offline — using cached/bundled tests catalog"))
        }
        return remoteApi.fetchRemoteTestsRaw(targetUrl).map { (rawJson, bundle) ->
            withContext(Dispatchers.IO) {
                runCatching { cachedTestsFile().writeText(rawJson) }
            }
            bundle
        }
    }

    private fun cachedQuizzesFile(): File = File(context.filesDir, "cached_quizzes.json")

    suspend fun clearQuizzesCache() = withContext(Dispatchers.IO) {
        runCatching { cachedQuizzesFile().delete() }
    }

    suspend fun syncQuizQuestionsIntoRoom(bundle: QuizzesCatalogBundle) {
        val synced = bundle.quizzes.flatMap { it.questions }
        if (synced.isEmpty()) return
        val existingBookmarkedIds = questionDao.getBookmarkedQuestions().map { it.id }.toSet()
        val merged = synced.map { q ->
            if (existingBookmarkedIds.contains(q.id)) q.copy(isBookmarked = true) else q
        }
        questionDao.insertQuestions(merged)
    }

    suspend fun loadCachedOrBundledQuizzesStrict(): Result<QuizzesCatalogBundle> = withContext(Dispatchers.IO) {
        val file = cachedQuizzesFile()
        if (file.exists() && file.length() > 2L) {
            val cachedResult = runCatching { QuizCatalogParser.parse(file.readText()) }
            if (cachedResult.isSuccess && cachedResult.getOrNull()?.quizzes?.isNotEmpty() == true) {
                return@withContext cachedResult
            }
            // If cached file is corrupt, clear it and try bundled asset strictly
            runCatching { file.delete() }
        }
        QuizCatalogParser.loadFromAssetsStrict(context)
    }

    suspend fun loadCachedOrBundledQuizzes(): QuizzesCatalogBundle =
        loadCachedOrBundledQuizzesStrict().getOrDefault(QuizzesCatalogBundle())

    suspend fun autoUpdateQuizzesFromGitHub(
        url: String = DEFAULT_REMOTE_QUIZZES_URL,
        forceRefresh: Boolean = false
    ): Result<QuizzesCatalogBundle> {
        val targetUrl = url.trim().ifBlank { DEFAULT_REMOTE_QUIZZES_URL }
        if (!isNetworkAvailable()) {
            return Result.failure(IllegalStateException("Offline — no internet connection"))
        }
        val previousRaw = withContext(Dispatchers.IO) {
            val f = cachedQuizzesFile()
            if (f.exists() && f.length() > 2L) runCatching { f.readText() }.getOrNull() else null
        }
        if (forceRefresh) {
            clearQuizzesCache()
        }
        val requestUrl = if (forceRefresh) {
            val sep = if (targetUrl.contains("?")) "&" else "?"
            "${targetUrl}${sep}t=${System.currentTimeMillis()}"
        } else {
            targetUrl
        }
        val result = remoteApi.fetchRemoteQuizzesRaw(requestUrl)
        return result.fold(
            onSuccess = { (rawJson, bundle) ->
                withContext(Dispatchers.IO) {
                    runCatching { cachedQuizzesFile().writeText(rawJson) }
                }
                questionDao.deleteLegacySampleQuestions()
                syncQuizQuestionsIntoRoom(bundle)
                Result.success(bundle)
            },
            onFailure = { err ->
                // Restore previous cached file if force refresh failed so offline fallback stays intact
                if (forceRefresh && !previousRaw.isNullOrBlank()) {
                    withContext(Dispatchers.IO) {
                        runCatching { cachedQuizzesFile().writeText(previousRaw) }
                    }
                }
                Result.failure(err)
            }
        )
    }

    private fun mistakeNotebookFile(): File = File(context.filesDir, "mistake_notebook.json")

    suspend fun loadMistakeNotebook(): List<QuestionEntity> = withContext(Dispatchers.IO) {
        val file = mistakeNotebookFile()
        if (!file.exists() || file.length() < 3L) return@withContext emptyList()
        MistakeNotebookCodec.decode(runCatching { file.readText() }.getOrDefault("[]"))
    }

    suspend fun addMistakesToNotebook(newMistakes: List<QuestionEntity>): List<QuestionEntity> =
        withContext(Dispatchers.IO) {
            if (newMistakes.isEmpty()) return@withContext loadMistakeNotebook()
            val existing = loadMistakeNotebook().toMutableList()
            val seenKeys = existing.map { it.questionEn.ifBlank { it.questionSd } }.toMutableSet()
            newMistakes.forEach { q ->
                val key = q.questionEn.ifBlank { q.questionSd }
                if (seenKeys.add(key)) {
                    existing.add(0, q)
                }
            }
            val trimmed = existing.take(150)
            runCatching { mistakeNotebookFile().writeText(MistakeNotebookCodec.encode(trimmed)) }
            trimmed
        }

    suspend fun clearMistakeNotebook() = withContext(Dispatchers.IO) {
        runCatching { mistakeNotebookFile().delete() }
    }

    private fun cachedUpdatesFile(): File = File(context.filesDir, "cached_updates.json")

    suspend fun loadCachedOrBundledUpdates(): AppUpdatesBundle = withContext(Dispatchers.IO) {
        val cached = runCatching {
            val file = cachedUpdatesFile()
            if (file.exists() && file.length() > 2L) {
                AssetContentLoader.parseUpdatesJson(file.readText())
            } else {
                AppUpdatesBundle()
            }
        }.getOrDefault(AppUpdatesBundle())
        if (cached.announcements.isNotEmpty() || cached.careerHub.isNotEmpty()) {
            cached
        } else {
            AssetContentLoader.loadUpdatesFromAssets(context)
        }
    }

    suspend fun clearUpdatesCache() = withContext(Dispatchers.IO) {
        runCatching { cachedUpdatesFile().delete() }
    }

    suspend fun autoUpdateUpdatesFromGitHub(
        url: String = DEFAULT_REMOTE_UPDATES_URL,
        forceRefresh: Boolean = false
    ): Result<AppUpdatesBundle> {
        val targetUrl = url.trim().ifBlank { DEFAULT_REMOTE_UPDATES_URL }
        if (!isNetworkAvailable()) {
            return Result.failure(IllegalStateException("Offline — no internet connection"))
        }
        val previousRaw = withContext(Dispatchers.IO) {
            val f = cachedUpdatesFile()
            if (f.exists() && f.length() > 2L) runCatching { f.readText() }.getOrNull() else null
        }
        if (forceRefresh) clearUpdatesCache()
        val requestUrl = if (forceRefresh) {
            val sep = if (targetUrl.contains("?")) "&" else "?"
            "${targetUrl}${sep}t=${System.currentTimeMillis()}"
        } else {
            targetUrl
        }
        val result = remoteApi.fetchRemoteUpdatesRaw(requestUrl)
        return result.fold(
            onSuccess = { (rawJson, bundle) ->
                withContext(Dispatchers.IO) {
                    runCatching { cachedUpdatesFile().writeText(rawJson) }
                }
                Result.success(bundle)
            },
            onFailure = { err ->
                if (forceRefresh && !previousRaw.isNullOrBlank()) {
                    withContext(Dispatchers.IO) {
                        runCatching { cachedUpdatesFile().writeText(previousRaw) }
                    }
                }
                Result.failure(err)
            }
        )
    }

    private fun cachedPricingFile(): File = File(context.filesDir, "cached_pricing.json")

    suspend fun loadCachedOrBundledPricing(): PricingCatalogBundle = withContext(Dispatchers.IO) {
        val cached = runCatching {
            val file = cachedPricingFile()
            if (file.exists() && file.length() > 2L) {
                FeaturePricingParser.parse(file.readText())
            } else {
                PricingCatalogBundle()
            }
        }.getOrDefault(PricingCatalogBundle())
        if (cached.features.isNotEmpty()) cached else FeaturePricingParser.loadFromAssets(context)
    }

    suspend fun autoUpdatePricingFromGitHub(url: String = DEFAULT_REMOTE_PRICING_URL): Result<PricingCatalogBundle> {
        val targetUrl = url.trim().ifBlank { DEFAULT_REMOTE_PRICING_URL }
        if (!isNetworkAvailable()) {
            return Result.failure(IllegalStateException("Offline — using cached/bundled pricing"))
        }
        return remoteApi.fetchRemotePricingRaw(targetUrl).map { (rawJson, bundle) ->
            withContext(Dispatchers.IO) {
                runCatching { cachedPricingFile().writeText(rawJson) }
            }
            bundle
        }
    }

    suspend fun savePricingBundle(bundle: PricingCatalogBundle): String = withContext(Dispatchers.IO) {
        val json = FeaturePricingParser.exportPricingJson(bundle)
        runCatching { cachedPricingFile().writeText(json) }
        json
    }

    private fun selectedLocationFile(): File = File(context.filesDir, "selected_location.json")
    private fun cachedWeatherFile(): File = File(context.filesDir, "cached_weather.json")
    private fun cachedPrayersFile(): File = File(context.filesDir, "cached_prayers.json")

    suspend fun loadSelectedLocation(): LocationPlace = withContext(Dispatchers.IO) {
        runCatching {
            val file = selectedLocationFile()
            if (!file.exists() || file.length() < 5L) return@runCatching null
            val o = org.json.JSONObject(file.readText())
            LocationPlace(
                id = o.optString("id", "sohrab_khan_nizamani"),
                nameEn = o.optString("nameEn", SindhQuickLocations.defaultLocation.nameEn),
                nameSd = o.optString("nameSd", SindhQuickLocations.defaultLocation.nameSd),
                region = o.optString("region", SindhQuickLocations.defaultLocation.region),
                lat = o.optDouble("lat", SindhQuickLocations.defaultLocation.lat),
                lon = o.optDouble("lon", SindhQuickLocations.defaultLocation.lon)
            )
        }.getOrNull() ?: SindhQuickLocations.defaultLocation
    }

    suspend fun saveSelectedLocation(place: LocationPlace) = withContext(Dispatchers.IO) {
        runCatching {
            val obj = org.json.JSONObject()
                .put("id", place.id)
                .put("nameEn", place.nameEn)
                .put("nameSd", place.nameSd)
                .put("region", place.region)
                .put("lat", place.lat)
                .put("lon", place.lon)
            selectedLocationFile().writeText(obj.toString())
        }
    }

    suspend fun loadCachedWeather(): WeatherData? = withContext(Dispatchers.IO) {
        runCatching {
            val file = cachedWeatherFile()
            if (!file.exists() || file.length() < 5L) return@runCatching null
            val o = org.json.JSONObject(file.readText())
            val forecastArr = o.optJSONArray("dailyForecast")
            val dailyList = buildList {
                if (forecastArr != null) {
                    for (i in 0 until forecastArr.length()) {
                        val f = forecastArr.optJSONObject(i) ?: continue
                        val dateIso = f.optString("dateIso")
                        if (dateIso.isBlank()) continue
                        add(
                            WeatherDailyForecast(
                                dateIso = dateIso,
                                weatherCode = f.optInt("weatherCode", 0),
                                tempMaxC = f.optDouble("tempMaxC", 0.0),
                                tempMinC = f.optDouble("tempMinC", 0.0),
                                precipitationProbMax = f.optInt("precipitationProbMax", 0),
                                windSpeedMaxKmh = f.optDouble("windSpeedMaxKmh", 0.0),
                                humidityMaxPercent = f.optInt("humidityMaxPercent", 0)
                            )
                        )
                    }
                }
            }
            WeatherData(
                cityName = o.optString("cityName"),
                temperatureC = o.optDouble("temperatureC", 28.0),
                humidityPercent = o.optInt("humidityPercent", 0),
                windSpeedKmh = o.optDouble("windSpeedKmh", 10.0),
                weatherCode = o.optInt("weatherCode", 0),
                isDayTime = o.optBoolean("isDayTime", true),
                tempMaxC = if (o.has("tempMaxC") && !o.isNull("tempMaxC")) o.optDouble("tempMaxC") else null,
                tempMinC = if (o.has("tempMinC") && !o.isNull("tempMinC")) o.optDouble("tempMinC") else null,
                isOfflineFallback = true,
                dailyForecast = dailyList
            )
        }.getOrNull()
    }

    suspend fun saveCachedWeather(w: WeatherData) = withContext(Dispatchers.IO) {
        runCatching {
            val forecastArr = org.json.JSONArray()
            w.dailyForecast.forEach { d ->
                forecastArr.put(
                    org.json.JSONObject()
                        .put("dateIso", d.dateIso)
                        .put("weatherCode", d.weatherCode)
                        .put("tempMaxC", d.tempMaxC)
                        .put("tempMinC", d.tempMinC)
                        .put("precipitationProbMax", d.precipitationProbMax)
                        .put("windSpeedMaxKmh", d.windSpeedMaxKmh)
                        .put("humidityMaxPercent", d.humidityMaxPercent)
                )
            }
            val obj = org.json.JSONObject()
                .put("cityName", w.cityName)
                .put("temperatureC", w.temperatureC)
                .put("humidityPercent", w.humidityPercent)
                .put("windSpeedKmh", w.windSpeedKmh)
                .put("weatherCode", w.weatherCode)
                .put("isDayTime", w.isDayTime)
                .put("tempMaxC", w.tempMaxC ?: org.json.JSONObject.NULL)
                .put("tempMinC", w.tempMinC ?: org.json.JSONObject.NULL)
                .put("dailyForecast", forecastArr)
            cachedWeatherFile().writeText(obj.toString())
        }
    }

    suspend fun loadCachedPrayers(): PrayerTimingsData? = withContext(Dispatchers.IO) {
        runCatching {
            val file = cachedPrayersFile()
            if (!file.exists() || file.length() < 5L) return@runCatching null
            val o = org.json.JSONObject(file.readText())
            PrayerTimingsData(
                fajr = o.optString("fajr", "05:35"),
                sunrise = o.optString("sunrise", "06:58"),
                dhuhr = o.optString("dhuhr", "12:25"),
                asr = o.optString("asr", "15:40"),
                maghrib = o.optString("maghrib", "17:52"),
                isha = o.optString("isha", "19:15"),
                hijriDate = o.optString("hijriDate"),
                gregorianDate = o.optString("gregorianDate"),
                isOfflineFallback = true
            )
        }.getOrNull()
    }

    suspend fun saveCachedPrayers(p: PrayerTimingsData) = withContext(Dispatchers.IO) {
        runCatching {
            val obj = org.json.JSONObject()
                .put("fajr", p.fajr)
                .put("sunrise", p.sunrise)
                .put("dhuhr", p.dhuhr)
                .put("asr", p.asr)
                .put("maghrib", p.maghrib)
                .put("isha", p.isha)
                .put("hijriDate", p.hijriDate)
                .put("gregorianDate", p.gregorianDate)
            cachedPrayersFile().writeText(obj.toString())
        }
    }

    private fun pendingPaymentsFile(): File = File(context.filesDir, "pending_payments.json")

    suspend fun loadPendingPayments(): List<PendingPaymentSubmission> = withContext(Dispatchers.IO) {
        val file = pendingPaymentsFile()
        if (!file.exists() || file.length() < 3L) return@withContext emptyList()
        FeaturePricingParser.decodePayments(runCatching { file.readText() }.getOrDefault("[]"))
    }

    suspend fun recordPendingPayment(submission: PendingPaymentSubmission): List<PendingPaymentSubmission> =
        withContext(Dispatchers.IO) {
            val updated = (listOf(submission) + loadPendingPayments()
                .filterNot { it.featureId == submission.featureId && it.transactionId == submission.transactionId })
                .take(40)
            runCatching { pendingPaymentsFile().writeText(FeaturePricingParser.encodePayments(updated)) }
            updated
        }

    suspend fun syncRemoteMcqs(url: String): Result<Int> {
        val result = remoteApi.fetchRemoteQuestions(url)
        return result.map { questions ->
            questionDao.insertQuestions(questions)
            questions.size
        }
    }

    suspend fun syncRemoteConfig(url: String, currentPrefs: UserPreferences): Result<RemoteAppConfig> {
        val result = remoteApi.fetchRemoteConfig(url)
        return result.map { cfg ->
            if (cfg.announcements.isNotEmpty()) {
                announcementDao.insertAnnouncements(cfg.announcements)
            }
            if (cfg.textbooks.isNotEmpty()) {
                textbookDao.insertBooks(cfg.textbooks)
            }
            prefsRepo.updateRemoteConfig(
                remoteNotesUrl = currentPrefs.remoteNotesUrl,
                remoteMcqsUrl = currentPrefs.remoteMcqsUrl,
                remoteConfigUrl = url,
                supabaseUrl = currentPrefs.supabaseUrl,
                supabaseAnonKey = currentPrefs.supabaseAnonKey,
                adminEmail = currentPrefs.adminEmail,
                latestVersionCode = cfg.latestVersionCode,
                latestVersionName = cfg.latestVersionName,
                forceUpdate = cfg.forceUpdate,
                maintenanceMode = cfg.maintenanceMode,
                maintenanceMessage = cfg.maintenanceMessage,
                updateDownloadUrl = cfg.downloadUrl
            )
            cfg
        }
    }

    suspend fun setSelectedCity(city: SindhCity) = prefsRepo.setSelectedCity(city)

    suspend fun updateRemoteConfigSettings(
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
        updateDownloadUrl: String
    ) {
        prefsRepo.updateRemoteConfig(
            remoteNotesUrl, remoteMcqsUrl, remoteConfigUrl, supabaseUrl, supabaseAnonKey,
            adminEmail, latestVersionCode, latestVersionName, forceUpdate,
            maintenanceMode, maintenanceMessage, updateDownloadUrl
        )
    }

    suspend fun setUserEmailVerified(userId: Int, verified: Boolean) {
        userDao.setEmailVerified(userId, verified)
    }

    suspend fun exportLecturesJson(): String =
        AssetContentLoader.exportLecturesJson(lectureDao.getAllLecturesOnce())

    suspend fun exportQuestionsJson(): String =
        AssetContentLoader.exportQuestionsJson(questionDao.getAllQuestionsOnce())

    suspend fun exportScienceNotesJson(): String =
        AssetContentLoader.exportScienceNotesJson(noteDao.getAllNotesOnce())

    suspend fun loadQuestions(config: QuizSessionConfig): List<QuestionEntity> {
        ensureSeeded()
        val questions = when {
            config.mode == QuizMode.BOOKMARKS -> questionDao.getBookmarkedQuestions()
            config.mode == QuizMode.PAST_PAPERS -> questionDao.getPastPaperQuestions()
            config.subjectId != null -> questionDao.getQuestionsBySubject(config.subjectId.name)
            config.categoryId != null -> {
                val catQuestions = questionDao.getQuestionsByCategory(config.categoryId.name)
                if (catQuestions.size >= 8) {
                    catQuestions
                } else {
                    val extras = questionDao.getAllQuestionsOnce()
                        .filter { q -> catQuestions.none { it.id == q.id } }
                    (catQuestions + extras).take(12)
                }
            }
            config.mode == QuizMode.MOCK_TEST -> questionDao.getAllQuestionsOnce().shuffled().take(20)
            else -> questionDao.getAllQuestionsOnce()
        }
        return questions
    }

    suspend fun toggleBookmark(questionId: Int, newValue: Boolean) {
        questionDao.setBookmarked(questionId, newValue)
    }

    suspend fun saveAttempt(attempt: TestAttemptEntity): Long {
        return attemptDao.insertAttempt(attempt)
    }

    suspend fun clearHistory() {
        attemptDao.clearAllAttempts()
    }

    suspend fun registerLocalUser(name: String, identifier: String, password: String): Result<LocalUserEntity> {
        val trimmedId = identifier.trim().lowercase()
        val trimmedName = name.trim()
        if (trimmedName.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter your full name."))
        }
        if (trimmedId.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedId).matches()) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (password.length < 7 || !hasLetter || !hasDigit) {
            return Result.failure(
                IllegalArgumentException("Password must be at least 7 characters and include both letters and numbers.")
            )
        }
        val existing = userDao.findByIdentifier(trimmedId)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists. Please log in."))
        }
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        val newUser = LocalUserEntity(
            name = trimmedName,
            phoneOrEmail = trimmedId,
            passwordHash = hash,
            salt = salt,
            isGuest = false,
            isPremiumMember = false
        )
        val id = userDao.insertUser(newUser).toInt()
        return Result.success(newUser.copy(id = id))
    }

    suspend fun loginLocalUser(identifier: String, password: String): Result<LocalUserEntity> {
        val trimmedId = identifier.trim()
        if (trimmedId.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter credentials to continue"))
        }
        val user = userDao.findByIdentifier(trimmedId)
            ?: return Result.failure(IllegalArgumentException("Account not found. Please register first."))
        val computed = hashPassword(password, user.salt)
        if (computed != user.passwordHash) {
            return Result.failure(IllegalArgumentException("Incorrect password"))
        }
        prefsRepo.setLoggedInUser(user.id)
        return Result.success(user)
    }

    suspend fun continueAsGuest(): LocalUserEntity {
        val guestId = "guest@local"
        val existing = userDao.findByIdentifier(guestId)
        val user = if (existing != null) {
            existing
        } else {
            val salt = generateSalt()
            val guest = LocalUserEntity(
                name = "Welcome",
                phoneOrEmail = guestId,
                passwordHash = hashPassword("guest", salt),
                salt = salt,
                isGuest = true,
                isPremiumMember = false
            )
            val id = userDao.insertUser(guest).toInt()
            guest.copy(id = id)
        }
        prefsRepo.setLoggedInUser(user.id)
        return user
    }

    suspend fun changePassword(userId: Int, currentPassword: String, newPassword: String): Result<Unit> {
        val user = userDao.getUserById(userId)
            ?: return Result.failure(IllegalArgumentException("User not found"))
        if (user.isGuest) {
            return Result.failure(IllegalArgumentException("Register an account to set a password"))
        }
        if (hashPassword(currentPassword, user.salt) != user.passwordHash) {
            return Result.failure(IllegalArgumentException("Current password is incorrect"))
        }
        if (newPassword.length < 4) {
            return Result.failure(IllegalArgumentException("New password must be at least 4 characters"))
        }
        val newSalt = generateSalt()
        val newHash = hashPassword(newPassword, newSalt)
        userDao.updatePassword(userId, newHash, newSalt)
        return Result.success(Unit)
    }

    suspend fun setLanguage(language: AppLanguage) = prefsRepo.setLanguage(language)
    suspend fun setDarkMode(enabled: Boolean) = prefsRepo.setDarkMode(enabled)
    suspend fun setNotificationsEnabled(enabled: Boolean) = prefsRepo.setNotificationsEnabled(enabled)
    suspend fun setOfflineModeEnabled(enabled: Boolean) = prefsRepo.setOfflineModeEnabled(enabled)
    suspend fun setGeminiApiKey(apiKey: String) = prefsRepo.setGeminiApiKey(apiKey)
    suspend fun logout() = prefsRepo.logout()
    suspend fun toggleEcosystemNotify(serviceId: String): Boolean = prefsRepo.toggleEcosystemNotify(serviceId)
    suspend fun saveSupportReportsJson(json: String) = prefsRepo.saveSupportReportsJson(json)

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
