package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.DailyHadithItem
import com.example.data.QuranCatalog
import com.example.data.SurahBookmark
import com.example.data.SurahMeta
import com.example.quran.QuranApiRepository
import com.example.quran.QuranBroadcastState
import com.example.quran.QuranPlaybackManager
import com.example.quran.QuranPlaybackPhase
import com.example.quran.QuranRichAyah
import com.example.quran.QuranTranslationLang
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.AjrakGoldDivider
import com.example.ui.components.LtrText
import com.example.ui.components.OfflineRetryBanner
import com.example.ui.components.QuranSurahSkeletonList
import com.example.ui.components.rememberIsOnline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import java.net.URLEncoder

@Composable
fun HolyQuranTab(
    language: AppLanguage,
    broadcastState: QuranBroadcastState = QuranBroadcastState(),
    autoOpenLive: Boolean = false,
    onConsumeAutoOpenLive: () -> Unit = {}
) {
    val context = LocalContext.current
    val playerState by QuranPlaybackManager.state.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var activeSurah by remember { mutableStateOf<SurahMeta?>(null) }
    var bookmark by remember { mutableStateOf(QuranCatalog.loadBookmark(context)) }
    var showTranslation by remember { mutableStateOf(true) }
    var translationLang by remember {
        mutableStateOf(
            when {
                broadcastState.translationLang.isNotBlank() -> broadcastState.translation
                language == AppLanguage.SINDHI -> QuranTranslationLang.SINDHI
                else -> QuranTranslationLang.ENGLISH
            }
        )
    }
    var ayahs by remember { mutableStateOf<List<QuranRichAyah>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableStateOf(0) }
    val isOnline by rememberIsOnline()
    val readerListState = rememberLazyListState()

    val startLiveStream: () -> Unit = {
        val localState = broadcastState.normalized()
        val meta = QuranCatalog.allSurahs.firstOrNull { it.number == localState.currentSurah }
            ?: QuranCatalog.allSurahs.first()
        translationLang = localState.translation
        QuranPlaybackManager.setTranslationLang(localState.translation)
        activeSurah = meta
        QuranPlaybackManager.startPlayback(
            context = context,
            surahNumber = localState.currentSurah,
            ayahNumber = localState.currentAyah,
            isLiveMode = true,
            translationLang = localState.translation
        )
    }

    // Handle deep link / notification / Home Live Banner tap
    LaunchedEffect(autoOpenLive) {
        if (autoOpenLive) {
            startLiveStream()
            onConsumeAutoOpenLive()
        }
    }

    // Keep reader synced when audio advances to next Surah in background
    LaunchedEffect(playerState.surahNumber, playerState.activeServiceRunning) {
        if (playerState.activeServiceRunning && activeSurah != null && activeSurah?.number != playerState.surahNumber) {
            val nextMeta = QuranCatalog.allSurahs.firstOrNull { it.number == playerState.surahNumber }
            if (nextMeta != null) activeSurah = nextMeta
        }
    }

    // Auto-scroll to currently reciting Ayah
    LaunchedEffect(playerState.ayahNumber, ayahs.size, activeSurah?.number) {
        if (playerState.activeServiceRunning && activeSurah?.number == playerState.surahNumber && ayahs.isNotEmpty()) {
            val idx = (playerState.ayahNumber - 1).coerceIn(0, ayahs.size - 1)
            runCatching { readerListState.animateScrollToItem(idx) }
        }
    }

    val filteredSurahs = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) QuranCatalog.allSurahs else QuranCatalog.allSurahs.filter {
            it.englishName.lowercase().contains(q) ||
                it.arabicName.contains(q) ||
                it.number.toString() == q
        }
    }

    LaunchedEffect(activeSurah?.number, reloadNonce) {
        val surah = activeSurah ?: return@LaunchedEffect
        isLoading = true
        loadError = null
        ayahs = emptyList()
        val result = QuranApiRepository.fetchSurahRich(context, surah.number, forceRefresh = reloadNonce > 0)
        result.fold(
            onSuccess = { ayahs = it },
            onFailure = {
                loadError = if (language == AppLanguage.SINDHI) {
                    "مڪمل سورت آف لائين محفوظ ناهي — مهرباني ڪري انٽرنيٽ آن ڪري ٻيهر کوليو."
                } else {
                    "Connect to the internet once to load and cache this Surah with Arabic, Sindhi, Urdu, and English translations."
                }
            }
        )
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            if (activeSurah != null) {
                BackHandler { activeSurah = null }
                val surah = activeSurah!!
                // Surah Reader Header with Prev / Next Surah & translation switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldPrimary.copy(alpha = 0.08f))
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { activeSurah = null }, modifier = Modifier.testTag("quran_reader_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Surahs", tint = EmeraldPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${surah.number}. ${surah.arabicName} • ${surah.englishName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = EmeraldDark),
                            maxLines = 1
                        )
                        LtrText(
                            text = "${surah.ayahCount} Ayahs • ${surah.revelationType}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    IconButton(
                        onClick = {
                            val prev = if (surah.number <= 1) 114 else surah.number - 1
                            activeSurah = QuranCatalog.allSurahs.firstOrNull { it.number == prev }
                        }
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous Surah", tint = EmeraldPrimary)
                    }
                    IconButton(
                        onClick = {
                            val isThisPlaying = playerState.surahNumber == surah.number && playerState.isPlaying
                            if (isThisPlaying) {
                                QuranPlaybackManager.togglePlayPause(context)
                            } else {
                                QuranPlaybackManager.startPlayback(
                                    context = context,
                                    surahNumber = surah.number,
                                    ayahNumber = 1,
                                    isLiveMode = false,
                                    translationLang = translationLang
                                )
                            }
                        },
                        modifier = Modifier.testTag("quran_reader_play_surah")
                    ) {
                        val isThisPlaying = playerState.surahNumber == surah.number && playerState.isPlaying
                        Icon(
                            imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play Surah Tilawat",
                            tint = EmeraldPrimary
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = if (surah.number >= 114) 1 else surah.number + 1
                            activeSurah = QuranCatalog.allSurahs.firstOrNull { it.number == next }
                        }
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next Surah", tint = EmeraldPrimary)
                    }
                }

                // Translation language selector strip (Sindhi / Urdu / English)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Translate, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(18.dp))
                    QuranTranslationLang.entries.forEach { lang ->
                        FilterChip(
                            selected = translationLang == lang && showTranslation,
                            onClick = {
                                translationLang = lang
                                showTranslation = true
                                QuranPlaybackManager.setTranslationLangAndNotifyService(context, lang)
                            },
                            label = { Text(lang.labelNative, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("quran_lang_chip_${lang.code}")
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Switch(
                        checked = showTranslation,
                        onCheckedChange = { showTranslation = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                    )
                }

                // Dual-audio Voice translation toggle strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldPrimary.copy(alpha = 0.05f))
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) {
                            "عربي تلاوت بعد ${translationLang.labelNative} آواز ۾ ترجمو"
                        } else {
                            "Dual Audio: Arabic → ${translationLang.labelEn} Voice"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = EmeraldDark,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = playerState.translationAudioEnabled,
                        onCheckedChange = { QuranPlaybackManager.setTranslationAudioEnabled(context, it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = GoldDeep),
                        modifier = Modifier.testTag("quran_dual_audio_switch")
                    )
                }

                if (!isOnline) {
                    OfflineRetryBanner(
                        language = language,
                        onRetry = { reloadNonce++ },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                when {
                    isLoading -> {
                        QuranSurahSkeletonList(
                            count = 5,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    loadError != null -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            OfflineRetryBanner(
                                language = language,
                                message = loadError.orEmpty(),
                                onRetry = { reloadNonce++ }
                            )
                            OutlinedButton(
                                onClick = { activeSurah = null },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(if (language == AppLanguage.SINDHI) "واپس وڃو" else "Back to Surahs")
                            }
                        }
                    }
                    else -> {
                        val bottomPad = if (playerState.activeServiceRunning) 156.dp else 24.dp
                        LazyColumn(
                            state = readerListState,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = bottomPad
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (surah.number != 1 && surah.number != 9) {
                                item(key = "bismillah") {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = EmeraldPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                    )
                                }
                            }
                            items(ayahs, key = { it.numberInSurah }) { ayah ->
                                val isBookmarked = bookmark.surahNumber == surah.number &&
                                    bookmark.ayahNumber == ayah.numberInSurah
                                val isPlayingAyah = playerState.activeServiceRunning &&
                                    playerState.surahNumber == surah.number &&
                                    playerState.ayahNumber == ayah.numberInSurah
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        if (isPlayingAyah || isBookmarked) 1.6.dp else 0.8.dp,
                                        when {
                                            isPlayingAyah -> EmeraldPrimary
                                            isBookmarked -> GoldAccent
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                        }
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isPlayingAyah) {
                                            EmeraldPrimary.copy(alpha = 0.08f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isPlayingAyah) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.12f)
                                                ) {
                                                    Text(
                                                        text = "${ayah.numberInSurah}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = if (isPlayingAyah) Color.White else EmeraldPrimary,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                    )
                                                }
                                                if (isPlayingAyah) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = when (playerState.phase) {
                                                            QuranPlaybackPhase.TRANSLATION_AUDIO,
                                                            QuranPlaybackPhase.TRANSLATION_TTS -> GoldAccent.copy(alpha = 0.28f)
                                                            else -> EmeraldPrimary.copy(alpha = 0.14f)
                                                        }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Rounded.GraphicEq,
                                                                contentDescription = "Currently playing",
                                                                tint = EmeraldDark,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = playerState.phase.labelEn,
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    color = EmeraldDark,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 10.sp
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = {
                                                        QuranPlaybackManager.startPlayback(
                                                            context = context,
                                                            surahNumber = surah.number,
                                                            ayahNumber = ayah.numberInSurah,
                                                            isLiveMode = false,
                                                            translationLang = translationLang
                                                        )
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPlayingAyah && playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                        contentDescription = "Recite from Ayah ${ayah.numberInSurah}",
                                                        tint = EmeraldPrimary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        val updated = SurahBookmark(
                                                            surahNumber = surah.number,
                                                            surahNameEn = surah.englishName,
                                                            ayahNumber = ayah.numberInSurah
                                                        )
                                                        QuranCatalog.saveBookmark(context, updated)
                                                        bookmark = updated
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                        contentDescription = "Save last-read bookmark",
                                                        tint = if (isBookmarked) GoldDeep else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = ayah.arabic,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontSize = 23.sp,
                                                    lineHeight = 40.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        val translationText = ayah.translationFor(translationLang)
                                        if (showTranslation && translationText.isNotBlank()) {
                                            AjrakGoldDivider(height = 8.dp)
                                            CompositionLocalProvider(
                                                LocalLayoutDirection provides if (translationLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                                            ) {
                                                Text(
                                                    text = translationText,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        lineHeight = 24.sp
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Surah Directory with Live Broadcast Banner
                val bottomPad = if (playerState.activeServiceRunning) 156.dp else 20.dp
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPad),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "live_banner") {
                        QuranLiveBroadcastBannerCard(
                            language = language,
                            broadcastState = broadcastState,
                            playerState = playerState,
                            onListenLive = startLiveStream
                        )
                    }

                    // Last-Read Bookmark Banner
                    item(key = "bookmark_banner") {
                        Surface(
                            onClick = {
                                val saved = QuranCatalog.allSurahs.firstOrNull { it.number == bookmark.surahNumber }
                                if (saved != null) activeSurah = saved
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, GoldAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary)))
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "آخري پڙهيل نشاني (Bookmark)" else "Last Read Bookmark",
                                        style = MaterialTheme.typography.labelSmall.copy(color = GoldBright, fontWeight = FontWeight.Bold)
                                    )
                                    LtrText(
                                        text = "Surah ${bookmark.surahNameEn} • Ayah ${bookmark.ayahNumber}",
                                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                }
                                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = GoldBright)
                            }
                        }
                    }

                    item(key = "search_bar") {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary) },
                            placeholder = {
                                Text(if (language == AppLanguage.SINDHI) "سورت ڳوليو (1–114)..." else "Search 114 Surahs by name or number...")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_search_input")
                        )
                    }

                    items(filteredSurahs, key = { it.number }) { surah ->
                        val isPlayingThis = playerState.activeServiceRunning &&
                            playerState.surahNumber == surah.number &&
                            playerState.isPlaying
                        Card(
                            onClick = { activeSurah = surah },
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                            border = BorderStroke(
                                if (isPlayingThis) 1.4.dp else 0.8.dp,
                                if (isPlayingThis) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            ),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("surah_row_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldPrimary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${surah.number}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = EmeraldPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = surah.englishName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${surah.revelationType} • ${surah.ayahCount} Ayahs",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                                Text(
                                    text = surah.arabicName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(Modifier.width(4.dp))
                                IconButton(
                                    onClick = {
                                        if (isPlayingThis) {
                                            QuranPlaybackManager.togglePlayPause(context)
                                        } else {
                                            QuranPlaybackManager.startPlayback(
                                                context = context,
                                                surahNumber = surah.number,
                                                ayahNumber = 1,
                                                isLiveMode = false,
                                                translationLang = translationLang
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("surah_play_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play Surah ${surah.englishName}",
                                        tint = EmeraldPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Persistent audio player bar when streaming/playing
        if (playerState.activeServiceRunning || playerState.errorMessage != null) {
            QuranAudioPlayerBar(
                playerState = playerState,
                language = language,
                onTogglePlayPause = { QuranPlaybackManager.togglePlayPause(context) },
                onPrevSurah = { QuranPlaybackManager.previousSurah(context) },
                onNextSurah = { QuranPlaybackManager.nextSurah(context) },
                onSeek = { QuranPlaybackManager.seekTo(context, it) },
                onStop = { QuranPlaybackManager.stopPlayback(context, saveCheckpoint = true) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 680.dp)
            )
        }
    }
}

@Composable
fun DailyHadithTab(
    language: AppLanguage,
    hadiths: List<DailyHadithItem>
) {
    val context = LocalContext.current
    val itemsList = remember(hadiths) {
        hadiths.ifEmpty { QuranCatalog.fallbackHadiths }
    }

    val shareOnWhatsApp: (DailyHadithItem) -> Unit = { h ->
        val msg = buildString {
            append("✨ Daily Hadith • Sindh Test Preparation\n\n")
            append("${h.arabic}\n\n")
            append("${h.translationSd}\n")
            append("${h.translationEn}\n\n")
            append("— ${h.reference}")
        }
        val encoded = URLEncoder.encode(msg, "UTF-8")
        val waUri = Uri.parse("https://wa.me/?text=$encoded")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
        }.onFailure {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, msg)
            }
            runCatching { context.startActivity(Intent.createChooser(fallback, "Share Hadith")) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(itemsList, key = { it.id }) { hadith ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 2.5.dp,
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.85f)),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AjrakAccentStrip(height = 3.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.FormatQuote, contentDescription = null, tint = GoldDeep)
                            Text(
                                text = if (language == AppLanguage.SINDHI) "حديث مبارڪ" else "Daily Hadith",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = GoldDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = hadith.arabic,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 36.sp
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        AjrakGoldDivider(height = 10.dp)

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = hadith.translationSd,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 26.sp
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = hadith.translationEn,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 22.sp
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldPrimary.copy(alpha = 0.1f)
                            ) {
                                LtrText(
                                    text = hadith.reference,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Button(
                                onClick = { shareOnWhatsApp(hadith) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF15803D),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("hadith_share_${hadith.id}")
                            ) {
                                Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (language == AppLanguage.SINDHI) "شيئر" else "WhatsApp", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}
