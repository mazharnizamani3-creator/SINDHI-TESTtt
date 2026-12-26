package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

/**
 * STRICT RTL Sindhi text composable. Always isolates directionality so Sindhi lines
 * never flip or mix awkwardly with English tokens.
 */
@Composable
fun SindhiText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier,
            style = style.copy(
                fontWeight = fontWeight ?: style.fontWeight,
                textDirection = TextDirection.Rtl
            ),
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

/**
 * STRICT LTR English text composable. Always isolates directionality so English lines
 * stay cleanly left-to-right even inside a Sindhi RTL screen.
 */
@Composable
fun EnglishText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            modifier = modifier,
            style = style.copy(
                fontWeight = fontWeight ?: style.fontWeight,
                textDirection = TextDirection.Ltr
            ),
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

/**
 * Renders Sindhi (RTL) and English (LTR) in strictly SEPARATED stacked lines.
 * NEVER mixes both scripts in the same sentence or line.
 */
@Composable
fun BilingualBlock(
    sindhiText: String,
    englishText: String,
    modifier: Modifier = Modifier,
    sindhiStyle: TextStyle = MaterialTheme.typography.titleSmall,
    englishStyle: TextStyle = MaterialTheme.typography.bodySmall,
    sindhiColor: Color = MaterialTheme.colorScheme.onSurface,
    englishColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    sindhiFontWeight: FontWeight = FontWeight.Bold,
    englishFontWeight: FontWeight = FontWeight.Medium,
    spacing: Dp = 2.dp
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (sindhiText.isNotBlank()) {
            SindhiText(
                text = sindhiText,
                modifier = Modifier.fillMaxWidth(),
                style = sindhiStyle,
                color = sindhiColor,
                fontWeight = sindhiFontWeight
            )
        }
        if (sindhiText.isNotBlank() && englishText.isNotBlank()) {
            Spacer(modifier = Modifier.height(spacing))
        }
        if (englishText.isNotBlank()) {
            EnglishText(
                text = englishText,
                modifier = Modifier.fillMaxWidth(),
                style = englishStyle,
                color = englishColor,
                fontWeight = englishFontWeight
            )
        }
    }
}

/**
 * Subtle traditional Sindhi Ajrak geometric diamond ribbon divider.
 */
@Composable
fun AjrakBorderStrip(
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    primaryColor: Color = Color(0xFF9E1B1B),
    accentColor: Color = GoldAccent,
    backgroundColor: Color = EmeraldPrimary
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
    ) {
        val step = size.height * 1.4f
        val midY = size.height / 2f
        val r = size.height * 0.34f
        var x = step / 2f
        while (x < size.width + step) {
            val diamond = Path().apply {
                moveTo(x, midY - r)
                lineTo(x + r, midY)
                lineTo(x, midY + r)
                lineTo(x - r, midY)
                close()
            }
            drawPath(diamond, color = primaryColor)
            drawPath(diamond, color = accentColor, style = Stroke(width = 1.4f))
            drawCircle(color = accentColor, radius = r * 0.28f, center = Offset(x, midY))
            x += step
        }
    }
}

/**
 * Clean Smart Sindh section header with separated English (LTR) & Sindhi (RTL) titles.
 */
@Composable
fun SmartSectionHeader(
    icon: ImageVector,
    titleEn: String,
    titleSd: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = accentColor,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                EnglishText(
                    text = titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SindhiText(
                    text = titleSd,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}
