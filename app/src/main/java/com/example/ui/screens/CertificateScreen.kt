package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CertificateExporter
import com.example.data.WinnerCertificateRecord
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.components.EnglishText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class CertificatePalette(
    val outerBorder: Color,
    val innerBorder: Color,
    val headerGradientStart: Color,
    val headerGradientEnd: Color,
    val surfaceBg: Color,
    val metallicLight: Color,
    val metallicMid: Color,
    val metallicDark: Color,
    val ribbonBg: Color,
    val ribbonText: Color,
    val tierLabel: String
)

private fun paletteForPosition(position: Int): CertificatePalette = when (position) {
    1 -> CertificatePalette(
        outerBorder = Color(0xFFD4AF37),
        innerBorder = Color(0xFF0B4F3A),
        headerGradientStart = Color(0xFF073B2B),
        headerGradientEnd = Color(0xFF0B4F3A),
        surfaceBg = Color(0xFFFFFCF3),
        metallicLight = Color(0xFFF6DF85),
        metallicMid = Color(0xFFD4AF37),
        metallicDark = Color(0xFF8C6B14),
        ribbonBg = Color(0xFFD4AF37),
        ribbonText = Color(0xFF073B2B),
        tierLabel = "1ST PLACE • GOLD HONORS"
    )
    2 -> CertificatePalette(
        outerBorder = Color(0xFF8F99A3),
        innerBorder = Color(0xFF1E3A34),
        headerGradientStart = Color(0xFF23323C),
        headerGradientEnd = Color(0xFF3E5260),
        surfaceBg = Color(0xFFF7FAFC),
        metallicLight = Color(0xFFE6EDF2),
        metallicMid = Color(0xFF9AA7B2),
        metallicDark = Color(0xFF4F5D68),
        ribbonBg = Color(0xFF8F99A3),
        ribbonText = Color(0xFFFFFFFF),
        tierLabel = "2ND PLACE • SILVER ACHIEVEMENT"
    )
    else -> CertificatePalette(
        outerBorder = Color(0xFFA97142),
        innerBorder = Color(0xFF6B3E1E),
        headerGradientStart = Color(0xFF3A2516),
        headerGradientEnd = Color(0xFF0B4F3A),
        surfaceBg = Color(0xFFFBF6F0),
        metallicLight = Color(0xFFE2BA91),
        metallicMid = Color(0xFFB87333),
        metallicDark = Color(0xFF6B3E1E),
        ribbonBg = Color(0xFFA97142),
        ribbonText = Color(0xFFFFFFFF),
        tierLabel = "3RD PLACE • BRONZE DISTINCTION"
    )
}

