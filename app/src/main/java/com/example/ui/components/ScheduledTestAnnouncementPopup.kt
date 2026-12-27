package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppLanguage
import com.example.data.MockScheduleDoc
import com.example.data.ScheduledExamSubmission
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun shouldShowTestAnnouncement(schedule: MockScheduleDoc?, nowMs: Long): Boolean {
    if (schedule == null || !schedule.announcePopupEnabled) return false
    if (schedule.scheduledStartEpochMs > 0L && nowMs > schedule.scheduledStartEpochMs) return false
    return true
}

fun announcementDisplayKey(schedule: MockScheduleDoc): String {
    return "${schedule.id}_${schedule.titleEn}_${schedule.scheduledStartEpochMs}_${schedule.testDateTimeLabel}_${schedule.customMessage}"
}

fun formatScheduleDateTime(schedule: MockScheduleDoc): String {
    if (schedule.testDateTimeLabel.isNotBlank()) return schedule.testDateTimeLabel.trim()
    if (schedule.scheduledStartEpochMs <= 0L) return "Date & time announced soon"
    return try {
        SimpleDateFormat("EEE, dd MMM yyyy • hh:mm a", Locale.US)
            .format(Date(schedule.scheduledStartEpochMs))
    } catch (_: Exception) {
        "Scheduled Test"
    }
}

@Composable
fun ScheduledTestAnnouncementDialog(
    schedule: MockScheduleDoc,
    onOpenScheduledTest: () -> Unit,
    onDismiss: () -> Unit
) {
    val dateTimeText = formatScheduleDateTime(schedule)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF8)),
            border = BorderStroke(2.dp, GoldAccent),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("scheduled_test_announcement_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary)))
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = "Test Announcement",
                                tint = GoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            EnglishText(
                                text = "Scheduled Mock Test",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold
                            )
                            EnglishText(
                                text = schedule.titleEn.ifBlank { "Smart Sindh Mock Test" },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldPrimary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Event,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                EnglishText(
                                    text = "Test Date & Time",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.Bold
                                )
                                EnglishText(
                                    text = dateTimeText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF1F2B27),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    if (schedule.customMessage.isNotBlank()) {
                        EnglishText(
                            text = schedule.customMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF2B3531),
                            textAlign = TextAlign.Start
                        )
                    } else {
                        EnglishText(
                            text = "Join on time for the official Scheduled Mock Test (Exam Mode). Results will be announced together after review.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF2B3531)
                        )
                    }

                    if (schedule.resultDateTimeLabel.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GoldAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            EnglishText(
                                text = "Result Announcement: ${schedule.resultDateTimeLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldDeep,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Button(
                        onClick = onOpenScheduledTest,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("announcement_open_test_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        EnglishText(
                            text = "Open Scheduled Test",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CreamOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("announcement_dismiss_button")
                    ) {
                        EnglishText(
                            text = "Dismiss",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduledTestTopBanner(
    schedule: MockScheduleDoc,
    onOpenScheduledTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateTimeText = formatScheduleDateTime(schedule)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = EmeraldDark),
        border = BorderStroke(1.2.dp, GoldAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenScheduledTest() }
            .testTag("home_scheduled_test_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GoldAccent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = "Scheduled Test Reminder",
                    tint = GoldBright,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                EnglishText(
                    text = schedule.titleEn.ifBlank { "Scheduled Mock Test" },
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold
                )
                EnglishText(
                    text = dateTimeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = GoldAccent
            ) {
                EnglishText(
                    text = "Open",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldDark,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun CandidateExamStatusCard(
    submission: ScheduledExamSubmission,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onViewCertificate: ((String) -> Unit)? = null
) {
    val isPublished = submission.status.equals("published", ignoreCase = true)
    val pct = if (submission.percentage > 0 || submission.score == 0) {
        submission.percentage.takeIf { it > 0 } ?: com.example.data.PerformanceFeedbackHelper.calculatePercentage(
            submission.score,
            submission.totalQuestions
        )
    } else {
        com.example.data.PerformanceFeedbackHelper.calculatePercentage(submission.score, submission.totalQuestions)
    }
    val remark = submission.performanceRemark.ifBlank {
        com.example.data.PerformanceFeedbackHelper.getRemark(pct)
    }
    val isWinner = isPublished && submission.rankPosition in 1..3 && submission.certificateId.isNotBlank()
    val badgeColor = when (submission.rankPosition) {
        1 -> Color(0xFFD4AF37)
        2 -> Color(0xFF8F99A3)
        3 -> Color(0xFFA97142)
        else -> EmeraldPrimary
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPublished) Color(0xFFFFFDF8) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isWinner) 2.dp else 1.4.dp,
            color = if (isWinner) badgeColor else if (isPublished) EmeraldPrimary else GoldAccent.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isWinner) 4.dp else 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("candidate_exam_status_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (isWinner) badgeColor.copy(alpha = 0.22f)
                            else if (isPublished) EmeraldPrimary.copy(alpha = 0.14f)
                            else GoldAccent.copy(alpha = 0.18f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPublished) Icons.Rounded.AssignmentTurnedIn else Icons.Rounded.HourglassTop,
                        contentDescription = null,
                        tint = if (isWinner) badgeColor else if (isPublished) EmeraldPrimary else GoldDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    EnglishText(
                        text = submission.mockTitle.ifBlank { "Scheduled Mock Test" },
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (isPublished) {
                        EnglishText(
                            text = "Result Announced: ${submission.score} / ${submission.totalQuestions} ($pct%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (language == AppLanguage.SINDHI) {
                            SindhiText(
                                text = "توهان جو نتيجو ظاهر ٿي ويو آهي!",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldDark
                            )
                        }
                    } else {
                        val dateLabel = submission.resultAnnouncementLabel.ifBlank { "scheduled date" }
                        EnglishText(
                            text = "Submitted • Result will be announced on $dateLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4F5B56)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isPublished) EmeraldPrimary else AjrakRed.copy(alpha = 0.14f)
                ) {
                    EnglishText(
                        text = if (isPublished) "Published" else "Pending",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPublished) Color.White else AjrakRed,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (isPublished) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPrimary.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EnglishText(
                        text = remark,
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (isWinner) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, badgeColor)
                    ) {
                        EnglishText(
                            text = "🏆 ${submission.positionLabel.ifBlank { com.example.data.CertificateRankingHelper.positionLabelFor(submission.rankPosition) }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (onViewCertificate != null) {
                        androidx.compose.material3.Button(
                            onClick = { onViewCertificate(submission.certificateId) },
                            shape = RoundedCornerShape(12.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = badgeColor,
                                contentColor = if (submission.rankPosition == 1) EmeraldDark else Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("candidate_view_certificate_button")
                        ) {
                            EnglishText(
                                text = "View Certificate",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (submission.rankPosition == 1) EmeraldDark else Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
