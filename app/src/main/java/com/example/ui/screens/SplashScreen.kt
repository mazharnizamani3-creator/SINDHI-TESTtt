package com.example.ui.screens

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedDark
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmerald
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    language: AppLanguage,
    onTimeout: () -> Unit
) {
    var started by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "smart_sindh_splash")
    val bowTilt by infiniteTransition.animateFloat(
        initialValue = -1.6f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1650, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bow_tilt"
    )
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_scale"
    )
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1950, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gold_ring"
    )

    val brandAlpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "brand_alpha"
    )
    val illustrationScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.88f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "illustration_scale"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(2500L)
        onTimeout()
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sindhi_welcome_1798216167651)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        EmeraldDark,
                        EmeraldPrimary,
                        RoyalEmerald,
                        EmeraldDark
                    )
                )
            )
    ) {
        // Ajrak corner geometric motifs & warm gold radial halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val haloCenter = Offset(size.width / 2f, size.height * 0.37f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldAccent.copy(alpha = 0.24f),
                        GoldAccent.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = haloCenter,
                    radius = size.minDimension * 0.60f * haloScale
                ),
                radius = size.minDimension * 0.60f * haloScale,
                center = haloCenter
            )
            drawCircle(
                color = GoldBright.copy(alpha = 0.22f),
                radius = size.minDimension * 0.36f * haloScale,
                center = haloCenter,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = AjrakRed.copy(alpha = 0.28f),
                radius = size.minDimension * 0.40f,
                center = haloCenter,
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Top-left Ajrak diagonal corner motif
            drawAjrakCornerMotif(
                originX = 0f,
                originY = 0f,
                dirX = 1f,
                dirY = 1f,
                sizePx = size.minDimension * 0.30f
            )
            // Top-right subtle gold accent corner
            drawAjrakCornerMotif(
                originX = size.width,
                originY = 0f,
                dirX = -1f,
                dirY = 1f,
                sizePx = size.minDimension * 0.22f,
                accentOnly = true
            )
            // Bottom-left Ajrak corner motif
            drawAjrakCornerMotif(
                originX = 0f,
                originY = size.height,
                dirX = 1f,
                dirY = -1f,
                sizePx = size.minDimension * 0.34f
            )
            // Bottom-right Ajrak corner motif
            drawAjrakCornerMotif(
                originX = size.width,
                originY = size.height,
                dirX = -1f,
                dirY = -1f,
                sizePx = size.minDimension * 0.34f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Animated Sindhi welcome graphic + Flagship branding
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(278.dp)
                        .scale(illustrationScale)
                        .graphicsLayer {
                            translationY = floatOffset
                            rotationZ = bowTilt
                            transformOrigin = TransformOrigin(0.5f, 0.92f)
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(GoldBright.copy(alpha = 0.28f), EmeraldPrimary.copy(alpha = 0.85f))
                            )
                        )
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(listOf(GoldBright, AjrakRed, GoldAccent)),
                            shape = CircleShape
                        )
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = R.drawable.img_sindhi_welcome_1798216167651,
                        contentDescription = "Smart Sindh welcoming illustration wearing Ajrak and Sindhi Topi",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Strictly separated English LTR & Sindhi RTL branding
                EnglishText(
                    text = "Smart Sindh",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 38.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(brandAlpha)
                )

                Spacer(modifier = Modifier.height(4.dp))

                SindhiText(
                    text = "سمارٽ سنڌ",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp),
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(brandAlpha)
                )

                Spacer(modifier = Modifier.height(10.dp))

                EnglishText(
                    text = "Knowledge  •  Opportunity  •  Community",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFD6EDE4),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(brandAlpha)
                )
            }

            // Gold circular loading ring + subtle Sindhi welcome line
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(brandAlpha),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 4.dp.toPx()
                        drawArc(
                            color = GoldAccent.copy(alpha = 0.22f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(stroke / 2f, stroke / 2f),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(Color.Transparent, GoldAccent, GoldBright, Color.White)
                            ),
                            startAngle = ringRotation,
                            sweepAngle = 240f,
                            useCenter = false,
                            topLeft = Offset(stroke / 2f, stroke / 2f),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                SindhiText(
                    text = if (language == AppLanguage.SINDHI) {
                        "سنڌ جي تعليم، روزگار ۽ زراعت جو جديد مرڪز"
                    } else {
                        "ڀليڪار — سمارٽ سنڌ"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldBright.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun DrawScope.drawAjrakCornerMotif(
    originX: Float,
    originY: Float,
    dirX: Float,
    dirY: Float,
    sizePx: Float,
    accentOnly: Boolean = false
) {
    val outer = Path().apply {
        moveTo(originX, originY)
        lineTo(originX + dirX * sizePx, originY)
        lineTo(originX, originY + dirY * sizePx)
        close()
    }
    if (!accentOnly) {
        drawPath(outer, color = AjrakRedDark.copy(alpha = 0.42f))
    }

    val bands = listOf(0.86f, 0.66f, 0.44f)
    bands.forEachIndexed { idx, frac ->
        val p1 = Offset(originX + dirX * (sizePx * frac), originY)
        val p2 = Offset(originX, originY + dirY * (sizePx * frac))
        drawLine(
            color = if (idx == 0) GoldBright.copy(alpha = 0.45f) else AjrakRed.copy(alpha = 0.55f),
            start = p1,
            end = p2,
            strokeWidth = if (idx == 0) 2.2.dp.toPx() else 1.4.dp.toPx()
        )
    }

    // Small diamond row along the inner edge
    val dots = 5
    for (i in 1 until dots) {
        val t = i.toFloat() / dots
        val cx = originX + dirX * (sizePx * 0.74f * t)
        val cy = originY + dirY * (sizePx * 0.74f * (1f - t))
        val r = 4.5.dp.toPx()
        val diamond = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        drawPath(diamond, color = GoldBright.copy(alpha = if (accentOnly) 0.30f else 0.62f))
    }
}
