package com.example.quran

import android.content.Context
import com.example.data.QuranCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Streams full Quran text (Arabic Uthmani + Sindhi, Urdu, English translations)
 * and Mishary Rashid Alafasy audio URLs from the public Al-Quran Cloud API.
 * Caches lightweight JSON per Surah in `filesDir/quran_cache/` so the APK stays lean.
 */
object QuranApiRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun cacheDir(context: Context): File =
        File(context.filesDir, "quran_cache").apply { if (!exists()) mkdirs() }

    private fun surahCacheFile(context: Context, surahNumber: Int): File =
        File(cacheDir(context), "surah_v3_$surahNumber.json")

    fun fullSurahAudioUrl(surahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/${surahNumber.coerceIn(1, 114)}.mp3"

    fun ayahAudioUrlFallback(globalAyahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/128/ar.alafasy/${globalAyahNumber.coerceAtLeast(1)}.mp3"

    suspend fun fetchSurahRich(
        context: Context,
        surahNumber: Int,
        forceRefresh: Boolean = false
    ): Result<List<QuranRichAyah>> = withContext(Dispatchers.IO) {
        val safeNumber = surahNumber.coerceIn(1, 114)
        val cacheFile = surahCacheFile(context, safeNumber)

        if (!forceRefresh && cacheFile.exists() && cacheFile.length() > 20L) {
            val cached = parseCachedJson(cacheFile.readText())
            if (cached.isNotEmpty()) return@withContext Result.success(cached)
        }

        val online = fetchEditions(
            safeNumber,
            "quran-uthmani,ar.alafasy,sd.amroti,ur.jalandhry,en.sahih,ur.khan"
        ).recoverCatching {
            // Graceful fallback to 5 core editions if ur.khan endpoint fails
            fetchEditions(
                safeNumber,
                "quran-uthmani,ar.alafasy,sd.amroti,ur.jalandhry,en.sahih"
            ).getOrThrow()
        }

        if (online.isSuccess) {
            val list = online.getOrNull().orEmpty()
            if (list.isNotEmpty()) writeCache(cacheFile, list)
            return@withContext online
        }

        // Graceful fallback to cached file if force refresh failed
        if (cacheFile.exists() && cacheFile.length() > 20L) {
            val cached = parseCachedJson(cacheFile.readText())
            if (cached.isNotEmpty()) return@withContext Result.success(cached)
        }

        // Graceful fallback to bundled offline starter Surahs (1, 103, 108, 112, 113, 114)
        val offline = QuranCatalog.offlineSurahs[safeNumber]
        if (!offline.isNullOrEmpty()) {
            val mapped = offline.map {
                QuranRichAyah(
                    numberInSurah = it.numberInSurah,
                    globalNumber = 0,
                    arabic = it.arabic,
                    audioUrl = "",
                    translationSd = it.translation,
                    translationUr = "",
                    translationEn = "",
                    translationAudioUrl = QuranRichAyah.everyAyahUrduUrl(safeNumber, it.numberInSurah)
                )
            }
            return@withContext Result.success(mapped)
        }

        online
    }

    private fun fetchEditions(safeNumber: Int, editions: String): Result<List<QuranRichAyah>> =
        runCatching {
            val url = "https://api.alquran.cloud/v1/surah/$safeNumber/editions/$editions"
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val body = resp.body?.string().orEmpty()
                val dataArr = JSONObject(body).getJSONArray("data")
                if (dataArr.length() < 5) error("Incomplete editions response")

                val arText = dataArr.getJSONObject(0).getJSONArray("ayahs")
                val arAudio = dataArr.getJSONObject(1).getJSONArray("ayahs")
                val trSd = dataArr.getJSONObject(2).getJSONArray("ayahs")
                val trUr = dataArr.getJSONObject(3).getJSONArray("ayahs")
                val trEn = dataArr.getJSONObject(4).getJSONArray("ayahs")
                val urAudio = if (dataArr.length() >= 6) {
                    dataArr.getJSONObject(5).optJSONArray("ayahs")
                } else null

                buildList {
                    for (i in 0 until arText.length()) {
                        val a = arText.getJSONObject(i)
                        val au = arAudio.optJSONObject(i)
                        val globalNum = a.optInt("number", 0)
                        val numInSurah = a.optInt("numberInSurah", i + 1)
                        val rawAudio = au?.optString("audio").orEmpty()
                            .replace("http://", "https://")
                        val audioUrl = rawAudio.ifBlank {
                            if (globalNum > 0) ayahAudioUrlFallback(globalNum) else ""
                        }
                        val rawUrAudio = urAudio?.optJSONObject(i)?.optString("audio").orEmpty()
                            .replace("http://", "https://")
                        val trAudioUrl = rawUrAudio.ifBlank {
                            QuranRichAyah.cdnUrduAyahUrl(globalNum)
                                .ifBlank { QuranRichAyah.everyAyahUrduUrl(safeNumber, numInSurah) }
                        }
                        add(
                            QuranRichAyah(
                                numberInSurah = numInSurah,
                                globalNumber = globalNum,
                                arabic = a.optString("text"),
                                audioUrl = audioUrl,
                                translationSd = trSd.optJSONObject(i)?.optString("text").orEmpty(),
                                translationUr = trUr.optJSONObject(i)?.optString("text").orEmpty(),
                                translationEn = trEn.optJSONObject(i)?.optString("text").orEmpty(),
                                translationAudioUrl = trAudioUrl
                            )
                        )
                    }
                }
            }
        }

    private fun writeCache(file: File, items: List<QuranRichAyah>) {
        runCatching {
            val arr = JSONArray()
            items.forEach { ayah ->
                arr.put(JSONObject().apply {
                    put("n", ayah.numberInSurah)
                    put("g", ayah.globalNumber)
                    put("ar", ayah.arabic)
                    put("au", ayah.audioUrl)
                    put("sd", ayah.translationSd)
                    put("ur", ayah.translationUr)
                    put("en", ayah.translationEn)
                    put("tu", ayah.translationAudioUrl)
                })
            }
            file.writeText(arr.toString())
        }
    }

    private fun parseCachedJson(raw: String): List<QuranRichAyah> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    QuranRichAyah(
                        numberInSurah = o.optInt("n", i + 1),
                        globalNumber = o.optInt("g", 0),
                        arabic = o.optString("ar"),
                        audioUrl = o.optString("au").replace("http://", "https://"),
                        translationSd = o.optString("sd"),
                        translationUr = o.optString("ur"),
                        translationEn = o.optString("en"),
                        translationAudioUrl = o.optString("tu").replace("http://", "https://")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
