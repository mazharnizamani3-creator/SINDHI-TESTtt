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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.FeatureAccessLevel
import com.example.data.PricingFeatureItem
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed

private data class VetGuideTopic(
    val id: String,
    val category: String,
    val titleSd: String,
    val titleEn: String,
    val bodySd: String,
    val bodyEn: String,
    val isPreview: Boolean = false
)

private val vetTopics = listOf(
    VetGuideTopic(
        id = "vet-care-1",
        category = "CARE",
        titleSd = "روزانو خوراڪ ۽ صاف پاڻي جي سنڀال",
        titleEn = "Daily Nutrition & Clean Water Care",
        bodySd = "ڳئون، مينهن ۽ ٻڪرين کي صاف وهندڙ پاڻي ۽ متوازن چارو (سائو چارو + خشک توڙي + ونڊو) ڏيو. گرمين ۾ ڇانو ۽ هوا جي گذرگاهه جو خيال رکو.",
        bodyEn = "Provide fresh, clean water and balanced fodder (green fodder, dry straw, and mineral-rich concentrate). Ensure ventilated shaded shelter during Sindh summers.",
        isPreview = true
    ),
    VetGuideTopic(
        id = "vet-disease-1",
        category = "DISEASES",
        titleSd = "منهن کُر (FMD) جون نشانيون",
        titleEn = "Foot & Mouth Disease (FMD) Signs",
        bodySd = "تيز بخار، منهن مان لعاب وهڻ، ڄڀ ۽ کُرن ۾ ڦڦونڊ/ڇالا ۽ خوراڪ ڇڏي ڏيڻ. بيمار جانور کي فوري طور ٻين جانورن کان الڳ ڪريو.",
        bodyEn = "High fever, excessive salivation, blisters on the mouth/hooves, and sudden drop in feed intake. Isolate affected animals immediately and call a vet.",
        isPreview = true
    ),
    VetGuideTopic(
        id = "vet-disease-2",
        category = "DISEASES",
        titleSd = "گل گھوٽو (Hemorrhagic Septicemia)",
        titleEn = "Hemorrhagic Septicemia (HS / Galghotu)",
        bodySd = "برساتي موسم ۾ وڌيڪ پکڙجندڙ خطرناڪ بيماري؛ ڳچيءَ ۾ سوڄ، ساهه کڻڻ ۾ تڪليف ۽ تيز بخار. بروقت ويڪسينيشن ئي سڀ کان محفوظ بچاءُ آهي.",
        bodyEn = "Rapid monsoon-season bacterial disease causing neck swelling, labored breathing, and high fever. Timely pre-monsoon vaccination is the best protection."
    ),
    VetGuideTopic(
        id = "vet-vaccine-1",
        category = "VACCINES",
        titleSd = "موسمي ويڪسينيشن شيڊول (سنڌ)",
        titleEn = "Seasonal Vaccination Calendar (Sindh)",
        bodySd = "• FMD (منهن کُر): سال ۾ ٻه ڀيرا (فيبروري/آگسٽ)\n• HS (گل گھوٽو): برسات کان اڳ (مئي–جون)\n• PPR (ٻڪرين جي طاعون): سال ۾ هڪ دفعو\n• Enterotoxemia: ٻڪرين ۽ رڍن لاءِ موسمي ويڪسين.",
        bodyEn = "• FMD: Twice yearly (Feb / Aug)\n• HS (Galghotu): Pre-monsoon (May–June)\n• PPR (Goats/Sheep): Once annually\n• Enterotoxemia (ETV): Seasonal booster as advised by Sindh Livestock Dept."
    ),
    VetGuideTopic(
        id = "vet-emergency-1",
        category = "EMERGENCY",
        titleSd = "هنگامي ابتدائي امداد جا قدم",
        titleEn = "Emergency First-Aid Checklist",
        bodySd = "1) بيمار جانور کي الڳ ۽ آرامده ڇانو ۾ رکو.\n2) تيز بخار يا آفري (Bloat) جي صورت ۾ پاڻمرادو دوائون نه ڏيو.\n3) فوري طور لائسنس يافته وٽرنري ڊاڪٽر يا ضلعي لائيو اسٽاڪ هيلپ لائن سان رابطو ڪريو.",
        bodyEn = "1) Isolate the animal in quiet shade.\n2) Never administer unprescribed injections or home remedies for severe bloat or high fever.\n3) Contact a licensed veterinarian or your district Livestock Department immediately."
    )
)

