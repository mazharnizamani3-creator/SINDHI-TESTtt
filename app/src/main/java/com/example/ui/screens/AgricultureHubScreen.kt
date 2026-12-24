package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.AppLanguage
import com.example.data.FeatureAccessLevel
import com.example.data.PricingFeatureItem
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep

private data class AgriTopic(
    val id: String,
    val category: String,
    val titleSd: String,
    val titleEn: String,
    val bodySd: String,
    val bodyEn: String,
    val icon: ImageVector
)

private val sindhAgriTopics = listOf(
    AgriTopic(
        id = "agri-crops-wheat",
        category = "CROPS",
        titleSd = "ڪڻڪ (Wheat) — ربيع جو بنيادي فصل",
        titleEn = "Wheat (Sindh Rabi Staple Crop)",
        bodySd = "پوکائي جو بهترين وقت: نومبر جو پهريون ۽ ٻيو هفتو. سنڌ جي مشهور قسمن ۾ ٽنڊوڄام-83، عروج ۽ اسد شامل آهن. زمين جي تياري وقت ٻه ڀيرا هَل هلايو ۽ ليزر ليولنگ ڪريو ته جيئن پاڻي برابر پهچي.",
        bodyEn = "Best sowing window in Sindh: early to mid-November. Popular recommended varieties include TD-1, TJ-83, and Benazir. Use laser land leveling for uniform irrigation and stronger tillering.",
        icon = Icons.Filled.Eco
    ),
    AgriTopic(
        id = "agri-crops-rice-cotton",
        category = "CROPS",
        titleSd = "ساريون (Rice) ۽ ڪپهه (Cotton) — خريف جا فصل",
        titleEn = "Rice & Cotton (Kharif Season Crops)",
        bodySd = "بدين، لاڙڪاڻي ۽ ٺٽي ۾ سارين (IRRI-6، سُپيريئر) لاءِ مئي–جون ۾ نرسري تيار ڪريو. ڪپهه لاءِ ٽنڊو الهيار، ميرپورخاص ۽ خيرپور ۾ مناسب صف بندي ۽ صاف ٻج استعمال ڪريو.",
        bodyEn = "In Badin, Larkana, and Thatta, sow rice nurseries in May–June (IRRI-6, Super). For cotton across Lower and Central Sindh, choose certified heat-tolerant seed with recommended row spacing.",
        icon = Icons.Filled.Agriculture
    ),
    AgriTopic(
        id = "agri-irrigation",
        category = "IRRIGATION",
        titleSd = "آبپاشي ۽ پاڻي جو بچاءُ",
        titleEn = "Irrigation Timing & Water Conservation",
        bodySd = "ڪڻڪ لاءِ پهرين آبپاشي پوکائي کان 21–25 ڏينهن پوءِ (Crown Root stage) تمام ضروري آهي. خشڪ علائقن لاءِ ڊرپ يا بيد-فرّو آبپاشي ذريعي 30% تائين پاڻي بچائي سگهجي ٿو.",
        bodyEn = "For wheat, the first irrigation at 21–25 days (crown root initiation) is critical. Raised-bed furrows and drip irrigation save up to 30% canal water while preventing waterlogging.",
        icon = Icons.Filled.WaterDrop
    ),
    AgriTopic(
        id = "agri-fertilizer",
        category = "FERTILIZERS",
        titleSd = "متوازن ڀاڻ (NPK) جو استعمال",
        titleEn = "Balanced Fertilizer (NPK) Management",
        bodySd = "پوکائي وقت DAP (فاسفورس) ۽ پوٽاش زمين ۾ شامل ڪريو، جڏهن ته يوريا (نائٽروجن) کي 2–3 قسطن ۾ آبپاشي سان ڏيو ته جيئن فصل جو قد مضبوط رهي ۽ ڀاڻ ضايع نه ٿئي.",
        bodyEn = "Apply DAP (Phosphorus) and Potash as a basal dose during land prep, and split Urea (Nitrogen) across 2–3 irrigation intervals to maximize uptake and reduce leaching losses.",
        icon = Icons.Filled.Science
    ),
    AgriTopic(
        id = "agri-pest",
        category = "PESTS",
        titleSd = "جيتن کان بچاءُ (IPM) ۽ محفوظ اسپري",
        titleEn = "Integrated Pest Management (IPM)",
        bodySd = "ڪپهه تي اڇي مک، گُلابي سُنڊي ۽ سبز تيلي لاءِ باقاعده فيلڊ اسڪائوٽنگ ڪريو. دوائون صرف زرعي ماهر جي مشوري سان، صبح يا شام جو ٿڌي وقت اسپري ڪريو ۽ حفاظت وارا دستانا پائيندا رهو.",
        bodyEn = "Scout cotton and vegetable plots weekly for whitefly, pink bollworm, and aphids. Prefer biological/IPM controls first, spray only during cool mornings/evenings, and always wear protective gear.",
        icon = Icons.Filled.BugReport
    )
)

