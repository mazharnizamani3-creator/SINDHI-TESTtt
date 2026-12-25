package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.SupportReportItem
import com.example.ui.AppText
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

private data class FaqEntry(
    val qSd: String,
    val qEn: String,
    val aSd: String,
    val aEn: String
)

private val supportFaqs = listOf(
    FaqEntry(
        qSd = "ڇا سائنس نوٽس ۽ MCQs انٽرنيٽ کان سواءِ (آف لائين) هلي سگهن ٿا؟",
        qEn = "Do Science Notes and MCQs work offline without internet?",
        aSd = "جي ها! سمورا 48+ بنيادي MCQs، گذريل پيپرز، سائنس نوٽس (6–10) ۽ توهان جا محفوظ سوال ڊوائس تي آف لائين محفوظ آهن. صرف لائيو موسم، نماز جا وقت، وڊيو ليڪچرز ۽ AI فيچرز لاءِ انٽرنيٽ گھربل آهي.",
        aEn = "Yes! All built-in MCQs, past papers, Science Notes (6–10), bookmarks, and test history stay available offline. Only live weather, prayer times, video lectures, and AI Tutor need internet."
    ),
    FaqEntry(
        qSd = "اڪائونٽ رجسٽر ۽ OTP تصديق ڪيئن ڪجي؟",
        qEn = "How do account sign-up and OTP verification work?",
        aSd = "رجسٽر ڪرڻ وقت پنهنجي اي ميل داخل ڪريو. جيڪڏهن Supabase Auth آن لائن جڙيل هجي ته تصديقي ڪوڊ اي ميل تي ايندو، ٻي صورت ۾ توهان کي ڊوائس اندر فوري ڊيمو OTP ڪوڊ ڏيکاريو ويندو.",
        aEn = "Enter your email on Register. When remote Supabase Auth is configured, a real OTP is emailed. Otherwise, a local offline demo OTP is shown so you can verify and test immediately."
    ),
    FaqEntry(
        qSd = "ايپ جون نيون اپڊيٽس ۽ نوان باب ڪيئن حاصل ڪجن؟",
        qEn = "How do I get app updates and newly added notes/MCQs?",
        aSd = "سيٽنگز ۾ 'App ورجن ۽ اپڊيٽس' تي وڃي تازيون معلومات چيڪ ڪريو. سائنس نوٽس اسڪرين تان ريموٽ سنڪ (Remote Sync) ذريعي نوان باب بنا نئين APK انسٽال ڪرڻ جي لوڊ ٿي سگهن ٿا.",
        aEn = "Open Settings → App Version & Updates to check release notes. You can also sync updated Science Notes and MCQs directly from the configured remote JSON URL without reinstalling the APK."
    ),
    FaqEntry(
        qSd = "AI استاد ۽ AI نوان سوال ڪيئن ڪم ڪن ٿا؟",
        qEn = "How do AI Tutor and AI study explanations work?",
        aSd = "AI فيچرز صرف آن لائن حالت ۾ دستياب هوندا آهن جڏهن سروس منتظم طرفان فعال هجي. سمورا آف لائين نوٽس، MCQs ۽ گذريل پيپرز هميشه مفت ۽ دستياب آهن.",
        aEn = "AI features work online when enabled by the administrator. All offline notes, MCQs, and past papers remain available anytime."
    ),
    FaqEntry(
        qSd = "غلط سوال يا ٽيڪنيڪل مسئلو ڪٿي رپورٽ ڪجي؟",
        qEn = "Where should I report an incorrect MCQ or technical bug?",
        aSd = "هيٺ ڏنل 'غلطي يا بگ رپورٽ ڪريو' فارم ڀري جمع ڪرايو يا سڌو اي ميل / واٽس اپ بٽڻ استعمال ڪري اسان جي ٽيم سان رابطو ڪريو.",
        aEn = "Use the Report a Mistake / Bug form below to save it locally or tap Email / WhatsApp Support to send it directly to our team."
    )
)

