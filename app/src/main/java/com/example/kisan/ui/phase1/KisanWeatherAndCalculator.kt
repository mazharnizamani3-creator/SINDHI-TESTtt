package com.example.kisan.ui.phase1

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.WeatherData
import com.example.kisan.data.KisanCatalog
import com.example.kisan.data.KisanDistrict
import com.example.kisan.ui.KisanAsyncState
import com.example.kisan.ui.components.KisanListenButton
import com.example.kisan.ui.components.KisanRetryBanner
import com.example.kisan.ui.components.KisanSkeletonCard
import com.example.kisan.ui.components.KisanSourceBadge
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun KisanWeatherTab(
    district: KisanDistrict,
    isSindhi: Boolean,
    weatherState: KisanAsyncState<WeatherData>,
    onRetry: () -> Unit,
    onSpeak: (String, Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (weatherState) {
            is KisanAsyncState.Idle, is KisanAsyncState.Loading -> KisanSkeletonCard("Fetching forecast for ${district.nameEn}...")
            is KisanAsyncState.Error -> KisanRetryBanner(weatherState.message, onRetry)
            is KisanAsyncState.Success -> {
                val w = weatherState.data
                val (goodSpray, sprayMsg) = sprayAdviceFor(w)
                val alerts = buildList {
                    if (w.temperatureC >= 40) add("Heatwave Warning: High crop transpiration stress (${w.temperatureC.toInt()}°C).")
                    if (w.next6HoursRainProbMax >= 50) add("Rain Alert: ${w.next6HoursRainProbMax}% chance of rain in next 6 hours.")
                    if (w.windSpeedKmh >= 22) add("Wind / Storm Alert: ${w.windSpeedKmh.toInt()} km/h winds may damage tall crops or drift sprays.")
                }

                Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${district.nameEn} Live Weather", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            KisanSourceBadge(!w.isOfflineFallback, if (w.isOfflineFallback) "Offline Cache" else "Open-Meteo")
                        }
                        Text("${w.temperatureC.toInt()}°C • ${w.conditionLabel(if (isSindhi) AppLanguage.SINDHI else AppLanguage.ENGLISH)}", style = MaterialTheme.typography.headlineSmall, color = GoldAccent, fontWeight = FontWeight.ExtraBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WaterDrop, null, tint = Color.White)
                                Spacer(Modifier.width(4.dp))
                                Text("${w.humidityPercent}%", color = Color.White)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Air, null, tint = Color.White)
                                Spacer(Modifier.width(4.dp))
                                Text("${w.windSpeedKmh.toInt()} km/h", color = Color.White)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WbSunny, null, tint = Color.White)
                                Spacer(Modifier.width(4.dp))
                                Text("Rain ${w.next6HoursRainProbMax}%", color = Color.White)
                            }
                        }
                        KisanListenButton("Listen Alert", onClick = {
                            onSpeak("${district.nameEn} temperature ${w.temperatureC.toInt()} degrees. $sprayMsg", false)
                        })
                    }
                }

                Surface(shape = RoundedCornerShape(16.dp), color = if (goodSpray) EmeraldLightContainer else Color(0xFFFBEAE8), border = BorderStroke(1.dp, if (goodSpray) EmeraldPrimary else AjrakRed), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (goodSpray) "Spray Advisory: FAVORABLE" else "Spray Advisory: POSTPONE", fontWeight = FontWeight.ExtraBold, color = if (goodSpray) EmeraldDark else AjrakRed)
                        Text(sprayMsg, style = MaterialTheme.typography.bodySmall)
                    }
                }

                alerts.forEach { a ->
                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFFF8E1), border = BorderStroke(1.dp, GoldAccent), modifier = Modifier.fillMaxWidth()) {
                        Text(a, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF5D4300), modifier = Modifier.padding(12.dp))
                    }
                }

                Text("7-Day Agriculture Forecast", style = MaterialTheme.typography.titleSmall, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                w.dailyForecast.take(7).forEach { day ->
                    Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(day.dateIso, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text(day.conditionLabel(AppLanguage.ENGLISH), style = MaterialTheme.typography.labelSmall)
                            }
                            Text("Rain ${day.precipitationProbMax}% • Wind ${day.windSpeedMaxKmh.toInt()}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                            Text("${day.tempMaxC.toInt()}° / ${day.tempMinC.toInt()}°", fontWeight = FontWeight.ExtraBold, color = EmeraldDark)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KisanCalculatorTab() {
    var calcMode by remember { mutableIntStateOf(0) }
    val modes = listOf("Land Area", "Seed", "Fertilizer", "Irrigation", "Expense", "Yield & Profit")

    var acresInput by remember { mutableStateOf("1") }
    var cropIdx by remember { mutableIntStateOf(0) }
    var unitPriceInput by remember { mutableStateOf("3500") }
    var totalCostInput by remember { mutableStateOf("45000") }

    var seedExpense by remember { mutableStateOf("6000") }
    var fertExpense by remember { mutableStateOf("18000") }
    var waterExpense by remember { mutableStateOf("8000") }
    var laborExpense by remember { mutableStateOf("12000") }
    var otherExpense by remember { mutableStateOf("4000") }

    val acres = acresInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val selectedCrop = KisanCatalog.cropCalendars[cropIdx]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            modes.forEachIndexed { idx, label ->
                FilterChip(selected = calcMode == idx, onClick = { calcMode = idx }, label = { Text(label) }, modifier = Modifier.height(48.dp))
            }
        }

        Surface(shape = RoundedCornerShape(18.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = acresInput,
                    onValueChange = { acresInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Land Area (Acres)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (calcMode in listOf(1, 2, 3, 5)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        KisanCatalog.cropCalendars.forEachIndexed { i, c ->
                            FilterChip(selected = cropIdx == i, onClick = { cropIdx = i }, label = { Text(c.nameEn) }, modifier = Modifier.height(48.dp))
                        }
                    }
                }

                when (calcMode) {
                    0 -> {
                        val guntha = acres * 40.0
                        val jareeb = acres * 2.0
                        val sqFt = acres * 43560.0
                        val hectares = acres * 0.404686
                        CalcOutput("Land Area Conversions", listOf(
                            "Acres" to "%.2f".format(acres),
                            "Guntha (40 per Acre)" to "%.1f".format(guntha),
                            "Jareeb (Sindh ~2 per Acre)" to "%.2f".format(jareeb),
                            "Hectares" to "%.2f".format(hectares),
                            "Square Feet" to "%.0f".format(sqFt)
                        ))
                    }
                    1 -> {
                        val totalKg = acres * selectedCrop.seedRatePerAcreKg
                        CalcOutput("Estimated Seed Requirement (${selectedCrop.nameEn})", listOf(
                            "Rate per Acre" to "${selectedCrop.seedRatePerAcreKg} kg",
                            "Total Seed Needed" to "%.1f kg".format(totalKg),
                            "Tip" to "Use certified germination-tested seed (85%+)."
                        ))
                    }
                    2 -> {
                        val ureaBags = (acres * 1.5)
                        val dapBags = (acres * 1.0)
                        val sopBags = (acres * 0.5)
                        CalcOutput("Baseline Fertilizer Estimate (${selectedCrop.nameEn})", listOf(
                            "DAP (50 kg bags)" to "%.1f bags".format(dapBags),
                            "Urea (50 kg bags)" to "%.1f bags".format(ureaBags),
                            "SOP / Potash" to "%.1f bags".format(sopBags),
                            "Advisory" to "Adjust strictly using your Soil Testing Lab report."
                        ))
                    }
                    3 -> {
                        val mmText = selectedCrop.waterReqMm
                        val approxLitersPerAcreDay = (acres * 18000).toInt()
                        CalcOutput("Irrigation Planning (${selectedCrop.nameEn})", listOf(
                            "Seasonal Water Need" to mmText,
                            "Peak Summer Est." to "~$approxLitersPerAcreDay L / irrigation cycle",
                            "Drip Saving (~45%)" to "Saves roughly ${(approxLitersPerAcreDay * 0.45).toInt()} L per cycle"
                        ))
                    }
                    4 -> {
                        OutlinedTextField(seedExpense, { seedExpense = it.filter(Char::isDigit) }, label = { Text("Seed Cost (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(fertExpense, { fertExpense = it.filter(Char::isDigit) }, label = { Text("Fertilizer & Spray (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(waterExpense, { waterExpense = it.filter(Char::isDigit) }, label = { Text("Water / Diesel (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(laborExpense, { laborExpense = it.filter(Char::isDigit) }, label = { Text("Labor / Harvest (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(otherExpense, { otherExpense = it.filter(Char::isDigit) }, label = { Text("Transport / Other (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        val total = listOf(seedExpense, fertExpense, waterExpense, laborExpense, otherExpense).sumOf { it.toLongOrNull() ?: 0L }
                        CalcOutput("Total Farming Expense", listOf(
                            "Total Cost" to "PKR $total",
                            "Per Acre Cost" to "PKR ${if (acres > 0) (total / acres).toLong() else 0}"
                        ))
                    }
                    5 -> {
                        OutlinedTextField(unitPriceInput, { unitPriceInput = it.filter(Char::isDigit) }, label = { Text("Expected Price per Maund (40 kg PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(totalCostInput, { totalCostInput = it.filter(Char::isDigit) }, label = { Text("Total Production Cost (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        val estYield = acres * selectedCrop.expectedYieldPerAcreMaunds
                        val price = unitPriceInput.toDoubleOrNull() ?: 0.0
                        val revenue = estYield * price
                        val cost = totalCostInput.toDoubleOrNull() ?: 0.0
                        val profit = revenue - cost
                        CalcOutput("Production & Profit Estimate (${selectedCrop.nameEn})", listOf(
                            "Expected Yield" to "%.1f Maunds".format(estYield),
                            "Gross Revenue" to "PKR ${"%.0f".format(revenue)}",
                            "Net Profit" to "PKR ${"%.0f".format(profit)}"
                        ))
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcOutput(title: String, rows: List<Pair<String, String>>) {
    Surface(shape = RoundedCornerShape(14.dp), color = EmeraldLightContainer, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
            rows.forEach { (k, v) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, style = MaterialTheme.typography.bodySmall, color = EmeraldDark)
                    Text(v, style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
