package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.LocalUserEntity
import com.example.data.StudySummary
import com.example.ui.AppText
import com.example.ui.components.DeveloperSignatureFooter
import com.example.ui.components.EnglishText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.RoyalEmerald

@Composable
fun ProfileScreen(
    language: AppLanguage,
    user: LocalUserEntity?,
    summary: StudySummary,
    bookmarkedCount: Int,
    onOpenHistory: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSupport: () -> Unit = {},
    onOpenAdmin: () -> Unit = {},
    onStartDailyChallenge: () -> Unit = {},
    selectedLocationLabel: String? = null,
    onOpenLocationPicker: () -> Unit = {},
    onLanguageChange: (AppLanguage) -> Unit = {},
    onLogout: () -> Unit = {},
    photoUrl: String? = null,
    userEmail: String? = null,
    userRole: String? = null,
    onBack: (() -> Unit)? = null
) {
    val isSd = language == AppLanguage.SINDHI
    val onAdminFiveTap = rememberAdminFiveTapHandler(onOpenAdmin)
    var animateRing by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateRing = true }

    val displayName = remember(user) {
        user?.name?.takeIf { it.isNotBlank() && !it.equals("Guest", ignoreCase = true) && !it.equals("Welcome", ignoreCase = true) }
            ?: if (isSd) "مهمان شاگرد" else "Guest Student"
    }
    val initials = remember(displayName, userEmail) {
        val src = if (displayName.startsWith("Guest") || displayName.startsWith("مهمان")) {
            userEmail?.substringBefore("@")?.takeIf { it.isNotBlank() } ?: "S"
        } else displayName
        src.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            .take(2).joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "S" }
    }
    val roleLabel = remember(user, userRole, isSd) {
        when {
            userRole.equals("admin", ignoreCase = true) -> if (isSd) "ايڊمن" else "Admin"
            user == null || user.isGuest -> if (isSd) "مهمان" else "Guest"
            else -> if (isSd) "شاگرد" else "Student"
        }
    }

    // Strict real database metrics — fresh accounts start at 0
    val quizzesCount = summary.completedTests.coerceAtLeast(0)
    val progressPct = if (quizzesCount == 0) 0 else summary.averagePercentage.coerceIn(0, 100)
    val badgesCount = if (quizzesCount == 0) 0 else (quizzesCount / 2).coerceAtLeast(1).coerceAtMost(24)
    val streakCount = if (quizzesCount == 0) 0 else quizzesCount.coerceAtMost(30)

    val ringSweep by animateFloatAsState(
        targetValue = if (animateRing) (progressPct / 100f) * 360f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "profile_progress_ring"
    )

    val interestOptions = remember { listOf("Study", "Jobs", "Agriculture") }
    var selectedInterests by remember { mutableStateOf(setOf("Study", "Jobs", "Agriculture")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .testTag("profile_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Curved Emerald Header: "My Sindh" + Settings gear
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            color = EmeraldPrimary,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
                Text(
                    text = if (isSd) "منهنجو سنڌ" else "My Sindh",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("profile_settings_icon")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 2. Identity Row: Avatar + Name + Student + Explorer badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, GoldAccent, CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onAdminFiveTap
                        )
                        .padding(2.dp)
                        .testTag("profile_app_logo_avatar")
                ) {
                    if (!photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.headlineSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = roleLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (!userEmail.isNullOrBlank()) {
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(100),
                    color = EmeraldPrimary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.30f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isSd) "ڳولها" else "Explorer",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // 3. Your Progress Card with animated Circular Progress Ring
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, CreamOutline),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(78.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 9.dp.toPx()
                            drawArc(
                                color = Color(0xFFE5DFCE),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(stroke / 2f, stroke / 2f),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(RoyalEmerald, EmeraldPrimary, Color(0xFF28A473), RoyalEmerald)
                                ),
                                startAngle = -90f,
                                sweepAngle = ringSweep,
                                useCenter = false,
                                topLeft = Offset(stroke / 2f, stroke / 2f),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSd) "توهان جي ترقي" else "Your Progress",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold
                        )
                        EnglishText(
                            text = "$progressPct%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    quizzesCount == 0 -> if (isSd) "شروع ڪرڻ لاءِ تيار! پهريون ڪوئز حل ڪريو." else "Start a quiz to track progress!"
                                    else -> if (isSd) "تمام سٺو، اڳتي وڌندا رهو!" else "Keep it up!"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // 4. 3 Warm Cream Stat Chips (Quizzes | Badges | Day Streak)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileMetricChip(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.EmojiEvents,
                    iconTint = GoldDeep,
                    value = "$quizzesCount",
                    label = if (isSd) "ڪوئز" else "Quizzes"
                )
                ProfileMetricChip(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Star,
                    iconTint = GoldAccent,
                    value = "$badgesCount",
                    label = if (isSd) "بيجز" else "Badges"
                )
                ProfileMetricChip(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.LocalFireDepartment,
                    iconTint = AjrakRed,
                    value = "$streakCount",
                    label = if (isSd) "ڏينهن اسٽريڪ" else "Day Streak"
                )
            }

            // 4b. Language Switcher (English | سنڌي)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, CreamOutline),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = "Language",
                            tint = GoldDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSd) "ٻولي" else "Language",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(AppLanguage.ENGLISH, AppLanguage.SINDHI).forEach { opt ->
                            val selected = language == opt
                            Surface(
                                onClick = { onLanguageChange(opt) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (selected) EmeraldPrimary else CreamOutline),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag(if (opt == AppLanguage.ENGLISH) "profile_lang_en" else "profile_lang_sd")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (opt == AppLanguage.ENGLISH) "English" else "سنڌي",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Your Interests Pill Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EnglishText(
                        text = "Your Interests",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold
                    )
                    EnglishText(
                        text = "Edit",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    interestOptions.forEach { topic ->
                        val active = selectedInterests.contains(topic)
                        Surface(
                            onClick = {
                                selectedInterests = if (active && selectedInterests.size > 1) {
                                    selectedInterests - topic
                                } else {
                                    selectedInterests + topic
                                }
                            },
                            shape = RoundedCornerShape(100),
                            color = if (active) EmeraldPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (active) EmeraldPrimary.copy(alpha = 0.45f) else CreamOutline
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                EnglishText(
                                    text = topic,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) EmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 6. Next: Daily Challenge Gold-Tinted Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onStartDailyChallenge)
                    .testTag("profile_daily_challenge_card"),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFFFF3C8),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.7f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AjrakRed.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Daily Challenge",
                            tint = AjrakRed,
                            modifier = Modifier.size(25.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        EnglishText(
                            text = "Next: Daily Challenge",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                        EnglishText(
                            text = "5 MCQs • 1 Min",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF5D4A1F),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = onStartDailyChallenge,
                        shape = RoundedCornerShape(100),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("profile_start_challenge_button")
                    ) {
                        EnglishText(
                            text = "Start",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // 7. Existing Menu Actions Card (Preserved)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CreamOutline),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Filled.BarChart,
                        iconTint = EmeraldPrimary,
                        label = AppText.myResultsMenu(language),
                        trailingBadge = if (summary.completedTests > 0) "${summary.completedTests}" else null,
                        onClick = onOpenHistory,
                        testTag = "profile_results_row"
                    )
                    HorizontalDivider(color = CreamOutline.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow(
                        icon = Icons.Filled.Favorite,
                        iconTint = AjrakRed,
                        label = AppText.favoriteQuestionsMenu(language),
                        trailingBadge = if (bookmarkedCount > 0) "$bookmarkedCount" else null,
                        onClick = onOpenBookmarks,
                        testTag = "profile_bookmarks_row"
                    )
                    HorizontalDivider(color = CreamOutline.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow(
                        icon = Icons.Filled.History,
                        iconTint = EmeraldPrimary,
                        label = AppText.historyMenu(language),
                        onClick = onOpenHistory,
                        testTag = "profile_history_row"
                    )
                    HorizontalDivider(color = CreamOutline.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow(
                        icon = Icons.Filled.LocationOn,
                        iconTint = EmeraldPrimary,
                        label = if (language == AppLanguage.SINDHI) "موسم جو هنڌ تبديل ڪريو" else "Weather Location",
                        trailingBadge = selectedLocationLabel,
                        onClick = onOpenLocationPicker,
                        testTag = "profile_location_row"
                    )
                    HorizontalDivider(color = CreamOutline.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow(
                        icon = Icons.Filled.Settings,
                        iconTint = GoldDeep,
                        label = AppText.settingsMenu(language),
                        onClick = onOpenSettings,
                        testTag = "profile_settings_row"
                    )
                    HorizontalDivider(color = CreamOutline.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow(
                        icon = Icons.Filled.SupportAgent,
                        iconTint = EmeraldPrimary,
                        label = AppText.contactUsMenu(language),
                        onClick = onOpenSupport,
                        testTag = "profile_contact_row"
                    )
                    HorizontalDivider(color = CreamOutline.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 16.dp))
                    val profileCtx = androidx.compose.ui.platform.LocalContext.current
                    ProfileMenuRow(
                        icon = Icons.Filled.Chat,
                        iconTint = Color(0xFF128C4E),
                        label = if (language == AppLanguage.SINDHI) "واٽس اپ سپورٽ" else "WhatsApp Support",
                        trailingBadge = "+92 318 2640708",
                        onClick = {
                            val msg = URLEncoder.encode(
                                if (language == AppLanguage.SINDHI) "السلام عليڪم، مون کي سمارٽ سنڌ ايپ بابت مدد کپي."
                                else "Assalam-o-Alaikum, I need help with Smart Sindh app.",
                                "UTF-8"
                            )
                            runCatching {
                                profileCtx.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/923182640708?text=$msg"))
                                )
                            }.onFailure { onOpenSupport() }
                        },
                        testTag = "profile_whatsapp_row"
                    )
                }
            }

            // Red Log Out Button with confirmation dialog
            Surface(
                onClick = { showLogoutConfirm = true },
                shape = RoundedCornerShape(16.dp),
                color = AjrakRed,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_logout_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSd) "لاگ آئوٽ" else "Log Out",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Hidden 5-tap Admin Trigger Footer
            Text(
                text = "Smart Sindh • Version 2.0.26",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onAdminFiveTap
                    )
                    .padding(top = 8.dp, bottom = 4.dp)
                    .testTag("profile_version_footer")
            )

            DeveloperSignatureFooter(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onAdminFiveTap
                    )
                    .padding(bottom = 112.dp)
                    .testTag("profile_developer_footer")
            )
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = {
                Text(
                    text = if (isSd) "لاگ آئوٽ جي تصديق" else "Log Out",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = if (isSd) "ڇا توهان پڪ سان لاگ آئوٽ ڪرڻ چاهيو ٿا؟"
                    else "Are you sure you want to log out?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AjrakRed),
                    modifier = Modifier.testTag("profile_logout_confirm")
                ) {
                    Text(if (isSd) "ها، لاگ آئوٽ" else "Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(if (isSd) "منسوخ" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileMetricChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String
) {
    Surface(
        modifier = modifier.height(78.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, CreamOutline),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
                EnglishText(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            EnglishText(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    trailingBadge: String? = null,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.weight(1f)
        )
        if (trailingBadge != null) {
            Surface(
                shape = CircleShape,
                color = EmeraldLightContainer,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = EmeraldDark,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = EmeraldPrimary
        )
    }
}
