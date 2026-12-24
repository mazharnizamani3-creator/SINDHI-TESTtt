package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.ExamTestItem
import com.example.data.MockQuizItem
import com.example.data.QuestionEntity
import com.example.data.SubjectId
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep

data class SyllabusFolder(
    val id: String,
    val titleEn: String,
    val titleSd: String,
    val mappedSubjects: List<String>,
    val keywords: List<String> = emptyList()
)

fun syllabusFoldersFor(test: ExamTestItem): List<SyllabusFolder> {
    val isTeaching = test.code.uppercase() in setOf("PST", "JEST", "EST", "JST", "HST") ||
        test.categoryId.equals("TEACHING", ignoreCase = true)
    return if (isTeaching) {
        listOf(
            SyllabusFolder("mother_tongue", "Mother Tongue (Sindhi / Urdu)", "مادري ٻولي (سنڌي / اردو)", listOf(SubjectId.SINDHI.name)),
            SyllabusFolder("english", "English", "انگريزي (English)", listOf(SubjectId.ENGLISH.name)),
            SyllabusFolder("mathematics", "Mathematics", "رياضي (Mathematics)", listOf(SubjectId.MATHEMATICS.name)),
            SyllabusFolder("general_science", "General Science", "جنرل سائنس", listOf(SubjectId.SCIENCE.name)),
            SyllabusFolder("computer_science", "Computer Science", "ڪمپيوٽر سائنس", listOf(SubjectId.COMPUTER.name)),
            SyllabusFolder("pak_sindh_gk", "Pakistan Studies & Sindh GK", "پاڪستان اسٽڊيز ۽ سنڌ GK", listOf(SubjectId.PAKISTAN_STUDIES.name, SubjectId.GENERAL_KNOWLEDGE.name)),
            SyllabusFolder("islamiat", "Islamiat", "اسلاميات", listOf(SubjectId.ISLAMIAT.name)),
            SyllabusFolder("pedagogy", "Pedagogy / Teaching Methods", "تدريسي طريقا (Pedagogy)", listOf(SubjectId.GENERAL_KNOWLEDGE.name, SubjectId.SINDHI.name), listOf("teach", "class", "student", "curriculum", "learn", "pedagog", "استاد", "شاگرد", "تعليم"))
        )
    } else {
        listOf(
            SyllabusFolder("english", "English", "انگريزي (English)", listOf(SubjectId.ENGLISH.name)),
            SyllabusFolder("gk_sindh", "General Knowledge & Sindh GK", "جنرل نالج ۽ سنڌ GK", listOf(SubjectId.GENERAL_KNOWLEDGE.name)),
            SyllabusFolder("current_affairs", "Current Affairs", "موجوده حالتون (Current Affairs)", listOf(SubjectId.GENERAL_KNOWLEDGE.name, SubjectId.PAKISTAN_STUDIES.name), listOf("capital", "un", "current", "president", "minister", "world", "organization", "sindh", "pakistan")),
            SyllabusFolder("islamiat_ethics", "Islamiat / Ethics", "اسلاميات / اخلاقيات", listOf(SubjectId.ISLAMIAT.name)),
            SyllabusFolder("pak_studies", "Pakistan Studies", "پاڪستان اسٽڊيز", listOf(SubjectId.PAKISTAN_STUDIES.name)),
            SyllabusFolder("computer_it", "Computer / IT", "ڪمپيوٽر / آءِ ٽي", listOf(SubjectId.COMPUTER.name)),
            SyllabusFolder("basic_math", "Basic Mathematics", "بنيادي رياضي", listOf(SubjectId.MATHEMATICS.name)),
            SyllabusFolder("iq_reasoning", "IQ & Analytical Reasoning", "ذهانت ۽ منطقي سوال (IQ)", listOf(SubjectId.MATHEMATICS.name, SubjectId.GENERAL_KNOWLEDGE.name), listOf("next", "series", "number", "ratio", "percent", "average", "age", "angle", "triangle", "square"))
        )
    }
}

