package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CropDiseaseCatalog
import com.example.data.CropDiseaseEntry
import com.example.data.CropFilterCategory
import com.example.data.DiseaseCureStatus
import com.example.ui.components.DeveloperSignatureFooter
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedDark
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.RoyalEmerald

private enum class GuideLanguageFilter(val label: String) {
    ALL("All"),
    SINDHI("سنڌي"),
    ENGLISH("English")
}

@Composable
fun CropDiseaseGuideScreen(
    onBack: () -> Unit
) {
    val allDiseases = remember { CropDiseaseCatalog.allDiseases }
    var selectedCategory by remember { mutableStateOf(CropFilterCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var activeDiseaseId by remember { mutableStateOf<String?>(null) }

    val activeIndex = remember(activeDiseaseId, allDiseases) {
        if (activeDiseaseId == null) -1
        else allDiseases.indexOfFirst { it.id == activeDiseaseId }
    }

    if (activeIndex >= 0) {
        CropDiseaseDetailPage(
            disease = allDiseases[activeIndex],
            hasPrevious = activeIndex > 0,
            hasNext = activeIndex < allDiseases.lastIndex,
            onPrevious = { activeDiseaseId = allDiseases[(activeIndex - 1).coerceAtLeast(0)].id },
            onNext = { activeDiseaseId = allDiseases[(activeIndex + 1).coerceAtMost(allDiseases.lastIndex)].id },
            onBack = { activeDiseaseId = null }
        )
        return
    }

    BackHandler { onBack() }

    val filteredDiseases = remember(selectedCategory, searchQuery, allDiseases) {
        val q = searchQuery.trim().lowercase()
        allDiseases.filter { entry ->
            val catMatch = selectedCategory == CropFilterCategory.ALL ||
                entry.categories.contains(selectedCategory)
            val textMatch = q.isBlank() ||
                entry.cropEn.lowercase().contains(q) ||
                entry.cropSd.contains(q) ||
                entry.nameEn.lowercase().contains(q) ||
                entry.nameSd.contains(q) ||
                entry.shortSymptomEn.lowercase().contains(q) ||
                entry.shortSymptomSd.contains(q)
            catMatch && textMatch
        }
    }

    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("crop_disease_guide_screen")
    ) {
        // Curved Deep Emerald Header + Search Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            color = EmeraldPrimary,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
                    .padding(top = statusTopPadding + 6.dp, start = 8.dp, end = 12.dp, bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("crop_guide_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        EnglishText(
                            text = "Crop Disease Guide",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        SindhiText(
                            text = "فصلن جون بيماريون • Kisan Bachao",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        EnglishText(
                            text = "Search crop or disease (e.g., Melon, Cotton, Rust)...",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4F625B)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = EmeraldPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = EmeraldPrimary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF7F3E9),
                        focusedBorderColor = GoldBright,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color(0xFF202B27),
                        unfocusedTextColor = Color(0xFF202B27)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                        .testTag("crop_guide_search_input")
                )
            }
        }

        // Scrollable Body with Filter Chips + Disease Cards + Disclaimer
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 12.dp, bottom = navBottomPadding + 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Horizontal Filter Chips by Crop
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(CropFilterCategory.entries) { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = RoundedCornerShape(50),
                            color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) GoldBright else CreamOutline
                            ),
                            shadowElevation = if (selected) 3.dp else 0.dp,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("crop_filter_${cat.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EnglishText(
                                    text = cat.labelEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Quick Farmer Protection Banner
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AjrakRed.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.38f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AjrakRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            EnglishText(
                                text = "Save Money Before Spraying!",
                                style = MaterialTheme.typography.labelLarge,
                                color = AjrakRedDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            SindhiText(
                                text = "وائرس يا مٽي جي بيمارين تي مهانگيون دوائون ضايع نه ڪريو — پهرين بيماري سڃاڻو.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Disease Cards
            if (filteredDiseases.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, CreamOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Eco,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            EnglishText(
                                text = "No matching crop disease found.",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            SindhiText(
                                text = "ڪو به ملندڙ فصل يا بيماري نه ملي.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredDiseases, key = { it.id }) { disease ->
                    CropDiseaseListCard(
                        disease = disease,
                        onClick = { activeDiseaseId = disease.id },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Official Disclaimer Footer
            item {
                CropDisclaimerCard(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            item {
                DeveloperSignatureFooter()
            }
        }
    }
}

@Composable
private fun CropDiseaseListCard(
    disease: CropDiseaseEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isIncurable = disease.status == DiseaseCureStatus.NO_DIRECT_CURE
    val badgeBg = if (isIncurable) AjrakRed else EmeraldPrimary
    val badgeFg = Color.White
    val borderColor = if (isIncurable) AjrakRed.copy(alpha = 0.42f) else GoldAccent.copy(alpha = 0.65f)
    val thumbResId = remember(disease.fieldPhotoResIds, context) {
        disease.fieldPhotoResIds.firstOrNull { id ->
            try {
                ContextCompat.getDrawable(context, id) != null
            } catch (_: Exception) {
                false
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("disease_card_${disease.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, borderColor),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Status Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isIncurable) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (isIncurable) GoldBright else Color(0xFFD6FFE8),
                        modifier = Modifier.size(14.dp)
                    )
                    EnglishText(
                        text = disease.statusLabelEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            SindhiText(
                text = disease.statusLabelSd,
                style = MaterialTheme.typography.labelMedium,
                color = if (isIncurable) AjrakRedDark else EmeraldPrimary,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (thumbResId != null) {
                    Image(
                        painter = painterResource(id = thumbResId),
                        contentDescription = disease.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isIncurable) AjrakRed.copy(alpha = 0.12f)
                                else EmeraldPrimary.copy(alpha = 0.12f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isIncurable) Icons.Rounded.BugReport else Icons.Rounded.Eco,
                            contentDescription = disease.cropEn,
                            tint = if (isIncurable) AjrakRed else EmeraldPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    EnglishText(
                        text = disease.cropEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldDeep,
                        fontWeight = FontWeight.ExtraBold
                    )
                    EnglishText(
                        text = disease.nameEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = "${disease.cropSd} — ${disease.nameSd}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Short Symptom Preview
            EnglishText(
                text = disease.shortSymptomEn,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            SindhiText(
                text = disease.shortSymptomSd,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EnglishText(
                    text = "View Field Guide",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open details",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CropDiseaseDetailPage(
    disease: CropDiseaseEntry,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var langFilter by remember { mutableStateOf(GuideLanguageFilter.ALL) }
    val showEn = langFilter == GuideLanguageFilter.ALL || langFilter == GuideLanguageFilter.ENGLISH
    val showSd = langFilter == GuideLanguageFilter.ALL || langFilter == GuideLanguageFilter.SINDHI
    val isIncurable = disease.status == DiseaseCureStatus.NO_DIRECT_CURE

    val validPhotos = remember(disease.fieldPhotoResIds, context) {
        disease.fieldPhotoResIds.filter { id ->
            try {
                ContextCompat.getDrawable(context, id) != null
            } catch (_: Exception) {
                false
            }
        }
    }

    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("crop_disease_detail_page")
    ) {
        // Curved Deep Emerald Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
            color = EmeraldPrimary,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
                    .padding(top = statusTopPadding + 6.dp, start = 8.dp, end = 14.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("disease_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Disease Guide",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    EnglishText(
                        text = disease.cropEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    EnglishText(
                        text = disease.nameEn,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = navBottomPadding + 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language Toggle: All / سنڌي / English
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GuideLanguageFilter.entries.forEach { option ->
                    val selected = langFilter == option
                    Surface(
                        onClick = { langFilter = option },
                        shape = RoundedCornerShape(50),
                        color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) GoldBright else CreamOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("disease_lang_${option.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (option == GuideLanguageFilter.SINDHI) {
                                SindhiText(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                EnglishText(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Disease Title & Status Banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isIncurable) AjrakRed else EmeraldPrimary,
                border = BorderStroke(1.5.dp, GoldBright.copy(alpha = 0.85f)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (showEn) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isIncurable) Icons.Rounded.Warning else Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                            EnglishText(
                                text = disease.statusLabelEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    if (showSd) {
                        SindhiText(
                            text = disease.nameSd,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        SindhiText(
                            text = disease.statusLabelSd,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFFF0B8),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Real Field Photo Gallery (when available, e.g., Melon Mosaic Virus)
            if (validPhotos.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(validPhotos) { resId ->
                                Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = disease.nameEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(260.dp)
                                        .height(185.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }
                        }
                        if (showEn && !disease.fieldPhotoCaptionEn.isNullOrBlank()) {
                            EnglishText(
                                text = disease.fieldPhotoCaptionEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (showSd && !disease.fieldPhotoCaptionSd.isNullOrBlank()) {
                            SindhiText(
                                text = disease.fieldPhotoCaptionSd,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Warning Box for Incurable Viral / Soil Diseases
            if (isIncurable && (!disease.warningNoteEn.isNullOrBlank() || !disease.warningNoteSd.isNullOrBlank())) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AjrakRed.copy(alpha = 0.11f),
                    border = BorderStroke(1.5.dp, AjrakRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("disease_warning_box")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = "Warning",
                                tint = AjrakRed,
                                modifier = Modifier.size(22.dp)
                            )
                            EnglishText(
                                text = "⚠️ Important Warning — Save Your Money",
                                style = MaterialTheme.typography.titleSmall,
                                color = AjrakRedDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (showEn && !disease.warningNoteEn.isNullOrBlank()) {
                            EnglishText(
                                text = disease.warningNoteEn,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (showSd && !disease.warningNoteSd.isNullOrBlank()) {
                            SindhiText(
                                text = disease.warningNoteSd,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Key Symptoms Section
            DiseaseSectionCard(
                titleEn = "Key Symptoms (Field Identification)",
                titleSd = "اهم علامتون (ٻني ۾ سڃاڻپ)",
                accent = EmeraldPrimary,
                showEn = showEn,
                showSd = showSd,
                bulletsEn = disease.keySymptomsEn,
                bulletsSd = disease.keySymptomsSd
            )

            // Cause & How It Spreads
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.BugReport, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(20.dp))
                        if (showEn) {
                            EnglishText(
                                text = "Cause & How It Spreads",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldDeep,
                                fontWeight = FontWeight.ExtraBold
                            )
                        } else {
                            SindhiText(
                                text = "سبب ۽ پکيڙڻ جو طريقو",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (showEn) {
                        EnglishText(
                            text = disease.causeAndSpreadEn,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (showSd) {
                        if (showEn) {
                            SindhiText(
                                text = "سبب ۽ پکيڙڻ جو طريقو",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        SindhiText(
                            text = disease.causeAndSpreadSd,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // What To Actually Do (Low-Cost Steps)
            DiseaseSectionCard(
                titleEn = "What To Actually Do (Low-Cost Steps)",
                titleSd = "حقيقت ۾ ڇا ڪجي (گهٽ خرچ وارا قدم)",
                accent = Color(0xFF0E6375),
                showEn = showEn,
                showSd = showSd,
                bulletsEn = disease.actionStepsEn,
                bulletsSd = disease.actionStepsSd
            )

            // Prev / Next Disease Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = hasPrevious,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("disease_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    EnglishText("Previous", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onNext,
                    enabled = hasNext,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("disease_next_button")
                ) {
                    EnglishText("Next Disease", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                }
            }

            CropDisclaimerCard()

            DeveloperSignatureFooter()
        }
    }
}

@Composable
private fun DiseaseSectionCard(
    titleEn: String,
    titleSd: String,
    accent: Color,
    showEn: Boolean,
    showSd: Boolean,
    bulletsEn: List<String>,
    bulletsSd: List<String>
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showEn) {
                EnglishText(
                    text = titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold
                )
                bulletsEn.forEachIndexed { idx, line ->
                    EnglishText(
                        text = "${idx + 1}. $line",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (showSd) {
                SindhiText(
                    text = titleSd,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = if (showEn) 6.dp else 0.dp)
                )
                bulletsSd.forEachIndexed { idx, line ->
                    SindhiText(
                        text = "${idx + 1}. $line",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun CropDisclaimerCard(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, CreamOutline),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "Disclaimer",
                tint = EmeraldPrimary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EnglishText(
                    text = "Disclaimer: Always confirm severe outbreaks or chemical spray dosages with your local Sindh Agriculture Extension officer before purchasing or applying pesticides.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SindhiText(
                    text = "وضاحت: سخت بيماري جي حملي يا ڪيميائي دوائن جي مقدار لاءِ هميشه پنهنجي علائقائي سنڌ زراعت ايڪسٽينشن آفيسر سان مشورو ڪريو.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 21.sp),
                    color = EmeraldDark,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
