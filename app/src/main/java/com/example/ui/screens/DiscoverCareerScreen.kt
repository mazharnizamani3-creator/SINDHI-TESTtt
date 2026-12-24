package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppUpdatesBundle
import com.example.data.AssetContentLoader
import com.example.data.BrainChallengeItem
import com.example.data.CareerHubItem
import com.example.data.DiscoverSindhCardItem
import com.example.data.FeatureAccessLevel
import com.example.data.ManualPaymentConfig
import com.example.data.MotivationItem
import com.example.data.PendingPaymentSubmission
import com.example.data.PricingCatalogUiState
import com.example.data.PricingFeatureItem
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.AjrakGoldDivider
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverCareerScreen(
    language: AppLanguage,
    initialTab: Int = 0, // 0 = Discover, 1 = Career Hub, 2 = Pricing & Plans
    isGuest: Boolean,
    userName: String?,
    updatesBundle: AppUpdatesBundle,
    pricingState: PricingCatalogUiState,
    pendingPayments: List<PendingPaymentSubmission>,
    onBack: () -> Unit,
    onRefreshRemote: () -> Unit,
    onOpenVeterinary: () -> Unit,
    onOpenAgriculture: () -> Unit = {},
    onRequireSignIn: (String) -> Unit,
    onSubmitPayment: (PricingFeatureItem, String, String, (Boolean) -> Unit) -> Unit,
    onShowToast: (String) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var paymentFeature by remember { mutableStateOf<PricingFeatureItem?>(null) }
    var lockedNoticeFeature by remember { mutableStateOf<PricingFeatureItem?>(null) }

    val tabTitles = listOf(
        if (language == AppLanguage.SINDHI) "ڳوليو" else "Discover",
        if (language == AppLanguage.SINDHI) "ڪيريئر هب" else "Career Hub",
        if (language == AppLanguage.SINDHI) "قيمتون ۽ رسائي" else "Plans & Access"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("discover_career_screen")
    ) {
        EmeraldHeaderBar(
            title = tabTitles[selectedTab],
            onBackClick = onBack,
            trailingContent = {
                IconButton(
                    onClick = onRefreshRemote,
                    enabled = !pricingState.isSyncing,
                    modifier = Modifier.testTag("discover_sync_button")
                ) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = if (language == AppLanguage.SINDHI) "اپڊيٽ ڪريو" else "Sync Updates",
                        tint = GoldBright
                    )
                }
            }
        )

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTab),
                    color = GoldAccent,
                    height = 3.dp
                )
            }
        ) {
            tabTitles.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("discover_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> DiscoverExploreTab(
                language = language,
                updatesBundle = updatesBundle
            )
            1 -> CareerHubTab(
                language = language,
                items = updatesBundle.careerHub,
                onShowToast = onShowToast
            )
            else -> PricingPlansTab(
                language = language,
                pricingState = pricingState,
                pendingPayments = pendingPayments,
                onOpenVeterinary = onOpenVeterinary,
                onOpenAgriculture = onOpenAgriculture,
                onLockedFeatureClick = { lockedNoticeFeature = it },
                onUnlockClick = { feature ->
                    if (isGuest) {
                        onRequireSignIn(
                            if (language == AppLanguage.SINDHI) {
                                "فيس جي تصديق موڪلڻ لاءِ پهرين اڪائونٽ لاگ ان ڪريو."
                            } else {
                                "Please sign in or create a free account before submitting a payment verification request."
                            }
                        )
                    } else {
                        paymentFeature = feature
                    }
                }
            )
        }
    }

    lockedNoticeFeature?.let { feature ->
        AlertDialog(
            onDismissRequest = { lockedNoticeFeature = null },
            icon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldDeep) },
            title = {
                Text(
                    text = "${feature.title(language)} • LOCKED",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = if (language == AppLanguage.SINDHI) {
                        "هي سروس هن وقت ايڊمن طرفان بند (LOCKED / Coming Soon) رکي وئي آهي. جڏهن منتظم طرفان فعال ڪئي ويندي ته هتي خودڪار کلي ويندي."
                    } else {
                        "This feature is currently locked by the administrator (Coming Soon). It will become available once enabled in an upcoming update."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { lockedNoticeFeature = null }) {
                    Text(if (language == AppLanguage.SINDHI) "ٺيڪ آهي" else "OK")
                }
            }
        )
    }

    paymentFeature?.let { feature ->
        ManualPaymentDialog(
            language = language,
            feature = feature,
            config = pricingState.bundle.paymentConfig,
            userName = userName ?: "Student",
            onDismiss = { paymentFeature = null },
            onSubmit = { method, txnId, onDone ->
                onSubmitPayment(feature, method, txnId) { ok ->
                    onDone(ok)
                    if (ok) paymentFeature = null
                }
            },
            onShowToast = onShowToast
        )
    }
}

