package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Offline-first SharedPreferences JSON store for:
 *  - User reading bookmarks, liked stories, and novel resume chapter index
 *  - Admin-created/edited/deleted Novels, Stories, Poems, and Videos
 */
class LibraryMediaStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadUserState(): LibraryUserState = try {
        val raw = prefs.getString(KEY_USER_STATE, null) ?: return LibraryUserState()
        val obj = JSONObject(raw)
        val resumeMap = mutableMapOf<String, Int>()
        val resumeObj = obj.optJSONObject("resumeChapters")
        if (resumeObj != null) {
            val keys = resumeObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                resumeMap[k] = resumeObj.optInt(k, 0).coerceAtLeast(0)
            }
        }
        val resumeStoryMap = mutableMapOf<String, Int>()
        val resumeStoryObj = obj.optJSONObject("resumeStoryPages")
        if (resumeStoryObj != null) {
            val keys = resumeStoryObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                resumeStoryMap[k] = resumeStoryObj.optInt(k, 0).coerceAtLeast(0)
            }
        }
        LibraryUserState(
            bookmarkedNovelIds = obj.optJSONArray("bookmarkedNovels").toStringSet(),
            bookmarkedStoryIds = obj.optJSONArray("bookmarkedStories").toStringSet(),
            bookmarkedPoemIds = obj.optJSONArray("bookmarkedPoems").toStringSet(),
            likedStoryIds = obj.optJSONArray("likedStories").toStringSet(),
            resumeChapterByNovelId = resumeMap,
            resumePageByStoryId = resumeStoryMap
        )
    } catch (_: Exception) {
        LibraryUserState()
    }

    fun saveUserState(state: LibraryUserState) {
        try {
            val obj = JSONObject().apply {
                put("bookmarkedNovels", state.bookmarkedNovelIds.toJsonArray())
                put("bookmarkedStories", state.bookmarkedStoryIds.toJsonArray())
                put("bookmarkedPoems", state.bookmarkedPoemIds.toJsonArray())
                put("likedStories", state.likedStoryIds.toJsonArray())
                val resumeObj = JSONObject()
                state.resumeChapterByNovelId.forEach { (k, v) -> resumeObj.put(k, v) }
                put("resumeChapters", resumeObj)
                val resumeStoryObj = JSONObject()
                state.resumePageByStoryId.forEach { (k, v) -> resumeStoryObj.put(k, v) }
                put("resumeStoryPages", resumeStoryObj)
            }
            prefs.edit().putString(KEY_USER_STATE, obj.toString()).apply()
        } catch (_: Exception) {
        }
    }

    fun loadOverrides(): LibraryCatalogOverrides = try {
        val raw = prefs.getString(KEY_OVERRIDES, null) ?: return LibraryCatalogOverrides()
        val obj = JSONObject(raw)
        LibraryCatalogOverrides(
            customNovels = parseNovels(obj.optJSONArray("customNovels")),
            customStories = parseStories(obj.optJSONArray("customStories")),
            customPoems = parsePoems(obj.optJSONArray("customPoems")),
            customVideos = parseVideos(obj.optJSONArray("customVideos")),
            deletedNovelIds = obj.optJSONArray("deletedNovels").toStringSet(),
            deletedStoryIds = obj.optJSONArray("deletedStories").toStringSet(),
            deletedPoemIds = obj.optJSONArray("deletedPoems").toStringSet(),
            deletedVideoIds = obj.optJSONArray("deletedVideos").toStringSet()
        )
    } catch (_: Exception) {
        LibraryCatalogOverrides()
    }

    fun saveOverrides(overrides: LibraryCatalogOverrides) {
        try {
            val obj = JSONObject().apply {
                put("customNovels", serializeNovels(overrides.customNovels))
                put("customStories", serializeStories(overrides.customStories))
                put("customPoems", serializePoems(overrides.customPoems))
                put("customVideos", serializeVideos(overrides.customVideos))
                put("deletedNovels", overrides.deletedNovelIds.toJsonArray())
                put("deletedStories", overrides.deletedStoryIds.toJsonArray())
                put("deletedPoems", overrides.deletedPoemIds.toJsonArray())
                put("deletedVideos", overrides.deletedVideoIds.toJsonArray())
            }
            prefs.edit().putString(KEY_OVERRIDES, obj.toString()).apply()
        } catch (_: Exception) {
        }
    }

    private fun serializeNovels(list: List<NovelItem>): JSONArray = JSONArray().apply {
        list.forEach { n ->
            put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("author", n.author)
                put("genre", n.genre)
                put("summary", n.summary)
                put("language", n.language.code)
                put("coverColorHex", n.coverColorHex)
                put("chapters", JSONArray().apply {
                    n.chapters.forEach { ch ->
                        put(JSONObject().apply {
                            put("title", ch.title)
                            put("content", ch.content)
                        })
                    }
                })
            })
        }
    }

    private fun parseNovels(arr: JSONArray?): List<NovelItem> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val chaptersArr = o.optJSONArray("chapters")
                val chapters = buildList {
                    if (chaptersArr != null) {
                        for (c in 0 until chaptersArr.length()) {
                            val co = chaptersArr.optJSONObject(c) ?: continue
                            add(
                                NovelChapter(
                                    title = co.optString("title", "Chapter ${c + 1}"),
                                    content = co.optString("content", "")
                                )
                            )
                        }
                    }
                }
                add(
                    NovelItem(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        author = o.optString("author"),
                        genre = o.optString("genre"),
                        summary = o.optString("summary"),
                        language = LitLanguage.fromCode(o.optString("language")),
                        coverColorHex = o.optLong("coverColorHex", 0xFF0B4F3A),
                        chapters = if (chapters.isEmpty()) listOf(NovelChapter("Chapter 1", "")) else chapters,
                        isCustom = true
                    )
                )
            }
        }
    }

    private fun serializeStories(list: List<StoryItem>): JSONArray = JSONArray().apply {
        list.forEach { s ->
            put(JSONObject().apply {
                put("id", s.id)
                put("title", s.title)
                put("author", s.author)
                put("category", s.category.key)
                put("language", s.language.code)
                put("readTimeMinutes", s.readTimeMinutes)
                put("content", s.content)
                if (s.pages.isNotEmpty()) {
                    put("pages", JSONArray().apply {
                        s.pages.forEach { p ->
                            put(JSONObject().apply {
                                put("title", p.title)
                                put("content", p.content)
                            })
                        }
                    })
                }
            })
        }
    }

    private fun parseStories(arr: JSONArray?): List<StoryItem> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val pagesArr = o.optJSONArray("pages")
                val pages = buildList {
                    if (pagesArr != null) {
                        for (p in 0 until pagesArr.length()) {
                            val po = pagesArr.optJSONObject(p) ?: continue
                            add(
                                NovelChapter(
                                    title = po.optString("title", "Page ${p + 1}"),
                                    content = po.optString("content", "")
                                )
                            )
                        }
                    }
                }
                add(
                    StoryItem(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        author = o.optString("author"),
                        category = StoryCategory.fromKey(o.optString("category")),
                        language = LitLanguage.fromCode(o.optString("language")),
                        readTimeMinutes = o.optInt("readTimeMinutes", 2).coerceAtLeast(1),
                        content = o.optString("content"),
                        isCustom = true,
                        pages = pages
                    )
                )
            }
        }
    }

    private fun serializePoems(list: List<PoemItem>): JSONArray = JSONArray().apply {
        list.forEach { p ->
            put(JSONObject().apply {
                put("id", p.id)
                put("title", p.title)
                put("poet", p.poet)
                put("category", p.category.key)
                put("language", p.language.code)
                put("lines", p.lines)
                put("meaning", p.meaning)
            })
        }
    }

    private fun parsePoems(arr: JSONArray?): List<PoemItem> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    PoemItem(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        poet = o.optString("poet"),
                        category = PoetryCategory.fromKey(o.optString("category")),
                        language = LitLanguage.fromCode(o.optString("language")),
                        lines = o.optString("lines"),
                        meaning = o.optString("meaning"),
                        isCustom = true
                    )
                )
            }
        }
    }

    private fun serializeVideos(list: List<VideoItem>): JSONArray = JSONArray().apply {
        list.forEach { v ->
            put(JSONObject().apply {
                put("id", v.id)
                put("title", v.title)
                put("creator", v.creator)
                put("category", v.category.key)
                put("youtubeUrl", v.youtubeUrl)
                put("durationLabel", v.durationLabel)
                put("description", v.description)
                put("videoUrl", v.videoUrl)
                put("thumbnailUrl", v.thumbnailUrl)
                put("isDirectUpload", v.isDirectUpload)
            })
        }
    }

    private fun parseVideos(arr: JSONArray?): List<VideoItem> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    VideoItem(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        creator = o.optString("creator"),
                        category = VideoCategory.fromKey(o.optString("category")),
                        youtubeUrl = o.optString("youtubeUrl"),
                        durationLabel = o.optString("durationLabel"),
                        description = o.optString("description"),
                        isCustom = true,
                        videoUrl = o.optString("videoUrl"),
                        thumbnailUrl = o.optString("thumbnailUrl"),
                        isDirectUpload = o.optBoolean("isDirectUpload", false)
                    )
                )
            }
        }
    }

    private fun JSONArray?.toStringSet(): Set<String> {
        if (this == null) return emptySet()
        return buildSet {
            for (i in 0 until length()) {
                val value = optString(i)
                if (value.isNotBlank()) add(value)
            }
        }
    }

    private fun Set<String>.toJsonArray(): JSONArray = JSONArray().apply {
        forEach { put(it) }
    }

    companion object {
        private const val PREFS_NAME = "smart_sindh_library_media"
        private const val KEY_USER_STATE = "user_state_v1"
        private const val KEY_OVERRIDES = "catalog_overrides_v1"

        fun mergeNovels(overrides: LibraryCatalogOverrides): List<NovelItem> {
            val byId = LinkedHashMap<String, NovelItem>()
            NovelsStarterCatalog.items
                .filterNot { it.id in overrides.deletedNovelIds }
                .forEach { byId[it.id] = it }
            overrides.customNovels
                .filterNot { it.id in overrides.deletedNovelIds }
                .forEach { byId[it.id] = it }
            return byId.values.toList()
        }

        fun mergeStories(overrides: LibraryCatalogOverrides): List<StoryItem> {
            val byId = LinkedHashMap<String, StoryItem>()
            StoriesStarterCatalog.items
                .filterNot { it.id in overrides.deletedStoryIds }
                .forEach { byId[it.id] = it }
            overrides.customStories
                .filterNot { it.id in overrides.deletedStoryIds }
                .forEach { byId[it.id] = it }
            return byId.values.toList()
        }

        fun mergePoems(overrides: LibraryCatalogOverrides): List<PoemItem> {
            val byId = LinkedHashMap<String, PoemItem>()
            PoetryStarterCatalog.items
                .filterNot { it.id in overrides.deletedPoemIds }
                .forEach { byId[it.id] = it }
            overrides.customPoems
                .filterNot { it.id in overrides.deletedPoemIds }
                .forEach { byId[it.id] = it }
            return byId.values.toList()
        }

        fun mergeVideos(overrides: LibraryCatalogOverrides): List<VideoItem> {
            val byId = LinkedHashMap<String, VideoItem>()
            VideosStarterCatalog.items
                .filterNot { it.id in overrides.deletedVideoIds }
                .forEach { byId[it.id] = it }
            overrides.customVideos
                .filterNot { it.id in overrides.deletedVideoIds }
                .forEach { byId[it.id] = it }
            return byId.values.toList()
        }
    }
}
