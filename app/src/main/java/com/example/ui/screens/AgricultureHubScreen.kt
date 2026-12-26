package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.CropDiseaseScannerClient
import com.example.data.DiseaseScanReport
import com.example.data.PricingFeatureItem
import com.example.data.SindhCropCatalog
import com.example.data.SindhCropInfo
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.components.SmartSectionHeader
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

@Composable
fun AgricultureHubScreen(
    language: AppLanguage,
    feature: PricingFeatureItem? = null,
    crops: List<SindhCropInfo> = SindhCropCatalog.defaultCrops,
    geminiApiKey: String = "",
    autoLaunchScanner: Boolean = false,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenDiseaseGuide: () -> Unit = {},
    onUpgradeClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scannerClient = remember { CropDiseaseScannerClient() }

    var selectedCrop by remember { mutableStateOf<SindhCropInfo?>(null) }
    var activeReport by remember { mutableStateOf<DiseaseScanReport?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var scanHintCrop by remember { mutableStateOf("") }

    BackHandler(enabled = activeReport != null || selectedCrop != null) {
        if (activeReport != null) activeReport = null
        else selectedCrop = null
    }

    fun runScan(base64: String, bitmap: Bitmap, cropHint: String) {
        capturedBitmap = bitmap
        scanError = null
        activeReport = null
        isScanning = true
        scope.launch {
            try {
                val report = scannerClient.scanCropImage(
                    apiKey = geminiApiKey,
                    jpegBase64 = base64,
                    cropHintEn = cropHint,
                    language = language
                )
                activeReport = report
            } catch (e: Exception) {
                scanError = e.localizedMessage ?: "Failed to analyze crop photo."
            } finally {
                isScanning = false
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val (bmp, b64) = scannerClient.loadCompressedJpegBase64(context, uri)
                    runScan(b64, bmp, scanHintCrop)
                } catch (e: Exception) {
                    scanError = e.localizedMessage ?: "Failed to read image."
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            runScan(b64, bitmap, scanHintCrop)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            scanError = if (language == AppLanguage.SINDHI) {
                "ڪيمرا جي اجازت گهربل آهي. اوهان گيلري مان به فوٽو اپ لوڊ ڪري سگهو ٿا."
            } else {
                "Camera permission is required. You can also upload a photo from your gallery."
            }
        }
    }

    val launchCamera: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) cameraLauncher.launch(null)
        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val launchGallery: () -> Unit = {
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(autoLaunchScanner) {
        if (autoLaunchScanner && activeReport == null && !isScanning) {
            // Keep UI ready right on the scanner card without unexpected permission popup
        }
    }

    val currentReport = activeReport
    if (currentReport != null) {
        DiseaseReportDetailView(
            report = currentReport,
            photoBitmap = capturedBitmap,
            onBack = { activeReport = null },
            onScanAnother = {
                activeReport = null
                launchGallery()
            }
        )
        return
    }

    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val horizontalCrops = remember(crops) {
        val priority = listOf("rice", "wheat", "cotton", "sugarcane")
        val picked = priority.mapNotNull { key ->
            crops.firstOrNull { it.nameEn.lowercase().contains(key) || it.id.lowercase().contains(key) }
        }
        (picked + crops).distinctBy { it.id }.take(6)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Curved Emerald Header: Smart Kisan / سمارٽ هاري
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
            color = EmeraldPrimary,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary))
                    )
                    .padding(top = statusTopPadding + 6.dp, start = 6.dp, end = 12.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("farmer_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4ADE80).copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = null,
                        tint = Color(0xFF86EFAC),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    EnglishText(
                        text = "Smart Kisan",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = "سمارٽ هاري",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Alerts and Settings",
                        tint = Color.White
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Crop Disease Guide / Kisan Bachao Quick Entry Card
            item {
                Surface(
                    onClick = onOpenDiseaseGuide,
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFA94339),
                    border = BorderStroke(1.5.dp, GoldBright),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("smart_kisan_open_disease_guide")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HealthAndSafety,
                                contentDescription = "Crop Disease Guide",
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            EnglishText(
                                text = "Crop Disease Guide / Kisan Bachao",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            SindhiText(
                                text = "فصلن جون بيماريون • دوائن تي فضول خرچ کان بچو",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFF0B8),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Guide",
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // FLAGSHIP AI CROP DISEASE SCANNER BANNER CARD
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    shadowElevation = 5.dp
                ) {
                    Column {
                        // Vibrant lush green field banner header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF65B34A), Color(0xFF2D8A3E), Color(0xFF14532D))
                                    )
                                )
                        ) {
                            AsyncImage(
                                model = horizontalCrops.firstOrNull { it.localDrawableRes != null }?.localDrawableRes,
                                contentDescription = "Lush crop field",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF14532D).copy(alpha = 0.25f), Color(0xFF0B4F3A).copy(alpha = 0.65f))
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(100),
                                color = Color.Black.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                EnglishText(
                                    text = "Gemini Vision AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            EnglishText(
                                text = "AI Crop Disease Scanner",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            EnglishText(
                                text = "Snap a leaf photo & get instant results",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            SindhiText(
                                text = "بيمار پن يا فصل جو صاف فوٽو وٺو ۽ فوري علاج ڄاڻو",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        scanHintCrop = selectedCrop?.nameEn.orEmpty()
                                        launchCamera()
                                    },
                                    enabled = !isScanning,
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(50.dp)
                                        .testTag("farmer_camera_scan_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    EnglishText(
                                        text = "Scan Now",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        scanHintCrop = selectedCrop?.nameEn.orEmpty()
                                        launchGallery()
                                    },
                                    enabled = !isScanning,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("farmer_gallery_scan_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    EnglishText(
                                        text = "Gallery",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (isScanning) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EmeraldPrimary.copy(alpha = 0.10f))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = EmeraldPrimary,
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    SindhiText(
                                        text = "فوٽو جي جاچ جاري آهي...",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldPrimary
                                    )
                                }
                            }

                            if (scanError != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFF7F1D1D).copy(alpha = 0.9f),
                                    border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.6f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        EnglishText(
                                            text = scanError.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFFEE2E2)
                                        )
                                        if (geminiApiKey.isBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Button(
                                                onClick = onOpenSettings,
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color.White,
                                                    contentColor = Color(0xFF7F1D1D)
                                                ),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                EnglishText("Open Settings", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // HORIZONTAL MAJOR CROPS ROW (Rice | Wheat | Cotton | Sugarcane)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EnglishText(
                        text = "Major Crops",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedCrop = crops.firstOrNull() }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        EnglishText(
                            text = "View All",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(horizontalCrops, key = { "mini_${it.id}" }) { crop ->
                        val accent = Color(crop.accentColorHex)
                        Surface(
                            modifier = Modifier
                                .width(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedCrop = crop }
                                .testTag("kisan_quick_crop_${crop.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            shadowElevation = 2.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(84.dp)
                                        .background(accent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = crop.localDrawableRes ?: crop.imageUrl,
                                        contentDescription = crop.nameEn,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                EnglishText(
                                    text = crop.nameEn.substringBefore(" "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Full Crop Guides List
            item {
                SmartSectionHeader(
                    icon = Icons.Rounded.Eco,
                    titleEn = "Sindh Crop Guides (${crops.size})",
                    titleSd = "سنڌ جون اهم فصلون ۽ رهنمائي",
                    accentColor = EmeraldPrimary
                )
            }

        // Crop cards
        items(crops, key = { it.id }) { crop ->
            CropGuideCard(
                crop = crop,
                expanded = selectedCrop?.id == crop.id,
                onToggleExpand = {
                    selectedCrop = if (selectedCrop?.id == crop.id) null else crop
                },
                onOpenDiseaseGuide = { report ->
                    capturedBitmap = null
                    activeReport = report
                },
                onScanThisCrop = {
                    scanHintCrop = crop.nameEn
                    launchCamera()
                }
            )
        }
    }
    }
}

@Composable
private fun CropGuideCard(
    crop: SindhCropInfo,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenDiseaseGuide: (DiseaseScanReport) -> Unit,
    onScanThisCrop: () -> Unit
) {
    val accent = Color(crop.accentColorHex)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("crop_card_${crop.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (expanded) 1.6.dp else 1.dp, accent.copy(alpha = if (expanded) 0.7f else 0.25f)),
        shadowElevation = if (expanded) 6.dp else 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .background(accent.copy(alpha = 0.14f))
            ) {
                AsyncImage(
                    model = crop.localDrawableRes ?: crop.imageUrl,
                    contentDescription = crop.nameEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    SindhiText(
                        text = crop.nameSd,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    EnglishText(
                        text = crop.nameEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(100),
                    color = accent.copy(alpha = 0.92f)
                ) {
                    EnglishText(
                        text = if (expanded) "Hide Guide" else "View Guide",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SindhiText(
                    text = crop.summarySd,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                EnglishText(
                    text = crop.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Quick icon specs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CropFactChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.WbSunny,
                        textSd = crop.seasonSd,
                        tint = Color(0xFFD97706)
                    )
                    CropFactChip(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.WaterDrop,
                        textSd = crop.waterSd,
                        tint = Color(0xFF0284C7)
                    )
                }

                if (expanded) {
                    CropFactChip(
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Terrain,
                        textSd = crop.soilSd,
                        tint = Color(0xFF78350F)
                    )

                    if (crop.commonDiseases.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SindhiText(
                            text = "عام بيماريون ۽ علاج",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFFB91C1C),
                            fontWeight = FontWeight.Bold
                        )
                        crop.commonDiseases.forEach { disease ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenDiseaseGuide(disease) },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFEF2F2),
                                border = BorderStroke(1.dp, Color(0xFFFECACA))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BugReport,
                                        contentDescription = null,
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        SindhiText(
                                            text = disease.diseaseNameSd,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFF7F1D1D),
                                            fontWeight = FontWeight.Bold
                                        )
                                        EnglishText(
                                            text = disease.diseaseNameEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF991B1B)
                                        )
                                    }
                                    EnglishText(
                                        text = "Open Report",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFDC2626),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onScanThisCrop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        EnglishText(
                            text = "Scan ${crop.nameEn} Photo",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CropFactChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    textSd: String,
    tint: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            SindhiText(
                text = textSd,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiseaseReportDetailView(
    report: DiseaseScanReport,
    photoBitmap: Bitmap? = null,
    onBack: () -> Unit,
    onScanAnother: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = EmeraldPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    EnglishText(
                        text = "Disease Identification Report",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = "فصل جي بيماري جي مڪمل رپورٽ",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Photo preview + Disease Title Header Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF7F1D1D),
                shadowElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (photoBitmap != null) {
                        Image(
                            bitmap = photoBitmap.asImageBitmap(),
                            contentDescription = "Scanned crop photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            EnglishText(
                                text = report.cropNameEn.ifBlank { "Crop Analysis" },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (report.confidenceLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(100),
                                color = GoldAccent
                            ) {
                                EnglishText(
                                    text = "Confidence: ${report.confidenceLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SindhiText(
                        text = report.diseaseNameSd,
                        style = MaterialTheme.typography.headlineSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    EnglishText(
                        text = report.diseaseNameEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 1. Similar-Looking Diseases
        if (report.similarDiseases.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Compare, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                EnglishText("Similar-Looking Diseases", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                SindhiText("هڪجهڙيون نظر ايندڙ ٻيون بيماريون", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD97706))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            report.similarDiseases.forEach { sim ->
                                Surface(
                                    shape = RoundedCornerShape(100),
                                    color = Color(0xFFFFFBEB),
                                    border = BorderStroke(1.dp, Color(0xFFFCD34D))
                                ) {
                                    EnglishText(
                                        text = sim,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF78350F),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Complete Identification Details (Symptoms)
        item {
            ReportDetailSectionCard(
                icon = Icons.Rounded.BugReport,
                titleEn = "Identification Details (Symptoms)",
                titleSd = "سڃاڻپ جون مڪمل نشانيون",
                bodySd = report.identificationDetailsSd,
                bodyEn = report.identificationDetailsEn,
                accentColor = Color(0xFF0284C7)
            )
        }

        // 3. Impact / Loss on the Crop
        item {
            ReportDetailSectionCard(
                icon = Icons.Rounded.Warning,
                titleEn = "Impact & Crop Loss",
                titleSd = "فصل تي اثر ۽ نقصان",
                bodySd = report.impactLossSd,
                bodyEn = report.impactLossEn,
                accentColor = Color(0xFFEA580C)
            )
        }

        // 4. Main Cause
        item {
            ReportDetailSectionCard(
                icon = Icons.Rounded.Science,
                titleEn = "Main Cause",
                titleSd = "بيماري جو بنيادي سبب",
                bodySd = report.mainCauseSd,
                bodyEn = report.mainCauseEn,
                accentColor = Color(0xFF7C3AED)
            )
        }

        // 5. Treatment / Pesticides
        item {
            ReportDetailSectionCard(
                icon = Icons.Rounded.LocalHospital,
                titleEn = "Treatment & Pesticides",
                titleSd = "علاج، دوائون ۽ اسپري جو مقدار",
                bodySd = report.treatmentPesticidesSd,
                bodyEn = report.treatmentPesticidesEn,
                accentColor = Color(0xFFDC2626)
            )
        }

        // 6. Organic / Medicine-Free Prevention
        item {
            ReportDetailSectionCard(
                icon = Icons.Rounded.HealthAndSafety,
                titleEn = "Organic / Medicine-Free Prevention",
                titleSd = "بنا دوائي جي فصل کي بچائڻ جا قدرتي طريقا",
                bodySd = report.organicPreventionSd,
                bodyEn = report.organicPreventionEn,
                accentColor = Color(0xFF15803D)
            )
        }

        item {
            Button(
                onClick = onScanAnother,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                EnglishText(
                    text = "Scan Another Photo",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ReportDetailSectionCard(
    icon: ImageVector,
    titleEn: String,
    titleSd: String,
    bodySd: String,
    bodyEn: String,
    accentColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    EnglishText(
                        text = titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        color = accentColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                    SindhiText(
                        text = titleSd,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (bodySd.isNotBlank()) {
                SindhiText(
                    text = bodySd,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (bodyEn.isNotBlank()) {
                EnglishText(
                    text = bodyEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