private data class AgriMcq(
    val id: String,
    val questionEn: String,
    val questionSd: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

private val sampleAgriMcqs = listOf(
    AgriMcq(
        id = "am-1",
        questionEn = "Which barrage in Sindh irrigates the largest canal command area in Pakistan?",
        questionSd = "سنڌ جو ڪهڙو بئراج پاڪستان جي سڀ کان وڏي نهري نظام کي پاڻي ڏئي ٿو؟",
        options = listOf("Guddu Barrage", "Sukkur Barrage", "Kotri Barrage", "Taunsa Barrage"),
        correctIndex = 1,
        explanation = "Sukkur Barrage (completed 1932) operates 7 major canals across Sindh."
    ),
    AgriMcq(
        id = "am-2",
        questionEn = "Which nutrient does Urea fertilizer primarily supply to crops?",
        questionSd = "يوريا ڀاڻ فصلن کي بنيادي طور ڪهڙو غذائي جزو مهيا ڪري ٿو؟",
        options = listOf("Potassium (K)", "Phosphorus (P)", "Nitrogen (N)", "Calcium (Ca)"),
        correctIndex = 2,
        explanation = "Urea contains approximately 46% Nitrogen, essential for leafy vegetative growth."
    ),
    AgriMcq(
        id = "am-3",
        questionEn = "Which crop season includes Wheat, Mustard, and Gram in Sindh?",
        questionSd = "سنڌ ۾ ڪڻڪ، سرنهن ۽ چڻا ڪهڙي زرعي موسم جا فصل آهن؟",
        options = listOf("Kharif", "Rabi", "Zaid Kharif", "Monsoon Only"),
        correctIndex = 1,
        explanation = "Rabi (winter) crops are sown in Oct–Dec and harvested in Mar–May."
    )
)

@Composable
fun AgricultureHubScreen(
    language: AppLanguage,
    feature: PricingFeatureItem?,
    onBack: () -> Unit,
    onUpgradeClick: () -> Unit
) {
    val isUpgradeRequired = feature == null || feature.access == FeatureAccessLevel.UPGRADE
    val priceBadge = feature?.resolvedPriceText() ?: "$5 / month"
    var selectedTab by remember { mutableStateOf("ALL") }

    val filters = listOf(
        "ALL" to if (language == AppLanguage.SINDHI) "سڀ" else "All",
        "CROPS" to if (language == AppLanguage.SINDHI) "فصل" else "Crops",
        "IRRIGATION" to if (language == AppLanguage.SINDHI) "آبپاشي" else "Irrigation",
        "FERTILIZERS" to if (language == AppLanguage.SINDHI) "ڀاڻ" else "Fertilizers",
        "PESTS" to if (language == AppLanguage.SINDHI) "جيت مار" else "Pest Control",
        "MCQS" to if (language == AppLanguage.SINDHI) "زرعي MCQs" else "Farming MCQs"
    )

    val visibleTopics = remember(selectedTab) {
        if (selectedTab == "ALL") sindhAgriTopics else sindhAgriTopics.filter { it.category == selectedTab }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("agriculture_hub_screen")
    ) {
        EmeraldHeaderBar(
            title = if (language == AppLanguage.SINDHI) "زراعت هب (Agriculture)" else "Agriculture Hub",
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Royal-gold UPGRADE Hero Banner (NOT locked!)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, GoldAccent),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary)))
                    ) {
                        AjrakAccentStrip(height = 3.5.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Agriculture, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "سنڌ زرعي رهنمائي" else "Sindh Farming Guide",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                if (isUpgradeRequired) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = GoldAccent
                                    ) {
                                        Text(
                                            text = "UPGRADE • $priceBadge",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = EmeraldDark,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (language == AppLanguage.SINDHI) {
                                    "فصلن، آبپاشي، ڀاڻ، جيتن کان بچاءُ ۽ زرعي MCQs جي عملي معلومات. هي سروس بند (LOCKED) ناهي — توهان هيٺ مفت جهلڪ پڙهي سگهو ٿا."
                                } else {
                                    "Practical Sindh guides covering crops, irrigation, fertilizers, pest control, and exam MCQs. Explore the preview below or upgrade for full access."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.9f),
                                    lineHeight = 19.sp
                                )
                            )
                            if (isUpgradeRequired) {
                                Button(
                                    onClick = onUpgradeClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldAccent,
                                        contentColor = EmeraldDark
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("agriculture_upgrade_cta")
                                ) {
                                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "اپ گريڊ ۽ ادائگي جا تفصيل ($priceBadge)" else "Upgrade & Payment Details ($priceBadge)",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedTab == key,
                            onClick = { selectedTab = key },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (selectedTab != "MCQS") {
                items(visibleTopics, key = { it.id }) { topic ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(EmeraldPrimary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(topic.icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(22.dp))
                                }
                                Text(
                                    text = if (language == AppLanguage.SINDHI) topic.titleSd else topic.titleEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.SINDHI) topic.bodySd else topic.bodyEn,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                )
                            )
                        }
                    }
                }
            }

            if (selectedTab == "ALL" || selectedTab == "MCQS") {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = GoldDeep)
                        Text(
                            text = if (language == AppLanguage.SINDHI) "حل ٿيل زرعي MCQs" else "Solved Farming MCQs (Preview)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                items(sampleAgriMcqs, key = { it.id }) { mcq ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.SINDHI) mcq.questionSd else mcq.questionEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            mcq.options.forEachIndexed { idx, option ->
                                val isCorrect = idx == mcq.correctIndex
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isCorrect) EmeraldBright.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = if (isCorrect) BorderStroke(1.dp, EmeraldPrimary) else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${('A' + idx)}. $option",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isCorrect) EmeraldDark else MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                        if (isCorrect) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                            Text(
                                text = mcq.explanation,
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
