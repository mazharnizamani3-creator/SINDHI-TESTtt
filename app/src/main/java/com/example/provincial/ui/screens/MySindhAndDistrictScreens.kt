package com.example.provincial.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.OpportunityDoc
import com.example.data.WeatherData
import com.example.kisan.ui.phase1.sprayAdviceFor
import com.example.provincial.data.AlertTopics
import com.example.provincial.data.DistrictResource
import com.example.provincial.data.MySindhProfile
import com.example.provincial.data.ProvincialCatalog
import com.example.provincial.data.ProvincialLang
import com.example.provincial.data.UserProfession
import com.example.provincial.ui.components.ProvincialLangChips
import com.example.provincial.ui.components.ProvincialRetryBanner
import com.example.provincial.ui.components.ProvincialRtlText
import com.example.provincial.ui.components.ProvincialSkeleton
import com.example.provincial.ui.components.ProvincialSourceBadge
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MySindhProfileTab(
    profile: MySindhProfile,
    lang: ProvincialLang,
    onSave: (MySindhProfile) -> Unit
) {
    var district by remember(profile.district) { mutableStateOf(profile.district) }
    var profession by remember(profile.profession) { mutableStateOf(UserProfession.fromName(profile.profession)) }
    var education by remember(profile.educationLevel) { mutableStateOf(profile.educationLevel) }
    var selectedLang by remember(profile.preferredLanguage) { mutableStateOf(ProvincialLang.fromCode(profile.preferredLanguage)) }
    var interests by remember(profile.interests) { mutableStateOf(profile.interests.toSet()) }
    var alertTopics by remember(profile.alertTopics) { mutableStateOf(profile.alertTopics.toSet()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = GoldAccent)
                        ProvincialRtlText(
                            text = when (lang) {
                                ProvincialLang.SD -> "منهنجي سنڌ پروفائيل"
                                ProvincialLang.UR -> "میرا سندھ پروفائل"
                                ProvincialLang.EN -> "My Sindh Profile"
                            },
                            isRtl = lang.isRtl,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        "Personalizes your Home Dashboard, My District hub, Smart Alerts, and Sindh AI language.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Preferred Language (EN | سنڌي | اردو)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    ProvincialLangChips(selected = selectedLang, onSelect = { selectedLang = it })

                    HorizontalDivider(color = CreamOutline)
                    Text("District (All 30 Sindh Districts)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProvincialCatalog.allSindhDistricts.forEach { d ->
                            FilterChip(
                                selected = district.equals(d.nameEn, ignoreCase = true),
                                onClick = { district = d.nameEn },
                                label = { Text(if (selectedLang == ProvincialLang.SD) d.nameSd else d.nameEn) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = CreamOutline)
                    Text("Profession (Personalizes Home Quick-Actions)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        UserProfession.entries.forEach { role ->
                            FilterChip(
                                selected = profession == role,
                                onClick = { profession = role },
                                label = { Text(role.label(selectedLang)) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = CreamOutline)
                    Text("Education Level", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ProvincialCatalog.educationLevels.forEach { ed ->
                            FilterChip(
                                selected = education == ed,
                                onClick = { education = ed },
                                label = { Text(ed) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = CreamOutline)
                    Text("Interests", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ProvincialCatalog.interestTags.forEach { tag ->
                            FilterChip(
                                selected = tag in interests,
                                onClick = {
                                    interests = interests.toMutableSet().apply { if (!add(tag)) remove(tag) }
                                },
                                label = { Text(tag) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = CreamOutline)
                    Text("Smart Alert Topics", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    AlertTopics.all.forEach { topic ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(topic, style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = topic in alertTopics,
                                onCheckedChange = { on ->
                                    alertTopics = alertTopics.toMutableSet().apply { if (on) add(topic) else remove(topic) }
                                }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSave(
                                profile.copy(
                                    district = district,
                                    profession = profession.name,
                                    educationLevel = education,
                                    interests = interests.toList(),
                                    preferredLanguage = selectedLang.code,
                                    alertTopics = alertTopics.toList()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("my_sindh_save_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, tint = GoldAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Save My Sindh Preferences", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MyDistrictHubTab(
    profile: MySindhProfile,
    lang: ProvincialLang,
    weather: WeatherData?,
    weatherError: String?,
    districtResources: List<DistrictResource>,
    opportunities: List<OpportunityDoc>,
    onRetryWeather: () -> Unit
) {
    val districtInfo = remember(profile.district) { ProvincialCatalog.findDistrict(profile.district) }
    val localHospitals = remember(districtInfo) {
        ProvincialCatalog.hospitalsDirectory.filter { it.district.equals(districtInfo.nameEn, true) || it.district.contains(districtInfo.nameEn.substringBefore(" "), true) }
    }
    val localJobs = remember(opportunities, districtInfo) {
        opportunities.filter {
            it.active && (it.locationEn.contains(districtInfo.nameEn.substringBefore(" "), true) || it.locationEn.contains("All Sindh", true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LocationCity, contentDescription = null, tint = GoldAccent)
                        Text(
                            text = if (lang == ProvincialLang.SD) "${districtInfo.nameSd} — منهنجو ضلعو" else "${districtInfo.nameEn} — My City",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text("Division: ${districtInfo.division} • Live Weather, Hospitals, Local Jobs & Emergency Numbers", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        item {
            when {
                weather != null -> {
                    val (okSpray, sprayMsg) = sprayAdviceFor(weather)
                    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = GoldAccent)
                                    Text("${weather.temperatureC.toInt()}°C • ${weather.conditionLabel(AppLanguage.ENGLISH)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                }
                                ProvincialSourceBadge(!weather.isOfflineFallback, if (weather.isOfflineFallback) "Cached" else "Open-Meteo Live")
                            }
                            Text("Humidity: ${weather.humidityPercent}% • Wind: ${weather.windSpeedKmh.toInt()} km/h • Rain risk (6h): ${weather.next6HoursRainProbMax}%", style = MaterialTheme.typography.bodySmall)
                            Surface(shape = RoundedCornerShape(10.dp), color = if (okSpray) EmeraldLightContainer else Color(0xFFFFF1F0)) {
                                Text("Spray Advisory: $sprayMsg", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (okSpray) EmeraldDark else AjrakRed, modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                }
                weatherError != null -> ProvincialRetryBanner(weatherError, onRetryWeather)
                else -> ProvincialSkeleton("Syncing Open-Meteo weather for ${districtInfo.nameEn}...")
            }
        }

        item {
            Text("Local Jobs & Opportunities (${localJobs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
        }
        if (localJobs.isEmpty()) {
            item {
                Text("No active jobs specifically tagged for ${districtInfo.nameEn} right now. Check Jobs & Career Portal for all Sindh listings.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(localJobs.take(5), key = { it.id }) { j ->
                Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(j.titleEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text("${j.organizationEn} • ${j.locationEn} • Last date: ${j.lastDate}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Text("District Offices & Events (${districtResources.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
        }
        if (districtResources.isEmpty()) {
            item {
                Text("Admin-published local offices, events & community updates for ${districtInfo.nameEn} appear here automatically.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(districtResources, key = { it.id }) { res ->
                Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(res.category, style = MaterialTheme.typography.labelSmall, color = AjrakRed, fontWeight = FontWeight.Bold)
                            ProvincialSourceBadge(res.isVerified, res.sourceLabel)
                        }
                        Text(res.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text(res.addressOrPhone, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Text("Hospitals in ${districtInfo.nameEn}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
        }
        val hospToShow = localHospitals.ifEmpty { ProvincialCatalog.hospitalsDirectory.take(3) }
        items(hospToShow) { h ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${h.name} (${h.type})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text("${h.address} • ${h.phone}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Text("Provincial Emergency Helplines", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
        }
        items(ProvincialCatalog.emergencyContacts) { e ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(e.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text(e.address, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(e.phone, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = AjrakRed)
                }
            }
        }
    }
}

@Composable
fun SmartAlertsTab(
    profile: MySindhProfile,
    weather: WeatherData?,
    onSave: (MySindhProfile) -> Unit
) {
    var topics by remember(profile.alertTopics) { mutableStateOf(profile.alertTopics.toSet()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = GoldAccent)
                        Text("Smart Sindh Alerts", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("District: ${profile.district} • Live Open-Meteo sync + Admin-verified feed alerts", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        if (weather != null) {
            val alerts = buildList {
                if (weather.temperatureC >= 40) add("Heatwave Advisory: ${weather.temperatureC.toInt()}°C in ${profile.district}. Stay hydrated & avoid midday outdoor work.")
                if (weather.next6HoursRainProbMax >= 45) add("Rain Alert: ${weather.next6HoursRainProbMax}% rain probability in next 6 hours in ${profile.district}.")
                if (weather.windSpeedKmh >= 20) add("Wind Alert: ${weather.windSpeedKmh.toInt()} km/h winds — postpone crop spraying.")
                if (isEmpty()) add("Weather in ${profile.district} is currently calm (${weather.temperatureC.toInt()}°C, ${weather.humidityPercent}% humidity).")
            }
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Live Weather Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            ProvincialSourceBadge(true, "Open-Meteo")
                        }
                        alerts.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Manage Topic Subscriptions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    AlertTopics.all.forEach { t ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(t, style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = t in topics,
                                onCheckedChange = { on ->
                                    topics = topics.toMutableSet().apply { if (on) add(t) else remove(t) }
                                    onSave(profile.copy(alertTopics = topics.toList()))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
