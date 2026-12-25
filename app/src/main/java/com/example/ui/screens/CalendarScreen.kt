package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CalendarEventItem
import com.example.data.SindhiDateHelper
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.components.LtrText
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import java.util.Calendar

@Composable
fun CalendarScreen(
    language: AppLanguage,
    hijriOverride: String?,
    events: List<CalendarEventItem>,
    onBack: () -> Unit
) {
    val today = remember { Calendar.getInstance() }
    var displayYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedCell by remember { mutableStateOf<SindhiDateHelper.CalendarDayCell?>(null) }

    val (leadingEmpty, dayCells) = remember(displayYear, displayMonth) {
        SindhiDateHelper.buildMonthGrid(displayYear, displayMonth)
    }

    val todayTriple = remember(language, hijriOverride) {
        SindhiDateHelper.fallbackTripleDate(language, hijriOverride)
    }
    val todayHijri = remember { SindhiDateHelper.computeHijriDate(today, language) }
    val (todaySindhiDef, todaySindhiDay) = remember { SindhiDateHelper.currentSindhiMonthPair(today) }

    val activeCell = selectedCell ?: dayCells.firstOrNull { it.isToday } ?: dayCells.firstOrNull()

    val moveMonth: (Int) -> Unit = { delta ->
        val c = Calendar.getInstance().apply {
            clear()
            set(displayYear, displayMonth, 1)
            add(Calendar.MONTH, delta)
        }
        displayYear = c.get(Calendar.YEAR)
        displayMonth = c.get(Calendar.MONTH)
        selectedCell = null
    }

    val eventDaysInMonth = remember(events, displayMonth) {
        events.filter { it.month == displayMonth + 1 && it.day > 0 }.map { it.day }.toSet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("calendar_screen")
    ) {
        EmeraldHeaderBar(
            title = if (language == AppLanguage.SINDHI) "3-ان-1 ڪئلينڊر" else "3-in-1 Calendar",
            onBackClick = onBack,
            trailingContent = {
                IconButton(
                    onClick = {
                        displayYear = today.get(Calendar.YEAR)
                        displayMonth = today.get(Calendar.MONTH)
                        selectedCell = null
                    },
                    modifier = Modifier.testTag("calendar_today_button")
                ) {
                    Icon(
                        Icons.Filled.Today,
                        contentDescription = if (language == AppLanguage.SINDHI) "اڄ" else "Jump to Today",
                        tint = GoldBright
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Today's Triple Summary Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.8f)),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calendar_summary_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)))
                    ) {
                        AjrakAccentStrip(height = 4.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = GoldBright)
                                Text(
                                    text = if (language == AppLanguage.SINDHI) {
                                        "اڄ جي تاريخ — انگريزي • اسلامي • سنڌي"
                                    } else {
                                        "Today • English • Islamic • Sindhi"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TripleDateTile(
                                    label = if (language == AppLanguage.SINDHI) "انگريزي" else "Gregorian",
                                    value = todayTriple.gregorian,
                                    accent = Color.White,
                                    forceLtr = true,
                                    modifier = Modifier.weight(1f)
                                )
                                TripleDateTile(
                                    label = if (language == AppLanguage.SINDHI) "اسلامي" else "Hijri",
                                    value = if (language == AppLanguage.SINDHI) {
                                        "${todayHijri.day} ${todayHijri.monthNameSd} ${todayHijri.year}"
                                    } else {
                                        todayTriple.hijri
                                    },
                                    accent = GoldBright,
                                    forceLtr = language != AppLanguage.SINDHI,
                                    modifier = Modifier.weight(1f)
                                )
                                TripleDateTile(
                                    label = if (language == AppLanguage.SINDHI) "سنڌي" else "Sindhi",
                                    value = "$todaySindhiDay ${todaySindhiDef.nameSd}",
                                    accent = Color(0xFFA7F3D0),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Traditional 12 Sindhi Months strip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SindhiDateHelper.allSindhiMonthsSd.forEach { mName ->
                                    val isCurrent = mName == todaySindhiDef.nameSd ||
                                        (mName == "جيٺ" && todaySindhiDef.nameSd == "ڄيٺ") ||
                                        (mName == "سانوڻ" && todaySindhiDef.nameSd == "ساوڻ") ||
                                        (mName == "پوه" && todaySindhiDef.nameSd == "پوهه")
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = if (isCurrent) GoldAccent else Color.White.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = mName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isCurrent) EmeraldDark else Color.White,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Month Grid Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val firstCell = dayCells.firstOrNull()
                        val lastCell = dayCells.lastOrNull()
                        val hijriSpan = if (firstCell != null && lastCell != null) {
                            if (firstCell.hijriMonthNameEn == lastCell.hijriMonthNameEn) {
                                if (language == AppLanguage.SINDHI) "${firstCell.hijriMonthNameSd} ${firstCell.hijriYear}"
                                else "${firstCell.hijriMonthNameEn} ${firstCell.hijriYear}"
                            } else {
                                if (language == AppLanguage.SINDHI) "${firstCell.hijriMonthNameSd} / ${lastCell.hijriMonthNameSd}"
                                else "${firstCell.hijriMonthNameEn} / ${lastCell.hijriMonthNameEn}"
                            }
                        } else ""
                        val sindhiSpan = if (firstCell != null && lastCell != null) {
                            if (firstCell.sindhiMonthSd == lastCell.sindhiMonthSd) firstCell.sindhiMonthSd
                            else "${firstCell.sindhiMonthSd} / ${lastCell.sindhiMonthSd}"
                        } else ""

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { moveMonth(-1) },
                                modifier = Modifier.testTag("calendar_prev_month")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous month",
                                    tint = EmeraldPrimary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                LtrText(
                                    text = SindhiDateHelper.gregorianMonthLabel(displayYear, displayMonth),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = "$hijriSpan  •  $sindhiSpan",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = GoldDeep,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { moveMonth(1) },
                                modifier = Modifier.testTag("calendar_next_month")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next month",
                                    tint = EmeraldPrimary
                                )
                            }
                        }

                        // Day of week header
                        val weekdays = if (language == AppLanguage.SINDHI) {
                            listOf("آچر", "سومر", "اڱارو", "اربع", "خميس", "جمعو", "ڇنڇر")
                        } else {
                            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdays.forEachIndexed { idx, w ->
                                Text(
                                    text = w,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx == 5) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp
                                    ),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Grid rows
                        val totalSlots = leadingEmpty + dayCells.size
                        val rowCount = (totalSlots + 6) / 7
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (r in 0 until rowCount) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (c in 0 until 7) {
                                        val idx = r * 7 + c - leadingEmpty
                                        if (idx in dayCells.indices) {
                                            val cell = dayCells[idx]
                                            val isSelected = activeCell?.gregorianDay == cell.gregorianDay &&
                                                activeCell.gregorianMonth == cell.gregorianMonth
                                            val hasEvent = cell.gregorianDay in eventDaysInMonth
                                            CalendarDayCellBox(
                                                cell = cell,
                                                isSelected = isSelected,
                                                hasEvent = hasEvent,
                                                onClick = { selectedCell = cell },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        // Legend
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(color = GoldAccent, label = if (language == AppLanguage.SINDHI) "اڄ" else "Today")
                            LegendDot(color = GoldDeep, label = if (language == AppLanguage.SINDHI) "اسلامي تاريخ" else "Hijri (H)")
                            LegendDot(color = EmeraldBright, label = if (language == AppLanguage.SINDHI) "سنڌي ديسي" else "Sindhi (S)")
                        }
                    }
                }
            }

            // Selected Day Detail Card
            if (activeCell != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldPrimary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (activeCell.isToday) GoldAccent else EmeraldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${activeCell.gregorianDay}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = if (activeCell.isToday) EmeraldDark else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                LtrText(
                                    text = "${activeCell.gregorianDay} ${SindhiDateHelper.gregorianMonthLabel(activeCell.gregorianYear, activeCell.gregorianMonth)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                LtrText(
                                    text = "${activeCell.hijriDay} ${if (language == AppLanguage.SINDHI) activeCell.hijriMonthNameSd else activeCell.hijriMonthNameEn} ${activeCell.hijriYear} AH",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = GoldDeep,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "${activeCell.sindhiDay} ${activeCell.sindhiMonthSd} (${activeCell.sindhiMonthEn})",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Important Dates & Events Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Event, contentDescription = null, tint = GoldDeep)
                    Text(
                        text = if (language == AppLanguage.SINDHI) "اهم تاريخون ۽ واقعا" else "Important Dates & Events",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            items(events, key = { it.id }) { ev ->
                val accent = when (ev.type.uppercase()) {
                    "ISLAMIC" -> GoldDeep
                    "SINDHI" -> EmeraldPrimary
                    "NATIONAL" -> EmeraldBright
                    else -> MaterialTheme.colorScheme.secondary
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.9.dp, accent.copy(alpha = 0.35f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (ev.type.uppercase() == "ISLAMIC") {
                                    Icon(Icons.Filled.Mosque, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = ev.dateLabel.ifBlank { ev.type },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 2,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = ev.title(language),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = ev.note(language),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun TripleDateTile(
    label: String,
    value: String,
    accent: Color,
    forceLtr: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.25f),
        border = BorderStroke(0.6.dp, GoldAccent.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            if (forceLtr) {
                LtrText(
                    text = value,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CalendarDayCellBox(
    cell: SindhiDateHelper.CalendarDayCell,
    isSelected: Boolean,
    hasEvent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        cell.isToday -> GoldAccent
        isSelected -> EmeraldPrimary.copy(alpha = 0.16f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
    }
    val border = when {
        cell.isToday -> BorderStroke(1.2.dp, GoldDeep)
        isSelected -> BorderStroke(1.2.dp, EmeraldPrimary)
        else -> null
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = border,
        modifier = modifier
            .aspectRatio(0.86f)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${cell.gregorianDay}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (cell.isToday || isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (cell.isToday) EmeraldDark else MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp
                    )
                )
                if (hasEvent) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (cell.isToday) EmeraldDark else GoldDeep)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${cell.hijriDay}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        color = if (cell.isToday) EmeraldDark else GoldDeep,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = "${cell.sindhiDay}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        color = if (cell.isToday) EmeraldDark else EmeraldBright,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )
    }
}
