package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.LtrText
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep

@Composable
fun PrivacyPolicyScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isSd = language == AppLanguage.SINDHI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("privacy_policy_screen")
    ) {
        Surface(
            color = EmeraldDark,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                AjrakAccentStrip(height = 3.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(
                        text = if (isSd) "رازداري پاليسي (Privacy Policy)" else "Privacy Policy",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = GoldBright, modifier = Modifier.padding(end = 12.dp))
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Shield,
                    title = "Effective Date & Commitment",
                    body = "Last updated: December 2026.\n\nSmart Sindh respects your privacy and is committed to protecting personal information collected while using our educational quizzes, Scheduled Mock Tests, Quran & Daily Broadcast, and Sindh Literary Library."
                )
            }
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Info,
                    title = "1. Information We Collect",
                    body = "• Account Details: Full name, email address, phone number, signup date, and role when you create an account or sign in with Google.\n" +
                        "• Learning Progress: Quiz scores, mock test submissions, bookmarked Surahs, saved novels/stories, and preferred interface language (stored securely via Firebase Firestore and local device storage).\n" +
                        "• Optional Media: Files selected explicitly by administrators via Android's zero-permission file picker are uploaded to Firebase Storage."
                )
            }
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.MenuBook,
                    title = "2. How We Use Information",
                    body = "• To provide personalized exam preparation, progress tracking, resume reading, and certificate generation.\n" +
                        "• To operate Scheduled Mock Tests and send optional result emails when triggered by an administrator.\n" +
                        "• To synchronize the daily Live Quran Broadcast window and bookmark across devices.\n" +
                        "• We never sell or rent your personal data to third parties."
                )
            }
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "3. Third-Party Services & Advertising",
                    body = "Smart Sindh may use the following trusted services:\n" +
                        "• Firebase (Authentication, Firestore, Storage, App Check) for secure cloud features.\n" +
                        "• Al-Quran Cloud & EveryAyah public endpoints for streaming Quran text and audio.\n" +
                        "• Google AdMob (when enabled in production releases) to serve non-intrusive ads supporting free educational content. Users can manage ad personalization in Android device settings."
                )
            }
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "4. Data Security & Account Deletion",
                    body = "All network communication uses HTTPS encryption. Administrators are protected by verified Google accounts and role-based Firestore/Storage rules. You may request account or data deletion at any time by contacting the Smart Sindh team."
                )
            }
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Email,
                    title = "5. Contact Us",
                    body = "For privacy questions, corrections, or data deletion requests:\nEmail: mazharnizamani903@gmail.com"
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun AboutAppScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isSd = language == AppLanguage.SINDHI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("about_app_screen")
    ) {
        Surface(
            color = EmeraldDark,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                AjrakAccentStrip(height = 3.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("about_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(
                        text = if (isSd) "اسمارٽ سنڌ بابت" else "About Smart Sindh",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.4.dp, GoldAccent),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary)))
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "اسمارٽ سنڌ • Smart Sindh",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        LtrText(
                            text = "Version 2.0 • Production Build",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Education, Literature, Heritage & Daily Quran Companion for Sindh",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        )
                    }
                }
            }
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.MenuBook,
                    title = "What Smart Sindh Offers",
                    body = "• 3,245+ solved MCQs across Sindhi Grammar, English, General Science, GK, Pakistan Studies, and Computer Science.\n" +
                        "• Normal Mock Tests & Scheduled Exam Mode with motivational feedback and Top-3 Winner Certificates.\n" +
                        "• Full 114-Surah Quran Reader with sequential Arabic Tilawat + Urdu/Sindhi/English Voice Translation and Daily Live Broadcast.\n" +
                        "• Multi-chapter Novels, Stories, Sufi Poetry, and in-app Educational Videos."
                )
            }
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Shield,
                    title = "Built for Reliability & Accessibility",
                    body = "• Default English (LTR) with instant Sindhi (RTL) interface switching.\n" +
                        "• Proper RTL rendering for Sindhi, Urdu, and Arabic content across all screens.\n" +
                        "• Offline caching for Quran Surahs, starter stories, and quiz banks.\n" +
                        "• Live connectivity detection with graceful Retry options."
                )
            }
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Email,
                    title = "Support & Feedback",
                    body = "Developed to empower students, teachers, and lifelong learners across Sindh.\nContact: mazharnizamani903@gmail.com"
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PolicySectionCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.8.dp, GoldAccent.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = EmeraldDark,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            )
        }
    }
}
