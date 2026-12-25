package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.PricingFeatureItem
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep

private data class SindhiCropGuide(
    val id: String,
    val nameSd: String,
    val seasonSd: String,
    val sowingSd: String,
    val varietiesSd: String,
    val tempOptimalSd: String,
    val criticalThresholdSd: String,
    val weatherImpactSd: String,
    val preventionSd: List<String>,
    val diseasesSd: List<String>,
    val treatmentSd: List<String>,
    val accent: Color
)

private val sindhiCrops = listOf(
    SindhiCropGuide(
        id = "bhindi",
        nameSd = "ڀينڊي",
        seasonSd = "بهار ۽ خريف جو ڀاڄي فصل",
        sowingSd = "بهار لاءِ فيبروري–مارچ ۽ خريف لاءِ جون–جولاءِ بهترين وقت آهي. ٻج کي قطارن ۾ 45 سينٽي ميٽر فاصلي تي پوکيو.",
        varietiesSd = "سبز پري، اَرڪا اناميڪا ۽ مقامي سٺي پيداوار وارا ٻج.",
        tempOptimalSd = "بهترين گرمي پد: 24°C کان 34°C",
        criticalThresholdSd = "خطري جي حد: 10°C کان هيٺ (سخت ٿڌ ۾ ٻج نه اُڀري ۽ پن پيلا ٿين) يا 40°C کان مٿي.",
        weatherImpactSd = "سردي ۽ پالي ۾ ڀينڊي جي واڌ رڪجي ويندي آهي، پن سُڪي ڳاڙها/پيلا ٿيندا آهن ۽ ڦَل گهٽجي ويندو آهي.",
        preventionSd = listOf(
            "شام جو هلڪي آبپاشي ڪريو ته جيئن زمين جي گرمي برقرار رهي.",
            "ٿڌي راتين ۾ فصل جي اُتر طرف کان پُراڻي گھاهه يا سُڪن پنن سان هلڪو دونهون ڪريو.",
            "نرسري يا چھوٽن ٻوٽن کي رات جو پلاسٽڪ ٽنل يا گھاهه جي ملچنگ سان ڍڪيو."
        ),
        diseasesSd = listOf(
            "پيلي رڳن وارو وائرس (اڇي مک ذريعي ڦهلجي ٿو).",
            "پائوڊري ملڊيو (پنن تي اڇي ڦڦوندي جو تهه).",
            "گلابي/سائي سُنڊي ۽ تيليو."
        ),
        treatmentSd = listOf(
            "وائرس روڪڻ لاءِ اڇي مک تي ضابطو رکو (ايما ميڪٽن يا ايسيٽاميپرڊ گروپ، ماهر جي مشوري سان).",
            "اڇي ڦڦوندي لاءِ سلفر بيسڊ يا فنگي سائيڊ اسپري شام جي وقت ڪريو.",
            "دوا صرف محفوظ دستانن سان استعمال ڪريو ۽ فصل چونڊڻ کان اڳ وقفو ضرور ڏيو."
        ),
        accent = Color(0xFF059669)
    ),
    SindhiCropGuide(
        id = "gadro",
        nameSd = "گدرو / ڇانهين",
        seasonSd = "بهار ۽ گرمين جو ميوو فصل",
        sowingSd = "جنوري جي آخر کان فيبروري تائين (اڳواٽ پوک لاءِ ٽنل ۾) يا مارچ ۾ کليل ميدان ۾ پوکيو.",
        varietiesSd = "حيدرآباد گرين، ميرپورخاص سلڪشن، رَوِي ۽ مقامي مٺيون قسمون.",
        tempOptimalSd = "بهترين گرمي پد: 22°C کان 32°C",
        criticalThresholdSd = "خطري جي حد: 5°C کان هيٺ پالو ماري سگهي ٿو؛ 12°C کان هيٺ گل جهڙڻ گھٽجي ويندو.",
        weatherImpactSd = "سخت ٿڌ ۾ ول جي ڇَڏي سڙي ويندي آهي ۽ گدري جي مٺاس گھٽجي ٿي. وڌيڪ نمي سبب پنن تي داغ پون ٿا.",
        preventionSd = listOf(
            "ٿڌ جي اڳڪٿي هجي ته شام جو هڪ ڏينهن اڳ هلڪو پاڻي ڏيو.",
            "پلاسٽڪ لو-ٽنل استعمال ڪريو ۽ ڏينهن جو هوا گذرڻ لاءِ پاسا کوليو.",
            "ولن هيٺان سُڪل گھاهه يا پرالي جي ملچنگ ڪريو ته ميوو زمين جي ٿڌ کان بچي."
        ),
        diseasesSd = listOf(
            "ڊائوني ملڊيو (پنن تي پيلا چٽا).",
            "اَنٿراڪنوز ۽ پھل جي مک (Fruit Fly).",
            "ولن جو سُڪي وڃڻ (Fusarium Wilt)."
        ),
        treatmentSd = listOf(
            "فنگل داغن لاءِ مينڪوزيب يا ڪاپر آڪسي ڪلورائڊ گروپ جو فنگي سائيڊ استعمال ڪريو.",
            "ميوو ٽُنگيندڙ مک لاءِ فيرومون ٽريپ لڳايو، غير ضروري زهر کان بچو.",
            "پاڙ جي بيماري لاءِ صاف ٻج ۽ فصل جي ڦيرڦار (Crop Rotation) اختيار ڪريو."
        ),
        accent = Color(0xFFD97706)
    ),
    SindhiCropGuide(
        id = "sarhen",
        nameSd = "سرنهن",
        seasonSd = "ربيع جو تيلدار فصل",
        sowingSd = "آڪٽوبر جو ٻيو هفتو کان نومبر جي شروعات تائين پوکيو. بهترين نمي ۾ هڪجهڙي ٻج جي پکيڙ رکو.",
        varietiesSd = "سنڌ سرنهن، سپر رايا، نيب ۽ لوڪل رايا.",
        tempOptimalSd = "بهترين گرمي پد: 15°C کان 25°C",
        criticalThresholdSd = "خطري جي حد: 2°C–4°C تائين سخت پالي ۾ ڦرين اندر داڻا سُڪي ويندا آهن.",
        weatherImpactSd = "گل ۽ ڦريون ٺهڻ وقت شديد پالو يا وڌيڪ ڌنڌ سبب داڻا کالي رهجي وڃن ٿا ۽ تيل جي مقدار گهٽجي ٿي.",
        preventionSd = listOf(
            "گل اچڻ ۽ ڦرين جي مرحلي تي سخت ٿڌ کان اڳ هلڪي آبپاشي ڪريو.",
            "رات جو دونهون (Smudging) ڪري پالي جو اثر گھٽايو.",
            "زمين ۾ پوٽاش ۽ فاسفورس متوازن رکو ته جيئن ٻوٽو ٿڌ برداشت ڪري سگهي."
        ),
        diseasesSd = listOf(
            "سائو/ڪارو تيليو (Aphid — گلن جو رس چوسيندو آهي).",
            "اڇي کُٿي (White Rust).",
            "الٽرنيريا بليٽ (ڦرين تي ڪارا چٽا)."
        ),
        treatmentSd = listOf(
            "تيليي لاءِ نيم تيل يا مناسب افيڊ ڪنٽرول اسپري صرف تڏهن ڪريو جڏهن ماکي جي مکين جو وقت نه هجي (شام جو).",
            "ڦڦوندي لاءِ فنگي سائيڊ (مينڪوزيب/پروپيڪونازول گروپ) زرعي ماهر جي صلاح سان استعمال ڪريو.",
            "هميشه صاف پاڻي ۽ صحيح مقدار ماپي اسپري ڪريو."
        ),
        accent = Color(0xFFB45309)
    ),
    SindhiCropGuide(
        id = "saryoon",
        nameSd = "ساريون",
        seasonSd = "خريف جو اهم اناج فصل",
        sowingSd = "مئي–جون ۾ نرسري پوکيو ۽ جون–جولاءِ ۾ منتقلي ڪريو. بدين، لاڙڪاڻي، شڪارپور ۽ ٺٽي لاءِ اهم فصل آهي.",
        varietiesSd = "آري-6، سپيريئر، باسمتي قسمون ۽ ڊي آر-92.",
        tempOptimalSd = "بهترين گرمي پد: 25°C کان 35°C",
        criticalThresholdSd = "خطري جي حد: 15°C کان هيٺ واڌ رڪجي ويندي؛ 38°C کان مٿي گلن جو زرخيز ٿيڻ متاثر ٿئي ٿو.",
        weatherImpactSd = "وقت کان اڳ ٿڌ يا هوا سان گڏ برسات فصل کي ڪيرائي (Lodging) سگهي ٿي ۽ داڻا اڌ ڀريل رهن ٿا.",
        preventionSd = listOf(
            "شديد گرمي يا تيز هوا ۾ مناسب پاڻي جي سطح (2–3 انچ) برقرار رکو.",
            "وڌيڪ يوريا هڪ ئي وقت نه ڏيو ته جيئن تَنا ڪمزور نه ٿين.",
            "آبپاشي جو پاڻي سڌي نڪاس سان رکڻ سان ڦڦوندي جو خطرو گھٽجي ٿو."
        ),
        diseasesSd = listOf(
            "تَني جي سُنڊي (Stem Borer).",
            "پنن جو بلاسٽ ۽ ڀورا چٽا (Brown Spot).",
            "پت جھڙ / بئڪٽيريل ليف بليٽ."
        ),
        treatmentSd = listOf(
            "سُنڊي لاءِ داڻيدار دوائون يا مناسب جيت مار دوائون ماهر جي هدايت سان ڏيو.",
            "بلاسٽ لاءِ ٽرائي سائيڪلازول يا ازوڪسي اسٽروبن گروپ جو فنگي سائيڊ استعمال ڪريو.",
            "پٽڪي ۽ مڇن لاءِ محفوظ ماسڪ ۽ دستانا ضرور پائيندا رهو."
        ),
        accent = Color(0xFF0F766E)
    ),
    SindhiCropGuide(
        id = "kanak",
        nameSd = "ڪڻڪ",
        seasonSd = "ربيع جو بنيادي غذائي فصل",
        sowingSd = "نومبر جو پهريون کان ٽيون هفتو بهترين وقت آهي. دير سان پوکڻ سان داڻي جو وزن گھٽجي ويندو آهي.",
        varietiesSd = "ٽنڊوڄام-83، ٽي ڊي-1، بينظير، ايم ايڇ-21 ۽ عروج.",
        tempOptimalSd = "بهترين گرمي پد: اُڀار لاءِ 15°C–22°C، پَڪڻ لاءِ 20°C–28°C",
        criticalThresholdSd = "خطري جي حد: 35°C کان مٿي مارچ–اپريل ۾ داڻا سُڪي وڃن ٿا؛ 0°C–2°C سخت پالو.",
        weatherImpactSd = "وقت کان اڳ گرمي (Heat Wave) سبب داڻا ڀرجڻ کان اڳ سُڪي وڃن ٿا ۽ پيداوار 15–25% تائين گھٽجي سگهي ٿي.",
        preventionSd = listOf(
            "پهرين آبپاشي 21–25 ڏينهن تي لازمي ڪريو (مُنڍ مضبوط ٿيندو).",
            "فيبروري–مارچ ۾ گرم هوا جي اڳڪٿي تي شام جو هلڪي آبپاشي ڪريو.",
            "زمين کي ليزر ليول ڪيو ته جيئن پاڻي هڪجهڙو پهچي ۽ تيز هوا ۾ فصل نه ڪِري."
        ),
        diseasesSd = listOf(
            "پنن جي ڪُنگي / پيلي ڪُنگي (Yellow & Leaf Rust).",
            "ڪاري ڪُنگي / اسٽم رسٽ ۽ لُوز اسمٽ.",
            "سائي تيليي جو حملو ۽ گاهه (Broadleaf weeds)."
        ),
        treatmentSd = listOf(
            "ڪُنگي نظر اچڻ تي فوري طور پروپيڪونازول يا ٽيبيوڪونازول گروپ جو فنگي سائيڊ اسپري ڪريو.",
            "بيج پوکڻ کان اڳ ڦڦوندي مار دوا سان ٻج جو علاج ڪريو.",
            "نارڊ / گاهه مار دوائون صرف صاف ڏينهن ۽ صحيح ناپ سان اسپري ڪريو."
        ),
        accent = Color(0xFF064E3B)
    )
)

