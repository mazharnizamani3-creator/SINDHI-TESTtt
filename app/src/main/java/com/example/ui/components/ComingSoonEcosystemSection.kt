package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.EcosystemService
import com.example.ui.AppText
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep

/**
 * Sleek "More Services — Coming Soon" Future Ecosystem Hub grid displaying 8 locked,
 * frosted emerald-and-gold cards on the Home Screen.
 */
@Composable
fun ComingSoonEcosystemSection(
    language: AppLanguage,
    notifiedIds: Set<String>,
    onServiceClick: (EcosystemService) -> Unit,
    modifier: Modifier = Modifier,
    unlockedIds: Set<String> = emptySet()
) {
    val rows = EcosystemService.entries.chunked(2)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("coming_soon_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section header with Ajrak divider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = AppText.comingSoonSectionTitle(language),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            AjrakGoldDivider(
                color = GoldAccent,
                accentColor = GoldDeep,
                height = 14.dp,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }

        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { service ->
                    val isNotified = notifiedIds.contains(service.id)
                    val isUnlocked = unlockedIds.contains(service.id)
                    ComingSoonServiceCard(
                        service = service,
                        language = language,
                        isNotified = isNotified,
                        isUnlocked = isUnlocked,
                        onClick = { onServiceClick(service) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ComingSoonServiceCard(
    service: EcosystemService,
    language: AppLanguage,
    isNotified: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBloodService = service == EcosystemService.BLOOD_DONOR_NETWORK && isUnlocked
    val borderColor = when {
        isBloodService -> Color(0xFFC62828).copy(alpha = 0.72f)
        isUnlocked -> EmeraldPrimary
        isNotified -> GoldAccent
        else -> GoldAccent.copy(alpha = 0.40f)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        border = BorderStroke(
            width = if (isUnlocked) 1.4.dp else 1.dp,
            color = borderColor
        ),
        shadowElevation = if (isUnlocked) 2.5.dp else 0.5.dp,
        modifier = modifier
            .height(118.dp)
            .testTag("coming_soon_${service.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Muted thin Ajrak accent strip
            AjrakAccentStrip(
                height = 3.dp,
                backgroundColor = if (isBloodService) Color(0xFFB71C1C) else EmeraldDark.copy(alpha = if (isUnlocked) 1f else 0.85f),
                goldColor = if (isUnlocked) GoldBright else GoldAccent.copy(alpha = 0.70f)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isBloodService) {
                                listOf(
                                    Color(0xFFC62828).copy(alpha = 0.08f),
                                    EmeraldPrimary.copy(alpha = 0.04f)
                                )
                            } else {
                                listOf(
                                    EmeraldPrimary.copy(alpha = 0.04f),
                                    GoldAccent.copy(alpha = 0.06f)
                                )
                            }
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                // Top badge row: Open badge for unlocked services, Lock + Coming Soon for others
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when {
                            isUnlocked -> EmeraldPrimary.copy(alpha = 0.14f)
                            isNotified -> GoldAccent.copy(alpha = 0.34f)
                            else -> GoldAccent.copy(alpha = 0.18f)
                        },
                        border = BorderStroke(
                            0.6.dp,
                            if (isUnlocked) EmeraldPrimary.copy(alpha = 0.55f) else GoldAccent.copy(alpha = 0.55f)
                        )
                    ) {
                        Text(
                            text = when {
                                isUnlocked -> if (language == AppLanguage.SINDHI) "کليل • مفت" else "OPEN • FREE"
                                isNotified -> if (language == AppLanguage.SINDHI) "فعال ✓" else "Alert On"
                                else -> AppText.comingSoonBadge(language)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isUnlocked) EmeraldPrimary else GoldDeep,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (!isUnlocked) {
                        Icon(
                            imageVector = if (isNotified) Icons.Filled.NotificationsActive else Icons.Filled.Lock,
                            contentDescription = "Locked feature",
                            tint = GoldDeep.copy(alpha = 0.85f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Center icon & title
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(top = 14.dp)
                        .alpha(if (isUnlocked) 1f else 0.86f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isBloodService) Color(0xFFC62828).copy(alpha = 0.14f)
                                else EmeraldPrimary.copy(alpha = 0.11f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ecosystemIcon(service),
                            contentDescription = service.title(language),
                            tint = if (isBloodService) Color(0xFFC62828)
                            else MaterialTheme.colorScheme.primary.copy(alpha = if (isUnlocked) 1f else 0.88f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = service.title(language),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isUnlocked) 1f else 0.88f),
                            fontSize = 12.5.sp,
                            lineHeight = 15.sp
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Sleek emerald-and-gold bottom sheet shown when a locked Coming Soon card is tapped.
 * Keeps navigation intact and offers a local "Notify Me" toggle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComingSoonBottomSheet(
    service: EcosystemService,
    language: AppLanguage,
    isNotified: Boolean,
    onToggleNotify: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EmeraldDark,
        contentColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldMid))
                )
                .navigationBarsPadding()
                .testTag("coming_soon_bottom_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AjrakAccentStrip(height = 4.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Locked Icon Crest
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ecosystemIcon(service),
                        contentDescription = service.title(language),
                        tint = GoldBright,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = GoldAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.SINDHI) "جلد اچي رھيو آهي" else "Coming Soon",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = AppText.comingSoonModalTitle(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = service.title(language),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                AjrakGoldDivider(
                    color = GoldBright,
                    accentColor = GoldAccent,
                    height = 14.dp,
                    modifier = Modifier.padding(horizontal = 36.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = service.description(language),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFFFF8E1),
                        lineHeight = 22.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleNotify,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNotified) Color.White.copy(alpha = 0.2f) else GoldAccent,
                            contentColor = if (isNotified) GoldBright else EmeraldDark
                        ),
                        border = if (isNotified) BorderStroke(1.2.dp, GoldBright) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("coming_soon_notify_button")
                    ) {
                        Icon(
                            imageVector = if (isNotified) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isNotified) AppText.notifyMeActive(language) else AppText.notifyMe(language),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("coming_soon_close_button")
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "ٺيڪ آهي" else "OK",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

fun ecosystemIcon(service: EcosystemService): ImageVector = when (service) {
    EcosystemService.AGRICULTURAL_EXPERT -> Icons.Filled.Eco
    EcosystemService.SINDHI_POETRY -> Icons.Filled.AutoStories
    EcosystemService.VIDEO_EDITING -> Icons.Filled.Movie
    EcosystemService.FREELANCING_ACADEMY -> Icons.Filled.LaptopMac
    EcosystemService.JOBS_SCHOLARSHIPS -> Icons.Filled.Work
    EcosystemService.CV_RESUME_BUILDER -> Icons.Filled.Badge
    EcosystemService.BLOOD_DONOR_NETWORK -> Icons.Filled.VolunteerActivism
    EcosystemService.SINDHI_AI_VOICE -> Icons.Filled.RecordVoiceOver
}
