package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import kotlin.math.ceil

/**
 * Lightweight Jetpack Compose vector artwork depicting iconic Sindh heritage landmarks:
 *  - Moen jo Daro Great Stupa (left bank)
 *  - Sukkur / Lansdowne Bridge steel cantilever arches & truss towers (center-right)
 *  - Indus River (سنڌو درياھه) flowing ribbons and golden twilight shimmer (foreground)
 */
@Composable
fun SindhLandmarksSilhouette(
    modifier: Modifier = Modifier,
    silhouetteColor: Color = EmeraldDark,
    bridgeHighlightColor: Color = GoldBright,
    riverTopColor: Color = Color(0xFF0A4729),
    riverBottomColor: Color = EmeraldDark,
    horizonGlowColor: Color = GoldAccent,
    horizonGlowAlpha: Float = 0.28f,
    goldRimAlpha: Float = 0.55f,
    compactMode: Boolean = false
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val horizonY = if (compactMode) h * 0.68f else h * 0.58f

        // 1. Warm golden twilight halo above the river horizon
        if (horizonGlowAlpha > 0f) {
            val sunCenter = Offset(w * 0.52f, horizonY - h * 0.04f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        horizonGlowColor.copy(alpha = horizonGlowAlpha),
                        horizonGlowColor.copy(alpha = horizonGlowAlpha * 0.35f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = w * if (compactMode) 0.42f else 0.55f
                ),
                center = sunCenter,
                radius = w * if (compactMode) 0.42f else 0.55f
            )
        }

        // 2. Distant rolling Indus valley dunes / hills
        val farHill = Path().apply {
            moveTo(0f, horizonY)
            cubicTo(w * 0.14f, horizonY - h * 0.12f, w * 0.28f, horizonY - h * 0.04f, w * 0.46f, horizonY - h * 0.06f)
            cubicTo(w * 0.65f, horizonY - h * 0.09f, w * 0.80f, horizonY - h * 0.03f, w, horizonY - h * 0.10f)
            lineTo(w, horizonY + h * 0.04f)
            lineTo(0f, horizonY + h * 0.04f)
            close()
        }
        drawPath(
            path = farHill,
            color = silhouetteColor.copy(alpha = if (compactMode) 0.35f else 0.45f)
        )

        // 3. Moen jo Daro Great Stupa (left bank)
        drawMoenJoDaroStupa(
            baseLeft = w * if (compactMode) 0.04f else 0.03f,
            baseY = horizonY,
            width = w * if (compactMode) 0.24f else 0.30f,
            height = h * if (compactMode) 0.42f else 0.42f,
            fillColor = silhouetteColor.copy(alpha = if (compactMode) 0.52f else 0.90f),
            rimColor = bridgeHighlightColor.copy(alpha = goldRimAlpha * 0.72f),
            strokeWidth = if (compactMode) 1.dp.toPx() else 1.4.dp.toPx()
        )

        // 4. Sukkur / Lansdowne Bridge (center-right spanning the Indus)
        drawLansdowneBridge(
            startX = w * if (compactMode) 0.30f else 0.28f,
            endX = w * if (compactMode) 0.98f else 0.99f,
            deckY = horizonY - h * if (compactMode) 0.10f else 0.11f,
            waterY = horizonY + h * 0.01f,
            towerHeight = h * if (compactMode) 0.30f else 0.30f,
            silhouetteColor = silhouetteColor.copy(alpha = if (compactMode) 0.56f else 0.94f),
            highlightColor = bridgeHighlightColor.copy(alpha = goldRimAlpha),
            thinStroke = if (compactMode) 0.9.dp.toPx() else 1.25.dp.toPx(),
            mainStroke = if (compactMode) 1.5.dp.toPx() else 2.2.dp.toPx()
        )

        // 5. Left and right sandy riverbanks grounding the landmarks
        val leftBank = Path().apply {
            moveTo(0f, horizonY - h * 0.01f)
            quadraticTo(w * 0.20f, horizonY - h * 0.025f, w * 0.34f, horizonY + h * 0.02f)
            lineTo(0f, horizonY + h * 0.05f)
            close()
        }
        drawPath(leftBank, color = silhouetteColor.copy(alpha = if (compactMode) 0.55f else 0.92f))

        val rightBank = Path().apply {
            moveTo(w, horizonY - h * 0.015f)
            quadraticTo(w * 0.93f, horizonY - h * 0.02f, w * 0.87f, horizonY + h * 0.02f)
            lineTo(w, horizonY + h * 0.05f)
            close()
        }
        drawPath(rightBank, color = silhouetteColor.copy(alpha = if (compactMode) 0.55f else 0.92f))

        // 6. Indus River (سنڌو درياھه) water surface
        val riverPath = Path().apply {
            moveTo(0f, horizonY + h * 0.01f)
            cubicTo(w * 0.25f, horizonY - h * 0.01f, w * 0.55f, horizonY + h * 0.03f, w, horizonY + h * 0.005f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = riverPath,
            brush = Brush.verticalGradient(
                colors = listOf(riverTopColor, riverBottomColor),
                startY = horizonY,
                endY = h
            )
        )

        // Horizon golden reflection band right along the waterline
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    bridgeHighlightColor.copy(alpha = goldRimAlpha * 0.55f),
                    horizonGlowColor.copy(alpha = goldRimAlpha * 0.85f),
                    bridgeHighlightColor.copy(alpha = goldRimAlpha * 0.45f),
                    Color.Transparent
                )
            ),
            start = Offset(0f, horizonY + h * 0.012f),
            end = Offset(w, horizonY + h * 0.012f),
            strokeWidth = if (compactMode) 1.dp.toPx() else 1.8.dp.toPx()
        )

        // Flowing Indus River wave ribbons & golden twilight shimmer
        val waveCount = if (compactMode) 3 else 5
        for (i in 0 until waveCount) {
            val t = (i + 1).toFloat() / (waveCount + 1)
            val wy = horizonY + (h - horizonY) * (t * 0.82f)
            val amp = h * (0.016f + t * 0.014f)
            val wave = Path().apply {
                moveTo(0f, wy)
                cubicTo(w * 0.28f, wy - amp, w * 0.62f, wy + amp, w, wy - amp * 0.4f)
            }
            drawPath(
                path = wave,
                color = bridgeHighlightColor.copy(alpha = (0.28f - i * 0.04f).coerceAtLeast(0.08f) * (if (compactMode) 0.7f else 1f)),
                style = Stroke(width = (1.3f - i * 0.14f).dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Subtle vertical water reflections under the bridge's central span
        val refCenterX = w * if (compactMode) 0.63f else 0.635f
        val shimmerLines = if (compactMode) 5 else 8
        for (i in 0 until shimmerLines) {
            val frac = (i + 1).toFloat() / (shimmerLines + 1)
            val ry = horizonY + (h - horizonY) * frac * 0.62f
            val halfSpan = w * (0.14f - frac * 0.07f).coerceAtLeast(0.025f)
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        bridgeHighlightColor.copy(alpha = (0.34f * (1f - frac)) * (if (compactMode) 0.65f else 1f)),
                        Color.Transparent
                    ),
                    startX = refCenterX - halfSpan,
                    endX = refCenterX + halfSpan
                ),
                start = Offset(refCenterX - halfSpan, ry),
                end = Offset(refCenterX + halfSpan, ry),
                strokeWidth = (1.6f * (1f - frac * 0.4f)).dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawMoenJoDaroStupa(
    baseLeft: Float,
    baseY: Float,
    width: Float,
    height: Float,
    fillColor: Color,
    rimColor: Color,
    strokeWidth: Float
) {
    // Stepped ancient citadel mound
    val mound = Path().apply {
        moveTo(baseLeft, baseY)
        lineTo(baseLeft + width * 0.08f, baseY - height * 0.24f)
        lineTo(baseLeft + width * 0.22f, baseY - height * 0.27f)
        lineTo(baseLeft + width * 0.26f, baseY - height * 0.44f)
        lineTo(baseLeft + width * 0.72f, baseY - height * 0.44f)
        lineTo(baseLeft + width * 0.78f, baseY - height * 0.25f)
        lineTo(baseLeft + width * 0.90f, baseY - height * 0.20f)
        lineTo(baseLeft + width, baseY)
        close()
    }
    drawPath(mound, color = fillColor)

    // Upper brick plinth & stepped bastion
    val plinthTop = baseY - height * 0.56f
    val plinthLeft = baseLeft + width * 0.30f
    val plinthWidth = width * 0.38f
    drawRect(
        color = fillColor,
        topLeft = Offset(plinthLeft, plinthTop),
        size = Size(plinthWidth, height * 0.14f)
    )

    // Stupa cylindrical drum
    val drumTop = plinthTop - height * 0.14f
    val drumLeft = baseLeft + width * 0.35f
    val drumWidth = width * 0.28f
    drawRect(
        color = fillColor,
        topLeft = Offset(drumLeft, drumTop),
        size = Size(drumWidth, height * 0.15f)
    )

    // Iconic rounded Stupa dome
    val domeRadiusX = drumWidth * 0.46f
    val domeRadiusY = height * 0.24f
    val domeCenterX = drumLeft + drumWidth * 0.5f
    val dome = Path().apply {
        moveTo(domeCenterX - domeRadiusX, drumTop + 1f)
        cubicTo(
            domeCenterX - domeRadiusX, drumTop - domeRadiusY * 1.1f,
            domeCenterX + domeRadiusX, drumTop - domeRadiusY * 1.1f,
            domeCenterX + domeRadiusX, drumTop + 1f
        )
        close()
    }
    drawPath(dome, color = fillColor)

    // Small Harmika crown notch subtle rim
    val rimOutline = Path().apply {
        moveTo(baseLeft + width * 0.26f, baseY - height * 0.44f)
        lineTo(plinthLeft, baseY - height * 0.44f)
        lineTo(plinthLeft, plinthTop)
        lineTo(drumLeft, plinthTop)
        lineTo(drumLeft, drumTop)
        moveTo(domeCenterX - domeRadiusX, drumTop)
        cubicTo(
            domeCenterX - domeRadiusX, drumTop - domeRadiusY * 1.1f,
            domeCenterX + domeRadiusX, drumTop - domeRadiusY * 1.1f,
            domeCenterX + domeRadiusX, drumTop
        )
        moveTo(drumLeft + drumWidth, drumTop)
        lineTo(drumLeft + drumWidth, plinthTop)
        lineTo(plinthLeft + plinthWidth, plinthTop)
        lineTo(plinthLeft + plinthWidth, baseY - height * 0.44f)
        lineTo(baseLeft + width * 0.72f, baseY - height * 0.44f)
    }
    drawPath(
        path = rimOutline,
        color = rimColor,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Subtle brickwork horizontal shadow accents
    for (step in 1..2) {
        val ly = baseY - height * (0.14f + step * 0.14f)
        drawLine(
            color = rimColor.copy(alpha = rimColor.alpha * 0.42f),
            start = Offset(baseLeft + width * (0.14f + step * 0.08f), ly),
            end = Offset(baseLeft + width * (0.86f - step * 0.08f), ly),
            strokeWidth = strokeWidth * 0.75f
        )
    }
}

private fun DrawScope.drawLansdowneBridge(
    startX: Float,
    endX: Float,
    deckY: Float,
    waterY: Float,
    towerHeight: Float,
    silhouetteColor: Color,
    highlightColor: Color,
    thinStroke: Float,
    mainStroke: Float
) {
    val span = endX - startX
    val leftTowerX = startX + span * 0.24f
    val rightTowerX = startX + span * 0.76f
    val towerHalfW = span * 0.048f
    val peakY = deckY - towerHeight

    // Roadway / rail deck across the Indus
    drawLine(
        color = silhouetteColor,
        start = Offset(startX, deckY),
        end = Offset(endX, deckY),
        strokeWidth = mainStroke * 1.45f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = highlightColor.copy(alpha = highlightColor.alpha * 0.85f),
        start = Offset(startX, deckY - mainStroke * 0.6f),
        end = Offset(endX, deckY - mainStroke * 0.6f),
        strokeWidth = thinStroke * 0.9f
    )

    // Stone masonry piers descending into the Indus water
    val pierXs = listOf(leftTowerX, rightTowerX)
    pierXs.forEach { px ->
        val pw = span * 0.056f
        val pier = Path().apply {
            moveTo(px - pw * 0.42f, deckY)
            lineTo(px + pw * 0.42f, deckY)
            lineTo(px + pw * 0.56f, waterY + 2f)
            lineTo(px - pw * 0.56f, waterY + 2f)
            close()
        }
        drawPath(pier, color = silhouetteColor)
        drawLine(
            color = highlightColor.copy(alpha = highlightColor.alpha * 0.5f),
            start = Offset(px - pw * 0.45f, deckY + 2f),
            end = Offset(px - pw * 0.52f, waterY),
            strokeWidth = thinStroke * 0.8f
        )

        // Iconic tall steel cantilever A-frame tower
        val towerOutline = Path().apply {
            moveTo(px - towerHalfW, deckY)
            lineTo(px - towerHalfW * 0.26f, peakY)
            lineTo(px + towerHalfW * 0.26f, peakY)
            lineTo(px + towerHalfW, deckY)
        }
        drawPath(
            path = towerOutline,
            color = silhouetteColor,
            style = Stroke(width = mainStroke, join = StrokeJoin.Round)
        )
        drawPath(
            path = towerOutline,
            color = highlightColor,
            style = Stroke(width = thinStroke * 0.95f, join = StrokeJoin.Round)
        )

        // Cross-bracing inside each tower pylon
        val levels = 3
        for (i in 1..levels) {
            val f0 = (i - 1).toFloat() / levels
            val f1 = i.toFloat() / levels
            val y0 = deckY - (deckY - peakY) * f0
            val y1 = deckY - (deckY - peakY) * f1
            val w0 = towerHalfW * (1f - 0.74f * f0)
            val w1 = towerHalfW * (1f - 0.74f * f1)
            drawLine(highlightColor.copy(alpha = highlightColor.alpha * 0.72f), Offset(px - w0, y0), Offset(px + w1, y1), thinStroke * 0.75f)
            drawLine(highlightColor.copy(alpha = highlightColor.alpha * 0.72f), Offset(px + w0, y0), Offset(px - w1, y1), thinStroke * 0.75f)
            drawLine(highlightColor.copy(alpha = highlightColor.alpha * 0.65f), Offset(px - w1, y1), Offset(px + w1, y1), thinStroke * 0.75f)
        }
    }

    // Sweeping cantilever upper booms curving into the suspended center span
    val centerLeftX = startX + span * 0.43f
    val centerRightX = startX + span * 0.57f
    val centerChordY = deckY - towerHeight * 0.26f

    // Left outer anchor boom
    drawCantileverArm(
        anchorX = startX + span * 0.02f,
        anchorY = deckY,
        towerX = leftTowerX - towerHalfW * 0.26f,
        towerTopY = peakY,
        deckY = deckY,
        highlightColor = highlightColor,
        mainStroke = mainStroke * 0.8f,
        thinStroke = thinStroke * 0.7f,
        segments = 4
    )
    // Left inner cantilever boom
    drawCantileverArm(
        anchorX = centerLeftX,
        anchorY = centerChordY,
        towerX = leftTowerX + towerHalfW * 0.26f,
        towerTopY = peakY,
        deckY = deckY,
        highlightColor = highlightColor,
        mainStroke = mainStroke * 0.82f,
        thinStroke = thinStroke * 0.72f,
        segments = 4
    )
    // Right inner cantilever boom
    drawCantileverArm(
        anchorX = centerRightX,
        anchorY = centerChordY,
        towerX = rightTowerX - towerHalfW * 0.26f,
        towerTopY = peakY,
        deckY = deckY,
        highlightColor = highlightColor,
        mainStroke = mainStroke * 0.82f,
        thinStroke = thinStroke * 0.72f,
        segments = 4
    )
    // Right outer anchor boom
    drawCantileverArm(
        anchorX = endX - span * 0.02f,
        anchorY = deckY,
        towerX = rightTowerX + towerHalfW * 0.26f,
        towerTopY = peakY,
        deckY = deckY,
        highlightColor = highlightColor,
        mainStroke = mainStroke * 0.8f,
        thinStroke = thinStroke * 0.7f,
        segments = 4
    )

    // Suspended central lattice girder connecting the two cantilevers
    val midX = (centerLeftX + centerRightX) / 2f
    val midPeakY = centerChordY - towerHeight * 0.08f
    val centerTop = Path().apply {
        moveTo(centerLeftX, centerChordY)
        quadraticTo(midX, midPeakY, centerRightX, centerChordY)
    }
    drawPath(centerTop, color = highlightColor, style = Stroke(width = mainStroke * 0.72f))
    val trussSteps = 4
    for (i in 0..trussSteps) {
        val t = i.toFloat() / trussSteps
        val x = centerLeftX + (centerRightX - centerLeftX) * t
        val archY = centerChordY - (towerHeight * 0.08f) * (4f * t * (1f - t))
        drawLine(highlightColor.copy(alpha = highlightColor.alpha * 0.65f), Offset(x, archY), Offset(x, deckY), thinStroke * 0.7f)
        if (i < trussSteps) {
            val nextX = centerLeftX + (centerRightX - centerLeftX) * ((i + 1).toFloat() / trussSteps)
            val nextT = (i + 1).toFloat() / trussSteps
            val nextArchY = centerChordY - (towerHeight * 0.08f) * (4f * nextT * (1f - nextT))
            drawLine(highlightColor.copy(alpha = highlightColor.alpha * 0.5f), Offset(x, deckY), Offset(nextX, nextArchY), thinStroke * 0.6f)
        }
    }

    // Subtle arched underside strut echoing the classic Sukkur iron span
    val lowerArch = Path().apply {
        moveTo(leftTowerX, deckY + (waterY - deckY) * 0.25f)
        quadraticTo((leftTowerX + rightTowerX) / 2f, deckY - towerHeight * 0.02f, rightTowerX, deckY + (waterY - deckY) * 0.25f)
    }
    drawPath(
        lowerArch,
        color = silhouetteColor.copy(alpha = silhouetteColor.alpha * 0.75f),
        style = Stroke(width = thinStroke * 1.15f)
    )
}

private fun DrawScope.drawCantileverArm(
    anchorX: Float,
    anchorY: Float,
    towerX: Float,
    towerTopY: Float,
    deckY: Float,
    highlightColor: Color,
    mainStroke: Float,
    thinStroke: Float,
    segments: Int
) {
    // Upper sweeping chord
    val chord = Path().apply {
        moveTo(towerX, towerTopY)
        quadraticTo((towerX + anchorX) * 0.5f, (towerTopY + anchorY) * 0.54f, anchorX, anchorY)
    }
    drawPath(chord, color = highlightColor, style = Stroke(width = mainStroke, cap = StrokeCap.Round))

    // Vertical & diagonal steel lattice struts to the deck
    for (i in 1..segments) {
        val t = i.toFloat() / segments
        val x = towerX + (anchorX - towerX) * t
        val ctrlY = (towerTopY + anchorY) * 0.54f
        val topY = (1 - t) * (1 - t) * towerTopY + 2 * (1 - t) * t * ctrlY + t * t * anchorY
        drawLine(highlightColor.copy(alpha = highlightColor.alpha * 0.58f), Offset(x, topY), Offset(x, deckY), thinStroke)
        val prevT = (i - 1).toFloat() / segments
        val prevX = towerX + (anchorX - towerX) * prevT
        val prevTopY = (1 - prevT) * (1 - prevT) * towerTopY + 2 * (1 - prevT) * prevT * ctrlY + prevT * prevT * anchorY
        drawLine(highlightColor.copy(alpha = highlightColor.alpha * 0.48f), Offset(prevX, prevTopY), Offset(x, deckY), thinStroke * 0.85f)
    }
}

/**
 * Refined Ajrak-inspired geometric gold divider line with central 8-point star / nested diamonds
 * and tapering hairline rays.
 */
@Composable
fun AjrakGoldDivider(
    modifier: Modifier = Modifier,
    color: Color = GoldBright,
    accentColor: Color = GoldAccent,
    height: Dp = 18.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val cy = size.height / 2f
        val cx = w / 2f
        val outerR = size.height * 0.42f
        val innerR = size.height * 0.21f
        val gap = outerR + 18.dp.toPx()

        // Tapering left & right double hairlines
        if (cx > gap + 12f) {
            drawLine(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, accentColor.copy(alpha = 0.85f))),
                start = Offset(0f, cy),
                end = Offset(cx - gap, cy),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                brush = Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.85f), Color.Transparent)),
                start = Offset(cx + gap, cy),
                end = Offset(w, cy),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Flanking mini Ajrak diamonds + dots
        listOf(-1f, 1f).forEach { dir ->
            val dx = cx + dir * (outerR + 11.dp.toPx())
            drawAjrakDiamond(Offset(dx, cy), outerR * 0.44f, color.copy(alpha = 0.9f), filled = true)
            drawCircle(
                color = accentColor.copy(alpha = 0.7f),
                radius = 1.8.dp.toPx(),
                center = Offset(cx + dir * (outerR + 22.dp.toPx()), cy)
            )
        }

        // Central hollow outer diamond (Ajrak star frame)
        drawAjrakDiamond(Offset(cx, cy), outerR, color, filled = false, strokeWidth = 1.5.dp.toPx())
        // Inner rotated square forming an 8-point Ajrak motif
        val sq = innerR * 1.1f
        drawRect(
            color = accentColor,
            topLeft = Offset(cx - sq, cy - sq),
            size = Size(sq * 2f, sq * 2f),
            style = Stroke(width = 1.1.dp.toPx())
        )
        // Bright jewel core
        drawAjrakDiamond(Offset(cx, cy), innerR * 0.68f, color, filled = true)
    }
}

