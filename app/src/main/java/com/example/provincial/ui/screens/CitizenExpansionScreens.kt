package com.example.provincial.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Diversity1
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OpportunityDoc
import com.example.provincial.data.ProvincialCatalog
import com.example.provincial.data.ProvincialLang
import com.example.provincial.data.SkilledWorkerEntry
import com.example.provincial.data.WorkerJobEntry
import com.example.provincial.export.ProvincialPdfExporter
import com.example.provincial.ui.components.ProvincialDisclaimerBanner
import com.example.provincial.ui.components.ProvincialListenButton
import com.example.provincial.ui.components.ProvincialRtlText
import com.example.provincial.ui.components.ProvincialSkeleton
import com.example.provincial.ui.components.ProvincialSourceBadge
import com.example.provincial.ui.components.rememberProvincialTts
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.launch

@Composable
fun BusinessHubTab(
    userDistrict: String,
    lang: ProvincialLang,
    onRunAi: suspend (domain: String, prompt: String) -> Result<String>
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speak = rememberProvincialTts()

    var mode by remember { mutableStateOf("Calculator") }
    var revenue by remember { mutableStateOf("") }
    var rent by remember { mutableStateOf("") }
    var stockCost by remember { mutableStateOf("") }
    var utility by remember { mutableStateOf("") }
    var wages by remember { mutableStateOf("") }

    var shopName by remember { mutableStateOf("") }
    var ownerPhone by remember { mutableStateOf("") }
    var customer by remember { mutableStateOf("") }
    var invItems by remember { mutableStateOf("Wheat Flour 10kg x 2 = 2800\nCooking Oil 5L x 1 = 2600") }
    var invTotal by remember { mutableStateOf("5400") }

    var bizIdea by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf("") }

    val totalExp = (rent.toDoubleOrNull() ?: 0.0) + (stockCost.toDoubleOrNull() ?: 0.0) + (utility.toDoubleOrNull() ?: 0.0) + (wages.toDoubleOrNull() ?: 0.0)
    val revVal = revenue.toDoubleOrNull() ?: 0.0
    val netProfit = revVal - totalExp

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.BusinessCenter, contentDescription = null, tint = GoldAccent)
                        Text("Business & Shopkeeper Hub", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("Expense & Profit Calculators, Invoice PDF Generator, Digital Card & AI Business/Marketing Tools.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Calculator", "Invoice PDF", "Business Card", "AI Plan & Ads").forEach { m ->
                    FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) }, modifier = Modifier.height(48.dp))
                }
            }
        }
        when (mode) {
            "Calculator" -> item {
                Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Monthly Shop Expense & Profit/Loss Calculator", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        OutlinedTextField(revenue, { revenue = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Total Sales / Revenue (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(stockCost, { stockCost = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Stock Cost") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(rent, { rent = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Shop Rent") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(utility, { utility = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Electricity/Bills") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(wages, { wages = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Staff Wages") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = if (netProfit >= 0) EmeraldLightContainer else Color(0xFFFFF1F0), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Total Expenses: PKR ${totalExp.toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    if (netProfit >= 0) "Net Profit: PKR ${netProfit.toInt()}" else "Net Loss: PKR ${(-netProfit).toInt()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (netProfit >= 0) EmeraldDark else AjrakRed
                                )
                            }
                        }
                    }
                }
            }

            "Invoice PDF" -> item {
                Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Simple Invoice / Bill Generator (PDF)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        OutlinedTextField(shopName, { shopName = it }, label = { Text("Business / Shop Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(ownerPhone, { ownerPhone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(customer, { customer = it }, label = { Text("Customer Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(invItems, { invItems = it }, label = { Text("Line Items") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(invTotal, { invTotal = it.filter(Char::isDigit) }, label = { Text("Grand Total (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                val body = buildString {
                                    appendLine("Customer: ${customer.ifBlank { "Walk-in Customer" }}")
                                    appendLine("Phone: $ownerPhone")
                                    appendLine("City/District: $userDistrict, Sindh")
                                    appendLine("-----------------------------------")
                                    appendLine(invItems)
                                    appendLine("-----------------------------------")
                                    appendLine("TOTAL PAYABLE: PKR $invTotal")
                                    appendLine()
                                    appendLine("Thank you for your business!")
                                }
                                ProvincialPdfExporter.exportAndSharePdf(
                                    context,
                                    "Invoice_${shopName.ifBlank { "Shop" }}",
                                    shopName.ifBlank { "Smart Sindh Business Invoice" },
                                    "Official Customer Bill • $userDistrict",
                                    body
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(6.dp))
                            Text("Generate & Share Invoice PDF")
                        }
                    }
                }
            }

            "Business Card" -> item {
                Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Digital Business Card Maker", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        OutlinedTextField(shopName, { shopName = it }, label = { Text("Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(ownerPhone, { ownerPhone = it }, label = { Text("Phone / WhatsApp") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Surface(shape = RoundedCornerShape(16.dp), color = EmeraldDark, border = BorderStroke(2.dp, GoldAccent), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(shopName.ifBlank { "Your Shop Name" }, style = MaterialTheme.typography.titleLarge, color = GoldAccent, fontWeight = FontWeight.ExtraBold)
                                Text("$userDistrict, Sindh • Pakistan", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Text("Tel / WhatsApp: ${ownerPhone.ifBlank { "03XX-XXXXXXX" }}", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                        Button(
                            onClick = {
                                ProvincialPdfExporter.exportAndSharePdf(
                                    context,
                                    "Card_${shopName.ifBlank { "Biz" }}",
                                    shopName.ifBlank { "Digital Business Card" },
                                    "$userDistrict, Sindh",
                                    "Business: $shopName\nPhone / WhatsApp: $ownerPhone\nLocation: $userDistrict, Sindh, Pakistan"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Export Business Card PDF") }
                    }
                }
            }

            else -> item {
                Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("AI Business Plan & Marketing Ideas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        OutlinedTextField(bizIdea, { bizIdea = it }, label = { Text("Describe your shop/startup & budget (e.g., Dairy shop PKR 200,000)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        aiBusy = true
                                        onRunAi("Business", "Write a practical small-business starter plan for $userDistrict, Sindh: $bizIdea. Include startup steps, cost buckets, break-even estimate note, and risks.")
                                            .onSuccess { aiResult = it }.onFailure { aiResult = "Error: ${it.localizedMessage}" }
                                        aiBusy = false
                                    }
                                },
                                enabled = !aiBusy && bizIdea.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Business Plan") }
                            Button(
                                onClick = {
                                    scope.launch {
                                        aiBusy = true
                                        onRunAi("Business", "Give 7 low-cost WhatsApp, Facebook & local shop marketing ideas for: $bizIdea in $userDistrict, Sindh.")
                                            .onSuccess { aiResult = it }.onFailure { aiResult = "Error: ${it.localizedMessage}" }
                                        aiBusy = false
                                    }
                                },
                                enabled = !aiBusy && bizIdea.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = AjrakRed),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Marketing Ideas") }
                        }
                        if (aiBusy) ProvincialSkeleton("Drafting business strategy...")
                        if (aiResult.isNotBlank()) {
                            HorizontalDivider(color = CreamOutline)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                ProvincialSourceBadge(false, "AI Business Guide")
                                ProvincialListenButton("Listen") { speak(aiResult, lang) }
                            }
                            ProvincialRtlText(aiResult, lang.isRtl, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LabourWorkerZoneTab(
    userDistrict: String,
    skilledWorkers: List<SkilledWorkerEntry>,
    workerJobs: List<WorkerJobEntry>,
    onRegisterWorker: (SkilledWorkerEntry) -> Unit
) {
    var wName by remember { mutableStateOf("") }
    var wSkill by remember { mutableStateOf("Electrician") }
    var wPhone by remember { mutableStateOf("") }
    var wArea by remember { mutableStateOf("") }
    var wExp by remember { mutableStateOf("3") }
    val skills = listOf("Electrician", "Plumber", "Mechanic", "Mason", "Carpenter", "Painter", "Welder", "Driver")

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Construction, contentDescription = null, tint = GoldAccent)
                        Text("Labour & Worker Zone", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("Daily Wage Jobs, Skilled Worker Directory, Labour Rights & Safety Education.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Register as Skilled Worker ($userDistrict)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        skills.forEach { s ->
                            FilterChip(selected = wSkill == s, onClick = { wSkill = s }, label = { Text(s) }, modifier = Modifier.height(48.dp))
                        }
                    }
                    OutlinedTextField(wName, { wName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(wPhone, { wPhone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(wExp, { wExp = it.filter(Char::isDigit) }, label = { Text("Years Exp.") }, singleLine = true, modifier = Modifier.weight(0.7f))
                    }
                    OutlinedTextField(wArea, { wArea = it }, label = { Text("City / Taluka") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onRegisterWorker(
                                SkilledWorkerEntry(
                                    fullName = wName,
                                    skill = wSkill,
                                    district = userDistrict,
                                    cityTaluka = wArea,
                                    phone = wPhone,
                                    experienceYears = wExp.toIntOrNull() ?: 1
                                )
                            )
                            wName = ""; wPhone = ""
                        },
                        enabled = wName.isNotBlank() && wPhone.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Save to Directory") }
                }
            }
        }

        item { Text("Skilled Worker Directory (${skilledWorkers.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark) }
        if (skilledWorkers.isEmpty()) {
            item { Text("No workers registered yet. Be the first electrician, plumber, or mechanic in $userDistrict!", style = MaterialTheme.typography.bodySmall) }
        } else {
            items(skilledWorkers, key = { it.id }) { w ->
                Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${w.fullName} • ${w.skill}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text("${w.district} ${w.cityTaluka} • ${w.experienceYears} yrs exp • Call: ${w.phone}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item { Text("Daily Wage & Factory Jobs (${workerJobs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark) }
        if (workerJobs.isEmpty()) {
            item { Text("No verified daily wage jobs posted yet. Admin-verified openings appear here.", style = MaterialTheme.typography.bodySmall) }
        } else {
            items(workerJobs, key = { it.id }) { j ->
                Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${j.title} (${j.category})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Text("${j.district} • ${j.wageInfo} • Contact: ${j.contactPhone}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item { Text("Labour Rights & Workplace Safety", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark) }
        items(ProvincialCatalog.labourRightsSummary) { (t, b) ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(t, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = AjrakRed)
                    Text(b, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun WomenEmpowermentTab(
    lang: ProvincialLang,
    opportunities: List<OpportunityDoc>
) {
    val womenOpps = remember(opportunities) {
        opportunities.filter {
            it.active && (it.type == "SCHOLARSHIP" || it.titleEn.contains("Women", true) || it.titleEn.contains("Female", true) || it.titleEn.contains("Teacher", true))
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = AjrakRed, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Diversity1, contentDescription = null, tint = GoldAccent)
                        Text("Women Empowerment Zone", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("Women Jobs & Scholarships, Home Business, Freelancing Skills, Legal Rights & Verified Support.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.92f))
                }
            }
        }
        items(ProvincialCatalog.womenResources) { item ->
            Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(item.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = AjrakRed, fontWeight = FontWeight.Bold)
                    ProvincialRtlText(if (lang == ProvincialLang.SD) item.titleSd else item.titleEn, lang == ProvincialLang.SD, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldDark)
                    ProvincialRtlText(if (lang == ProvincialLang.SD) item.descriptionSd else item.descriptionEn, lang == ProvincialLang.SD, style = MaterialTheme.typography.bodySmall)
                    Surface(shape = RoundedCornerShape(8.dp), color = EmeraldLightContainer) {
                        Text(item.actionInfo, style = MaterialTheme.typography.labelSmall, color = EmeraldDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
        item { Text("Relevant Jobs & Scholarships (${womenOpps.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark) }
        items(womenOpps.take(8), key = { it.id }) { opp ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(opp.titleEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text("${opp.organizationEn} • ${opp.locationEn} • Last date: ${opp.lastDate}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun LivestockCareTab(
    lang: ProvincialLang,
    onRunAi: suspend (domain: String, prompt: String) -> Result<String>
) {
    val scope = rememberCoroutineScope()
    val speak = rememberProvincialTts()

    var query by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf("") }

    var animalsCount by remember { mutableStateOf("5") }
    var dailyMilkPerAnimal by remember { mutableStateOf("8") }
    var milkPrice by remember { mutableStateOf("180") }
    var feedCostPerDay by remember { mutableStateOf("4500") }

    val dailyRev = (animalsCount.toDoubleOrNull() ?: 0.0) * (dailyMilkPerAnimal.toDoubleOrNull() ?: 0.0) * (milkPrice.toDoubleOrNull() ?: 0.0)
    val dailyNet = dailyRev - (feedCostPerDay.toDoubleOrNull() ?: 0.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Pets, contentDescription = null, tint = GoldAccent)
                        Text("Livestock & Poultry Care", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("AI Animal Health Assistant, Dairy/Poultry Guides, Vaccination Reminders, Vet Hospitals & Profit Calculator.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI Animal Health Assistant", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    ProvincialDisclaimerBanner("Veterinary Disclaimer: Preliminary guidance only. Consult a qualified Vet Doctor before administering injections, antibiotics, or vaccines.")
                    OutlinedTextField(query, { query = it }, label = { Text("Describe animal type & symptoms (e.g., goat cough, cow milk drop)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            scope.launch {
                                aiBusy = true
                                onRunAi("Livestock", query).onSuccess { aiResult = it }.onFailure { aiResult = "Error: ${it.localizedMessage}" }
                                aiBusy = false
                            }
                        },
                        enabled = !aiBusy && query.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldAccent)
                        Spacer(Modifier.width(6.dp))
                        Text("Ask Animal Health AI")
                    }
                    if (aiBusy) ProvincialSkeleton("Analyzing livestock guidance...")
                    if (aiResult.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            ProvincialSourceBadge(false, "AI Vet Advisory")
                            ProvincialListenButton("Listen") { speak(aiResult, lang) }
                        }
                        ProvincialRtlText(aiResult, lang.isRtl, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dairy Farm Daily Profit Calculator", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(animalsCount, { animalsCount = it.filter(Char::isDigit) }, label = { Text("Milking Animals") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(dailyMilkPerAnimal, { dailyMilkPerAnimal = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Liters/Animal") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(milkPrice, { milkPrice = it.filter(Char::isDigit) }, label = { Text("PKR / Liter") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(feedCostPerDay, { feedCostPerDay = it.filter(Char::isDigit) }, label = { Text("Total Feed PKR/day") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = if (dailyNet >= 0) EmeraldLightContainer else Color(0xFFFFF1F0), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Daily Milk Sales: PKR ${dailyRev.toInt()} • Est. Daily Net: PKR ${dailyNet.toInt()} (Monthly: PKR ${(dailyNet * 30).toInt()})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (dailyNet >= 0) EmeraldDark else AjrakRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
        items(ProvincialCatalog.livestockGuides, key = { it.id }) { g ->
            Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ProvincialRtlText(if (lang == ProvincialLang.SD) "${g.animalSd} (${g.animalEn})" else g.animalEn, lang == ProvincialLang.SD, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldDark)
                    ProvincialRtlText(if (lang == ProvincialLang.SD) g.careTipsSd else g.careTipsEn, lang == ProvincialLang.SD, style = MaterialTheme.typography.bodySmall)
                    Text("Vaccination: ${g.vaccinationSchedule}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                    Text("Warning Signs: ${g.emergencySignEn}", style = MaterialTheme.typography.labelSmall, color = AjrakRed)
                }
            }
        }
        item { Text("Veterinary Hospital Directory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark) }
        items(ProvincialCatalog.vetHospitals) { v ->
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(v.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text("${v.district} • ${v.address} • ${v.phone}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
