package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.ui.AppText
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

object NavRoutes {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val HOME = "home"
    const val TOPICS = "topics"
    const val PRACTICE = "practice"
    const val RESULTS = "results"
    const val PROFILE = "profile"
    const val BOOKMARKS = "bookmarks"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val AI_TUTOR = "ai_tutor"
    const val LECTURES = "lectures"
    const val SCIENCE_NOTES = "science_notes"
    const val SCIENCE_NOTE_DETAIL = "science_note_detail"
    const val ISLAMIC_WEATHER = "islamic_weather"
    const val OTP_VERIFY = "otp_verify"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val SUPPORT_CENTER = "support_center"
    const val TESTS = "tests"
    const val TEST_DETAIL = "test_detail"
    const val LIBRARY = "library"
    const val CALENDAR = "calendar"
    const val DISCOVER_HUB = "discover_hub"
    const val CAREER_HUB = "career_hub"
    const val PRICING_PLANS = "pricing_plans"
    const val VETERINARY_INFO = "veterinary_info"
    const val AGRICULTURE_HUB = "agriculture_hub"
    const val CROP_SCANNER = "crop_scanner"
    const val GRAMMAR_NOTES = "grammar_notes"
    const val BLOOD_DONATION = "blood_donation"
    const val JOBS_SCHOLARSHIPS = "jobs_scholarships"
    const val HERITAGE_EXPLORER = "heritage_explorer"
    const val CROP_DISEASE_GUIDE = "crop_disease_guide"
    const val OTAQ_STORIES = "otaq_stories"
    const val FOLK_MUSIC = "folk_music"
    const val PAST_PAPERS = "past_papers"
    const val CERTIFICATE = "certificate"
    const val PRIVACY_POLICY = "privacy_policy"
    const val ABOUT_APP = "about_app"
    const val TEACHERS_STUDIO = "teachers_studio"
    const val KISAN_ZONE = "kisan_zone"
    const val PROVINCIAL_PLATFORM = "provincial_platform"
}

/** Wraps text containing English dates, numbers, or units with Unicode LTR isolate marks. */
fun ltrIsolate(text: String): String = "\u2066$text\u2069"

/** Renders English dates, numbers, or weather units strictly LTR even inside global RTL Sindhi mode. */
@Composable
fun LtrText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

@Composable
fun EmeraldHeaderBar(
    title: String,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    roundedBottom: Boolean = true
) {
    val shape = if (roundedBottom) {
        RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
    } else {
        RoundedCornerShape(0.dp)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    leadingContent != null -> leadingContent()
                    onBackClick != null -> IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("header_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Row(
                modifier = Modifier.height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                if (trailingContent != null) {
                    trailingContent()
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun SindhBottomNavBar(
    currentRoute: String,
    language: AppLanguage,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        BottomNavItem(
            route = NavRoutes.HOME,
            label = AppText.navHome(language),
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_home"
        ),
        BottomNavItem(
            route = NavRoutes.TESTS,
            label = AppText.navTests(language),
            selectedIcon = Icons.Filled.Assignment,
            unselectedIcon = Icons.Outlined.Assignment,
            testTag = "nav_tests"
        ),
        BottomNavItem(
            route = NavRoutes.LIBRARY,
            label = AppText.navLibrary(language),
            selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
            unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
            testTag = "nav_library"
        ),
        BottomNavItem(
            route = NavRoutes.TOPICS,
            label = AppText.navPractice(language),
            selectedIcon = Icons.Filled.BarChart,
            unselectedIcon = Icons.Outlined.BarChart,
            testTag = "nav_practice"
        ),
        BottomNavItem(
            route = NavRoutes.PROFILE,
            label = AppText.navProfile(language),
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person,
            testTag = "nav_profile"
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("floating_bottom_nav_bar"),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            ),
            tonalElevation = 6.dp,
            shadowElevation = 14.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    val pillColor = if (selected) EmeraldPrimary else Color.Transparent
                    val iconTint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    val labelColor = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true),
                                onClick = { onNavigate(item.route) }
                            )
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(pillColor)
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GoldEmeraldWaveTop(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        val w = size.width
        val h = size.height
        // Gold ribbon under wave
        val goldPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.25f)
            cubicTo(w * 0.65f, h * 0.15f, w * 0.4f, h * 1.1f, 0f, h * 0.82f)
            close()
        }
        drawPath(goldPath, color = GoldAccent)

        // Deep emerald wave over top
        val emeraldPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.12f)
            cubicTo(w * 0.62f, h * 0.08f, w * 0.36f, h * 0.92f, 0f, h * 0.68f)
            close()
        }
        drawPath(
            emeraldPath,
            brush = Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary))
        )
    }
}

@Composable
fun GoldEmeraldWaveBottom(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
    ) {
        val w = size.width
        val h = size.height
        val goldPath = Path().apply {
            moveTo(0f, h * 0.12f)
            cubicTo(w * 0.35f, h * 0.48f, w * 0.7f, h * 0.46f, w, h * 0.86f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(goldPath, color = GoldAccent)

        val emeraldPath = Path().apply {
            moveTo(0f, h * 0.26f)
            cubicTo(w * 0.34f, h * 0.60f, w * 0.68f, h * 0.56f, w, h * 0.94f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            emeraldPath,
            brush = Brush.verticalGradient(listOf(EmeraldPrimary, EmeraldDark))
        )
    }
}

@Composable
fun AiTutorFab(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        shadowElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(1.6.dp, GoldAccent),
        color = Color.Transparent,
        modifier = modifier.testTag("ai_tutor_fab")
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary))
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.AutoAwesome,
                contentDescription = label,
                tint = GoldAccent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