@Composable
fun VeterinaryInfoScreen(
    language: AppLanguage,
    feature: PricingFeatureItem?,
    onBack: () -> Unit,
    onUnlockClick: () -> Unit
) {
    val isFree = feature == null || feature.access == FeatureAccessLevel.FREE
    var selectedCategory by remember { mutableStateOf("ALL") }

    val filters = listOf(
        "ALL" to if (language == AppLanguage.SINDHI) "سڀ" else "All",
        "CARE" to if (language == AppLanguage.SINDHI) "سنڀال" else "Care",
        "DISEASES" to if (language == AppLanguage.SINDHI) "بيماريون" else "Diseases",
        "VACCINES" to if (language == AppLanguage.SINDHI) "ويڪسينيشن" else "Vaccines",
        "EMERGENCY" to if (language == AppLanguage.SINDHI) "هنگامي امداد" else "First Aid"
    )
    val items = remember(selectedCategory) {
        if (selectedCategory == "ALL") vetTopics else vetTopics.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("veterinary_info_screen")
    ) {
        EmeraldHeaderBar(
            title = if (language == AppLanguage.SINDHI) "وٽرنري معلومات" else "Veterinary Information",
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
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = GoldDeep)
                        Text(
                            text = if (language == AppLanguage.SINDHI) {
                                "تعليمي رهنمائي: بيماري جي تشخيص ۽ دوائن لاءِ هميشه لائسنس يافته وٽرنري ڊاڪٽر سان رجوع ڪريو."
                            } else {
                                "Educational guide only — always consult a licensed veterinarian for diagnosis, injections, and prescriptions."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                }
            }

            if (!isFree) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldDark,
                        border = BorderStroke(1.2.dp, GoldAccent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.SINDHI) "جهلڪ (Preview Mode)" else "Preview Mode Active",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (language == AppLanguage.SINDHI) {
                                        "مڪمل گائيڊ ${feature?.resolvedPriceText() ?: "Rs. 300 / mo"} ۾ ان لاڪ ڪريو."
                                    } else {
                                        "Unlock full guide — ${feature?.resolvedPriceText() ?: "Rs. 300 / mo"}."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onUnlockClick,
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = EmeraldDark)
                            ) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (language == AppLanguage.SINDHI) "ان لاڪ" else "Unlock", fontWeight = FontWeight.Bold)
                            }
                        }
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
                            selected = selectedCategory == key,
                            onClick = { selectedCategory = key },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            items(items, key = { it.id }) { topic ->
                val locked = !isFree && !topic.isPreview
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.9.dp, if (locked) GoldAccent.copy(alpha = 0.55f) else EmeraldPrimary.copy(alpha = 0.25f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (locked) GoldAccent.copy(alpha = 0.2f) else EmeraldPrimary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        locked -> Icons.Filled.Lock
                                        topic.category == "VACCINES" -> Icons.Filled.Vaccines
                                        topic.category == "EMERGENCY" -> Icons.Filled.Warning
                                        else -> Icons.Filled.MedicalServices
                                    },
                                    contentDescription = null,
                                    tint = if (locked) GoldDeep else if (topic.category == "EMERGENCY") WrongRed else EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.SINDHI) topic.titleSd else topic.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (locked) {
                            Text(
                                text = if (language == AppLanguage.SINDHI) {
                                    "هي حصو ان لاڪ ڪرڻ کان پوءِ پڙهي سگهبو (JazzCash / EasyPaisa تصديق)."
                                } else {
                                    "Locked — unlock via JazzCash / EasyPaisa manual verification to read the full guidance."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = GoldDeep, fontWeight = FontWeight.Medium)
                            )
                        } else {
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

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
