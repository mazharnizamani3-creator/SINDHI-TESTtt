package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class WeatherData(
    val cityName: String,
    val temperatureC: Double,
    val humidityPercent: Int = 0,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val isDayTime: Boolean,
    val tempMaxC: Double? = null,
    val tempMinC: Double? = null,
    val isOfflineFallback: Boolean = false
) {
    fun conditionLabel(lang: AppLanguage): String = when (weatherCode) {
        0 -> if (lang == AppLanguage.SINDHI) "صاف آسمان" else "Clear Sky"
        1, 2 -> if (lang == AppLanguage.SINDHI) "ٿورا ڪڪر" else "Partly Cloudy"
        3 -> if (lang == AppLanguage.SINDHI) "ڪڪر" else "Overcast"
        45, 48 -> if (lang == AppLanguage.SINDHI) "ڌنڌ" else "Foggy"
        51, 53, 55, 61, 63, 65 -> if (lang == AppLanguage.SINDHI) "برسات" else "Rain"
        80, 81, 82 -> if (lang == AppLanguage.SINDHI) "تيز وسڪارو" else "Showers"
        95, 96, 99 -> if (lang == AppLanguage.SINDHI) "گجگوڙ سان برسات" else "Thunderstorm"
        else -> if (lang == AppLanguage.SINDHI) "گرم ۽ خشڪ" else "Clear / Warm"
    }
}

data class PrayerTimingsData(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriDate: String,
    val gregorianDate: String,
    val isOfflineFallback: Boolean = false
)

data class RemoteAppConfig(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val forceUpdate: Boolean,
    val maintenanceMode: Boolean,
    val maintenanceMessage: String,
    val downloadUrl: String,
    val announcements: List<AnnouncementEntity>,
    val textbooks: List<TextbookLinkEntity>
)

class IslamicWeatherApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchWeather(city: SindhCity): Result<WeatherData> =
        fetchWeatherByCoords(city.lat, city.lon, city.nameEn)

    suspend fun fetchWeatherByCoords(
        lat: Double,
        lon: Double,
        placeLabel: String
    ): Result<WeatherData> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$lat&longitude=$lon" +
                "&current_weather=true" +
                "&daily=temperature_2m_max,temperature_2m_min" +
                "&timezone=auto"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("Weather HTTP ${resp.code}")
                val root = JSONObject(resp.body?.string().orEmpty())
                val current = root.getJSONObject("current_weather")
                val daily = root.optJSONObject("daily")
                val maxArr = daily?.optJSONArray("temperature_2m_max")
                val minArr = daily?.optJSONArray("temperature_2m_min")
                val maxT = if (maxArr != null && maxArr.length() > 0 && !maxArr.isNull(0)) maxArr.optDouble(0) else null
                val minT = if (minArr != null && minArr.length() > 0 && !minArr.isNull(0)) minArr.optDouble(0) else null
                WeatherData(
                    cityName = placeLabel,
                    temperatureC = current.optDouble("temperature", 0.0),
                    humidityPercent = 0,
                    windSpeedKmh = current.optDouble("windspeed", 0.0),
                    weatherCode = current.optInt("weathercode", 0),
                    isDayTime = current.optInt("is_day", 1) == 1,
                    tempMaxC = maxT,
                    tempMinC = minT,
                    isOfflineFallback = false
                )
            }
        }
    }

    suspend fun fetchPrayerTimings(city: SindhCity): Result<PrayerTimingsData> =
        fetchPrayerTimingsByCoords(city.lat, city.lon)

    suspend fun fetchPrayerTimingsByCoords(
        lat: Double,
        lon: Double
    ): Result<PrayerTimingsData> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.aladhan.com/v1/timings?latitude=$lat&longitude=$lon&method=1"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("Prayer HTTP ${resp.code}")
                val body = resp.body?.string().orEmpty()
                val data = JSONObject(body).getJSONObject("data")
                val timings = data.getJSONObject("timings")
                val date = data.getJSONObject("date")
                val hijri = date.getJSONObject("hijri")
                val hijriMonth = hijri.optJSONObject("month")?.optString("en").orEmpty()
                val hijriStr = "${hijri.optString("day")} $hijriMonth ${hijri.optString("year")} AH"
                val gregStr = date.optJSONObject("gregorian")?.optString("date").orEmpty()
                PrayerTimingsData(
                    fajr = cleanTime(timings.optString("Fajr")),
                    sunrise = cleanTime(timings.optString("Sunrise")),
                    dhuhr = cleanTime(timings.optString("Dhuhr")),
                    asr = cleanTime(timings.optString("Asr")),
                    maghrib = cleanTime(timings.optString("Maghrib")),
                    isha = cleanTime(timings.optString("Isha")),
                    hijriDate = hijriStr,
                    gregorianDate = gregStr,
                    isOfflineFallback = false
                )
            }
        }
    }

    suspend fun searchLocations(query: String): Result<List<LocationPlace>> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@runCatching emptyList()
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=10&language=en&format=json"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("Geocoding HTTP ${resp.code}")
                val body = resp.body?.string().orEmpty()
                val results = JSONObject(body).optJSONArray("results") ?: JSONArray()
                buildList {
                    for (i in 0 until results.length()) {
                        val item = results.optJSONObject(i) ?: continue
                        val name = item.optString("name").trim()
                        if (name.isBlank()) continue
                        val admin1 = item.optString("admin1").trim()
                        val country = item.optString("country").trim()
                        val region = listOf(admin1, country).filter { it.isNotBlank() }.joinToString(", ")
                        add(
                            LocationPlace(
                                id = item.optLong("id", i.toLong()).toString(),
                                nameEn = name,
                                nameSd = name,
                                region = region,
                                lat = item.optDouble("latitude", 0.0),
                                lon = item.optDouble("longitude", 0.0)
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun fetchRemoteNotesRaw(url: String): Result<Pair<String, List<ScienceNoteEntity>>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(url.startsWith("https://")) { "Only https:// URLs are allowed" }
                val request = Request.Builder()
                    .url(url)
                    .header("Cache-Control", "no-cache")
                    .get()
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val body = resp.body?.string().orEmpty()
                    val parsed = AssetContentLoader.parseScienceNotesJson(body)
                    if (parsed.isEmpty()) error("No valid notes found in JSON")
                    body to parsed
                }
            }
        }

    suspend fun fetchRemoteNotes(url: String): Result<List<ScienceNoteEntity>> =
        fetchRemoteNotesRaw(url).map { it.second }

    suspend fun fetchRemoteTestsRaw(url: String): Result<Pair<String, TestsCatalogBundle>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(url.startsWith("https://")) { "Only https:// URLs are allowed" }
                val request = Request.Builder()
                    .url(url)
                    .header("Cache-Control", "no-cache")
                    .get()
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val body = resp.body?.string().orEmpty()
                    val parsed = TestCatalogParser.parse(body)
                    if (parsed.categories.isEmpty()) error("No valid exam categories in tests.json")
                    body to parsed
                }
            }
        }

    suspend fun fetchRemoteQuizzesRaw(url: String): Result<Pair<String, QuizzesCatalogBundle>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(url.startsWith("https://")) { "Only https:// URLs are allowed" }
                val request = Request.Builder()
                    .url(url)
                    .header("Cache-Control", "no-cache")
                    .get()
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val body = resp.body?.string().orEmpty()
                    val parsed = QuizCatalogParser.parse(body)
                    if (parsed.quizzes.isEmpty()) error("No valid mock tests in quizzes.json")
                    body to parsed
                }
            }
        }

    suspend fun fetchRemoteUpdatesRaw(url: String): Result<Pair<String, AppUpdatesBundle>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(url.startsWith("https://")) { "Only https:// URLs are allowed" }
                val request = Request.Builder()
                    .url(url)
                    .header("Cache-Control", "no-cache")
                    .get()
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val body = resp.body?.string().orEmpty()
                    val parsed = AssetContentLoader.parseUpdatesJson(body)
                    if (parsed.announcements.isEmpty() && parsed.calendarEvents.isEmpty() && parsed.careerHub.isEmpty()) {
                        error("No valid updates in updates.json")
                    }
                    body to parsed
                }
            }
        }

    suspend fun fetchRemotePricingRaw(url: String): Result<Pair<String, PricingCatalogBundle>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(url.startsWith("https://")) { "Only https:// URLs are allowed" }
                val request = Request.Builder()
                    .url(url)
                    .header("Cache-Control", "no-cache")
                    .get()
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val body = resp.body?.string().orEmpty()
                    val parsed = FeaturePricingParser.parse(body)
                    if (parsed.features.isEmpty()) error("No valid features in pricing.json")
                    body to parsed
                }
            }
        }

    suspend fun fetchRemoteQuestions(url: String): Result<List<QuestionEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            require(url.startsWith("https://")) { "Only https:// URLs are allowed" }
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val body = resp.body?.string().orEmpty()
                AssetContentLoader.parseQuestionsJson(body)
                    .also { if (it.isEmpty()) error("No valid questions found in JSON") }
            }
        }
    }

    suspend fun fetchRemoteConfig(url: String): Result<RemoteAppConfig> = withContext(Dispatchers.IO) {
        runCatching {
            require(url.startsWith("https://")) { "Only https:// URLs are allowed" }
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val obj = JSONObject(resp.body?.string().orEmpty())
                val annArr = obj.optJSONArray("announcements") ?: JSONArray()
                val anns = buildList {
                    for (i in 0 until annArr.length()) {
                        val a = annArr.optJSONObject(i) ?: continue
                        add(
                            AnnouncementEntity(
                                titleSd = a.optString("titleSd"),
                                titleEn = a.optString("titleEn"),
                                bodySd = a.optString("bodySd"),
                                bodyEn = a.optString("bodyEn"),
                                badgeText = a.optString("badgeText", "UPDATE"),
                                isActive = a.optBoolean("isActive", true)
                            )
                        )
                    }
                }
                val bookArr = obj.optJSONArray("textbooks") ?: JSONArray()
                val books = buildList {
                    for (i in 0 until bookArr.length()) {
                        val b = bookArr.optJSONObject(i) ?: continue
                        val bookUrl = b.optString("url")
                        if (!bookUrl.startsWith("https://")) continue
                        add(
                            TextbookLinkEntity(
                                subjectId = b.optString("subjectId", "SCIENCE"),
                                grade = b.optString("grade", "9–10"),
                                titleSd = b.optString("titleSd"),
                                titleEn = b.optString("titleEn"),
                                url = bookUrl
                            )
                        )
                    }
                }
                val dlUrl = obj.optString("downloadUrl").takeIf { it.startsWith("https://") }.orEmpty()
                RemoteAppConfig(
                    latestVersionCode = obj.optInt("latestVersionCode", 1),
                    latestVersionName = obj.optString("latestVersionName", "1.0.0"),
                    forceUpdate = obj.optBoolean("forceUpdate", false),
                    maintenanceMode = obj.optBoolean("maintenanceMode", false),
                    maintenanceMessage = obj.optString("maintenanceMessage"),
                    downloadUrl = dlUrl,
                    announcements = anns,
                    textbooks = books
                )
            }
        }
    }

    private fun cleanTime(raw: String): String =
        raw.substringBefore(" ").trim().ifBlank { "--:--" }
}
