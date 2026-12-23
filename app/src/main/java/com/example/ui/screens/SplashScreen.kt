package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.AppText
import com.example.ui.components.AjrakGoldDivider
import com.example.ui.components.SindhLandmarksSilhouette
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    language: AppLanguage,
    onTimeout: () -> Unit
) {
    val logoScale = remember { Animatable(0.76f) }
    val titleScale = remember { Animatable(0.90f) }
    val titleAlpha = remember { Animatable(0f) }
    val dividerAlpha = remember { Animatable(0f) }
    val sloganAlpha = remember { Animatable(0f) }
    val sloganOffsetY = remember { Animatable(12f) }

    val infinite = rememberInfiniteTransition(label = "splash_ambient")
    val spinAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.36f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(140)
            launch {
                titleAlpha.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
            }
            launch {
                titleScale.animateTo(1f, animationSpec = tween(620, easing = FastOutSlowInEasing))
            }
        }
        launch {
            delay(380)
            dividerAlpha.animateTo(1f, animationSpec = tween(480, easing = FastOutSlowInEasing))
        }
        launch {
            delay(580)
            launch {
                sloganAlpha.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
            }
            launch {
                sloganOffsetY.animateTo(0f, animationSpec = tween(650, easing = FastOutSlowInEasing))
            }
        }
        delay(2850)
        onTimeout()
    }

    // Subtle twilight sky gradient: deep emerald night -> emerald mid -> warm amber-gold horizon -> deep emerald Indus river
    val twilightGradient = Brush.verticalGradient(
        colorStops = arrayOf(
            0.00f to Color(0xFF032312),
            0.34f to EmeraldDark,
            0.54f to EmeraldPrimary,
            0.66f to Color(0xFF5D5E23),
            0.73f to GoldDeep.copy(alpha = 0.88f),
            0.80f to EmeraldMid,
            1.00f to Color(0xFF032211)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(twilightGradient)
            .testTag("splash_screen")
    ) {
        // Subtle twilight stars & halo behind brand emblem
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldBright.copy(alpha = glowPulse * 0.72f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.25f),
                    radius = w * 0.52f
                ),
                center = Offset(w * 0.5f, h * 0.25f),
                radius = w * 0.52f
            )

            // Delicate twilight star points in upper sky
            val stars = listOf(
                Triple(0.14f, 0.11f, 1.8f),
                Triple(0.28f, 0.08f, 1.3f),
                Triple(0.42f, 0.14f, 1.1f),
                Triple(0.64f, 0.09f, 1.5f),
                Triple(0.79f, 0.13f, 2.0f),
                Triple(0.88f, 0.22f, 1.2f),
                Triple(0.11f, 0.27f, 1.4f),
                Triple(0.74f, 0.28f, 1.2f)
            )
            stars.forEach { (xf, yf, r) ->
                drawCircle(
                    color = GoldBright.copy(alpha = 0.42f),
                    radius = r.dp.toPx(),
                    center = Offset(w * xf, h * yf)
                )
            }
        }

        // Sindh Landmarks Vector Artwork: Moen jo Daro Stupa, Sukkur/Lansdowne Bridge & Indus River
        SindhLandmarksSilhouette(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.44f)
                .align(Alignment.BottomCenter),
            silhouetteColor = Color(0xFF032312),
            bridgeHighlightColor = GoldBright,
            riverTopColor = Color(0xFF094426),
            riverBottomColor = Color(0xFF021C0E),
            horizonGlowColor = GoldAccent,
            horizonGlowAlpha = glowPulse,
            goldRimAlpha = 0.62f,
            compactMode = false
        )

        // Subtle poetic label over the Indus River horizon
        Text(
            text = "سنڌو درياھه",
            style = MaterialTheme.typography.labelSmall.copy(
                color = GoldBright.copy(alpha = 0.48f),
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.6.sp
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 104.dp)
                .alpha(sloganAlpha.value)
        )

        // Main center branding
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            Image(
                painter = painterResource(id = R.drawable.ic_sindh_brand_logo),
                contentDescription = "Sindh Test Tayari emblem",
                modifier = Modifier
                    .size(width = 148.dp, height = 122.dp)
                    .scale(logoScale.value)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "سنڌ ٽيسٽ تياري",
                style = MaterialTheme.typography.displaySmall.copy(
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 46.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(titleAlpha.value)
                    .scale(titleScale.value)
            )

            Spacer(modifier = Modifier.height(10.dp))

            AjrakGoldDivider(
                color = GoldBright,
                accentColor = GoldAccent,
                height = 18.dp,
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .alpha(dividerAlpha.value)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "سنڌ ھڪ آهي ۽ ھڪ رھندي",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color(0xFFFFF8E1),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    lineHeight = 28.sp,
                    letterSpacing = 0.4.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset(y = sloganOffsetY.value.dp)
                    .alpha(sloganAlpha.value)
            )
        }

        // Bottom circular progress arc & attribution
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(modifier = Modifier.size(32.dp)) {
                drawArc(
                    color = Color.White.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = GoldBright,
                    startAngle = spinAngle,
                    sweepAngle = 210f,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = AppText.poweredBy(language),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Color.White.copy(alpha = 0.86f),
                    letterSpacing = 0.3.sp
                )
            )
        }
    }
}
