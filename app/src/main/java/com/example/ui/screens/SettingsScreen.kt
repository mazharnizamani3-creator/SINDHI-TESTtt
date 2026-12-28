package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.AppLanguage
import com.example.data.AppReleaseInfo
import com.example.data.UserPreferences
import com.example.quran.QuranBroadcastScheduler
import com.example.ui.AppText
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.AccentEnglish
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    releaseInfo: AppReleaseInfo,
    mcqsCount: Int,
    lecturesCount: Int,
    pastPapersCount: Int,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
    onOfflineModeToggle: (Boolean) -> Unit,
    onSaveApiKey: (String) -> Unit = {},
    isAdminUser: Boolean = false,
    onOpenAdmin: () -> Unit,
    onChangePassword: (current: String, newPass: String, callback: (Boolean, String) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onOpenSupport: () -> Unit = {}
) {
    val lang = preferences.language
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showUpdatesDialog by remember { mutableStateOf(false) }
    var versionTapCount by remember { mutableIntStateOf(0) }
    var lastVersionTapAt by remember { mutableLongStateOf(0L) }
    var apiKeyDraft by remember(preferences.geminiApiKey) { mutableStateOf(preferences.geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("settings_screen")
    ) {
        EmeraldHeaderBar(
            title = AppText.settingsTitle(lang),
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Clear Language Switcher (English | سنڌي)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("settings_language_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GoldDeep.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = AppText.chooseLanguage(lang),
                                    tint = GoldDeep,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = AppText.chooseLanguage(lang),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(AppLanguage.ENGLISH, AppLanguage.SINDHI).forEach { opt ->
                                val selected = lang == opt
                                Surface(
                                    onClick = { onLanguageChange(opt) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag(if (opt == AppLanguage.ENGLISH) "settings_lang_en" else "settings_lang_sd")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp),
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
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    // Notifications switch
                    SettingsSwitchRow(
                        icon = Icons.Filled.Notifications,
                        iconTint = AccentEnglish,
                        label = AppText.notifications(lang),
                        checked = preferences.notificationsEnabled,
                        onCheckedChange = onNotificationsToggle,
                        testTag = "settings_notifications_switch"
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    // Daily Live Quran Notification (5:00 AM – 7:00 AM PKT)
                    val quranContext = LocalContext.current
                    var quranNotifEnabled by remember {
                        mutableStateOf(QuranBroadcastScheduler.isNotifEnabled(quranContext))
                    }
                    val quranNotifPermLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        if (granted) {
                            quranNotifEnabled = true
                            QuranBroadcastScheduler.setNotifEnabled(quranContext, true)
                        }
                    }
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsSwitchRow(
                            icon = Icons.Filled.Radio,
                            iconTint = EmeraldPrimary,
                            label = if (lang == AppLanguage.SINDHI) {
                                "روزاني لائيو قرآن الرٽ (5:00–7:00 ص)"
                            } else {
                                "Daily Live Quran Alert (5–7 AM PKT)"
                            },
                            checked = quranNotifEnabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        quranContext,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (!hasPerm) {
                                        quranNotifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        return@SettingsSwitchRow
                                    }
                                }
                                quranNotifEnabled = wantEnable
                                QuranBroadcastScheduler.setNotifEnabled(quranContext, wantEnable)
                            },
                            testTag = "settings_live_quran_notif_switch"
                        )
                        Text(
                            text = if (lang == AppLanguage.SINDHI) {
                                "انٽرنيٽ آن هئڻ تي 5 کان 7 وڳي تائين \"قرآن ٻڌو\" الرٽ ملندو."
                            } else {
                                "Sends \"Quran Suno\" alert during 5:00–7:00 AM PKT when connected."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 64.dp, end = 16.dp, bottom = 10.dp)
                        )
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    // Dark mode switch
                    SettingsSwitchRow(
                        icon = Icons.Filled.DarkMode,
                        iconTint = AccentEnglish,
                        label = AppText.darkMode(lang),
                        checked = preferences.darkMode,
                        onCheckedChange = onDarkModeToggle,
                        testTag = "settings_dark_mode_switch"
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    // Offline mode switch
                    SettingsSwitchRow(
                        icon = Icons.Filled.DownloadForOffline,
                        iconTint = AccentEnglish,
                        label = AppText.offlineMode(lang),
                        checked = preferences.offlineModeEnabled,
                        onCheckedChange = onOfflineModeToggle,
                        testTag = "settings_offline_switch"
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    // Change password
                    SettingsActionRow(
                        icon = Icons.Filled.Lock,
                        iconTint = AccentEnglish,
                        label = AppText.changePassword(lang),
                        onClick = { showPasswordDialog = true },
                        testTag = "settings_password_row"
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    // Help & Support
                    SettingsActionRow(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        iconTint = AccentEnglish,
                        label = AppText.helpSupport(lang),
                        onClick = onOpenSupport,
                        testTag = "settings_help_row"
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    // About App
                    SettingsActionRow(
                        icon = Icons.Filled.Info,
                        iconTint = AccentEnglish,
                        label = AppText.aboutApp(lang),
                        onClick = { showAboutDialog = true },
                        testTag = "settings_about_row"
                    )
                }
            }

            // AI Tutor / Gemini API Key Card — hidden from normal users (admin only)
            if (isAdminUser) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_gemini_key_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = "Gemini API Key",
                                    tint = GoldDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI Tutor / Gemini API Key",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (preferences.geminiApiKey.isNotBlank()) {
                                        if (lang == AppLanguage.SINDHI) "محفوظ ٿيل آهي ✓ (AI ٽيوٽر لاءِ تيار)" else "Key saved locally ✓ (Ready for AI Tutor)"
                                    } else {
                                        if (lang == AppLanguage.SINDHI) "AI ٽيوٽر استعمال ڪرڻ لاءِ پنهنجي Gemini API Key هتي محفوظ ڪريو" else "Paste your Gemini API key to enable AI Tutor"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (preferences.geminiApiKey.isNotBlank()) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                            if (preferences.geminiApiKey.isNotBlank()) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Key saved",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = { apiKeyDraft = it },
                            label = { Text("Gemini API Key") },
                            placeholder = { Text("AIza...") },
                            singleLine = true,
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showApiKey = !showApiKey },
                                    modifier = Modifier.testTag("settings_api_key_toggle_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showApiKey) "Hide API key" else "Show API key",
                                        tint = EmeraldPrimary
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_api_key_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onSaveApiKey(apiKeyDraft.trim()) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_save_api_key_button")
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.SINDHI) "Key محفوظ ڪريو" else "Save Key",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (preferences.geminiApiKey.isNotBlank() || apiKeyDraft.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        apiKeyDraft = ""
                                        onSaveApiKey("")
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("settings_clear_api_key_button")
                                ) {
                                    Text(if (lang == AppLanguage.SINDHI) "صاف ڪريو" else "Clear")
                                }
                            }
                        }
                    }
                }
            }

            // App Version & Updates Card — strictly hidden from normal users (admin only)
            if (isAdminUser) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_version_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SystemUpdateAlt,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppText.versionCardTitle(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (lang == AppLanguage.SINDHI) {
                                        "v${releaseInfo.version} • $mcqsCount سوال • $lecturesCount ليڪچرز • $pastPapersCount پيپرز"
                                    } else {
                                        "v${releaseInfo.version} • $mcqsCount MCQs • $lecturesCount Lectures • $pastPapersCount Papers"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { showUpdatesDialog = true },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_check_updates_button")
                        ) {
                            Text(AppText.checkUpdatesButton(lang))
                        }
                    }
                }
            }

            // Red Logout button with confirmation dialog
            Surface(
                onClick = { showLogoutConfirm = true },
                shape = RoundedCornerShape(16.dp),
                color = com.example.ui.theme.AjrakRed,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("settings_logout_button")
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
                        text = AppText.logout(lang),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            if (showLogoutConfirm) {
                AlertDialog(
                    onDismissRequest = { showLogoutConfirm = false },
                    title = {
                        Text(
                            text = if (lang == AppLanguage.SINDHI) "لاگ آئوٽ جي تصديق" else "Log Out",
                            fontWeight = FontWeight.ExtraBold
                        )
                    },
                    text = {
                        Text(
                            text = if (lang == AppLanguage.SINDHI) "ڇا توهان پڪ سان لاگ آئوٽ ڪرڻ چاهيو ٿا؟"
                            else "Are you sure you want to log out?"
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showLogoutConfirm = false
                                onLogout()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.AjrakRed),
                            modifier = Modifier.testTag("settings_logout_confirm")
                        ) {
                            Text(
                                text = AppText.logout(lang),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutConfirm = false }) {
                            Text(if (lang == AppLanguage.SINDHI) "منسوخ" else "Cancel")
                        }
                    }
                )
            }

            Text(
                text = "${AppText.appName(lang)} v1.0.0",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val now = System.currentTimeMillis()
                        versionTapCount = if (now - lastVersionTapAt <= 2500L) versionTapCount + 1 else 1
                        lastVersionTapAt = now
                        if (versionTapCount >= 5) {
                            versionTapCount = 0
                            onOpenAdmin()
                        }
                    }
                    .padding(vertical = 12.dp)
                    .testTag("settings_version_footer")
            )
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(AppText.chooseLanguage(lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { option ->
                        val selected = option == lang
                        Surface(
                            onClick = {
                                onLanguageChange(option)
                                showLanguageDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${option.nativeLabel} (${option.englishLabel})",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(if (lang == AppLanguage.SINDHI) "بند ڪريو" else "Close")
                }
            }
        )
    }

    if (showPasswordDialog) {
        var currentPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var statusMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text(AppText.changePassword(lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it },
                        label = { Text(if (lang == AppLanguage.SINDHI) "موجوده پاسورڊ" else "Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text(if (lang == AppLanguage.SINDHI) "نئون پاسورڊ" else "New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    if (statusMsg != null) {
                        Text(
                            text = statusMsg.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onChangePassword(currentPass, newPass) { ok, msg ->
                            statusMsg = msg
                            if (ok) showPasswordDialog = false
                        }
                    }
                ) {
                    Text(if (lang == AppLanguage.SINDHI) "محفوظ ڪريو" else "Update")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) {
                    Text(if (lang == AppLanguage.SINDHI) "منسوخ" else "Cancel")
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(AppText.helpSupport(lang)) },
            text = {
                Text(
                    if (lang == AppLanguage.SINDHI) {
                        "• موضوعات مان پنهنجو مضمون چونڊي MCQs حل ڪريو.\n" +
                            "• ٻولي (سنڌي/English) ڪنهن به وقت هتان تبديل ڪريو.\n" +
                            "• سمورا سوال ۽ توهان جا نتيجا آف لائين محفوظ رهن ٿا."
                    } else {
                        "• Select any subject from Topics to start practicing bilingual MCQs.\n" +
                            "• Switch between Sindhi and English anytime from Settings or Home.\n" +
                            "• All questions, bookmarks, and test scores stay available offline."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(if (lang == AppLanguage.SINDHI) "ٺيڪ آهي" else "OK")
                }
            }
        )
    }

    if (showUpdatesDialog) {
        AlertDialog(
            onDismissRequest = { showUpdatesDialog = false },
            title = {
                Text(
                    if (lang == AppLanguage.SINDHI) releaseInfo.headlineSd else releaseInfo.headlineEn
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.SINDHI) {
                            "ورجن ${releaseInfo.version} (${releaseInfo.releaseDate}) — تازه ترين ✓"
                        } else {
                            "Version ${releaseInfo.version} (${releaseInfo.releaseDate}) — Up to date ✓"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary)
                    )
                    releaseInfo.announcements.forEach { item ->
                        Column {
                            Text(
                                text = "• ${item.title(lang)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = item.body(lang),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUpdatesDialog = false }) {
                    Text(if (lang == AppLanguage.SINDHI) "بند ڪريو" else "Close")
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(AppText.aboutApp(lang)) },
            text = {
                Text(
                    if (lang == AppLanguage.SINDHI) {
                        "سنڌ ٽيسٽ تياري v1.0.0\nSTS، SPSC، سنڌ پوليس، ٽيچنگ (PST/JEST) ۽ IBA سکر جي امتحانن جي تياري لاءِ ٻٽي ٻولي (سنڌي + انگلش) ايپ."
                    } else {
                        "Sindh Test Tayari v1.0.0\nA bilingual Sindhi & English exam preparation app tailored for STS, SPSC, Sindh Police, Teaching (PST/JEST), and IBA Sukkur tests."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(if (lang == AppLanguage.SINDHI) "بند ڪريو" else "Close")
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    trailingText: String? = null,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.weight(1f)
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.padding(end = 6.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldPrimary
            )
        )
    }
}
