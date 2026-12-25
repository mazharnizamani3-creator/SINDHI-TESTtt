package com.example.ui.screens

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.webkit.WebView
import android.widget.ImageView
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.AppText
import com.example.ui.components.AjrakGoldDivider
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    language: AppLanguage,
    onTimeout: () -> Unit
) {
    val context = LocalContext.current
    val bgResId = remember(context) {
        context.resources.getIdentifier("welcome_bg", "drawable", context.packageName)
    }
    val gifResId = remember(context) {
        context.resources.getIdentifier("bhalekar", "drawable", context.packageName)
    }

    val screenAlpha = remember { Animatable(1f) }
    val emblemScale = remember { Animatable(0.78f) }
    val welcomeAlpha = remember { Animatable(0f) }
    val metaAlpha = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "splash_ring")
    val spinAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.36f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LaunchedEffect(Unit) {
        launch {
            emblemScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(180)
            welcomeAlpha.animateTo(1f, animationSpec = tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            delay(460)
            metaAlpha.animateTo(1f, animationSpec = tween(540, easing = FastOutSlowInEasing))
        }
        delay(2800)
        screenAlpha.animateTo(0f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldPrimary)
            .alpha(screenAlpha.value)
            .testTag("splash_screen")
    ) {
        // 1. Sukkur Bridge Sunset Background (res/drawable/welcome_bg.png)
        if (bgResId != 0) {
            Image(
                painter = painterResource(id = bgResId),
                contentDescription = "Sukkur Bridge Sunset",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft dark emerald gradient overlay so text & GIF pop cleanly
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                EmeraldDark.copy(alpha = 0.55f),
                                EmeraldDark.copy(alpha = 0.35f),
                                EmeraldDark.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
        }

        // 2. Centered Bhalekar GIF (res/drawable/bhalekar.gif) + Title
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(216.dp)
                    .scale(emblemScale.value),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(GoldBright.copy(alpha = glowPulse), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.width * 0.52f
                        )
                    )
                    drawCircle(
                        color = GoldAccent.copy(alpha = 0.55f),
                        radius = size.minDimension * 0.48f,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                if (gifResId != 0) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        AndroidView(
                            factory = { ctx ->
                                ImageView(ctx).apply {
                                    scaleType = ImageView.ScaleType.CENTER_CROP
                                    val source = ImageDecoder.createSource(ctx.resources, gifResId)
                                    val drawable = ImageDecoder.decodeDrawable(source)
                                    setImageDrawable(drawable)
                                    if (drawable is AnimatedImageDrawable) {
                                        drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                                        drawable.start()
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(188.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .testTag("splash_bhalekar_gif")
                        )
                    } else {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                    loadDataWithBaseURL(
                                        null,
                                        "<html><body style='margin:0;padding:0;background:transparent;display:flex;justify-content:center;align-items:center;height:100vh;'><img src='android.resource://${ctx.packageName}/drawable/bhalekar' style='width:100%;height:100%;object-fit:cover;'/></body></html>",
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            },
                            modifier = Modifier
                                .size(188.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .testTag("splash_bhalekar_gif")
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .clip(CircleShape)
                            .background(EmeraldDark.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_sindh_brand_logo),
                            contentDescription = "Sindh Test Preparation logo",
                            modifier = Modifier.size(width = 132.dp, height = 108.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "ڀليڪار",
                style = MaterialTheme.typography.displaySmall.copy(
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    lineHeight = 50.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(welcomeAlpha.value)
                    .testTag("splash_welcome_text")
            )

            Spacer(modifier = Modifier.height(8.dp))

            AjrakGoldDivider(
                color = GoldBright,
                accentColor = GoldAccent,
                height = 16.dp,
                modifier = Modifier
                    .widthIn(max = 220.dp)
                    .alpha(metaAlpha.value)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "سنڌ ٽيسٽ تياري",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(metaAlpha.value)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = AppText.tagline(language),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.90f),
                    letterSpacing = 0.8.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(metaAlpha.value)
            )
        }

        // Bottom subtle golden spinner
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(modifier = Modifier.size(28.dp)) {
                drawArc(
                    color = Color.White.copy(alpha = 0.25f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = GoldBright,
                    startAngle = spinAngle,
                    sweepAngle = 190f,
                    useCenter = false,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}