@Composable
fun CertificateScreen(
    record: WinnerCertificateRecord?,
    onBack: () -> Unit,
    onToast: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isBusy by remember { mutableStateOf(false) }

    val pngLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        val target = record
        if (uri != null && target != null) {
            isBusy = true
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    CertificateExporter.exportPngToUri(context, uri, target)
                }
                isBusy = false
                onToast(if (ok) "Certificate PNG saved!" else "Could not save certificate PNG.")
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val target = record
        if (uri != null && target != null) {
            isBusy = true
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    CertificateExporter.exportPdfToUri(context, uri, target)
                }
                isBusy = false
                onToast(if (ok) "Certificate PDF saved!" else "Could not save certificate PDF.")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .testTag("certificate_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary)))
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("certificate_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        EnglishText(
                            text = "Winner Certificate",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        EnglishText(
                            text = record?.positionLabel?.ifBlank { "Official Honor" } ?: "Verification",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                AjrakBorderStrip(height = 8.dp, backgroundColor = EmeraldDark, accentColor = GoldBright)
            }
        }

        if (record == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(48.dp)
                        )
                        EnglishText(
                            text = "Certificate Not Found",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        EnglishText(
                            text = "This certificate link may belong to another device or results have not yet been published. Please check back after the official announcement.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4F5B56),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("certificate_empty_back_button")
                        ) {
                            EnglishText("Go Back", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return@Column
        }

        val palette = remember(record.position) { paletteForPosition(record.position) }
        val appName = stringResource(R.string.app_name)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Certificate Preview Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surfaceBg),
                border = BorderStroke(4.dp, palette.outerBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("winner_certificate_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .border(1.5.dp, palette.innerBorder, RoundedCornerShape(14.dp))
                ) {
                    // Subtle ornamental corner filigree lines
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val inset = 14.dp.toPx()
                        val arm = 24.dp.toPx()
                        val c = palette.metallicMid.copy(alpha = 0.7f)
                        val stroke = 2.dp.toPx()
                        // Top-left
                        drawLine(c, Offset(inset, inset), Offset(inset + arm, inset), stroke)
                        drawLine(c, Offset(inset, inset), Offset(inset, inset + arm), stroke)
                        // Top-right
                        drawLine(c, Offset(size.width - inset, inset), Offset(size.width - inset - arm, inset), stroke)
                        drawLine(c, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), stroke)
                        // Bottom-left
                        drawLine(c, Offset(inset, size.height - inset), Offset(inset + arm, size.height - inset), stroke)
                        drawLine(c, Offset(inset, size.height - inset), Offset(inset, size.height - inset - arm), stroke)
                        // Bottom-right
                        drawLine(c, Offset(size.width - inset, size.height - inset), Offset(size.width - inset - arm, size.height - inset), stroke)
                        drawLine(c, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - arm), stroke)
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Metallic Header Strip
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.headerGradientStart, palette.headerGradientEnd)
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.smart_sindh_icon),
                                    contentDescription = appName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .border(1.8.dp, palette.metallicLight, CircleShape)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(horizontalAlignment = Alignment.Start) {
                                    EnglishText(
                                        text = appName.uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.5.sp),
                                        color = palette.metallicLight,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    EnglishText(
                                        text = "Official Merit & Achievement Award",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }

                        // Position Ribbon
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.ribbonBg,
                            border = BorderStroke(1.dp, palette.metallicLight),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = palette.ribbonText,
                                    modifier = Modifier.size(16.dp)
                                )
                                EnglishText(
                                    text = palette.tierLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = palette.ribbonText,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EnglishText(
                                text = record.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.innerBorder,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            EnglishText(
                                text = "This is proudly presented to",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = Color(0xFF5D6B65),
                                textAlign = TextAlign.Center
                            )

                            EnglishText(
                                text = record.candidateName,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = FontFamily.Serif
                                ),
                                color = EmeraldDark,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            HorizontalDivider(
                                thickness = 1.6.dp,
                                color = palette.metallicMid,
                                modifier = Modifier.fillMaxWidth(0.75f)
                            )

                            EnglishText(
                                text = record.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3E4A45),
                                textAlign = TextAlign.Center
                            )

                            // Test & Score Pill
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.metallicLight.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, palette.metallicMid.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    EnglishText(
                                        text = record.mockTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center
                                    )
                                    EnglishText(
                                        text = "Score: ${record.score} / ${record.totalQuestions}  •  ${record.percentage}%  •  ${record.positionLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.metallicDark,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            // Signatory + Seal + Issue Date Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    EnglishText(
                                        text = "ISSUE DATE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF6B7772),
                                        fontWeight = FontWeight.Bold
                                    )
                                    EnglishText(
                                        text = record.issueDateLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    EnglishText(
                                        text = "ID: ${record.certificateId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AjrakRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(palette.metallicLight, palette.metallicMid, palette.metallicDark)
                                            )
                                        )
                                        .border(1.5.dp, palette.innerBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Verified Official Seal",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    HorizontalDivider(
                                        color = palette.innerBorder,
                                        thickness = 1.dp,
                                        modifier = Modifier.fillMaxWidth(0.9f)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    EnglishText(
                                        text = record.signatoryName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.End
                                    )
                                    EnglishText(
                                        text = "Authorized Signatory",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF6B7772),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic Motivational Remark Card
            if (record.performanceRemark.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EnglishText(
                            text = "Performance Remark",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        EnglishText(
                            text = record.performanceRemark,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF3E4A45)
                        )
                    }
                }
            }

            // Download & Share Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    enabled = !isBusy,
                    onClick = {
                        val safe = record.certificateId.filter { it.isLetterOrDigit() || it == '-' }.ifBlank { "certificate" }
                        pngLauncher.launch("${safe}.png")
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("certificate_download_png_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        EnglishText("Save PNG", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    enabled = !isBusy,
                    onClick = {
                        val safe = record.certificateId.filter { it.isLetterOrDigit() || it == '-' }.ifBlank { "certificate" }
                        pdfLauncher.launch("${safe}.pdf")
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("certificate_download_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    EnglishText("Save PDF", color = EmeraldDark, fontWeight = FontWeight.ExtraBold)
                }
            }

            OutlinedButton(
                enabled = !isBusy,
                onClick = {
                    isBusy = true
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) {
                            CertificateExporter.shareCertificate(context, record, asPdf = true)
                        }
                        isBusy = false
                        if (!ok) onToast("Could not share certificate.")
                    }
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, EmeraldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("certificate_share_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                EnglishText("Share Official Certificate (PDF)", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