@Composable
fun AgricultureHubScreen(
    language: AppLanguage,
    feature: PricingFeatureItem?,
    onBack: () -> Unit,
    onUpgradeClick: () -> Unit = {}
) {
    // Agriculture Hub is 100% unlocked & presented strictly in Sindhi (RTL)
    var selectedTab by remember { mutableStateOf("ALL") }
    var expandedCropId by remember { mutableStateOf<String?>("bhindi") }

    val filters = listOf(
        "ALL" to "سڀ",
        "CROPS" to "فصل",
        "WEATHER" to "موسمي اثر ۽ بچاءُ",
        "DISEASES" to "بيماريون",
        "TREATMENT" to "دوائون/علاج"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("agriculture_hub_screen")
        ) {
            EmeraldHeaderBar(
                title = "زراعت هب — سنڌ",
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
                // Fully Unlocked Emerald & Gold Sindhi Hero Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.3.dp, GoldAccent.copy(alpha = 0.85f)),
                        color = Color.Transparent,
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldMid)))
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
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(GoldAccent.copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Agriculture, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
                                        }
                                        Column {
                                            Text(
                                                text = "سنڌ زرعي رهنمائي",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Text(
                                                text = "ڀينڊي • گدرو • سرنهن • ساريون • ڪڻڪ",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = GoldBright.copy(alpha = 0.92f)
                                                )
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = EmeraldBright.copy(alpha = 0.25f),
                                        border = BorderStroke(0.8.dp, EmeraldBright)
                                    ) {
                                        Text(
                                            text = "مفت • کليل",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "هي سموري زرعي معلومات سڀني هارين ۽ شاگردن لاءِ بلڪل مفت آهي. سردي ۽ گرمي پد جا اثر، اڳواٽ بچاءُ جا طريقا، بيمارين جي سڃاڻپ ۽ دوائن جي محفوظ استعمال بابت مڪمل رهنمائي.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color.White.copy(alpha = 0.92f),
                                        lineHeight = 20.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Filter Tabs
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
                                label = { Text(label, maxLines = 1, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Quick Temperature & Frost Protection Summary (visible in ALL and WEATHER)
                if (selectedTab == "ALL" || selectedTab == "WEATHER") {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.7f)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GoldAccent.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.AcUnit, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(20.dp))
                                    }
                                    Text(
                                        text = "سردي ۽ گرمي پد جا اثر — عام اڳواٽ بچاءُ",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                AgriBulletRow(
                                    icon = Icons.Filled.Thermostat,
                                    tint = Color(0xFFB91C1C),
                                    text = "پالي جي حد: 0°C کان 5°C تائين گدري، ڀينڊي ۽ سرنهن کي سخت نقصان جو خطرو."
                                )
                                AgriBulletRow(
                                    icon = Icons.Filled.Shield,
                                    tint = EmeraldPrimary,
                                    text = "دونهون (Smudging): سخت ٿڌ واري رات ۾ اُتر پاسي کان سُڪل پن ۽ پرالي جلائي هلڪو دونهون ڪريو."
                                )
                                AgriBulletRow(
                                    icon = Icons.Filled.Eco,
                                    tint = EmeraldMid,
                                    text = "هلڪي آبپاشي ۽ ملچنگ: ٿڌ جي اڳڪٿي کان هڪ ڏينهن اڳ شام جو هلڪو پاڻي ڏيو ۽ ٻوٽن کي پرالي/پلاسٽڪ سان ڍڪيو."
                                )
                            }
                        }
                    }
                }

                // 5 Crop Guide Cards (strictly Sindhi)
                items(sindhiCrops, key = { it.id }) { crop ->
                    val isExpanded = expandedCropId == crop.id || selectedTab != "ALL"
                    SindhiCropCard(
                        crop = crop,
                        selectedTab = selectedTab,
                        isExpanded = isExpanded,
                        onToggle = {
                            expandedCropId = if (expandedCropId == crop.id) null else crop.id
                        }
                    )
                }

                // Safe Pesticide Usage Warning Card (visible in ALL & TREATMENT)
                if (selectedTab == "ALL" || selectedTab == "TREATMENT") {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(22.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "دوائن جي محفوظ استعمال جي هدايت",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = Color(0xFF78350F),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "ڪنهن به جيت مار يا فنگي سائيڊ دوا جي اسپري کان اڳ مقامي زرعي آفيسر کان تصديق ڪريو. اسپري صبح يا شام جي ٿڌي وقت ڪريو، ماسڪ ۽ دستانا ضرور استعمال ڪريو ۽ خالي دٻن کي ٻارن کان پري محفوظ تلف ڪريو.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color(0xFF451A03),
                                            lineHeight = 19.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun SindhiCropCard(
    crop: SindhiCropGuide,
    selectedTab: String,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        onClick = onToggle,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (isExpanded) crop.accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("agri_crop_card_${crop.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AjrakAccentStrip(height = 3.dp, backgroundColor = crop.accent, goldColor = GoldBright)
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(crop.accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Eco, contentDescription = null, tint = crop.accent, modifier = Modifier.size(23.dp))
                        }
                        Column {
                            Text(
                                text = crop.nameSd,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = crop.seasonSd,
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = crop.accent
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        if (selectedTab == "ALL" || selectedTab == "CROPS") {
                            CropSectionBlock(
                                title = "پوکائي ۽ مشهور قسمون",
                                icon = Icons.Filled.Agriculture,
                                accent = crop.accent
                            ) {
                                Text(crop.sowingSd, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp))
                                Spacer(Modifier.height(4.dp))
                                Text("قسمون: ${crop.varietiesSd}", style = MaterialTheme.typography.labelMedium.copy(color = EmeraldPrimary, fontWeight = FontWeight.SemiBold))
                            }
                        }

                        if (selectedTab == "ALL" || selectedTab == "WEATHER") {
                            CropSectionBlock(
                                title = "سردي ۽ گرمي پد جا اثر ۽ اڳواٽ بچاءُ",
                                icon = Icons.Filled.Thermostat,
                                accent = GoldDeep
                            ) {
                                Text(crop.tempOptimalSd, style = MaterialTheme.typography.labelMedium.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold))
                                Text(crop.criticalThresholdSd, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF991B1B), fontWeight = FontWeight.SemiBold, lineHeight = 19.sp))
                                Spacer(Modifier.height(2.dp))
                                Text(crop.weatherImpactSd, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp))
                                Spacer(Modifier.height(4.dp))
                                crop.preventionSd.forEach { step ->
                                    AgriBulletRow(icon = Icons.Filled.CheckCircle, tint = EmeraldPrimary, text = step)
                                }
                            }
                        }

                        if (selectedTab == "ALL" || selectedTab == "DISEASES") {
                            CropSectionBlock(
                                title = "عام بيماريون ۽ جيت",
                                icon = Icons.Filled.BugReport,
                                accent = Color(0xFFB91C1C)
                            ) {
                                crop.diseasesSd.forEach { d ->
                                    AgriBulletRow(icon = Icons.Filled.BugReport, tint = Color(0xFFB91C1C), text = d)
                                }
                            }
                        }

                        if (selectedTab == "ALL" || selectedTab == "TREATMENT") {
                            CropSectionBlock(
                                title = "بيماري کان پوءِ علاج ۽ دوائن جي رهنمائي",
                                icon = Icons.Filled.Medication,
                                accent = EmeraldMid
                            ) {
                                crop.treatmentSd.forEach { tr ->
                                    AgriBulletRow(icon = Icons.Filled.Medication, tint = EmeraldMid, text = tr)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CropSectionBlock(
    title: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.06f),
        border = BorderStroke(0.7.dp, accent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            content()
        }
    }
}

@Composable
private fun AgriBulletRow(icon: ImageVector, tint: Color, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier.padding(vertical = 1.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(16.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(11.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 19.sp
            ),
            modifier = Modifier.weight(1f)
        )
    }
}
