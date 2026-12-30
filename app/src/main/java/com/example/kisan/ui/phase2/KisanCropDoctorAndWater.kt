package com.example.kisan.ui.phase2

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.kisan.data.CropDiagnosisRecord
import com.example.kisan.data.KisanAnnouncement
import com.example.kisan.data.KisanCatalog
import com.example.kisan.data.MandiDateHelper
import com.example.kisan.ui.KisanAsyncState
import com.example.kisan.ui.components.KisanListenButton
import com.example.kisan.ui.components.KisanRetryBanner
import com.example.kisan.ui.components.KisanRtlText
import com.example.kisan.ui.components.KisanSkeletonCard
import com.example.kisan.ui.components.KisanSourceBadge
import com.example.kisan.ui.components.rememberKisanSpeaker
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedSoft
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import java.io.File

@Composable
fun KisanCropDoctorTab(
    isSindhi: Boolean,
    diagnosisState: KisanAsyncState<CropDiagnosisRecord>,
    history: List<CropDiagnosisRecord>,
    onAnalyze: (cropType: String, symptoms: String, photoUri: Uri?) -> Unit
) {
    val context = LocalContext.current
    val speak = rememberKisanSpeaker()

    val cropList = remember { KisanCatalog.cropCalendars.map { it.nameEn } + "Other" }
    var selectedCrop by remember { mutableStateOf(cropList.first()) }
    var symptomsInput by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) selectedPhotoUri = uri }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success -> if (success && tempCameraUri != null) selectedPhotoUri = tempCameraUri }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldAccent)
                        KisanRtlText(
                            text = if (isSindhi) "اي آءِ فصل ڊاڪٽر" else "AI Crop Doctor",
                            isRtl = isSindhi,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    KisanRtlText(
                        text = if (isSindhi) {
                            "متاثر پن، ڦل يا ٽانڊي جي صاف تصوير اپلوڊ ڪريو. هيءَ رڳو شروعاتي اي آءِ راءِ آهي — پڪي تشخيص لاءِ زراعت آفيس يا ليبارٽري سان رابطو ڪريو."
                        } else {
                            "Upload a clear leaf/stem photo and describe visible symptoms. AI returns preliminary possibilities only — confirm severe issues with an Agriculture Extension Lab."
                        },
                        isRtl = isSindhi,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, CreamOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isSindhi) "1. فصل چونڊيو" else "1. Select Crop", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cropList.forEach { crop ->
                            FilterChip(
                                selected = selectedCrop == crop,
                                onClick = { selectedCrop = crop },
                                label = { Text(crop) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLightContainer),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    Text(if (isSindhi) "2. تصوير چونڊيو (ڪئميرا يا گيلري)" else "2. Leaf / Crop Photo (Compressed automatically)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                val dir = File(context.cacheDir, "kisan_photos").apply { mkdirs() }
                                val file = File(dir, "crop_${System.currentTimeMillis()}.jpg")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                tempCameraUri = uri
                                cameraLauncher.launch(uri)
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("crop_doctor_camera_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Take photo", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Camera")
                        }
                        OutlinedButton(
                            onClick = {
                                galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("crop_doctor_gallery_btn")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Choose photo", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gallery")
                        }
                    }

                    selectedPhotoUri?.let { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = "Selected crop photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }

                    OutlinedTextField(
                        value = symptomsInput,
                        onValueChange = { symptomsInput = it },
                        label = { Text(if (isSindhi) "علامتون لکو (مثال: پيلا داغ، پن مروڙ)" else "Describe visible symptoms (e.g., yellow spots, leaf curl)") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("crop_doctor_symptoms_input")
                    )

                    Button(
                        onClick = { onAnalyze(selectedCrop, symptomsInput.ifBlank { "Visible discoloration/spots on leaf." }, selectedPhotoUri) },
                        enabled = diagnosisState !is KisanAsyncState.Loading && (selectedPhotoUri != null || symptomsInput.isNotBlank()),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("crop_doctor_analyze_btn")
                    ) {
                        Icon(Icons.Rounded.Science, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isSindhi) "فصل جي جانچ ڪريو" else "Analyze Crop Health", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            when (diagnosisState) {
                is KisanAsyncState.Loading -> KisanSkeletonCard(diagnosisState.label)
                is KisanAsyncState.Error -> KisanRetryBanner(
                    message = diagnosisState.message,
                    onRetry = { onAnalyze(selectedCrop, symptomsInput.ifBlank { "Visible issue on crop." }, selectedPhotoUri) }
                )
                is KisanAsyncState.Success -> DiagnosisResultCard(
                    record = diagnosisState.data,
                    isSindhi = isSindhi,
                    onListen = {
                        val r = diagnosisState.data
                        val txt = if (isSindhi) {
                            "${r.possibleIssueSd}. علاج: ${r.treatmentSd}. ليبارٽري مشورو: ${r.whenToVisitLabSd}"
                        } else {
                            "${r.possibleIssueEn}. Suggested guidance: ${r.treatmentEn}. Lab note: ${r.whenToVisitLabEn}"
                        }
                        speak(txt, isSindhi)
                    }
                )
                KisanAsyncState.Idle -> Unit
            }
        }

        if (history.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = EmeraldPrimary)
                    Text(
                        text = if (isSindhi) "اڳيون جانچ رپورٽون" else "Saved Diagnosis History (${history.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark
                    )
                }
            }
            items(history.take(8), key = { it.id }) { rec ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, CreamOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${rec.cropType}: ${rec.possibleIssueEn}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark, modifier = Modifier.weight(1f))
                            Text(MandiDateHelper.formatUpdatedLabel(rec.createdAt).take(11), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        KisanRtlText(
                            text = if (isSindhi) rec.treatmentSd.ifBlank { rec.treatmentEn } else rec.treatmentEn,
                            isRtl = isSindhi && rec.treatmentSd.isNotBlank(),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosisResultCard(
    record: CropDiagnosisRecord,
    isSindhi: Boolean,
    onListen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.5.dp, GoldAccent),
        modifier = Modifier.fillMaxWidth().testTag("crop_doctor_result_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                KisanSourceBadge(isOfficialVerified = false, label = record.confidenceLabel.ifBlank { "Preliminary AI Assessment" })
                KisanListenButton(label = if (isSindhi) "ٻڌو" else "Listen", onClick = onListen)
            }
            KisanRtlText(
                text = if (isSindhi && record.possibleIssueSd.isNotBlank()) record.possibleIssueSd else record.possibleIssueEn,
                isRtl = isSindhi && record.possibleIssueSd.isNotBlank(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = EmeraldDark
            )
            if (record.symptomsEn.isNotBlank()) {
                Text("Observed / Possible Symptoms: ${record.symptomsEn}", style = MaterialTheme.typography.bodySmall)
            }
            if (record.causesEn.isNotBlank()) {
                Text("Possible Causes: ${record.causesEn}", style = MaterialTheme.typography.bodySmall)
            }
            HorizontalDivider(color = CreamOutline)
            Text(if (isSindhi) "تجويز ڪيل سنڀال ۽ بچاءُ" else "Recommended Care & Prevention", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
            KisanRtlText(
                text = if (isSindhi && record.treatmentSd.isNotBlank()) record.treatmentSd else record.treatmentEn,
                isRtl = isSindhi && record.treatmentSd.isNotBlank(),
                style = MaterialTheme.typography.bodyMedium
            )
            if (record.preventionSd.isNotBlank() && isSindhi) {
                KisanRtlText(text = record.preventionSd, isRtl = true, style = MaterialTheme.typography.bodySmall, color = EmeraldDark)
            }
            Surface(shape = RoundedCornerShape(12.dp), color = AjrakRedSoft, border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = AjrakRed, modifier = Modifier.size(18.dp))
                    KisanRtlText(
                        text = if (isSindhi && record.whenToVisitLabSd.isNotBlank()) record.whenToVisitLabSd else record.whenToVisitLabEn.ifBlank {
                            "Important: This is a preliminary AI suggestion, not a confirmed lab diagnosis. Verify with an Agriculture Extension officer before chemical spraying."
                        },
                        isRtl = isSindhi && record.whenToVisitLabSd.isNotBlank(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF5A1D17)
                    )
                }
            }
        }
    }
}

@Composable
fun KisanWaterManagementTab(
    isSindhi: Boolean,
    announcements: List<KisanAnnouncement>
) {
    val speak = rememberKisanSpeaker()
    val canalUpdates = remember(announcements) {
        announcements.filter { it.category.equals("CanalWater", ignoreCase = true) || it.titleEn.contains("canal", ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = GoldAccent)
                        KisanRtlText(
                            text = if (isSindhi) "پاڻي جي سنڀال ۽ آبپاشي" else "Water Management & Irrigation",
                            isRtl = isSindhi,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        "Crop-wise water demand, drip irrigation savings, soil moisture checks & live canal updates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Live Canal Water Updates from Firestore
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isSindhi) "نهري پاڻي جون تازيون خبرون" else "Live Canal-Water Updates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        KisanSourceBadge(isOfficialVerified = canalUpdates.isNotEmpty(), label = if (canalUpdates.isNotEmpty()) "Admin Published" else "No Active Notice")
                    }
                    if (canalUpdates.isEmpty()) {
                        Text(
                            "No live canal closure or rotation notices published right now. Verify schedules with Sindh Irrigation Department.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        canalUpdates.forEach { u ->
                            Surface(shape = RoundedCornerShape(10.dp), color = EmeraldLightContainer.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    KisanRtlText(if (isSindhi && u.titleSd.isNotBlank()) u.titleSd else u.titleEn, isRtl = isSindhi && u.titleSd.isNotBlank(), style = MaterialTheme.typography.labelLarge, color = EmeraldDark)
                                    KisanRtlText(if (isSindhi && u.bodySd.isNotBlank()) u.bodySd else u.bodyEn, isRtl = isSindhi && u.bodySd.isNotBlank(), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Soil Moisture & Drip Tips
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tipBody = if (isSindhi) {
                        "هٿ سان نمي چيڪ ڪريو: 4 انچ هيٺان مٽي وٺي مٺ بند ڪريو. جيڪڏهن گولو ٺهي وڃي ته پاڻي موجود آهي. ڊرپ سسٽم ۽ ملچنگ سان 40–60٪ پاڻي بچي ٿو."
                    } else {
                        "Feel Test (4 inches deep): Squeeze a handful of soil. If it holds a loose ball, moisture is adequate — delay irrigation. Drip lines + organic mulching cut water loss by 40–60% in Sindh heat."
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isSindhi) "پاڻي بچائڻ ۽ نمي جي جانچ" else "Soil Moisture & Water-Saving Tips", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark, modifier = Modifier.weight(1f))
                        KisanListenButton(label = if (isSindhi) "ٻڌو" else "Listen", onClick = { speak(tipBody, isSindhi) })
                    }
                    KisanRtlText(text = tipBody, isRtl = isSindhi, style = MaterialTheme.typography.bodySmall)
                    Text("• Irrigate early morning or after 5 PM to limit evaporation.", style = MaterialTheme.typography.bodySmall)
                    Text("• Use laser land leveling to save 25–30% water per acre.", style = MaterialTheme.typography.bodySmall)
                    Text("• Alternate Wetting & Drying (AWD) works well for rice fields.", style = MaterialTheme.typography.bodySmall)
                    Text("• During water shortages, prioritize flowering & grain-filling stages.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Crop-wise Water Requirements
        item {
            Text(
                if (isSindhi) "فصلن موجب پاڻي جي گھرج" else "Crop-Wise Seasonal Water Requirements",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark
            )
        }
        items(KisanCatalog.cropCalendars, key = { it.id }) { crop ->
            Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        KisanRtlText(
                            text = if (isSindhi) "${crop.nameSd} (${crop.nameEn})" else crop.nameEn,
                            isRtl = isSindhi,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldDark
                        )
                        Surface(shape = RoundedCornerShape(50), color = EmeraldLightContainer) {
                            Text(crop.waterReqMm, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                    KisanRtlText(
                        text = if (isSindhi) crop.irrigationScheduleSd else crop.irrigationScheduleEn,
                        isRtl = isSindhi,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
