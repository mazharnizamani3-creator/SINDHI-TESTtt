package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AssetContentLoader
import com.example.data.OpportunityCatalog
import com.example.data.OpportunityDoc
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import android.content.Context

@Composable
fun JobsScholarshipsScreen(
    language: AppLanguage,
    opportunities: List<OpportunityDoc>,
    initialTab: Int = 0,
    isLiveSynced: Boolean = false,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val savedPrefs = remember(context) {
        context.getSharedPreferences("smart_sindh_saved_jobs", Context.MODE_PRIVATE)
    }
    var savedIds by remember {
        mutableStateOf(savedPrefs.getStringSet("ids", emptySet())?.toSet() ?: emptySet())
    }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDetail by remember { mutableStateOf<OpportunityDoc?>(null) }

    LaunchedEffect(selectedTab) {
        selectedCategory = "All"
    }

    val activeItems = remember(opportunities) {
        opportunities.filter { it.active }
    }

    val jobsList = remember(activeItems) { activeItems.filter { it.type.equals("JOB", ignoreCase = true) } }
    val scholarshipsList = remember(activeItems) { activeItems.filter { it.type.equals("SCHOLARSHIP", ignoreCase = true) } }
    val internshipsList = remember(activeItems) { activeItems.filter { it.type.equals("INTERNSHIP", ignoreCase = true) } }

    val categories = when (selectedTab) {
        0 -> OpportunityCatalog.jobCategories
        1 -> OpportunityCatalog.scholarshipCategories
        else -> OpportunityCatalog.internshipCategories
    }

    val currentTabList = when (selectedTab) {
        0 -> jobsList
        1 -> scholarshipsList
        else -> internshipsList
    }

    val filteredList = remember(currentTabList, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        currentTabList.filter { item ->
            val catMatch = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
            val queryMatch = q.isEmpty() ||
                item.titleEn.lowercase().contains(q) ||
                item.titleSd.contains(q) ||
                item.organizationEn.lowercase().contains(q) ||
                item.organizationSd.contains(q) ||
                item.category.lowercase().contains(q) ||
                item.locationEn.lowercase().contains(q) ||
                item.locationSd.contains(q)
            catMatch && queryMatch
        }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("jobs_scholarships_screen")
    ) {
        // Curved Emerald Header with overlapping elevated rounded Search Bar
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                color = EmeraldPrimary,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)
                            )
                        )
                        .padding(top = topInset + 8.dp, bottom = 34.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("jobs_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            EnglishText(
                                text = "Jobs, Scholarships & Internships",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            SindhiText(
                                text = "نوڪريون، اسڪالرشپس ۽ انٽرنشپس",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                EnglishText(
                                    text = if (isLiveSynced) "LIVE" else "VERIFIED",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = GoldBright,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        AjrakBorderStrip(
                            height = 5.dp,
                            primaryColor = Color(0xFFB91C1C),
                            accentColor = GoldBright,
                            backgroundColor = EmeraldDark
                        )
                    }
                }
            }

            // Overlapping Rounded Search Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .offset(y = 24.dp)
                    .padding(horizontal = 18.dp)
                    .testTag("jobs_search_bar"),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        EnglishText(
                            text = "Search SPSC, PST, JEST, HEC, Police, IT...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(26.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(34.dp))

        // 3 Clean Pill Tabs: Latest Jobs | Scholarships | Internships
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OpportunityTabPill(
                modifier = Modifier
                    .weight(1f)
                    .testTag("jobs_tab_latest_jobs"),
                labelEn = "Latest Jobs",
                labelSd = "نوڪريون",
                count = jobsList.size,
                icon = Icons.Rounded.Work,
                selected = selectedTab == 0,
                activeTint = EmeraldPrimary,
                onClick = { selectedTab = 0 }
            )
            OpportunityTabPill(
                modifier = Modifier
                    .weight(1f)
                    .testTag("jobs_tab_scholarships"),
                labelEn = "Scholarships",
                labelSd = "اسڪالرشپس",
                count = scholarshipsList.size,
                icon = Icons.Rounded.School,
                selected = selectedTab == 1,
                activeTint = Color(0xFFB45309),
                onClick = { selectedTab = 1 }
            )
            OpportunityTabPill(
                modifier = Modifier
                    .weight(1f)
                    .testTag("jobs_tab_internships"),
                labelEn = "Internships",
                labelSd = "انٽرنشپس",
                count = internshipsList.size,
                icon = Icons.Rounded.LaptopMac,
                selected = selectedTab == 2,
                activeTint = Color(0xFF1D4ED8),
                onClick = { selectedTab = 2 }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Sub-Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = cat },
                    label = {
                        EnglishText(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    shape = RoundedCornerShape(100),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = EmeraldPrimary.copy(alpha = 0.28f),
                        selectedBorderColor = GoldAccent
                    ),
                    modifier = Modifier.testTag("jobs_filter_${cat.lowercase().replace(" ", "_")}")
                )
            }
        }

        // Main Bento List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomInset + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredList.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = EmeraldPrimary.copy(alpha = 0.6f),
                                modifier = Modifier.size(38.dp)
                            )
                            EnglishText(
                                text = "No active job alerts right now. Check back soon!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            SindhiText(
                                text = "في الحال ڪا به نئين نوڪري موجود ناهي.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredList, key = { it.id.ifBlank { "${it.type}_${it.titleEn}" } }) { item ->
                    val itemKey = item.id.ifBlank { "${item.type}_${item.titleEn}" }
                    val isSaved = savedIds.contains(itemKey)
                    OpportunityBentoCard(
                        item = item,
                        isSaved = isSaved,
                        onToggleSave = {
                            val updated = if (isSaved) savedIds - itemKey else savedIds + itemKey
                            savedIds = updated
                            savedPrefs.edit().putStringSet("ids", updated).apply()
                        },
                        onOpenDetails = { selectedDetail = item }
                    )
                }
            }
        }
    }

    selectedDetail?.let { detail ->
        OpportunityDetailDialog(
            item = detail,
            language = language,
            onDismiss = { selectedDetail = null },
            onApply = { url ->
                if (AssetContentLoader.isSafeHttpsUrl(url)) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (_: Exception) {
                        Toast.makeText(context, "Could not open browser.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(
                        context,
                        "No valid HTTPS application link attached yet.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
}

@Composable
private fun OpportunityTabPill(
    modifier: Modifier = Modifier,
    labelEn: String,
    labelSd: String,
    count: Int,
    icon: ImageVector,
    selected: Boolean,
    activeTint: Color,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) activeTint else MaterialTheme.colorScheme.surface,
        animationSpec = tween(220),
        label = "opp_tab_bg"
    )
    val contentTint by animateColorAsState(
        targetValue = if (selected) Color.White else activeTint,
        animationSpec = tween(220),
        label = "opp_tab_tint"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(
            width = if (selected) 1.3.dp else 1.dp,
            color = if (selected) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        shadowElevation = if (selected) 5.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = labelEn,
                    tint = if (selected) GoldBright else activeTint,
                    modifier = Modifier.size(16.dp)
                )
                Surface(
                    shape = RoundedCornerShape(100),
                    color = if (selected) Color.White.copy(alpha = 0.2f) else activeTint.copy(alpha = 0.12f)
                ) {
                    EnglishText(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (selected) Color.White else activeTint,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            EnglishText(
                text = labelEn,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = contentTint,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            SindhiText(
                text = labelSd,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = if (selected) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun OpportunityBentoCard(
    item: OpportunityDoc,
    isSaved: Boolean = false,
    onToggleSave: () -> Unit = {},
    onOpenDetails: () -> Unit
) {
    val accent = when (item.type.uppercase()) {
        "SCHOLARSHIP" -> Color(0xFFB45309)
        "INTERNSHIP" -> Color(0xFF1D4ED8)
        else -> EmeraldPrimary
    }
    val typeBadgeIcon = when (item.type.uppercase()) {
        "SCHOLARSHIP" -> Icons.Rounded.School
        "INTERNSHIP" -> Icons.Rounded.LaptopMac
        else -> Icons.Rounded.Work
    }
    val isClosingSoon = item.featured || item.lastDate.contains("Soon", ignoreCase = true)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenDetails)
            .testTag("opportunity_card_${item.id.ifBlank { item.titleEn.hashCode() }}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (item.featured) 1.3.dp else 1.dp,
            color = if (item.featured) GoldAccent.copy(alpha = 0.7f) else CreamOutline
        ),
        shadowElevation = if (item.featured) 4.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = typeBadgeIcon,
                        contentDescription = item.type,
                        tint = accent,
                        modifier = Modifier.size(25.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Status pill: Closing Soon (Ajrak Red) or Verified (Emerald)
                    Surface(
                        shape = RoundedCornerShape(100),
                        color = if (isClosingSoon) AjrakRed else EmeraldPrimary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isClosingSoon) Icons.Rounded.CalendarMonth else Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                            EnglishText(
                                text = if (isClosingSoon) "Closing Soon" else "Verified",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (item.titleEn.isNotBlank()) {
                        EnglishText(
                            text = item.titleEn,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (item.titleSd.isNotBlank()) {
                        SindhiText(
                            text = item.titleSd,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = "Department",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        EnglishText(
                            text = item.organizationEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Location",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        EnglishText(
                            text = item.locationEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Last Date",
                            tint = AjrakRed,
                            modifier = Modifier.size(13.dp)
                        )
                        EnglishText(
                            text = "Last Date: ${item.lastDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AjrakRed,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Bottom Action Row: Save Toggle + View Details ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .weight(0.75f)
                        .height(48.dp)
                        .testTag("opportunity_save_${item.id.ifBlank { item.titleEn.hashCode() }}"),
                    shape = RoundedCornerShape(100),
                    color = if (isSaved) GoldAccent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(
                        1.dp,
                        if (isSaved) GoldAccent else CreamOutline
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) "Saved" else "Save",
                            tint = if (isSaved) GoldDeep else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        EnglishText(
                            text = if (isSaved) "Saved" else "Save",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSaved) GoldDeep else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = onOpenDetails,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .testTag("opportunity_apply_${item.id.ifBlank { item.titleEn.hashCode() }}"),
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    EnglishText(
                        text = "View Details",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OpportunityDetailDialog(
    item: OpportunityDoc,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(100),
                    color = GoldAccent.copy(alpha = 0.22f)
                ) {
                    EnglishText(
                        text = "${item.type} • ${item.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldDeep,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                if (item.titleSd.isNotBlank()) {
                    SindhiText(
                        text = item.titleSd,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                EnglishText(
                    text = item.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldPrimary.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Badge, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            EnglishText(item.organizationEn, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(16.dp))
                            EnglishText(item.locationEn, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                            EnglishText("Last Date: ${item.lastDate}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (item.detailsSd.isNotBlank()) {
                    SindhiText(
                        text = item.detailsSd,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (item.detailsSd.isNotBlank() && item.detailsEn.isNotBlank()) {
                    HorizontalDivider()
                }
                if (item.detailsEn.isNotBlank()) {
                    EnglishText(
                        text = item.detailsEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (AssetContentLoader.isSafeHttpsUrl(item.applyUrl)) {
                Button(
                    onClick = { onApply(item.applyUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    EnglishText(
                        text = "Apply Now",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                EnglishText(
                    text = if (language == AppLanguage.SINDHI) "Close" else "Close",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}
