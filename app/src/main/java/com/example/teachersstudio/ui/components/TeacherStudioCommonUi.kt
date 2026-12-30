package com.example.teachersstudio.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.teachersstudio.data.StudioLanguage
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedSoft
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun RtlAwareText(
    text: String,
    language: StudioLanguage,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
        Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color
        )
    }
}

@Composable
fun StudioLanguageSelector(
    selected: StudioLanguage,
    onSelect: (StudioLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StudioLanguage.entries.forEach { lang ->
            val isSelected = lang == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(lang) },
                label = {
                    Text(
                        text = if (lang == StudioLanguage.ENGLISH) "English" else "${lang.label} • ${lang.nativeLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White,
                    containerColor = CreamCard
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = CreamOutline,
                    selectedBorderColor = EmeraldPrimary
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("studio_lang_${lang.code}")
            )
        }
    }
}

@Composable
fun StudioSkeletonLoader(
    label: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "studio_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "shimmer_alpha"
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamOutline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold
            )
            listOf(1f, 0.92f, 0.84f, 0.6f).forEach { w ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(w)
                        .height(14.dp)
                        .alpha(alpha)
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldLightContainer)
                )
            }
        }
    }
}

@Composable
fun StudioErrorCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AjrakRedSoft,
        border = BorderStroke(1.dp, AjrakRed.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = "Error",
                    tint = AjrakRed,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Something went wrong",
                    style = MaterialTheme.typography.titleSmall,
                    color = AjrakRed,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF5A1D17)
            )
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = AjrakRed),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("studio_retry_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry")
                }
            }
        }
    }
}

@Composable
fun StudioDocumentExportBar(
    onSave: (() -> Unit)? = null,
    onExportPdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onShareText: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onExportPdf,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("studio_export_pdf_btn")
        ) {
            Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("PDF", maxLines = 1)
        }
        OutlinedButton(
            onClick = onPrintPdf,
            border = BorderStroke(1.dp, EmeraldPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("studio_print_pdf_btn")
        ) {
            Icon(Icons.Rounded.Print, contentDescription = "Print", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Print", color = EmeraldPrimary, maxLines = 1)
        }
        OutlinedButton(
            onClick = onShareText,
            border = BorderStroke(1.dp, GoldAccent),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag("studio_share_btn")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = "Share", tint = EmeraldDark, modifier = Modifier.size(18.dp))
        }
        if (onSave != null) {
            OutlinedButton(
                onClick = onSave,
                border = BorderStroke(1.dp, CreamOutline),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("studio_save_btn")
            ) {
                Icon(Icons.Rounded.Bookmark, contentDescription = "Save", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun StudioSyncChip(
    isSignedIn: Boolean,
    onSignInHintClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isSignedIn) EmeraldLightContainer else Color(0xFFFFF3E0),
        border = BorderStroke(1.dp, if (isSignedIn) EmeraldPrimary.copy(alpha = 0.4f) else GoldAccent),
        modifier = modifier
            .then(
                if (!isSignedIn && onSignInHintClick != null) Modifier.clickable { onSignInHintClick() }
                else Modifier
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = if (isSignedIn) EmeraldPrimary else AjrakRed,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (isSignedIn) "Cloud Sync Active" else "Local Mode • Sign in to sync",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSignedIn) EmeraldDark else Color(0xFF6B3E00),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