/**
 * Subtle Ajrak-style thin repeating gold geometric strip along the top or bottom border of primary cards.
 */
@Composable
fun AjrakAccentStrip(
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    backgroundColor: Color = EmeraldDark,
    goldColor: Color = GoldAccent
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val h = size.height
        val cy = h / 2f

        // Base deep emerald-gold ribbon
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(backgroundColor, EmeraldPrimary, backgroundColor)
            ),
            size = size
        )

        // Thin gold edge hairlines
        drawLine(goldColor.copy(alpha = 0.45f), Offset(0f, 0.5f), Offset(w, 0.5f), strokeWidth = 0.7.dp.toPx())
        drawLine(goldColor.copy(alpha = 0.45f), Offset(0f, h - 0.5f), Offset(w, h - 0.5f), strokeWidth = 0.7.dp.toPx())

        // Repeating crisp geometric Ajrak micro-diamonds across the strip
        val step = (h * 3.1f).coerceAtLeast(10.dp.toPx())
        val count = ceil(w / step).toInt() + 1
        val dRadius = h * 0.34f
        for (i in 0 until count) {
            val x = i * step + step * 0.5f
            drawAjrakDiamond(Offset(x, cy), dRadius, goldColor.copy(alpha = 0.92f), filled = true)
            if (i < count - 1) {
                drawCircle(
                    color = GoldDeep.copy(alpha = 0.85f),
                    radius = h * 0.14f,
                    center = Offset(x + step * 0.5f, cy)
                )
            }
        }
    }
}

private fun DrawScope.drawAjrakDiamond(
    center: Offset,
    radius: Float,
    color: Color,
    filled: Boolean,
    strokeWidth: Float = 1.2f
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    if (filled) {
        drawPath(path, color = color)
    } else {
        drawPath(path, color = color, style = Stroke(width = strokeWidth, join = StrokeJoin.Miter))
    }
}
