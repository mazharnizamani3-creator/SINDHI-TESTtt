package com.example.kisan.ui.phase2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kisan.data.KisanDistrict
import com.example.kisan.data.MandiDateHelper
import com.example.kisan.data.MandiRateRecord
import com.example.kisan.ui.components.KisanListenButton
import com.example.kisan.ui.components.KisanRtlText
import com.example.kisan.ui.components.KisanSourceBadge
import com.example.kisan.ui.components.rememberKisanSpeaker
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun KisanMandiRatesTab(
    selectedDistrict: KisanDistrict,
    allMandiRates: List<MandiRateRecord>,
    isSindhi: Boolean
) {
    val speak = rememberKisanSpeaker()
    val activeDateKey = remember { MandiDateHelper.currentActiveDateKey() }
    val todayRates = remember(allMandiRates, activeDateKey) {
        allMandiRates.filter { it.dateKey == activeDateKey }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var filterByDistrictOnly by remember { mutableStateOf(false) }

    val categories = listOf("All", "Crop", "Vegetable", "Fruit")
    val filteredToday = remember(todayRates, searchQuery, selectedCategory, filterByDistrictOnly, selectedDistrict) {
        todayRates.filter { r ->
            val matchesCat = selectedCategory == "All" || r.category.equals(selectedCategory, ignoreCase = true)
            val matchesDistrict = !filterByDistrictOnly || r.district.equals(selectedDistrict.nameEn, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesSearch = q.isBlank() ||
                r.cropNameEn.contains(q, ignoreCase = true) ||
                r.cropNameSd.contains(q, ignoreCase = true) ||
                r.district.contains(q, ignoreCase = true) ||
                r.marketName.contains(q, ignoreCase = true)
            matchesCat && matchesDistrict && matchesSearch
        }.sortedWith(compareBy<MandiRateRecord> { !it.district.equals(selectedDistrict.nameEn, ignoreCase = true) }.thenBy { it.cropNameEn })
    }

    val cropOptionsForAnalysis = remember(allMandiRates) {
        allMandiRates.map { it.cropNameEn }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedCompareCrop by remember(cropOptionsForAnalysis) {
        mutableStateOf(cropOptionsForAnalysis.firstOrNull().orEmpty())
    }

    val comparisonRows = remember(todayRates, selectedCompareCrop) {
        if (selectedCompareCrop.isBlank()) emptyList()
        else todayRates.filter { it.cropNameEn.equals(selectedCompareCrop, ignoreCase = true) }.sortedByDescending { it.modalPricePkr }
    }

    val historicalPoints = remember(allMandiRates, selectedCompareCrop, selectedDistrict) {
        if (selectedCompareCrop.isBlank()) emptyList()
        else allMandiRates
            .filter {
                it.cropNameEn.equals(selectedCompareCrop, ignoreCase = true) &&
                    (it.district.equals(selectedDistrict.nameEn, ignoreCase = true) || true)
            }
            .groupBy { it.dateKey }
            .mapNotNull { (day, list) ->
                val avg = list.map { it.modalPricePkr }.filter { it > 0 }.average()
                if (avg.isNaN()) null else day to avg.toInt()
            }
            .sortedBy { it.first }
            .takeLast(7)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = GoldAccent)
                        KisanRtlText(
                            text = if (isSindhi) "روزانا منڊي اگهه (صبح 7:00 وڳي)" else "Daily Mandi Rates (7:00 AM PKT Reset)",
                            isRtl = isSindhi,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Active Market Day: $activeDateKey • Only rates published for today appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    if (filteredToday.isNotEmpty()) {
                        val speakSummary = filteredToday.take(5).joinToString(". ") { r ->
                            if (isSindhi && r.cropNameSd.isNotBlank()) {
                                "${r.district} منڊي ۾ ${r.cropNameSd} جو اگهه ${r.modalPricePkr} رپيا في ${r.unitLabel}"
                            } else {
                                "${r.district}: ${r.cropNameEn} modal price ${r.modalPricePkr} rupees per ${r.unitLabel}"
                            }
                        }
                        KisanListenButton(
                            label = if (isSindhi) "اگهه ٻڌو" else "Listen to Rates",
                            onClick = { speak(speakSummary, isSindhi) }
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(if (isSindhi) "فصل يا ضلعو ڳوليو..." else "Search crop, vegetable, or district...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("mandi_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterByDistrictOnly,
                    onClick = { filterByDistrictOnly = !filterByDistrictOnly },
                    label = { Text(if (filterByDistrictOnly) selectedDistrict.nameEn else "All Sindh") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.height(48.dp)
                )
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLightContainer),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        if (filteredToday.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, CreamOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        KisanSourceBadge(isOfficialVerified = false, label = "Zero Fabricated Rates")
                        KisanRtlText(
                            text = if (isSindhi) {
                                "اڄ ($activeDateKey) لاءِ اڃا ڪي به تصديق ٿيل منڊي اگهه اپڊيٽ ناهن ٿيا. صبح 7:00 وڳي کان پوءِ ايڊمن پينل ذريعي نوان اگهه جاري ڪيا ويندا."
                            } else {
                                "No verified Mandi rates have been published for $activeDateKey yet. Fresh rates automatically clear at 7:00 AM PKT until published from the Admin Panel."
                            },
                            isRtl = isSindhi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldDark
                        )
                    }
                }
            }
        } else {
            items(filteredToday, key = { it.id }) { rate ->
                MandiRateCard(
                    rate = rate,
                    isSindhi = isSindhi,
                    onListen = {
                        val txt = if (isSindhi && rate.cropNameSd.isNotBlank()) {
                            "${rate.district} منڊي ۾ ${rate.cropNameSd} گهٽ ۾ گهٽ ${rate.minPricePkr}، وڌ ۾ وڌ ${rate.maxPricePkr}، عام اگهه ${rate.modalPricePkr} رپيا في ${rate.unitLabel}."
                        } else {
                            "${rate.cropNameEn} in ${rate.district}. Minimum ${rate.minPricePkr}, maximum ${rate.maxPricePkr}, modal rate ${rate.modalPricePkr} PKR per ${rate.unitLabel}."
                        }
                        speak(txt, isSindhi)
                    }
                )
            }
        }

        if (cropOptionsForAnalysis.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, CreamOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = EmeraldPrimary)
                            Text(
                                text = if (isSindhi) "مارڪيٽ ڀيٽ ۽ اگهه جو رڪارڊ" else "Market Comparison & Price Trend",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDark
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            cropOptionsForAnalysis.forEach { crop ->
                                FilterChip(
                                    selected = selectedCompareCrop == crop,
                                    onClick = { selectedCompareCrop = crop },
                                    label = { Text(crop) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                        if (comparisonRows.size >= 2) {
                            Text("Today across Sindh districts:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            comparisonRows.forEach { r ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${r.district} (${r.unitLabel})", style = MaterialTheme.typography.bodySmall)
                                    Text("PKR ${r.modalPricePkr}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                }
                            }
                        } else {
                            Text(
                                "Multi-district comparison appears once 2+ districts have today's verified rate for $selectedCompareCrop.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = CreamOutline)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = AjrakRed, modifier = Modifier.size(18.dp))
                            Text("Historical Trend (stored days)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        if (historicalPoints.size >= 2) {
                            MandiTrendChart(points = historicalPoints)
                        } else {
                            Text(
                                "Price trend chart unlocks automatically once at least 2 daily entries are saved for $selectedCompareCrop.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MandiRateCard(
    rate: MandiRateRecord,
    isSindhi: Boolean,
    onListen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, if (rate.isOfficialVerified) EmeraldPrimary.copy(alpha = 0.45f) else CreamOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    KisanRtlText(
                        text = if (isSindhi && rate.cropNameSd.isNotBlank()) "${rate.cropNameSd} (${rate.cropNameEn})" else rate.cropNameEn,
                        isRtl = isSindhi && rate.cropNameSd.isNotBlank(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldDark
                    )
                    Text(
                        text = "${rate.district} • ${rate.marketName.ifBlank { "${rate.district} Mandi" }} • ${rate.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                KisanSourceBadge(
                    isOfficialVerified = rate.isOfficialVerified,
                    label = if (rate.isOfficialVerified) "Verified Official" else "Admin Entry"
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PricePill("Min", "PKR ${rate.minPricePkr}", CreamBackground, EmeraldDark)
                PricePill("Modal", "PKR ${rate.modalPricePkr}", EmeraldLightContainer, EmeraldDark)
                PricePill("Max", "PKR ${rate.maxPricePkr}", CreamBackground, EmeraldDark)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Unit: ${rate.unitLabel}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Source: ${rate.sourceLabel.ifBlank { "Admin Market Committee" }} • ${MandiDateHelper.formatUpdatedLabel(rate.updatedAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                KisanListenButton(label = if (isSindhi) "ٻڌو" else "Listen", onClick = onListen)
            }
        }
    }
}

@Composable
private fun PricePill(label: String, value: String, bg: Color, textColor: Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = bg, border = BorderStroke(1.dp, CreamOutline)) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.75f))
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}

@Composable
private fun MandiTrendChart(points: List<Pair<String, Int>>) {
    val maxVal = (points.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp).padding(vertical = 4.dp)) {
            val barCount = points.size
            val slot = size.width / barCount
            val barW = slot * 0.55f
            points.forEachIndexed { idx, (_, price) ->
                val ratio = price.toFloat() / maxVal.toFloat()
                val h = (size.height - 12f) * ratio.coerceIn(0.08f, 1f)
                val x = idx * slot + (slot - barW) / 2f
                drawRoundRect(
                    color = if (idx == barCount - 1) EmeraldPrimary else GoldAccent,
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { (day, price) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$price", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text(day.takeLast(5), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
