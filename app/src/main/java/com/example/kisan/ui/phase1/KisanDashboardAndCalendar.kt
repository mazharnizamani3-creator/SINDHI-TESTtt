package com.example.kisan.ui.phase1

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.WeatherData
import com.example.kisan.data.KisanAnnouncement
import com.example.kisan.data.KisanCatalog
import com.example.kisan.data.KisanDistrict
import com.example.kisan.data.KisanSectionTab
import com.example.kisan.data.MandiDateHelper
import com.example.kisan.data.MandiRateRecord
import com.example.kisan.ui.KisanAsyncState
import com.example.kisan.ui.components.KisanListenButton
import com.example.kisan.ui.components.KisanRetryBanner
import com.example.kisan.ui.components.KisanRtlText
import com.example.kisan.ui.components.KisanSkeletonCard
import com.example.kisan.ui.components.KisanSourceBadge
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmerald

fun sprayAdviceFor(weather: WeatherData): Pair<Boolean, String> {
    val rainRisk = weather.next6HoursRainProbMax >= 40 || (weather.dailyForecast.firstOrNull()?.precipitationProbMax ?: 0) >= 45
    val windy = weather.windSpeedKmh >= 18.0
    val extremeHeat = weather.temperatureC >= 40.0
    return when {
        rainRisk -> false to "Rain expected — postpone pesticide/foliar spraying today."
        windy -> false to "Strong wind (${weather.windSpeedKmh.toInt()} km/h) — postpone spraying to avoid drift."
        extremeHeat -> false to "Extreme heat (${weather.temperatureC.toInt()}°C) — irrigate carefully and avoid midday spray."
        else -> true to "Good calm weather to spray in early morning or late evening."
    }
}