@Composable
fun SolvedMcqsSyllabusBrowser(
    language: AppLanguage,
    test: ExamTestItem,
    allQuestions: List<QuestionEntity>,
    mockQuizzes: List<MockQuizItem>,
    onToggleBookmark: (Int, Boolean) -> Unit,
    onExitToOverview: () -> Unit = {}
) {
    val folders = remember(test.id) { syllabusFoldersFor(test) }
    var activeFolder by remember(test.id) { mutableStateOf<SyllabusFolder?>(null) }
    var searchQuery by remember(activeFolder?.id) { mutableStateOf("") }

    // Combine quizzes.json + Room questions deduplicated by text
    val combinedPool = remember(allQuestions, mockQuizzes) {
        val fromQuizzes = mockQuizzes.flatMap { it.questions }
        val seen = mutableSetOf<String>()
        buildList {
            (fromQuizzes + allQuestions).forEach { q ->
                val key = q.questionEn.ifBlank { q.questionSd }.trim().lowercase()
                if (key.isNotBlank() && seen.add(key)) add(q)
            }
        }
    }

    if (activeFolder != null) {
        BackHandler { activeFolder = null }
        val folder = activeFolder!!
        val folderQuestions = remember(folder, combinedPool, test.categoryId) {
            val subjectMatch = combinedPool.filter { q ->
                folder.mappedSubjects.any { it.equals(q.subjectId, ignoreCase = true) }
            }
            val keywordMatch = if (folder.keywords.isNotEmpty()) {
                val kw = subjectMatch.filter { q ->
                    val hay = "${q.questionEn} ${q.questionSd} ${q.explanationEn}".lowercase()
                    folder.keywords.any { hay.contains(it) }
                }
                if (kw.isNotEmpty()) kw else subjectMatch
            } else {
                subjectMatch
            }
            // Prefer questions matching this exam category first
            val catSorted = keywordMatch.sortedByDescending {
                if (it.categoryId.equals(test.categoryId, ignoreCase = true)) 1 else 0
            }
            if (catSorted.isNotEmpty()) catSorted else combinedPool.take(15)
        }

        val filtered = remember(folderQuestions, searchQuery) {
            val q = searchQuery.trim().lowercase()
            if (q.isBlank()) folderQuestions else folderQuestions.filter {
                it.questionEn.lowercase().contains(q) ||
                    it.questionSd.lowercase().contains(q) ||
                    it.explanationEn.lowercase().contains(q) ||
                    it.explanationSd.lowercase().contains(q)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Folder Breadcrumb Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldPrimary.copy(alpha = 0.08f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { activeFolder = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to subjects", tint = EmeraldPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) folder.titleSd else folder.titleEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = EmeraldDark),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (language == AppLanguage.SINDHI) {
                            "${filtered.size} حل ٿيل MCQs • پڙهو ۽ دهرايو (بنا ٽائيمر)"
                        } else {
                            "${filtered.size} Solved MCQs • Read & Revise (No Timer)"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary) },
                placeholder = {
                    Text(if (language == AppLanguage.SINDHI) "سوال ڳوليو..." else "Search solved MCQs...")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("solved_mcqs_search_input")
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(filtered, key = { idx, item -> "${item.id}_$idx" }) { index, q ->
                    ReadAndReviseMcqCard(
                        number = index + 1,
                        question = q,
                        language = language,
                        onToggleBookmark = { onToggleBookmark(q.id, q.isBookmarked) }
                    )
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(0.9.dp, GoldAccent)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = GoldDeep)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.SINDHI) {
                                    "حل ٿيل MCQs — نصاب مطابق (Read & Revise)"
                                } else {
                                    "Solved MCQs — Syllabus-Wise (Read & Revise)"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = EmeraldDark)
                            )
                            Text(
                                text = if (language == AppLanguage.SINDHI) {
                                    "ڪنهن به مضمون جو فولڊر کوليو ۽ درست جواب سائي نشان سان پڙهو."
                                } else {
                                    "No timer. Tap any subject folder to revise MCQs with green-highlighted answers & explanations."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(onClick = onExitToOverview) {
                            Text(if (language == AppLanguage.SINDHI) "نصاب" else "Tabs")
                        }
                    }
                }
            }

            itemsIndexed(folders, key = { _, f -> f.id }) { idx, folder ->
                val count = remember(folder, combinedPool) {
                    combinedPool.count { q -> folder.mappedSubjects.any { it.equals(q.subjectId, ignoreCase = true) } }
                }
                Card(
                    onClick = { activeFolder = folder },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.28f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("syllabus_folder_${folder.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.SINDHI) folder.titleSd else folder.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (language == AppLanguage.SINDHI) {
                                    "حصو ${idx + 1} • $count حل ٿيل سوال"
                                } else {
                                    "Portion ${idx + 1} • $count solved MCQs"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(color = GoldDeep, fontWeight = FontWeight.SemiBold)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldBright.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (language == AppLanguage.SINDHI) "پڙهو" else "Revise",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun ReadAndReviseMcqCard(
    number: Int,
    question: QuestionEntity,
    language: AppLanguage,
    onToggleBookmark: () -> Unit
) {
    val isRtl = language == AppLanguage.SINDHI
    val qText = if (isRtl) question.questionSd.ifBlank { question.questionEn } else question.questionEn.ifBlank { question.questionSd }
    val options = if (isRtl) {
        listOf(
            question.optionASd.ifBlank { question.optionAEn },
            question.optionBSd.ifBlank { question.optionBEn },
            question.optionCSd.ifBlank { question.optionCEn },
            question.optionDSd.ifBlank { question.optionDEn }
        )
    } else {
        listOf(
            question.optionAEn.ifBlank { question.optionASd },
            question.optionBEn.ifBlank { question.optionBSd },
            question.optionCEn.ifBlank { question.optionCSd },
            question.optionDEn.ifBlank { question.optionDSd }
        )
    }
    val explanation = if (isRtl) {
        question.explanationSd.ifBlank { question.explanationEn }
    } else {
        question.explanationEn.ifBlank { question.explanationSd }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Q$number. $qText",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("revise_bookmark_${question.id}")
                    ) {
                        Icon(
                            imageVector = if (question.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark MCQ",
                            tint = if (question.isBookmarked) GoldDeep else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                options.forEachIndexed { idx, opt ->
                    val isCorrect = idx == question.correctIndex
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCorrect) EmeraldBright.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        border = BorderStroke(
                            if (isCorrect) 1.3.dp else 0.7.dp,
                            if (isCorrect) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${('A' + idx)}.",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCorrect) EmeraldDark else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            if (isCorrect) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "Correct answer",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                if (explanation.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent.copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, GoldAccent)
                    ) {
                        Text(
                            text = "💡 $explanation",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 19.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