@Composable
private fun DiscoverExploreTab(
    language: AppLanguage,
    updatesBundle: AppUpdatesBundle
) {
    var challengeIndex by remember { mutableIntStateOf(0) }
    var showHint by remember { mutableStateOf(false) }
    var showAnswer by remember { mutableStateOf(false) }

    val challenges = updatesBundle.brainChallenges
    val activeChallenge = challenges.getOrNull(challengeIndex % challenges.size.coerceAtLeast(1))
    val motivation = updatesBundle.dailyMotivation.firstOrNull()
    val word = updatesBundle.wordOfTheDay

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Daily Brain Challenge
        if (activeChallenge != null) {
            item {
                BrainChallengeCard(
                    language = language,
                    challenge = activeChallenge,
                    showHint = showHint,
                    showAnswer = showAnswer,
                    onToggleHint = { showHint = !showHint },
                    onToggleAnswer = { showAnswer = !showAnswer },
                    onNext = {
                        challengeIndex = (challengeIndex + 1) % challenges.size
                        showHint = false
                        showAnswer = false
                    }
                )
            }
        }

        // Daily Motivation Card
        if (motivation != null) {
            item {
                MotivationCard(language = language, item = motivation)
            }
        }

        // Word of the Day Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.SINDHI) "اڄ جو لفظ (Word of the Day)" else "Word of the Day",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = GoldDeep,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${word.wordSd}  •  ${word.wordEn}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "(${word.transliteration})",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    AjrakGoldDivider(height = 10.dp)
                    Text(
                        text = if (language == AppLanguage.SINDHI) word.meaningSd else word.meaningEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (language == AppLanguage.SINDHI) "مثال: ${word.exampleSd}" else "Example: ${word.exampleEn}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }

        // Discover Sindh Section
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Explore, contentDescription = null, tint = EmeraldPrimary)
                Text(
                    text = if (language == AppLanguage.SINDHI) "سنڌ ڳوليو — تاريخ، ثقافت ۽ ادب" else "Discover Sindh — Heritage & Culture",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        items(updatesBundle.discoverSindhItems, key = { it.id }) { card ->
            DiscoverSindhCard(language = language, item = card)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun BrainChallengeCard(
    language: AppLanguage,
    challenge: BrainChallengeItem,
    showHint: Boolean,
    showAnswer: Boolean,
    onToggleHint: () -> Unit,
    onToggleAnswer: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.8f)),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("brain_challenge_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary)))
        ) {
            AjrakAccentStrip(height = 3.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Psychology, contentDescription = null, tint = GoldBright)
                        Text(
                            text = if (language == AppLanguage.SINDHI) "اڄ جو دماغي چئلينج" else "Daily Brain Challenge",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = GoldAccent.copy(alpha = 0.25f)) {
                        Text(
                            text = challenge.category,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = challenge.question(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 24.sp
                    )
                )

                AnimatedVisibility(visible = showHint) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) "اشارو: ${challenge.hint(language)}" else "Hint: ${challenge.hint(language)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = GoldBright),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showAnswer) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldAccent
                    ) {
                        Text(
                            text = challenge.answer(language),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onToggleHint,
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (language == AppLanguage.SINDHI) "اشارو" else "Hint", maxLines = 1)
                    }
                    Button(
                        onClick = onToggleAnswer,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = EmeraldDark),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (showAnswer) {
                                if (language == AppLanguage.SINDHI) "لڪايو" else "Hide"
                            } else {
                                if (language == AppLanguage.SINDHI) "جواب" else "Answer"
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    TextButton(
                        onClick = onNext,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                    ) {
                        Text(if (language == AppLanguage.SINDHI) "اڳيون" else "Next", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun MotivationCard(language: AppLanguage, item: MotivationItem) {
    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(18.dp))
                Text(
                    text = if (language == AppLanguage.SINDHI) "اڄ جو حوصلو" else "Daily Motivation",
                    style = MaterialTheme.typography.labelLarge.copy(color = GoldDeep, fontWeight = FontWeight.Bold)
                )
            }
            Text(
                text = "“${item.quote(language)}”",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = "— ${item.author(language)}",
                style = MaterialTheme.typography.labelMedium.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldPrimary.copy(alpha = 0.08f)
            ) {
                Text(
                    text = item.story(language),
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun DiscoverSindhCard(language: AppLanguage, item: DiscoverSindhCardItem) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title(language),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldAccent.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldDeep,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = item.summary(language),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 19.sp
                )
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldPrimary.copy(alpha = 0.08f)
            ) {
                Text(
                    text = item.fact(language),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun CareerHubTab(
    language: AppLanguage,
    items: List<CareerHubItem>,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("ALL") }
    val filters = listOf(
        "ALL" to if (language == AppLanguage.SINDHI) "سڀ" else "All",
        "JOB" to if (language == AppLanguage.SINDHI) "سرڪاري پورٽل" else "Govt Portals",
        "SCHOLARSHIP" to if (language == AppLanguage.SINDHI) "اسڪالرشپ" else "Scholarships",
        "INTERNSHIP" to if (language == AppLanguage.SINDHI) "انٽرنشپ / اسڪلس" else "Internships",
        "INTERVIEW" to if (language == AppLanguage.SINDHI) "انٽرويو ٽپس" else "Interview Tips"
    )
    val filtered = remember(items, selectedFilter) {
        if (selectedFilter == "ALL") items else items.filter { it.type.equals(selectedFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GoldAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = GoldDeep)
                    Text(
                        text = if (language == AppLanguage.SINDHI) {
                            "اسان ڪوڙيون نوڪريون نه ڏيکاريندا آهيون — هميشه اصل سرڪاري ويب سائيٽ تي تصديق ڪريو."
                        } else {
                            "Official portals only — we never list fake vacancies. Always verify deadlines directly on the official source."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val icon = when (item.type.uppercase()) {
                "SCHOLARSHIP" -> Icons.Filled.School
                "INTERNSHIP" -> Icons.Filled.AutoAwesome
                "INTERVIEW" -> Icons.Filled.Lightbulb
                else -> Icons.Filled.Work
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.9.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title(language),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${item.sourceName}  •  ${item.deadline}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldDeep,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                    Text(
                        text = item.summary(language),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 19.sp
                        )
                    )
                    if (AssetContentLoader.isSafeHttpsUrl(item.sourceUrl)) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.sourceUrl)))
                                }.onFailure {
                                    onShowToast(
                                        if (language == AppLanguage.SINDHI) "لنڪ کولي نه سگهياسين" else "Unable to open browser"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.SINDHI) "اصل ويب سائيٽ کوليو" else "Open Official Portal",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun PricingPlansTab(
    language: AppLanguage,
    pricingState: PricingCatalogUiState,
    pendingPayments: List<PendingPaymentSubmission>,
    onOpenVeterinary: () -> Unit,
    onOpenAgriculture: () -> Unit,
    onLockedFeatureClick: (PricingFeatureItem) -> Unit,
    onUnlockClick: (PricingFeatureItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldPrimary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (pricingState.isSyncedRemote) {
                            if (language == AppLanguage.SINDHI) "آن لائين اپڊيٽ ٿيل (GitHub)" else "Live Pricing (Synced from GitHub)"
                        } else {
                            if (language == AppLanguage.SINDHI) "محفوظ / آف لائين قيمتون" else "Cached / Offline Pricing"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = pricingState.bundle.updatedAt.ifBlank { "Offline" },
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }

        items(pricingState.bundle.features, key = { it.id }) { feature ->
            val pending = pendingPayments.firstOrNull { it.featureId == feature.id }
            val isVet = feature.id == "veterinary_info"
            val isAgri = feature.id == "agriculture_hub"
            val isNovel = feature.id == "novel_reader"
            val isLocked = feature.access == FeatureAccessLevel.LOCKED
            val isUpgrade = feature.access == FeatureAccessLevel.UPGRADE
            val badgeBg = when (feature.access) {
                FeatureAccessLevel.FREE -> EmeraldBright.copy(alpha = 0.16f)
                FeatureAccessLevel.UPGRADE -> GoldAccent.copy(alpha = 0.28f)
                FeatureAccessLevel.LOCKED -> MaterialTheme.colorScheme.surfaceVariant
            }
            val badgeFg = when (feature.access) {
                FeatureAccessLevel.FREE -> EmeraldPrimary
                FeatureAccessLevel.UPGRADE -> GoldDeep
                FeatureAccessLevel.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Card(
                onClick = {
                    when {
                        isLocked -> onLockedFeatureClick(feature)
                        isAgri -> onOpenAgriculture()
                        isVet -> onOpenVeterinary()
                        isUpgrade -> onUnlockClick(feature)
                    }
                },
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    if (isAgri || isVet) 1.5.dp else 1.dp,
                    when {
                        isLocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        isAgri || isVet -> GoldAccent
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    }
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isLocked) {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pricing_card_${feature.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isLocked -> MaterialTheme.colorScheme.surfaceVariant
                                            isAgri || isVet -> GoldAccent.copy(alpha = 0.22f)
                                            else -> EmeraldPrimary.copy(alpha = 0.12f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isLocked -> Icons.Filled.Lock
                                        isAgri -> Icons.Filled.Agriculture
                                        isVet -> Icons.Filled.MedicalServices
                                        isNovel -> Icons.Filled.MenuBook
                                        feature.access == FeatureAccessLevel.FREE -> Icons.Filled.CheckCircle
                                        else -> Icons.Filled.AccountBalanceWallet
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        isLocked -> MaterialTheme.colorScheme.onSurfaceVariant
                                        isAgri || isVet -> GoldDeep
                                        else -> EmeraldPrimary
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = feature.title(language),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = feature.resolvedPriceText(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isUpgrade) GoldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isUpgrade) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                )
                            }
                        }

                        Surface(shape = RoundedCornerShape(10.dp), color = badgeBg) {
                            Text(
                                text = when (feature.access) {
                                    FeatureAccessLevel.FREE -> if (language == AppLanguage.SINDHI) "مفت" else "FREE"
                                    FeatureAccessLevel.UPGRADE -> "UPGRADE • ${feature.resolvedPriceText()}"
                                    FeatureAccessLevel.LOCKED -> "LOCKED / Coming Soon"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = badgeFg,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        text = feature.description(language),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 19.sp
                        )
                    )

                    feature.highlights(language).forEach { h ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = if (isLocked) MaterialTheme.colorScheme.outline else EmeraldBright, modifier = Modifier.size(15.dp))
                            Text(h, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (pending != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldAccent.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, GoldAccent)
                        ) {
                            Text(
                                text = if (language == AppLanguage.SINDHI) {
                                    "تصديق هيٺ • ${pending.method} ID: ${pending.transactionId}"
                                } else {
                                    "Pending Verification • ${pending.method} ID: ${pending.transactionId}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldDeep,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isAgri || isVet) {
                            OutlinedButton(
                                onClick = { if (isAgri) onOpenAgriculture() else onOpenVeterinary() },
                                border = BorderStroke(1.dp, EmeraldPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    if (feature.access == FeatureAccessLevel.FREE) {
                                        if (language == AppLanguage.SINDHI) "کوليو" else "Open Hub"
                                    } else {
                                        if (language == AppLanguage.SINDHI) "جهلڪ ڏسو" else "Preview"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                        if (isUpgrade) {
                            Button(
                                onClick = { onUnlockClick(feature) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("unlock_${feature.id}_button")
                            ) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (language == AppLanguage.SINDHI) "اپ گريڊ / ادائگي" else "Upgrade Details",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                        if (isLocked) {
                            OutlinedButton(
                                onClick = { onLockedFeatureClick(feature) },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (language == AppLanguage.SINDHI) "بند • جلد اچي رهيو آهي" else "Admin Locked", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun ManualPaymentDialog(
    language: AppLanguage,
    feature: PricingFeatureItem,
    config: ManualPaymentConfig,
    userName: String,
    onDismiss: () -> Unit,
    onSubmit: (method: String, transactionId: String, onDone: (Boolean) -> Unit) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedMethod by remember { mutableStateOf("JazzCash") }
    var transactionId by remember { mutableStateOf("") }

    val copyText: (String, String) -> Unit = { label, value ->
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, value))
        onShowToast(if (language == AppLanguage.SINDHI) "$label نمبر ڪاپي ٿي ويو!" else "$label copied!")
    }

    val sendWhatsApp: () -> Unit = {
        val message = buildString {
            append("Assalam-o-Alaikum, I want to verify my upgrade for Sindh Test Preparation.\n")
            append("Name: $userName\n")
            append("Feature: ${feature.titleEn}\n")
            append("Plan: ${feature.resolvedPriceText()}\n")
            append("Method: $selectedMethod\n")
            append("Transaction ID: ${transactionId.ifBlank { "(Attached in screenshot)" }}\n")
            append("Please find my payment screenshot attached.")
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val waUri = Uri.parse("https://wa.me/923182640708?text=$encoded")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
        }.onFailure {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            runCatching { context.startActivity(Intent.createChooser(fallback, "Share Payment Details")) }
        }
    }

    val sendEmail: () -> Unit = {
        val subject = URLEncoder.encode("Upgrade Request: ${feature.titleEn} (${feature.resolvedPriceText()})", "UTF-8")
        val body = URLEncoder.encode(
            "Assalam-o-Alaikum,\n\nI would like to upgrade: ${feature.titleEn}\nPrice: ${feature.resolvedPriceText()}\nMethod: $selectedMethod\nTransaction ID: ${transactionId.ifBlank { "(Attach screenshot)" }}\n\nStudent Name: $userName",
            "UTF-8"
        )
        val emailUri = Uri.parse("mailto:mazharnizamani903@gmail.com?subject=$subject&body=$body")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_SENDTO, emailUri))
        }.onFailure {
            onShowToast("Email: mazharnizamani903@gmail.com")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = GoldDeep)
                Text(
                    text = if (language == AppLanguage.SINDHI) "اپ گريڊ ۽ ادائگي جا تفصيل" else "Upgrade & Payment Details",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(0.9.dp, GoldAccent)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${feature.title(language)} • ${feature.resolvedPriceText()}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = config.instructions(language),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Exact JazzCash & EasyPaisa Copy Cards
                listOf("JazzCash" to "03252576654", "EasyPaisa" to "03252576654").forEach { (method, number) ->
                    val isSelected = selectedMethod == method
                    Surface(
                        onClick = { selectedMethod = method },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) EmeraldPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$method:",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                                Text(
                                    text = number,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                            IconButton(onClick = { copyText(method, number) }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $method number", tint = EmeraldPrimary)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = transactionId,
                    onValueChange = { transactionId = it },
                    label = {
                        Text(if (language == AppLanguage.SINDHI) "ٽرانزيڪشن ID (TID)" else "Transaction ID (TID)")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_tid_input")
                )

                Button(
                    onClick = sendWhatsApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF15803D),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("payment_whatsapp_button")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.SINDHI) {
                            "واٽس ايپ تي اسڪرين شاٽ موڪليو"
                        } else {
                            "Send Screenshot on WhatsApp"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = sendEmail,
                    border = BorderStroke(1.dp, EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("payment_email_button")
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.SINDHI) {
                            "اي ميل ذريعي درخواست موڪليو"
                        } else {
                            "Request via Email"
                        },
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedMethod, transactionId) {} },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White)
            ) {
                Text(if (language == AppLanguage.SINDHI) "درخواست محفوظ ڪريو" else "Submit Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == AppLanguage.SINDHI) "بند ڪريو" else "Cancel")
            }
        }
    )
}
