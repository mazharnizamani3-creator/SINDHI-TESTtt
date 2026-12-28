package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.location.LocationManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AppLanguage
import com.example.data.DailyHadithItem
import com.example.data.LocationPlace
import com.example.data.PrayerTimingsData
import com.example.data.SindhCity
import com.example.data.SindhQuickLocations
import com.example.data.SindhiDateHelper
import com.example.data.WeatherDailyForecast
import com.example.notifications.PrayerNotificationPrefs
import com.example.notifications.PrayerScheduler
import com.example.quran.QuranBroadcastState
import com.example.ui.AppText
import com.example.ui.IslamicWeatherUiState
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

private const val MAKKAH_LAT = 21.4225
private const val MAKKAH_LON = 39.8262

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicWeatherScreen(
    language: AppLanguage,
    selectedCity: SindhCity,
    state: IslamicWeatherUiState,
    onSelectCity: (SindhCity) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    selectedLocation: LocationPlace = SindhQuickLocations.fromCity(selectedCity),
    searchResults: List<LocationPlace> = emptyList(),
    isSearchingLocations: Boolean = false,
    onSearchLocations: (String) -> Unit = {},
    onSelectLocation: (LocationPlace) -> Unit = {},
    onClearSearch: () -> Unit = {},
    dailyHadiths: List<DailyHadithItem> = emptyList(),
    initialTabIndex: Int = 0,
    quranBroadcastState: QuranBroadcastState = QuranBroadcastState(),
    autoOpenLiveQuran: Boolean = false,
    onConsumeAutoOpenLiveQuran: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedHubTab by remember { mutableIntStateOf(initialTabIndex.coerceIn(0, 2)) } // 0=Prayer & Weather, 1=Holy Quran, 2=Daily Hadith
    LaunchedEffect(initialTabIndex, autoOpenLiveQuran) {
        if (autoOpenLiveQuran) {
            selectedHubTab = 1
        } else if (initialTabIndex in 0..2) {
            selectedHubTab = initialTabIndex
        }
    }
    var currentLat by remember(selectedLocation) { mutableDoubleStateOf(selectedLocation.lat) }
    var currentLon by remember(selectedLocation) { mutableDoubleStateOf(selectedLocation.lon) }
    var usingGps by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var notifPrefs by remember { mutableStateOf(PrayerScheduler.loadPrefs(context)) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val updated = notifPrefs.copy(masterEnabled = true)
            notifPrefs = updated
            PrayerScheduler.saveAndSchedule(context, updated, state.prayers)
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchBestLastLocation(context)?.let { (lat, lon) ->
                currentLat = lat
                currentLon = lon
                usingGps = true
                onSelectLocation(
                    LocationPlace(
                        id = "gps_current",
                        nameEn = "Current GPS Location",
                        nameSd = "موجوده GPS لوڪيشن",
                        region = "%.3f, %.3f".format(lat, lon),
                        lat = lat,
                        lon = lon
                    )
                )
            }
        }
    }

    LaunchedEffect(selectedLocation.id) {
        if (state.weather == null || state.prayers == null) {
            onRefresh()
        }
    }

    // Live ticker for next prayer countdown & Day/Night indicator
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowMillis = System.currentTimeMillis()
        }
    }

    val isDayTime = remember(nowMillis, state.prayers) {
        computeIsDayTime(nowMillis, state.prayers?.sunrise, state.prayers?.maghrib)
    }

    val tripleDate = remember(state.prayers, language) {
        SindhiDateHelper.fallbackTripleDate(language, state.prayers?.hijriDate)
    }

    val nextPrayerInfo = remember(nowMillis, state.prayers) {
        computeNextPrayerCountdown(nowMillis, state.prayers)
    }

    val hubTabs = listOf(
        if (language == AppLanguage.SINDHI) "نماز ۽ موسم" else "Prayer & Weather",
        if (language == AppLanguage.SINDHI) "قرآن شريف" else "Holy Quran",
        if (language == AppLanguage.SINDHI) "روزاني حديث" else "Daily Hadith"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("islamic_weather_screen")
    ) {
        EmeraldHeaderBar(
            title = if (language == AppLanguage.SINDHI) "اسلامي هب (Islamic Hub)" else "Islamic Hub",
            onBackClick = onBack,
            trailingContent = {
                if (selectedHubTab == 0) {
                    IconButton(onClick = onRefresh, modifier = Modifier.testTag("islamic_refresh_button")) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = Color.White)
                    }
                }
            }
        )

        PrimaryTabRow(
            selectedTabIndex = selectedHubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedHubTab),
                    color = GoldAccent,
                    height = 3.dp
                )
            }
        ) {
            hubTabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedHubTab == idx,
                    onClick = { selectedHubTab = idx },
                    text = {
                        Text(
                            text = label,
                            fontWeight = if (selectedHubTab == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("islamic_hub_tab_$idx")
                )
            }
        }

        if (selectedHubTab == 1) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                HolyQuranTab(
                    language = language,
                    broadcastState = quranBroadcastState,
                    autoOpenLive = autoOpenLiveQuran,
                    onConsumeAutoOpenLive = onConsumeAutoOpenLiveQuran
                )
            }
            return@Column
        }
        if (selectedHubTab == 2) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                DailyHadithTab(language = language, hadiths = dailyHadiths)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 660.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Universal Search Bar ("Search any City, Town or Village")
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    if (it.trim().length >= 2) {
                        onSearchLocations(it)
                    } else {
                        onClearSearch()
                    }
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary) },
                trailingIcon = {
                    if (isSearchingLocations) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = EmeraldPrimary)
                    }
                },
                placeholder = {
                    Text(
                        if (language == AppLanguage.SINDHI) "ڪو به شهر، قصبو يا ڳوٺ ڳوليو"
                        else "Search any City, Town or Village"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("location_search_input")
            )

            if (searchResults.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GoldAccent),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column {
                        searchResults.take(6).forEachIndexed { idx, place ->
                            Surface(
                                onClick = {
                                    usingGps = false
                                    searchQuery = ""
                                    onClearSearch()
                                    onSelectLocation(place)
                                },
                                color = Color.Transparent
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(place.displayName(language), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        if (place.region.isNotBlank()) {
                                            Text(place.region, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                        }
                                    }
                                }
                            }
                            if (idx < searchResults.take(6).lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            }
                        }
                    }
                }
            }

            // Priority Quick-Pick List (20 Sindh places incl. Village Sohrab Khan Nizamani & Kario Ghanwer)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = usingGps,
                        onClick = {
                            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                            if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
                                fetchBestLastLocation(context)?.let { (lat, lon) ->
                                    currentLat = lat
                                    currentLon = lon
                                    usingGps = true
                                    onSelectLocation(
                                        LocationPlace(
                                            id = "gps_current",
                                            nameEn = "Current GPS Location",
                                            nameSd = "موجوده GPS لوڪيشن",
                                            region = "%.3f, %.3f".format(lat, lon),
                                            lat = lat,
                                            lon = lon
                                        )
                                    )
                                }
                            } else {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("GPS") }
                    )
                }
                items(SindhQuickLocations.all, key = { it.id }) { place ->
                    FilterChip(
                        selected = place.id == selectedLocation.id && !usingGps,
                        onClick = {
                            usingGps = false
                            onSelectLocation(place)
                        },
                        label = { Text(place.displayName(language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            if (state.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent.copy(alpha = 0.22f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Dynamic Day/Night + Live Weather Card
            val heroGradient = if (isDayTime) {
                listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)
            } else {
                listOf(Color(0xFF06151F), Color(0xFF0C2A35), Color(0xFF0F403A))
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                shadowElevation = 4.dp,
                border = BorderStroke(1.3.dp, if (isDayTime) GoldAccent.copy(alpha = 0.85f) else Color(0xFF4CA88F)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("weather_day_night_card")
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(heroGradient))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isDayTime) Icons.Filled.WbSunny else Icons.Filled.NightsStay,
                                    contentDescription = null,
                                    tint = if (isDayTime) GoldBright else Color(0xFFBFE9FF),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isDayTime) AppText.dayLabel(language) else AppText.nightLabel(language),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (isDayTime) GoldBright else Color(0xFFBFE9FF),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Text(
                                text = selectedLocation.displayName(language),
                                style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.92f)),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (state.isLoading && state.weather == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = GoldBright)
                            }
                        } else {
                            val w = state.weather
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    LtrText(
                                        text = "${w?.temperatureC?.toInt() ?: 29}°C",
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = w?.conditionLabel(language) ?: "Clear",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = GoldBright,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                                Icon(
                                    imageVector = weatherConditionIcon(w?.weatherCode ?: 0, isDayTime),
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(56.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (w?.tempMaxC != null && w.tempMinC != null) {
                                    WeatherHeroMetric(
                                        icon = Icons.Filled.WbSunny,
                                        text = "H: ${w.tempMaxC.toInt()}° / L: ${w.tempMinC.toInt()}°",
                                        tint = GoldBright
                                    )
                                }
                                WeatherHeroMetric(
                                    icon = Icons.Filled.Air,
                                    text = "Wind: ${w?.windSpeedKmh?.toInt() ?: 0} km/h",
                                    tint = Color.White
                                )
                                if ((w?.humidityPercent ?: 0) > 0) {
                                    WeatherHeroMetric(
                                        icon = Icons.Filled.WaterDrop,
                                        text = "${w?.humidityPercent ?: 0}%",
                                        tint = Color(0xFF93E5F9)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 10-Day Weather Forecast & Crop Temperature Alert Section
            val forecastDays = state.weather?.dailyForecast.orEmpty()
            if (forecastDays.isNotEmpty()) {
                TenDayForecastSection(
                    language = language,
                    forecast = forecastDays
                )
            }

            // Triple Date Display Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("triple_date_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AjrakAccentStrip(height = 3.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.SINDHI) "اڄ جي ٽي تاريخون" else "Today's Dates",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DatePill(
                                label = if (language == AppLanguage.SINDHI) "انگريزي" else "Gregorian",
                                value = tripleDate.gregorian,
                                forceLtr = true,
                                modifier = Modifier.weight(1f)
                            )
                            DatePill(
                                label = if (language == AppLanguage.SINDHI) "هجري" else "Hijri",
                                value = tripleDate.hijri,
                                forceLtr = true,
                                modifier = Modifier.weight(1f)
                            )
                            DatePill(
                                label = if (language == AppLanguage.SINDHI) "ديسي مهينو" else "Sindhi Desi",
                                value = "${tripleDate.sindhiDesiDay} ${tripleDate.sindhiDesiMonth}",
                                forceLtr = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Prayer Timings + Live Countdown Card (Editorial Serenity)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("prayer_timings_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)))
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = AppText.prayerTimesTitle(language),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = selectedLocation.displayName(language),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = GoldBright.copy(alpha = 0.9f)
                                    )
                                )
                            }
                            if (nextPrayerInfo != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.Black.copy(alpha = 0.25f),
                                    border = BorderStroke(0.9.dp, GoldBright.copy(alpha = 0.7f))
                                ) {
                                    LtrText(
                                        text = "${nextPrayerInfo.first} • ${nextPrayerInfo.second}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val p = state.prayers
                        val rows = listOf(
                            Triple("Fajr", "فجر", p?.fajr ?: "--:--"),
                            Triple("Sunrise", "سج اڀرڻ", p?.sunrise ?: "--:--"),
                            Triple("Dhuhr", "ظهر", p?.dhuhr ?: "--:--"),
                            Triple("Asr", "عصر", p?.asr ?: "--:--"),
                            Triple("Maghrib", "مغرب", p?.maghrib ?: "--:--"),
                            Triple("Isha", "عشاء", p?.isha ?: "--:--")
                        )
                        rows.forEachIndexed { idx, (en, sd, timeStr) ->
                            val isNext = nextPrayerInfo?.first == en
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isNext) EmeraldPrimary.copy(alpha = 0.11f)
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (isNext) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(GoldAccent)
                                        )
                                    }
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "$sd ($en)" else en,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isNext) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                                LtrText(
                                    text = timeStr,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNext) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                            if (idx < rows.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            }
                        }
                    HorizontalDivider(color = GoldAccent.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 4.dp))

                    // Master Prayer Notification Toggle + 5 Per-Prayer Switches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(20.dp))
                            Text(
                                text = if (language == AppLanguage.SINDHI) "نماز جا اطلاع (Notifications)" else "Prayer Notifications",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Switch(
                            checked = notifPrefs.masterEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val updated = notifPrefs.copy(masterEnabled = enable)
                                    notifPrefs = updated
                                    PrayerScheduler.saveAndSchedule(context, updated, state.prayers)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
                            modifier = Modifier.testTag("prayer_notif_master_switch")
                        )
                    }

                    if (notifPrefs.masterEnabled) {
                        val prayerToggles = listOf(
                            "Fajr" to notifPrefs.fajr,
                            "Dhuhr" to notifPrefs.dhuhr,
                            "Asr" to notifPrefs.asr,
                            "Maghrib" to notifPrefs.maghrib,
                            "Isha" to notifPrefs.isha
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(prayerToggles) { (name, enabled) ->
                                FilterChip(
                                    selected = enabled,
                                    onClick = {
                                        val updated = when (name) {
                                            "Fajr" -> notifPrefs.copy(fajr = !enabled)
                                            "Dhuhr" -> notifPrefs.copy(dhuhr = !enabled)
                                            "Asr" -> notifPrefs.copy(asr = !enabled)
                                            "Maghrib" -> notifPrefs.copy(maghrib = !enabled)
                                            else -> notifPrefs.copy(isha = !enabled)
                                        }
                                        notifPrefs = updated
                                        PrayerScheduler.saveAndSchedule(context, updated, state.prayers)
                                    },
                                    label = { Text(name) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                    }
                }
            }

            // Interactive Qibla Compass Card
            QiblaCompassCard(
                language = language,
                lat = currentLat,
                lon = currentLon,
                label = if (usingGps) "GPS (${String.format(Locale.US, "%.2f", currentLat)}, ${String.format(Locale.US, "%.2f", currentLon)})"
                else selectedCity.displayName(language)
            )
        }
    }
}

@Composable
private fun WeatherHeroMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Black.copy(alpha = 0.22f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            LtrText(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TenDayForecastSection(
    language: AppLanguage,
    forecast: List<WeatherDailyForecast>
) {
    val firstDay = forecast.firstOrNull()
    val frostDays = forecast.count { it.tempMinC <= 5.0 }
    val coolDays = forecast.count { it.tempMinC in 5.1..10.0 }
    val heatDays = forecast.count { it.tempMaxC >= 38.0 }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("ten_day_forecast_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Icon(Icons.Filled.WbSunny, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(19.dp))
                    Text(
                        text = if (language == AppLanguage.SINDHI) "10 ڏينهن جي موسمي اڳڪٿي" else "10-Day Forecast",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                if (firstDay != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldPrimary.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "${forecast.size} ڏينهن" else "${forecast.size} Days",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Crop Temperature Threshold Summary Banner
            val alertBg = when {
                frostDays > 0 || heatDays > 0 -> Color(0xFFFEF2F2)
                coolDays > 0 -> Color(0xFFFFFBEB)
                else -> Color(0xFFECFDF5)
            }
            val alertBorder = when {
                frostDays > 0 || heatDays > 0 -> Color(0xFFDC2626).copy(alpha = 0.45f)
                coolDays > 0 -> GoldAccent.copy(alpha = 0.7f)
                else -> EmeraldBright.copy(alpha = 0.5f)
            }
            val alertFg = when {
                frostDays > 0 || heatDays > 0 -> Color(0xFF991B1B)
                coolDays > 0 -> GoldDeep
                else -> EmeraldPrimary
            }
            val alertMsg = when {
                frostDays > 0 -> if (language == AppLanguage.SINDHI) {
                    "فصلن لاءِ شديد ٿڌ/پالي جو الرٽ: $frostDays ڏينهن ۾ گرمي پد 5°C کان هيٺ وڃڻ جو امڪان آهي. اڳواٽ دونهون ۽ هلڪي آبپاشي ڪريو."
                } else {
                    "Crop Cold Alert: Min temp ≤ 5°C on $frostDays day(s). Use evening smoke/smudging & light irrigation to protect Okra, Melon & Wheat."
                }
                heatDays > 0 -> if (language == AppLanguage.SINDHI) {
                    "گرم هوا جو الرٽ: $heatDays ڏينهن ۾ گرمي پد 38°C کان مٿي. شام جو هلڪي آبپاشي ڪريو."
                } else {
                    "Crop Heat Alert: Max temp ≥ 38°C on $heatDays day(s). Prefer evening light irrigation."
                }
                coolDays > 0 -> if (language == AppLanguage.SINDHI) {
                    "معتدل ٿڌ احتياط: $coolDays ڏينهن ۾ رات جو گرمي پد 6°C–10°C تائين. ڀينڊي ۽ گدري جي فصلن جو خيال رکو."
                } else {
                    "Cool Night Watch: $coolDays day(s) drop to 6–10°C. Monitor sensitive Okra & Melon plots."
                }
                else -> if (language == AppLanguage.SINDHI) {
                    "فصلن لاءِ موسمي حالت مناسب آهي (11°C – 35°C)."
                } else {
                    "Optimal temperature band for Sindh crops (11°C – 35°C)."
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = alertBg,
                border = BorderStroke(0.9.dp, alertBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = alertFg, modifier = Modifier.size(18.dp))
                    Text(
                        text = alertMsg,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = alertFg,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 16.sp
                        )
                    )
                }
            }

            // Daily Forecast Rows
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                forecast.forEachIndexed { index, day ->
                    ForecastDayRow(day = day, isToday = index == 0, language = language)
                }
            }
        }
    }
}

@Composable
private fun ForecastDayRow(
    day: WeatherDailyForecast,
    isToday: Boolean,
    language: AppLanguage
) {
    val label = remember(day.dateIso, isToday, language) {
        if (isToday) {
            if (language == AppLanguage.SINDHI) "اڄ" else "Today"
        } else {
            formatForecastDay(day.dateIso)
        }
    }
    val (cropTag, cropBg, cropFg) = when {
        day.tempMinC <= 5.0 -> Triple(
            if (language == AppLanguage.SINDHI) "پالو!" else "Frost!",
            Color(0xFFFEE2E2),
            Color(0xFFB91C1C)
        )
        day.tempMaxC >= 38.0 -> Triple(
            if (language == AppLanguage.SINDHI) "تيز گرمي" else "Heat!",
            Color(0xFFFFEDD5),
            Color(0xFFC2410C)
        )
        day.precipitationProbMax >= 60 -> Triple(
            if (language == AppLanguage.SINDHI) "برسات" else "Rain",
            Color(0xFFE0F2FE),
            Color(0xFF0369A1)
        )
        day.tempMinC <= 10.0 -> Triple(
            if (language == AppLanguage.SINDHI) "ٿڌ" else "Cool",
            Color(0xFFFEF3C7),
            GoldDeep
        )
        else -> Triple(
            if (language == AppLanguage.SINDHI) "مناسب" else "OK",
            Color(0xFFECFDF5),
            EmeraldPrimary
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isToday) EmeraldPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f),
        border = if (isToday) BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = weatherConditionIcon(day.weatherCode, isDay = true),
                        contentDescription = day.conditionLabel(language),
                        tint = if (day.weatherCode in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82)) Color(0xFF0284C7) else GoldDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        LtrText(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = day.conditionLabel(language),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(8.dp), color = cropBg) {
                    Text(
                        text = cropTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = cropFg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                LtrText(
                    text = "${day.tempMinC.toInt()}° / ${day.tempMaxC.toInt()}°",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Filled.Air, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                    LtrText(
                        text = "${day.windSpeedMaxKmh.toInt()} km/h",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(12.dp))
                    LtrText(
                        text = "${day.humidityMaxPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Filled.Umbrella, contentDescription = null, tint = EmeraldMid, modifier = Modifier.size(12.dp))
                    LtrText(
                        text = "${day.precipitationProbMax}%",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    )
                }
            }
        }
    }
}

private fun formatForecastDay(dateIso: String): String {
    return runCatching {
        val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outFmt = SimpleDateFormat("EEE, dd MMM", Locale.US)
        val date = inFmt.parse(dateIso)
        if (date != null) outFmt.format(date) else dateIso
    }.getOrDefault(dateIso)
}

@Composable
private fun DatePill(
    label: String,
    value: String,
    forceLtr: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            if (forceLtr) {
                LtrText(
                    text = value,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            } else {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun QiblaCompassCard(
    language: AppLanguage,
    lat: Double,
    lon: Double,
    label: String
) {
    val context = LocalContext.current
    val qiblaBearing = remember(lat, lon) { calculateQiblaBearing(lat, lon) }
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    var wasAligned by remember { mutableStateOf(false) }

    val deltaAngle = remember(azimuthDeg, qiblaBearing) {
        val diff = ((qiblaBearing - azimuthDeg) + 540f) % 360f - 180f
        diff
    }
    val isAligned = abs(deltaAngle) <= 5f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            vibrateBriefly(context)
        }
        wasAligned = isAligned
    }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        hasSensor = rotationSensor != null || (accelSensor != null && magSensor != null)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        if (!SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) return
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        if (!SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) return
                    }
                    else -> return
                }
                val displayRotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                val (axisX, axisY) = when (displayRotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientation)
                val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                azimuthDeg = azimuthDeg + ((deg - azimuthDeg + 540f) % 360f - 180f) * 0.25f
                azimuthDeg = (azimuthDeg + 360f) % 360f
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isAligned) 2.2.dp else 1.2.dp,
            color = if (isAligned) EmeraldBright else GoldAccent.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("qibla_compass_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Explore, contentDescription = null, tint = if (isAligned) EmeraldBright else GoldDeep)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = AppText.qiblaCompassTitle(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Text(
                text = "$label • ${qiblaBearing.toInt()}° from North",
                style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f - 10f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    drawCircle(
                        color = if (isAligned) EmeraldBright.copy(alpha = 0.16f) else Color(0xFF0B5D32).copy(alpha = 0.08f),
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        color = if (isAligned) EmeraldBright else GoldAccent,
                        radius = radius,
                        center = center,
                        style = Stroke(width = 6f)
                    )

                    // North indicator tick ticks rotated with -azimuthDeg
                    rotate(degrees = -azimuthDeg, pivot = center) {
                        for (i in 0 until 36) {
                            val angle = Math.toRadians((i * 10).toDouble())
                            val inner = if (i % 9 == 0) radius - 22f else radius - 10f
                            val start = Offset(
                                center.x + (inner * sin(angle)).toFloat(),
                                center.y - (inner * cos(angle)).toFloat()
                            )
                            val end = Offset(
                                center.x + (radius * sin(angle)).toFloat(),
                                center.y - (radius * cos(angle)).toFloat()
                            )
                            drawLine(
                                color = if (i == 0) Color.Red else GoldDeep.copy(alpha = 0.7f),
                                start = start,
                                end = end,
                                strokeWidth = if (i % 9 == 0) 5f else 2f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Qibla needle pointing relative to current heading
                    rotate(degrees = deltaAngle, pivot = center) {
                        val needlePath = Path().apply {
                            moveTo(center.x, center.y - radius + 24f)
                            lineTo(center.x - 16f, center.y + 12f)
                            lineTo(center.x + 16f, center.y + 12f)
                            close()
                        }
                        drawPath(
                            path = needlePath,
                            color = if (isAligned) EmeraldBright else GoldDeep
                        )
                        drawCircle(color = EmeraldDark, radius = 12f, center = center)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isAligned) EmeraldBright.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = when {
                        !hasSensor -> if (language == AppLanguage.SINDHI) "ڪمپاس سينسر موجود نه آهي — مڪه جو زاويه ${qiblaBearing.toInt()}° آهي" else "No compass sensor detected — Qibla bearing is ${qiblaBearing.toInt()}°"
                        isAligned -> AppText.alignedWithQibla(language)
                        else -> if (language == AppLanguage.SINDHI) "موبائل کي سڌو رکي ${qiblaBearing.toInt()}° طرف ڦيرايو" else "Rotate phone flat until the needle aligns green (${qiblaBearing.toInt()}°)"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (isAligned) EmeraldBright else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun calculateQiblaBearing(latDeg: Double, lonDeg: Double): Float {
    val lat1 = Math.toRadians(latDeg)
    val lon1 = Math.toRadians(lonDeg)
    val lat2 = Math.toRadians(MAKKAH_LAT)
    val lon2 = Math.toRadians(MAKKAH_LON)
    val dLon = lon2 - lon1
    val y = sin(dLon)
    val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(dLon)
    val bearing = (atan2(y, x) * 180.0 / PI + 360.0) % 360.0
    return bearing.toFloat()
}

private fun vibrateBriefly(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(70, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(70, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(70)
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchBestLastLocation(context: Context): Pair<Double, Double>? {
    return runCatching {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        val net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        val best = gps ?: net
        best?.let { it.latitude to it.longitude }
    }.getOrNull()
}

private fun weatherConditionIcon(code: Int, isDay: Boolean) = when (code) {
    0 -> if (isDay) Icons.Filled.WbSunny else Icons.Filled.NightsStay
    51, 53, 55, 61, 63, 65, 80, 81, 82 -> Icons.Filled.Umbrella
    95, 96, 99 -> Icons.Filled.Thunderstorm
    else -> Icons.Filled.Cloud
}

private fun parseMinutes(hhmm: String?): Int? {
    if (hhmm.isNullOrBlank()) return null
    val parts = hhmm.split(":")
    if (parts.size < 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    return h * 60 + m
}

private fun computeIsDayTime(nowMillis: Long, sunrise: String?, maghrib: String?): Boolean {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val curMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val riseMin = parseMinutes(sunrise) ?: (6 * 60 + 45)
    val setMin = parseMinutes(maghrib) ?: (17 * 60 + 55)
    return curMin in riseMin until setMin
}

private fun computeNextPrayerCountdown(nowMillis: Long, prayers: PrayerTimingsData?): Pair<String, String>? {
    if (prayers == null) return null
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val curSec = cal.get(Calendar.HOUR_OF_DAY) * 3600 + cal.get(Calendar.MINUTE) * 60 + cal.get(Calendar.SECOND)
    val schedule = listOf(
        "Fajr" to parseMinutes(prayers.fajr),
        "Dhuhr" to parseMinutes(prayers.dhuhr),
        "Asr" to parseMinutes(prayers.asr),
        "Maghrib" to parseMinutes(prayers.maghrib),
        "Isha" to parseMinutes(prayers.isha)
    )
    val next = schedule.firstOrNull { (_, min) -> min != null && min * 60 > curSec }
    val (name, diffSec) = if (next != null) {
        next.first to (next.second!! * 60 - curSec)
    } else {
        val fajrMin = parseMinutes(prayers.fajr) ?: (5 * 60 + 30)
        "Fajr" to ((24 * 3600 - curSec) + fajrMin * 60)
    }
    val h = diffSec / 3600
    val m = (diffSec % 3600) / 60
    val s = diffSec % 60
    return name to String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