@Composable
fun KisanDashboardTab(
    district: KisanDistrict,
    isSindhi: Boolean,
    weatherState: KisanAsyncState<WeatherData>,
    todayRates: List<MandiRateRecord>,
    announcements: List<KisanAnnouncement>,
    topFarmerName: String?,
    topFarmerPoints: Int,
    onRetryWeather: () -> Unit,
    onOpenTab: (KisanSectionTab) -> Unit,
    onOpenLegacyDiseaseGuide: () -> Unit,
    onSpeak: (String, Boolean) -> Unit
) {
    val tip = remember { KisanCatalog.todayTip() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Daily Farming Tip w/ TTS Listen
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmeraldPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSindhi) "اڄوڪي زرعي صلاح" else "Daily Farming Tip • ${district.nameEn}",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        onClick = { onSpeak(tip.first, true) }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Listen", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                KisanRtlText(text = tip.first, isRtl = true, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                Text(text = tip.second, color = Color(0xFFD6EDE4), style = MaterialTheme.typography.bodySmall)
            }
        }

        // Live Weather & Spray Alert Summary
        when (weatherState) {
            is KisanAsyncState.Idle, is KisanAsyncState.Loading -> KisanSkeletonCard("Loading live weather for ${district.nameEn}...")
            is KisanAsyncState.Error -> KisanRetryBanner(weatherState.message, onRetryWeather)
            is KisanAsyncState.Success -> {
                val w = weatherState.data
                val (goodSpray, advice) = sprayAdviceFor(w)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, if (goodSpray) EmeraldPrimary.copy(alpha = 0.45f) else AjrakRed.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenTab(KisanSectionTab.WEATHER) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = if (goodSpray) EmeraldPrimary else AjrakRed)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${district.nameEn}: ${w.temperatureC.toInt()}°C", style = MaterialTheme.typography.titleMedium, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                            }
                            KisanSourceBadge(isOfficialVerified = !w.isOfflineFallback, label = if (w.isOfflineFallback) "Cached" else "Open-Meteo Live")
                        }
                        Text("Humidity ${w.humidityPercent}% • Wind ${w.windSpeedKmh.toInt()} km/h • 6h Rain ${w.next6HoursRainProbMax}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (goodSpray) EmeraldLightContainer else Color(0xFFFBEAE8),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = advice,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (goodSpray) EmeraldDark else AjrakRed,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick Agriculture Action Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KisanQuickCard(Modifier.weight(1f), Icons.Rounded.LocalHospital, "Crop Doctor", "AI Photo Check", AjrakRed) { onOpenTab(KisanSectionTab.CROP_DOCTOR) }
            KisanQuickCard(Modifier.weight(1f), Icons.Rounded.Storefront, "Mandi Rates", "${todayRates.size} today", EmeraldPrimary) { onOpenTab(KisanSectionTab.MANDI) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KisanQuickCard(Modifier.weight(1f), Icons.Rounded.CalendarMonth, "Crop Calendar", "9 Sindh Crops", Color(0xFF1E56A0)) { onOpenTab(KisanSectionTab.CALENDAR) }
            KisanQuickCard(Modifier.weight(1f), Icons.Rounded.Calculate, "Farm Calc", "Seed • Profit", Color(0xFF9A7712)) { onOpenTab(KisanSectionTab.CALCULATOR) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KisanQuickCard(Modifier.weight(1f), Icons.Rounded.WaterDrop, "Water Guide", "Drip • Saving", Color(0xFF0E7490)) { onOpenTab(KisanSectionTab.WATER) }
            KisanQuickCard(Modifier.weight(1f), Icons.Rounded.Agriculture, "Disease Guide", "Kisan Bachao", EmeraldDark, onOpenLegacyDiseaseGuide)
        }

        // Mandi Preview (strict 7 AM PKT honesty)
        Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth().clickable { onOpenTab(KisanSectionTab.MANDI) }) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Today's Mandi Rates (${MandiDateHelper.currentActiveDateKey()})", fontWeight = FontWeight.ExtraBold, color = EmeraldDark)
                if (todayRates.isEmpty()) {
                    Text(
                        "No verified daily rates published yet after 7:00 AM PKT. We never show fabricated live prices — check back once Admin publishes fresh market data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    todayRates.take(3).forEach { r ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${r.cropNameEn} (${r.district})", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                            Text("Rs ${r.modalPricePkr} / ${r.unitLabel}", fontWeight = FontWeight.Bold, color = EmeraldPrimary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Kisan of the Week Highlight
        if (!topFarmerName.isNullOrBlank()) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFFFF8E1), border = BorderStroke(1.dp, GoldAccent), modifier = Modifier.fillMaxWidth().clickable { onOpenTab(KisanSectionTab.PROFILE) }) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFF9A7712), modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kisan of the Week", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9A7712), fontWeight = FontWeight.Bold)
                        Text("$topFarmerName • $topFarmerPoints Quiz Pts", style = MaterialTheme.typography.titleSmall, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Featured Announcements from Firestore
        if (announcements.isNotEmpty()) {
            Text("Verified Farming Announcements", style = MaterialTheme.typography.titleSmall, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
            announcements.take(3).forEach { ann ->
                Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(ann.titleEn, fontWeight = FontWeight.Bold, color = EmeraldDark, modifier = Modifier.weight(1f))
                            KisanSourceBadge(ann.isOfficialVerified, ann.category)
                        }
                        if (ann.titleSd.isNotBlank()) KisanRtlText(ann.titleSd, isRtl = true, color = EmeraldPrimary, style = MaterialTheme.typography.bodySmall)
                        if (ann.bodyEn.isNotBlank()) Text(ann.bodyEn, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun KisanQuickCard(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 2.dp,
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = EmeraldDark, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
fun KisanCalendarTab(
    isSindhi: Boolean,
    personalCrops: List<String>,
    onSpeak: (String, Boolean) -> Unit
) {
    var seasonFilter by remember { mutableStateOf("All") }
    var selectedCropId by remember { mutableStateOf(KisanCatalog.cropCalendars.first().id) }
    val filtered = remember(seasonFilter) {
        if (seasonFilter == "All") KisanCatalog.cropCalendars
        else KisanCatalog.cropCalendars.filter { it.season.equals(seasonFilter, ignoreCase = true) }
    }
    val selectedCrop = filtered.firstOrNull { it.id == selectedCropId } ?: filtered.first()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Kharif", "Rabi", "Perennial").forEach { s ->
                FilterChip(selected = seasonFilter == s, onClick = { seasonFilter = s }, label = { Text(s) }, modifier = Modifier.height(48.dp))
            }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filtered.forEach { crop ->
                val isMine = personalCrops.any { it.equals(crop.nameEn, ignoreCase = true) }
                FilterChip(
                    selected = selectedCrop.id == crop.id,
                    onClick = { selectedCropId = crop.id },
                    label = { Text((if (isMine) "★ " else "") + if (isSindhi) crop.nameSd else crop.nameEn) },
                    modifier = Modifier.height(48.dp).testTag("kisan_cal_crop_${crop.id}")
                )
            }
        }

        Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${selectedCrop.nameEn} • ${selectedCrop.nameSd}", style = MaterialTheme.typography.titleLarge, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                        Text("Season: ${selectedCrop.season}  •  Water: ${selectedCrop.waterReqMm}", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    }
                    KisanListenButton(label = "Listen", onClick = {
                        onSpeak("${selectedCrop.nameSd}. ${selectedCrop.irrigationScheduleSd} ${selectedCrop.fertilizerGuideSd} ${selectedCrop.pestReminderSd}", true)
                    })
                }
                InfoBlock("Sowing Window", selectedCrop.sowingWindow)
                InfoBlock("Harvesting Window", selectedCrop.harvestingWindow)
                InfoBlock("Growth Stages", (if (isSindhi) selectedCrop.growthStagesSd else selectedCrop.growthStagesEn).joinToString("\n• ", prefix = "• "), isRtl = isSindhi)
                InfoBlock("Irrigation Schedule", if (isSindhi) selectedCrop.irrigationScheduleSd else selectedCrop.irrigationScheduleEn, isRtl = isSindhi)
                InfoBlock("Fertilizer Guidance", if (isSindhi) selectedCrop.fertilizerGuideSd else selectedCrop.fertilizerGuideEn, isRtl = isSindhi)
                InfoBlock("Pest Monitoring Reminder", if (isSindhi) selectedCrop.pestReminderSd else selectedCrop.pestReminderEn, isRtl = isSindhi)
            }
        }
    }
}

@Composable
private fun InfoBlock(title: String, body: String, isRtl: Boolean = false) {
    Surface(shape = RoundedCornerShape(12.dp), color = EmeraldLightContainer.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = EmeraldDark, fontWeight = FontWeight.Bold)
            KisanRtlText(body, isRtl = isRtl, style = MaterialTheme.typography.bodySmall)
        }
    }
}
