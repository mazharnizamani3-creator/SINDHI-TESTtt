package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PersonPinCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.RoyalEmerald

enum class DrawerSection(
    val titleEn: String,
    val titleSd: String,
    val icon: ImageVector,
    val iconTint: Color,
    val tag: String
) {
    HOME("Home", "هوم", Icons.Rounded.Home, EmeraldPrimary, "drawer_home"),
    EXPLORE_SERVICES("Explore All Services", "سڀ سهولتون", Icons.Rounded.Work, EmeraldDark, "drawer_explore_services"),
    SINDH_AI("Sindh AI Assistant", "سنڌ AI", Icons.Rounded.AutoAwesome, Color(0xFF9A7712), "drawer_sindh_ai"),
    HERITAGE("Sindh Heritage", "سنڌ جي ورثي", Icons.Rounded.LocationCity, Color(0xFF9C5E12), "drawer_heritage"),
    OTAQ_STORIES("Otaq Stories", "اوطاق جون ڪهاڻيون", Icons.Rounded.AutoStories, EmeraldPrimary, "drawer_otaq_stories"),
    FOLK_MUSIC("Folk Music / Lok Geet", "لوڪ گيت", Icons.Rounded.MusicNote, AjrakRed, "drawer_folk_music"),
    QUIZ_MCQS("Quiz & MCQs", "ڪوئز ۽ ايم سي ڪيوز", Icons.Rounded.Quiz, Color(0xFF1D4E89), "drawer_quiz_mcqs"),
    KISAN_ZONE("Digital Kisan Zone", "سمارٽ ڪسان زون", Icons.Rounded.Eco, EmeraldDark, "drawer_kisan_zone"),
    CROP_DISEASE_GUIDE("Crop Disease Guide / Kisan Bachao", "فصلن جون بيماريون", Icons.Rounded.Eco, Color(0xFF1C7C54), "drawer_crop_disease_guide"),
    JOBS_ALERTS("Jobs Alerts", "نوڪريون", Icons.Rounded.Work, EmeraldDark, "drawer_jobs_alerts"),
    BLOOD_DONATION("Blood Donation", "رت عطيو", Icons.Rounded.Bloodtype, AjrakRed, "drawer_blood_donation"),
    AI_TUTOR("AI Tutor", "اي آءِ ٽيوٽر", Icons.Rounded.AutoAwesome, Color(0xFF7B4B94), "drawer_ai_tutor"),
    TEACHERS_STUDIO("AI Teachers Studio", "اي آءِ ٽيچرز اسٽوڊيو", Icons.Rounded.School, EmeraldDark, "drawer_teachers_studio"),
    PROFILE_LOCATION("Profile & Location", "پروفائيل ۽ لوڪيشن", Icons.Rounded.PersonPinCircle, EmeraldPrimary, "drawer_profile_location"),
    HELP_SUPPORT("Help & Support", "مدد ۽ رابطو", Icons.Rounded.SupportAgent, Color(0xFF0E6375), "drawer_help_support")
}

/**
 * Clean public Navigation Drawer showing ONLY Smart Sindh's core sections.
 * Admin Panel / App Update tools are intentionally excluded from this drawer.
 */
@Composable
fun SmartSindhDrawerContent(
    userName: String,
    selectedSection: DrawerSection = DrawerSection.HOME,
    onSelectSection: (DrawerSection) -> Unit
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    ModalDrawerSheet(
        drawerContainerColor = CreamBackground,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier
            .width(312.dp)
            .fillMaxHeight()
            .testTag("smart_sindh_drawer")
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // Deep Emerald Branded Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, RoyalEmerald)))
                    .padding(top = statusTop + 16.dp, start = 18.dp, end = 18.dp, bottom = 18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = GoldAccent.copy(alpha = 0.24f),
                            border = BorderStroke(1.5.dp, GoldBright),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                EnglishText(
                                    text = "SS",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldBright,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            EnglishText(
                                text = "Smart Sindh",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            SindhiText(
                                text = "سمارٽ سنڌ",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    EnglishText(
                        text = userName.ifBlank { "Welcome Explorer" },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFD6EDE4),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Gold accent hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brush.horizontalGradient(listOf(GoldAccent, GoldBright, GoldAccent)))
            )

            // Scrollable Clean Menu Links (NO admin, NO update tools)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DrawerSection.entries.forEach { item ->
                    val isSelected = item == selectedSection
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) EmeraldPrimary.copy(alpha = 0.12f) else Color.Transparent,
                        border = if (isSelected) BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectSection(item) }
                            .testTag(item.tag)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(item.iconTint.copy(alpha = 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.titleEn,
                                    tint = item.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                EnglishText(
                                    text = item.titleEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) EmeraldDark else Color(0xFF202B27),
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                SindhiText(
                                    text = item.titleSd,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = EmeraldPrimary.copy(alpha = 0.55f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = CreamOutline)
            DeveloperSignatureFooter(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = navBottom + 12.dp)
            )
        }
    }
}
