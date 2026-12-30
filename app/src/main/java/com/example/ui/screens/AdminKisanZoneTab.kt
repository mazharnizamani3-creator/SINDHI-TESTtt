package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.kisan.data.KisanAnnouncement
import com.example.kisan.data.KisanCommunityPost
import com.example.kisan.data.KisanComplaint
import com.example.kisan.data.KisanDistricts
import com.example.kisan.data.KisanRepository
import com.example.kisan.data.MandiDateHelper
import com.example.kisan.data.MandiRateRecord
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.launch

@Composable
fun AdminKisanZoneTab(
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val repo = remember(context) { KisanRepository(context) }
    val scope = rememberCoroutineScope()

    var rates by remember { mutableStateOf<List<MandiRateRecord>>(emptyList()) }
    var announcements by remember { mutableStateOf<List<KisanAnnouncement>>(emptyList()) }
    var posts by remember { mutableStateOf<List<KisanCommunityPost>>(emptyList()) }
    var complaints by remember { mutableStateOf<List<KisanComplaint>>(emptyList()) }
    var activeSubTab by remember { mutableStateOf("Mandi Rates") }

    fun reload() {
        scope.launch {
            rates = repo.loadMandiRates()
            announcements = repo.loadAnnouncements()
            posts = repo.loadCommunityPosts()
            complaints = repo.loadComplaints()
        }
    }

    LaunchedEffect(Unit) { reload() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(shape = RoundedCornerShape(16.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Agriculture, contentDescription = null, tint = GoldAccent)
                    Column {
                        Text("Advanced Kisan Zone Manager", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Active Market Day (7 AM PKT): ${MandiDateHelper.currentActiveDateKey()}", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                    }
                }
                IconButton(onClick = { reload() }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = Color.White)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Mandi Rates", "Announcements", "Moderation (${posts.count { it.reportsCount > 0 }})", "Complaints (${complaints.size})").forEach { label ->
                FilterChip(
                    selected = activeSubTab == label,
                    onClick = { activeSubTab = label },
                    label = { Text(label) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        when {
            activeSubTab.startsWith("Mandi") -> {
                var district by remember { mutableStateOf("Badin") }
                var cropEn by remember { mutableStateOf("") }
                var cropSd by remember { mutableStateOf("") }
                var category by remember { mutableStateOf("Crop") }
                var unit by remember { mutableStateOf("40 kg") }
                var minP by remember { mutableStateOf("") }
                var maxP by remember { mutableStateOf("") }
                var modalP by remember { mutableStateOf("") }
                var source by remember { mutableStateOf("District Market Committee") }
                var verified by remember { mutableStateOf(true) }

                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Publish Daily Mandi Rate (${MandiDateHelper.currentActiveDateKey()})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            KisanDistricts.all.forEach { d ->
                                FilterChip(selected = district == d.nameEn, onClick = { district = d.nameEn }, label = { Text(d.nameEn) }, modifier = Modifier.height(48.dp))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Crop", "Vegetable", "Fruit").forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) }, modifier = Modifier.height(48.dp))
                            }
                        }
                        OutlinedTextField(value = cropEn, onValueChange = { cropEn = it }, label = { Text("Crop Name (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = cropSd, onValueChange = { cropSd = it }, label = { Text("Crop Name (Sindhi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = minP, onValueChange = { minP = it.filter(Char::isDigit) }, label = { Text("Min PKR") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = modalP, onValueChange = { modalP = it.filter(Char::isDigit) }, label = { Text("Modal PKR") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = maxP, onValueChange = { maxP = it.filter(Char::isDigit) }, label = { Text("Max PKR") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit (40 kg / 100 kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Source Label") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Official Verified Source", style = MaterialTheme.typography.bodySmall)
                            Switch(checked = verified, onCheckedChange = { verified = it })
                        }
                        Button(
                            onClick = {
                                val minV = minP.toIntOrNull() ?: 0
                                val maxV = maxP.toIntOrNull() ?: minV
                                val modV = modalP.toIntOrNull() ?: ((minV + maxV) / 2)
                                scope.launch {
                                    repo.saveMandiRate(
                                        MandiRateRecord(
                                            district = district,
                                            cropNameEn = cropEn,
                                            cropNameSd = cropSd,
                                            category = category,
                                            unitLabel = unit.ifBlank { "40 kg" },
                                            minPricePkr = minV,
                                            maxPricePkr = maxV,
                                            modalPricePkr = modV,
                                            dateKey = MandiDateHelper.currentActiveDateKey(),
                                            sourceLabel = source,
                                            isOfficialVerified = verified
                                        )
                                    ).onSuccess {
                                        onToast("Published Mandi rate for $cropEn ($district).")
                                        cropEn = ""; cropSd = ""; minP = ""; maxP = ""; modalP = ""
                                        reload()
                                    }.onFailure { onToast(it.localizedMessage ?: "Failed to save rate.") }
                                }
                            },
                            enabled = cropEn.isNotBlank() && (modalP.isNotBlank() || minP.isNotBlank()),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Publish Mandi Rate")
                        }
                    }
                }

                Text("Stored Mandi Rates (${rates.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                rates.take(30).forEach { r ->
                    Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${r.district} • ${r.cropNameEn} (${r.dateKey})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("Min ${r.minPricePkr} / Modal ${r.modalPricePkr} / Max ${r.maxPricePkr} PKR • ${r.unitLabel}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        repo.deleteMandiRate(r.id)
                                        onToast("Deleted rate.")
                                        reload()
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete rate", tint = AjrakRed)
                            }
                        }
                    }
                }
            }

            activeSubTab.startsWith("Announcements") -> {
                var cat by remember { mutableStateOf("CanalWater") }
                var titleEn by remember { mutableStateOf("") }
                var titleSd by remember { mutableStateOf("") }
                var bodyEn by remember { mutableStateOf("") }
                var bodySd by remember { mutableStateOf("") }
                var source by remember { mutableStateOf("Sindh Agriculture / Irrigation Dept") }
                var verified by remember { mutableStateOf(true) }

                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Publish Official Announcement / Canal Update", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("CanalWater", "Scheme", "Alert", "News").forEach { c ->
                                FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) }, modifier = Modifier.height(48.dp))
                            }
                        }
                        OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = titleSd, onValueChange = { titleSd = it }, label = { Text("Title (Sindhi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("Details (English)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = bodySd, onValueChange = { bodySd = it }, label = { Text("Details (Sindhi)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Official Source") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Official Verified Badge", style = MaterialTheme.typography.bodySmall)
                            Switch(checked = verified, onCheckedChange = { verified = it })
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    repo.saveAnnouncement(
                                        KisanAnnouncement(
                                            category = cat,
                                            titleEn = titleEn,
                                            titleSd = titleSd,
                                            bodyEn = bodyEn,
                                            bodySd = bodySd,
                                            sourceLabel = source,
                                            isOfficialVerified = verified,
                                            active = true
                                        )
                                    ).onSuccess {
                                        onToast("Announcement published.")
                                        titleEn = ""; titleSd = ""; bodyEn = ""; bodySd = ""
                                        reload()
                                    }.onFailure { onToast(it.localizedMessage ?: "Failed.") }
                                }
                            },
                            enabled = titleEn.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Publish Announcement")
                        }
                    }
                }

                Text("Note: Upload Kisan Academy videos directly inside the Library tab using category/title containing 'Kisan' or 'Crop'.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                announcements.forEach { a ->
                    Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${a.category} • ${a.titleEn}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(a.bodyEn, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        repo.deleteAnnouncement(a.id)
                                        onToast("Deleted announcement.")
                                        reload()
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = AjrakRed)
                            }
                        }
                    }
                }
            }

            activeSubTab.startsWith("Moderation") -> {
                val flaggedFirst = posts.sortedByDescending { it.reportsCount }
                if (flaggedFirst.isEmpty()) {
                    Text("No community posts to moderate.", style = MaterialTheme.typography.bodyMedium)
                }
                flaggedFirst.forEach { p ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (p.reportsCount > 0) Color(0xFFFFF1F0) else CreamCard,
                        border = BorderStroke(1.dp, if (p.reportsCount > 0) AjrakRed else CreamOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${p.authorName} (${p.district}) • Reports: ${p.reportsCount}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(p.questionText, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        repo.deleteCommunityPost(p.id)
                                        onToast("Post removed.")
                                        reload()
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove post", tint = AjrakRed)
                            }
                        }
                    }
                }
            }

            else -> {
                if (complaints.isEmpty()) {
                    Text("No farmer complaints submitted yet.", style = MaterialTheme.typography.bodyMedium)
                }
                complaints.forEach { c ->
                    Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${c.category} • ${c.subject}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            Text("${c.farmerName} • ${c.district} • ${c.contactPhone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider(color = CreamOutline)
                            Text(c.details, style = MaterialTheme.typography.bodySmall)
                            Surface(shape = RoundedCornerShape(50), color = EmeraldLightContainer) {
                                Text(c.status, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
