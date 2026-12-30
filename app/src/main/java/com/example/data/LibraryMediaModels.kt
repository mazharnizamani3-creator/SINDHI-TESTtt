package com.example.data

enum class LitLanguage(
    val code: String,
    val labelEn: String,
    val labelSd: String,
    val isRtl: Boolean
) {
    SINDHI("sd", "Sindhi", "سنڌي", true),
    URDU("ur", "Urdu", "اردو", true),
    ENGLISH("en", "English", "انگريزي", false);

    companion object {
        fun fromCode(code: String?): LitLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class StoryCategory(
    val key: String,
    val labelEn: String,
    val labelSd: String
) {
    SINDHI_FOLK("sindhi_folk", "Sindhi Folk", "لوڪ ڪهاڻيون"),
    MORAL("moral", "Moral", "اخلاقي"),
    HISTORICAL("historical", "Historical", "تاريخي"),
    HORROR_THRILLER("horror", "Horror / Thriller", "سسپينس / ڊپ"),
    SHORT_READS("short_reads", "Short Reads", "مختصر ڪهاڻيون");

    companion object {
        fun fromKey(key: String?): StoryCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: SHORT_READS
    }
}

enum class PoetryCategory(
    val key: String,
    val labelEn: String,
    val labelSd: String
) {
    SHAH_LATIF("shah_latif", "Shah Latif", "شاهه لطيف"),
    SACHAL_SARMAST("sachal", "Sachal Sarmast", "سچل سرمست"),
    MODERN_SINDHI("modern_sindhi", "Modern Sindhi", "جديد سنڌي"),
    URDU_SHAYARI("urdu_shayari", "Urdu Shayari", "اردو شاعري"),
    ENGLISH_QUOTES("english_quotes", "English Quotes", "انگريزي قول");

    companion object {
        fun fromKey(key: String?): PoetryCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: SHAH_LATIF
    }
}

enum class VideoCategory(
    val key: String,
    val labelEn: String,
    val labelSd: String
) {
    POETRY_RECITALS("poetry_recitals", "Poetry Recitals", "شاعري ۽ ڪلام"),
    SINDH_HERITAGE("sindh_heritage", "Sindh Heritage", "سنڌ جي ثقافت"),
    MOTIVATIONAL("motivational", "Study & Motivation", "تعليم ۽ حوصله افزائي");

    companion object {
        fun fromKey(key: String?): VideoCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MOTIVATIONAL
    }
}

data class NovelChapter(
    val title: String,
    val content: String
)

data class NovelItem(
    val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val summary: String,
    val language: LitLanguage,
    val coverColorHex: Long,
    val chapters: List<NovelChapter>,
    val isCustom: Boolean = false
)

data class StoryItem(
    val id: String,
    val title: String,
    val author: String,
    val category: StoryCategory,
    val language: LitLanguage,
    val readTimeMinutes: Int,
    val content: String,
    val isCustom: Boolean = false,
    val pages: List<NovelChapter> = emptyList()
) {
    /** Returns multi-chapter/paginated pages when present, or splits legacy content cleanly. */
    fun resolvedPages(): List<NovelChapter> {
        if (pages.isNotEmpty()) return pages
        val clean = content.trim()
        if (clean.isEmpty()) return listOf(NovelChapter("Page 1", ""))
        val paragraphs = clean.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }
        if (paragraphs.size <= 2) return listOf(NovelChapter("Page 1", clean))
        val chunked = paragraphs.chunked(2)
        return chunked.mapIndexed { idx, chunk ->
            NovelChapter(
                title = "Page ${idx + 1}",
                content = chunk.joinToString("\n\n")
            )
        }
    }
}

data class PoemItem(
    val id: String,
    val title: String,
    val poet: String,
    val category: PoetryCategory,
    val language: LitLanguage,
    val lines: String,
    val meaning: String = "",
    val isCustom: Boolean = false
)

data class VideoItem(
    val id: String,
    val title: String,
    val creator: String,
    val category: VideoCategory,
    val youtubeUrl: String,
    val durationLabel: String = "",
    val description: String = "",
    val isCustom: Boolean = false,
    val videoUrl: String = "",
    val thumbnailUrl: String = "",
    val isDirectUpload: Boolean = false
) {
    /** Prefer direct uploaded MP4/MOV/WEBM stream URL when present, otherwise fall back to youtubeUrl. */
    fun effectivePlayableUrl(): String =
        videoUrl.trim().takeIf { it.isNotEmpty() } ?: youtubeUrl.trim()
}

data class LibraryUserState(
    val bookmarkedNovelIds: Set<String> = emptySet(),
    val bookmarkedStoryIds: Set<String> = emptySet(),
    val bookmarkedPoemIds: Set<String> = emptySet(),
    val likedStoryIds: Set<String> = emptySet(),
    val resumeChapterByNovelId: Map<String, Int> = emptyMap(),
    val resumePageByStoryId: Map<String, Int> = emptyMap()
)

data class LibraryCatalogOverrides(
    val customNovels: List<NovelItem> = emptyList(),
    val customStories: List<StoryItem> = emptyList(),
    val customPoems: List<PoemItem> = emptyList(),
    val customVideos: List<VideoItem> = emptyList(),
    val deletedNovelIds: Set<String> = emptySet(),
    val deletedStoryIds: Set<String> = emptySet(),
    val deletedPoemIds: Set<String> = emptySet(),
    val deletedVideoIds: Set<String> = emptySet()
)

fun isValidHttpUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return false
    return trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)
}