@Composable
fun SupportCenterScreen(
    language: AppLanguage,
    supportEmail: String,
    supportWhatsapp: String,
    savedReports: List<SupportReportItem>,
    onBack: () -> Unit,
    onSubmitReport: (category: String, reference: String, message: String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var expandedFaqIndex by remember { mutableIntStateOf(0) }
    val categories = remember(language) {
        listOf(
            "Wrong MCQ" to if (language == AppLanguage.SINDHI) "غلط سوال" else "Wrong MCQ",
            "Notes Issue" to if (language == AppLanguage.SINDHI) "نوٽس مسئلو" else "Notes Issue",
            "Technical Bug" to if (language == AppLanguage.SINDHI) "ٽيڪنيڪل بگ" else "Bug",
            "Suggestion" to if (language == AppLanguage.SINDHI) "تجويز" else "Idea"
        )
    }
    var selectedCategory by remember { mutableStateOf("Wrong MCQ") }
    var referenceText by remember { mutableStateOf("") }
    var bugMessage by remember { mutableStateOf("") }
    var feedbackText by remember { mutableStateOf("") }
    var showSavedReports by remember { mutableStateOf(false) }

    val sendEmail: (String, String) -> Unit = { subject, body ->
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$supportEmail")
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            context.startActivity(intent)
        }.onFailure {
            onShowToast(
                if (language == AppLanguage.SINDHI) "اي ميل ايپ دستياب ناهي ($supportEmail)"
                else "No email app found ($supportEmail)"
            )
        }
    }

    val displayWhatsapp = remember(supportWhatsapp) {
        val raw = supportWhatsapp.filter { it.isDigit() }
        if (raw.length == 12 && raw.startsWith("92")) {
            "+${raw.substring(0, 2)} ${raw.substring(2, 5)} ${raw.substring(5)}"
        } else {
            supportWhatsapp.ifBlank { "+92 318 2640708" }
        }
    }

    val openWhatsApp: () -> Unit = {
        val digits = supportWhatsapp.filter { it.isDigit() }.ifBlank { "923182640708" }
        val greeting = URLEncoder.encode(
            if (language == AppLanguage.SINDHI) "السلام عليڪم، مون کي سمارٽ سنڌ ايپ بابت مدد کپي."
            else "Assalam-o-Alaikum, I need help with Smart Sindh app.",
            "UTF-8"
        )
        runCatching {
            val uri = Uri.parse("https://wa.me/$digits?text=$greeting")
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }.onFailure {
            onShowToast(
                if (language == AppLanguage.SINDHI) "واٽس اپ نه کلي سگهيو ($displayWhatsapp)"
                else "WhatsApp not available ($displayWhatsapp)"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("support_center_screen")
    ) {
        EmeraldHeaderBar(
            title = AppText.supportCenterTitle(language),
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Heritage Support Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.72f)),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.background(
                            Brush.horizontalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldMid))
                        )
                    ) {
                        AjrakAccentStrip(height = 4.dp, goldColor = GoldBright)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SupportAgent,
                                    contentDescription = AppText.supportCenterTitle(language),
                                    tint = GoldBright,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.SINDHI) {
                                        "اسان توهان جي مدد لاءِ حاضر آهيون"
                                    } else {
                                        "We're here to help you succeed"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (language == AppLanguage.SINDHI) {
                                        "FAQ ڏسو، غلطي رپورٽ ڪريو يا سڌو اسان سان رابطو ڪريو."
                                    } else {
                                        "Browse FAQs, report wrong MCQs or bugs, or reach out directly."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color.White.copy(alpha = 0.90f)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 1. Direct Contact Buttons (Email & WhatsApp)
            item {
                SectionLabel(
                    icon = Icons.Filled.Chat,
                    text = AppText.directContactTitle(language)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Prominent Direct WhatsApp Support Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.2.dp, Color(0xFF1E8E5A)),
                        shadowElevation = 4.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_whatsapp_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF0A5C36), Color(0xFF128C4E), Color(0xFF1CA65C))
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.20f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Chat,
                                        contentDescription = "WhatsApp Support",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "WhatsApp Support",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Text(
                                        text = displayWhatsapp,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) {
                                            "سڌو واٽس اپ تي تڪڙي مدد حاصل ڪريو"
                                        } else {
                                            "Fast direct support for Smart Sindh users"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color.White.copy(alpha = 0.90f)
                                        )
                                    )
                                }
                            }
                            Button(
                                onClick = openWhatsApp,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0A5C36)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("support_whatsapp_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.SINDHI) "واٽس اپ تي چيٽ ڪريو" else "Chat on WhatsApp",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // Secondary Email Support Card
                    ContactActionCard(
                        title = if (language == AppLanguage.SINDHI) "اي ميل سپورٽ" else "Email Support",
                        subtitle = supportEmail,
                        icon = Icons.Filled.Email,
                        containerTint = EmeraldPrimary,
                        onClick = {
                            sendEmail(
                                "Smart Sindh — Support Request",
                                if (language == AppLanguage.SINDHI) "السلام عليڪم، مون کي هن موضوع بابت مدد کپي:\n"
                                else "Assalam-o-Alaikum, I need assistance with:\n"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_email_button")
                    )
                }
            }

            // 2. FAQ Accordion
            item {
                SectionLabel(
                    icon = Icons.Filled.QuestionAnswer,
                    text = AppText.faqTitle(language)
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        AjrakAccentStrip(height = 3.5.dp)
                        supportFaqs.forEachIndexed { idx, faq ->
                            val isExpanded = expandedFaqIndex == idx
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedFaqIndex = if (isExpanded) -1 else idx
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("faq_item_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) faq.qSd else faq.qEn,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isExpanded) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) faq.aSd else faq.aEn,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 22.sp
                                        ),
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                            if (idx < supportFaqs.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Report a Mistake / Bug Form
            item {
                SectionLabel(
                    icon = Icons.Filled.BugReport,
                    text = AppText.reportBugTitle(language)
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        AjrakAccentStrip(height = 3.5.dp)
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { (key, label) ->
                                    val selected = selectedCategory == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedCategory = key },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldPrimary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = referenceText,
                                onValueChange = { referenceText = it },
                                label = {
                                    Text(
                                        if (language == AppLanguage.SINDHI) {
                                            "سوال / باب جو نالو (اختياري)"
                                        } else {
                                            "Question / Chapter Reference (optional)"
                                        }
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("support_report_reference_input")
                            )

                            OutlinedTextField(
                                value = bugMessage,
                                onValueChange = { bugMessage = it },
                                label = {
                                    Text(
                                        if (language == AppLanguage.SINDHI) {
                                            "مسئلي يا غلطي جي تفصيل لکو..."
                                        } else {
                                            "Describe the mistake or bug..."
                                        }
                                    )
                                },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("support_report_message_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (bugMessage.isBlank()) {
                                            onShowToast(
                                                if (language == AppLanguage.SINDHI) "مهرباني ڪري تفصيل لکو"
                                                else "Please enter a brief description"
                                            )
                                        } else {
                                            onSubmitReport(selectedCategory, referenceText, bugMessage)
                                            referenceText = ""
                                            bugMessage = ""
                                            showSavedReports = true
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("support_submit_report_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) "محفوظ ڪريو" else "Save Report",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val body = "Category: $selectedCategory\nRef: $referenceText\n\n$bugMessage"
                                        sendEmail("Sindh Test Tayari — $selectedCategory", body)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("support_send_email_report_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Email,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (language == AppLanguage.SINDHI) "اي ميل" else "Email")
                                }
                            }

                            if (savedReports.isNotEmpty()) {
                                AjrakGoldDivider(height = 14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showSavedReports = !showSavedReports }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.SINDHI) {
                                            "توهان جون محفوظ رپورٽون (${savedReports.size})"
                                        } else {
                                            "Saved Reports (${savedReports.size})"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Icon(
                                        imageVector = if (showSavedReports) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                AnimatedVisibility(visible = showSavedReports) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        savedReports.take(5).forEach { rep ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = EmeraldPrimary.copy(alpha = 0.14f)
                                                        ) {
                                                            Text(
                                                                text = rep.category,
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    fontWeight = FontWeight.Bold
                                                                ),
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = rep.timestampLabel,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        )
                                                    }
                                                    if (rep.reference.isNotBlank()) {
                                                        Text(
                                                            text = rep.reference,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            ),
                                                            modifier = Modifier.padding(top = 4.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = rep.message,
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        ),
                                                        maxLines = 3,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(top = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Feedback & Suggestion Box
            item {
                SectionLabel(
                    icon = Icons.Filled.Feedback,
                    text = AppText.feedbackBoxTitle(language)
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.SINDHI) {
                                "سنڌ ٽيسٽ تياري کي وڌيڪ بهتر بڻائڻ لاءِ پنهنجي تجويز شيئر ڪريو."
                            } else {
                                "Share ideas for new subjects, features, or improvements."
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        OutlinedTextField(
                            value = feedbackText,
                            onValueChange = { feedbackText = it },
                            placeholder = {
                                Text(
                                    if (language == AppLanguage.SINDHI) "پنهنجي راءِ هتي لکو..."
                                    else "Write your suggestion here..."
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_feedback_input")
                        )
                        Button(
                            onClick = {
                                if (feedbackText.isBlank()) {
                                    onShowToast(
                                        if (language == AppLanguage.SINDHI) "مهرباني ڪري پنهنجي راءِ لکو"
                                        else "Please write a suggestion first"
                                    )
                                } else {
                                    onSubmitReport("Feedback", "App Suggestion", feedbackText)
                                    feedbackText = ""
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = EmeraldDark
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("support_submit_feedback_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.SINDHI) "راءِ موڪليو" else "Send Feedback",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SectionLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
    }
}

@Composable
private fun ContactActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, containerTint.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column {
            AjrakAccentStrip(height = 3.dp, goldColor = GoldAccent)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(containerTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (containerTint == EmeraldPrimary) EmeraldBright else GoldDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
