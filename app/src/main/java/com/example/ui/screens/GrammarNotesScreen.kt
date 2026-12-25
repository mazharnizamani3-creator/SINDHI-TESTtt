package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.GrammarChapter
import com.example.data.GrammarNotesRepository
import com.example.data.GrammarTable
import com.example.data.GrammarTopic
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep

@Composable
fun GrammarNotesScreen(
    language: AppLanguage,
    chapters: List<GrammarChapter> = GrammarNotesRepository.grammarChapters,
    onBack: () -> Unit
) {
    val safeChapters = remember(chapters) {
        if (chapters.isEmpty()) GrammarNotesRepository.grammarChapters else chapters
    }
    var selectedChapterNumber by remember(safeChapters) {
        mutableIntStateOf(
            safeChapters.firstOrNull()?.number ?: 1
        )
    }
    var searchQuery by remember { mutableStateOf("") }
    var expandedTopicId by remember(selectedChapterNumber, safeChapters) {
        mutableStateOf(safeChapters.firstOrNull { it.number == selectedChapterNumber }?.topics?.firstOrNull()?.id)
    }

    val activeChapter = remember(selectedChapterNumber, safeChapters) {
        safeChapters.firstOrNull { it.number == selectedChapterNumber } ?: safeChapters.first()
    }

    val visibleTopics = remember(activeChapter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            activeChapter.topics
        } else {
            activeChapter.topics.filter { t ->
                t.titleEn.lowercase().contains(q) ||
                    t.titleSd.contains(q) ||
                    t.definitionEn.lowercase().contains(q) ||
                    t.definitionSd.contains(q) ||
                    t.examples.any { it.lowercase().contains(q) } ||
                    (t.table?.rows?.any { row -> row.any { it.lowercase().contains(q) } } == true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("grammar_notes_screen")
    ) {
        EmeraldHeaderBar(
            title = if (language == AppLanguage.SINDHI) "سنڌي-انگريزي گريمر" else "Sindhi-English Grammar",
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.8f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)))
                    ) {
                        AjrakAccentStrip(height = 3.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GoldAccent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Translate, contentDescription = null, tint = GoldBright, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                EnglishText(
                                    text = "Sindhi-English Grammar Notes",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                SindhiText(
                                    text = "سنڌي ۽ انگريزي گريمر نوٽس",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldBright,
                                    fontWeight = FontWeight.SemiBold
                                )
                                EnglishText(
                                    text = "${safeChapters.size} Chapters ready • Live synced with cloud admin",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Expandable Chapter Selector Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    safeChapters.forEach { chapter ->
                        val isSelected = chapter.number == selectedChapterNumber
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedChapterNumber = chapter.number },
                            leadingIcon = {
                                Icon(
                                    Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                if (language == AppLanguage.SINDHI) {
                                    SindhiText(
                                        text = "باب ${chapter.number}: ${chapter.titleSd}",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                } else {
                                    EnglishText(
                                        text = "Ch ${chapter.number}: ${chapter.titleEn}",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = GoldBright
                            ),
                            modifier = Modifier.testTag("grammar_chapter_chip_${chapter.number}")
                        )
                    }
                }
            }

            // Search bar inside chapter
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            if (language == AppLanguage.SINDHI) "قاعدو يا لفظ ڳوليو (مثال: Noun، Gender، Apostrophe)..."
                            else "Search rules (e.g., Vowel, Plural, Apostrophe)..."
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grammar_search_input")
                )
            }

            // Active Chapter Subtitle Banner
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPrimary.copy(alpha = 0.08f),
                    border = BorderStroke(0.8.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EnglishText(
                            text = "Chapter ${activeChapter.number}: ${activeChapter.titleEn}",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SindhiText(
                            text = "باب ${activeChapter.number}: ${activeChapter.titleSd}",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldDeep,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        EnglishText(
                            text = activeChapter.subtitleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (activeChapter.subtitleSd.isNotBlank()) {
                            SindhiText(
                                text = activeChapter.subtitleSd,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Topics List
            items(visibleTopics, key = { it.id }) { topic ->
                val isExpanded = expandedTopicId == topic.id || searchQuery.isNotBlank()
                GrammarTopicCard(
                    topic = topic,
                    isExpanded = isExpanded,
                    onToggle = {
                        expandedTopicId = if (expandedTopicId == topic.id) null else topic.id
                    }
                )
            }

            if (visibleTopics.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "ڪو به قاعدو نه مليو." else "No matching grammar topics found.",
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun GrammarTopicCard(
    topic: GrammarTopic,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        onClick = onToggle,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isExpanded) 1.2.dp else 0.9.dp,
            color = if (isExpanded) GoldAccent.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("grammar_topic_${topic.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (isExpanded) {
                AjrakAccentStrip(height = 3.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = topic.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = topic.titleSd,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = GoldDeep,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = EmeraldPrimary
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                        // Bilingual Definition Block
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = topic.definitionEn,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = topic.definitionSd,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        // Key Bullets
                        topic.bullets.forEach { b ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldPrimary.copy(alpha = 0.05f),
                                border = BorderStroke(0.7.dp, EmeraldPrimary.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = "${b.labelEn}: ${b.detailEn}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Medium,
                                                lineHeight = 18.sp
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = "${b.labelSd}: ${b.detailSd}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                lineHeight = 18.sp
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        // Bilingual Table
                        topic.table?.let { tbl ->
                            GrammarBilingualTable(table = tbl)
                        }

                        // Examples
                        if (topic.examples.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldBright.copy(alpha = 0.08f),
                                border = BorderStroke(0.7.dp, EmeraldBright.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = "Examples:",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = EmeraldPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        topic.examples.forEach { ex ->
                                            Text(
                                                text = "• $ex",
                                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Points to Ponder
                        if (topic.notes.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFFBEB),
                                border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(16.dp))
                                        Column {
                                            EnglishText(
                                                text = "Points to Ponder",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = GoldDeep,
                                                fontWeight = FontWeight.Bold
                                            )
                                            SindhiText(
                                                text = "اهم نڪتا",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldDeep,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    topic.notes.forEach { note ->
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = "• ${note.labelEn}: ${note.detailEn}",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = Color(0xFF451A03),
                                                    lineHeight = 17.sp
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = note.detailSd,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color(0xFF78350F),
                                                    lineHeight = 17.sp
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
        }
    }
}

@Composable
private fun GrammarBilingualTable(table: GrammarTable) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(0.8.dp, EmeraldPrimary.copy(alpha = 0.35f)),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldPrimary)
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    table.headers.forEachIndexed { idx, header ->
                        Text(
                            text = header,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(if (idx == table.headers.lastIndex) 1.5f else 1f)
                        )
                    }
                }
                // Data Rows
                table.rows.forEachIndexed { rIdx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (rIdx % 2 == 0) Color.Transparent
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        row.forEachIndexed { cIdx, cell ->
                            Text(
                                text = cell,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (cIdx == 0) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (cIdx == 0) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                ),
                                modifier = Modifier.weight(if (cIdx == row.lastIndex) 1.5f else 1f)
                            )
                        }
                    }
                    if (rIdx < table.rows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        }
    }
}
