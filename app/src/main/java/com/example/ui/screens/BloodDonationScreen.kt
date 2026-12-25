package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.util.Patterns
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.BloodDonor
import com.example.data.SINDH_BLOOD_GROUPS
import com.example.data.SINDH_CIVIL_HOSPITALS
import com.example.ui.components.AjrakAccentStrip
import com.example.ui.components.EmeraldHeaderBar
import com.example.ui.components.LtrText
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedContainer

private enum class BloodDonationTab {
    DONOR,
    NEEDED
}

@Composable
fun BloodDonationScreen(
    language: AppLanguage,
    donors: List<BloodDonor>,
    onRegisterDonor: (BloodDonor) -> Unit,
    onDeleteDonor: (String) -> Unit,
    onBack: () -> Unit
) {
    val isSd = language == AppLanguage.SINDHI
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val activeTab = if (selectedTabIndex == 0) BloodDonationTab.DONOR else BloodDonationTab.NEEDED
    var donorToDelete by remember { mutableStateOf<BloodDonor?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("blood_donation_screen")
    ) {
        EmeraldHeaderBar(
            title = if (isSd) "بلڊ ڊونيشن / Blood Donation" else "Blood Donation • بلڊ ڊونيشن",
            onBackClick = onBack,
            roundedBottom = false
        )
        AjrakAccentStrip(height = 4.dp, backgroundColor = EmeraldDark, goldColor = GoldBright)

        // Hero open banner + two prominent tabs
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EmeraldDark,
                            EmeraldPrimary.copy(alpha = 0.94f)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(WrongRed.copy(alpha = 0.90f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolunteerActivism,
                        contentDescription = "Blood Donation",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isSd) "سڀني لاءِ مفت • انساني خدمت" else "100% Free & Open Community Hub",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (isSd) {
                            "رت عطيو ڪندڙ طور رجسٽر ٿيو يا ويجهي سول اسپتال مطابق ڊونر ڳوليو."
                        } else {
                            "Register as a donor or search available donors by Civil Hospital, area, or blood group."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.90f),
                            lineHeight = 17.sp
                        )
                    )
                }
            }

            // Two prominent distinct entry tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BloodModeCard(
                    title = if (isSd) "خون عطيو ڪندڙ" else "Blood Donor",
                    subtitle = if (isSd) "I Want to Donate" else "خون عطيو ڪندڙ",
                    icon = Icons.Filled.VolunteerActivism,
                    selected = activeTab == BloodDonationTab.DONOR,
                    accentColor = EmeraldBright,
                    onClick = { selectedTabIndex = 0 },
                    testTag = "tab_blood_donor",
                    modifier = Modifier.weight(1f)
                )
                BloodModeCard(
                    title = if (isSd) "خون جي ضرورت آهي" else "Blood Needed",
                    subtitle = if (isSd) "Find a Donor (${donors.size})" else "خون جي ضرورت (${donors.size})",
                    icon = Icons.Filled.Bloodtype,
                    selected = activeTab == BloodDonationTab.NEEDED,
                    accentColor = WrongRed,
                    onClick = { selectedTabIndex = 1 },
                    testTag = "tab_blood_needed",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        AnimatedContent(
            targetState = activeTab,
            label = "blood_donation_tab_content",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                BloodDonationTab.DONOR -> BloodDonorFormTab(
                    language = language,
                    onRegisterDonor = { donor ->
                        onRegisterDonor(donor)
                    },
                    onViewDonors = { selectedTabIndex = 1 }
                )

                BloodDonationTab.NEEDED -> BloodNeededSearchTab(
                    language = language,
                    donors = donors,
                    onDeleteRequest = { donorToDelete = it },
                    onSwitchToRegister = { selectedTabIndex = 0 }
                )
            }
        }
    }

    donorToDelete?.let { donor ->
        AlertDialog(
            onDismissRequest = { donorToDelete = null },
            title = {
                Text(if (isSd) "ڊونر پروفائيل هٽايو؟" else "Remove Donor Profile?")
            },
            text = {
                Text(
                    if (isSd) {
                        "ڇا توهان واقعي ${donor.fullName} (${donor.bloodGroup}) کي ڊونرز جي لسٽ مان هٽائڻ چاهيو ٿا؟"
                    } else {
                        "Remove ${donor.fullName} (${donor.bloodGroup}) from the local donors list?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDonor(donor.id)
                        donorToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongRed)
                ) {
                    Text(if (isSd) "هٽايو" else "Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { donorToDelete = null }) {
                    Text(if (isSd) "رد ڪريو" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun BloodModeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color.White else Color.White.copy(alpha = 0.14f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) GoldBright else Color.White.copy(alpha = 0.30f)
        ),
        shadowElevation = if (selected) 4.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 78.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) accentColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.16f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) accentColor else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (selected) EmeraldDark else Color.White
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (selected) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.85f),
                        fontSize = 10.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BloodDonorFormTab(
    language: AppLanguage,
    onRegisterDonor: (BloodDonor) -> Unit,
    onViewDonors: () -> Unit
) {
    val isSd = language == AppLanguage.SINDHI
    var fullName by remember { mutableStateOf("") }
    var selectedBloodGroup by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var nearestHospital by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lastSavedDonor by remember { mutableStateOf<BloodDonor?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("blood_donor_form_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (lastSavedDonor != null) {
            item {
                val saved = lastSavedDonor!!
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.2.dp, EmeraldBright),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("donor_saved_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Saved",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (isSd) {
                                    "توهان جو ڊونر پروفائيل محفوظ ٿي ويو!"
                                } else {
                                    "Donor profile saved successfully!"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDark
                                )
                            )
                        }
                        Text(
                            text = if (isSd) {
                                "${saved.fullName} (${saved.bloodGroup}) هاڻي ڊونرز جي لسٽ ۾ موجود آهي."
                            } else {
                                "${saved.fullName} (${saved.bloodGroup}) is now visible in the Blood Needed list."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        OutlinedButton(
                            onClick = onViewDonors,
                            border = BorderStroke(1.dp, EmeraldPrimary),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("view_saved_donors_button")
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSd) "ڊونرز جي لسٽ ڏسو" else "View Available Donors")
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isSd) "بلڊ ڊونر رجسٽريشن فارم" else "Blood Donor Registration",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = if (isSd) {
                            "مهرباني ڪري پنهنجي صحيح ڄاڻ لکو ته جيئن ضرورت جي وقت ماڻهو سڌو رابطو ڪري سگهن."
                        } else {
                            "Enter accurate details so patients and families can contact you in an emergency."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    // Full Name
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            errorMessage = null
                        },
                        label = { Text(if (isSd) "مڪمل نالو (Full Name) *" else "Full Name *") },
                        leadingIcon = {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = EmeraldMid)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donor_name_input")
                    )

                    // Blood Group chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isSd) "بلڊ گروپ چونڊيو (Blood Group) *" else "Select Blood Group *",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SINDH_BLOOD_GROUPS.forEach { group ->
                                val selected = selectedBloodGroup == group
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedBloodGroup = group
                                        errorMessage = null
                                    },
                                    label = {
                                        LtrText(
                                            text = group,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (selected) Color.White else WrongRed
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = WrongRed,
                                        selectedLabelColor = Color.White,
                                        containerColor = WrongRedContainer.copy(alpha = 0.55f)
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = WrongRed.copy(alpha = 0.45f),
                                        selectedBorderColor = WrongRed
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("blood_group_chip_$group")
                                )
                            }
                        }
                    }

                    // Phone Number
                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            errorMessage = null
                        },
                        label = { Text(if (isSd) "فون نمبر (Phone Number) *" else "Phone Number *") },
                        placeholder = { LtrText("0300-1234567") },
                        leadingIcon = {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = EmeraldMid)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donor_phone_input")
                    )

                    // Email Address
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorMessage = null
                        },
                        label = { Text(if (isSd) "اي ميل ايڊريس (Email Address) *" else "Email Address *") },
                        placeholder = { LtrText("name@example.com") },
                        leadingIcon = {
                            Icon(Icons.Filled.Email, contentDescription = null, tint = EmeraldMid)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donor_email_input")
                    )

                    // Location / Area
                    OutlinedTextField(
                        value = area,
                        onValueChange = {
                            area = it
                            errorMessage = null
                        },
                        label = { Text(if (isSd) "علائقو / شهر / ڳوٺ (Area / City) *" else "Location / Area (City, Town, or Village) *") },
                        leadingIcon = {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GoldDeep)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donor_area_input")
                    )

                    // Nearest Civil Hospital (editable + quick suggestions)
                    OutlinedTextField(
                        value = nearestHospital,
                        onValueChange = {
                            nearestHospital = it
                            errorMessage = null
                        },
                        label = { Text(if (isSd) "ويجهو سول اسپتال (Nearest Civil Hospital) *" else "Nearest Civil Hospital *") },
                        placeholder = { LtrText("e.g., Civil Hospital Hyderabad") },
                        leadingIcon = {
                            Icon(Icons.Filled.LocalHospital, contentDescription = null, tint = WrongRed)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donor_hospital_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isSd) "جلد چونڊ لاءِ اسپتالون:" else "Quick select Sindh Civil Hospital:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SINDH_CIVIL_HOSPITALS.forEach { hospital ->
                                val selected = nearestHospital.equals(hospital, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        nearestHospital = hospital
                                        errorMessage = null
                                    },
                                    label = {
                                        LtrText(
                                            text = hospital.removePrefix("Civil Hospital "),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    errorMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WrongRedContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msg,
                                color = WrongRed,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            when {
                                fullName.isBlank() -> errorMessage = if (isSd) "مهرباني ڪري مڪمل نالو لکو." else "Please enter your full name."
                                selectedBloodGroup.isBlank() -> errorMessage = if (isSd) "مهرباني ڪري بلڊ گروپ چونڊيو." else "Please select a blood group."
                                phone.trim().length < 7 -> errorMessage = if (isSd) "مهرباني ڪري صحيح فون نمبر لکو." else "Please enter a valid phone number."
                                email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
                                    errorMessage = if (isSd) "مهرباني ڪري صحيح اي ميل ايڊريس لکو." else "Please enter a valid email address."
                                }
                                area.isBlank() -> errorMessage = if (isSd) "مهرباني ڪري پنهنجو شهر يا علائقو لکو." else "Please enter your city, town, or village."
                                nearestHospital.isBlank() -> errorMessage = if (isSd) "مهرباني ڪري ويجهي سول اسپتال جو نالو لکو." else "Please enter your nearest Civil Hospital."
                                else -> {
                                    val saved = BloodDonor(
                                        fullName = fullName.trim(),
                                        bloodGroup = selectedBloodGroup,
                                        phone = phone.trim(),
                                        email = email.trim(),
                                        area = area.trim(),
                                        nearestHospital = nearestHospital.trim()
                                    )
                                    onRegisterDonor(saved)
                                    lastSavedDonor = saved
                                    fullName = ""
                                    selectedBloodGroup = ""
                                    phone = ""
                                    email = ""
                                    area = ""
                                    nearestHospital = ""
                                    errorMessage = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_donor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolunteerActivism,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSd) "ڊونر طور محفوظ ڪريو" else "Save Donor Profile",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun BloodNeededSearchTab(
    language: AppLanguage,
    donors: List<BloodDonor>,
    onDeleteRequest: (BloodDonor) -> Unit,
    onSwitchToRegister: () -> Unit
) {
    val context = LocalContext.current
    val isSd = language == AppLanguage.SINDHI
    var searchQuery by remember { mutableStateOf("") }
    var bloodGroupFilter by remember { mutableStateOf("ALL") }

    val filteredDonors = remember(donors, searchQuery, bloodGroupFilter) {
        donors.filter { it.matchesQuery(searchQuery, bloodGroupFilter) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("blood_needed_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Prominent Search Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isSd) {
                                "سول اسپتال، شهر يا بلڊ گروپ ڳوليو..."
                            } else {
                                "Search by Civil Hospital, Area, or Blood Group..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search donors", tint = EmeraldPrimary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("clear_donor_search_button")
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blood_donor_search_input")
                )

                // Blood Group quick filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allSelected = bloodGroupFilter == "ALL"
                    FilterChip(
                        selected = allSelected,
                        onClick = { bloodGroupFilter = "ALL" },
                        label = {
                            Text(
                                text = if (isSd) "سڀ (${donors.size})" else "All (${donors.size})",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("filter_group_ALL")
                    )
                    SINDH_BLOOD_GROUPS.forEach { group ->
                        val selected = bloodGroupFilter == group
                        FilterChip(
                            selected = selected,
                            onClick = { bloodGroupFilter = group },
                            label = {
                                LtrText(
                                    text = group,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color.White else WrongRed
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WrongRed,
                                selectedLabelColor = Color.White,
                                containerColor = WrongRedContainer.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("filter_group_$group")
                        )
                    }
                }
            }
        }

        if (filteredDonors.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blood_donors_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(WrongRedContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bloodtype,
                                contentDescription = null,
                                tint = WrongRed,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = if (donors.isEmpty()) {
                                if (isSd) "اڃا تائين ڪو به ڊونر رجسٽر نه آهي" else "No Donors Registered Yet"
                            } else {
                                if (isSd) "توهان جي ڳولا مطابق ڪو ڊونر نه مليو" else "No Matching Donors Found"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (donors.isEmpty()) {
                                if (isSd) {
                                    "پهريون خون عطيو ڪندڙ بڻجو ۽ پنهنجو نالو رجسٽر ڪري ڪنهن جي جان بچائڻ ۾ مدد ڪريو."
                                } else {
                                    "Be the first to register as a blood donor and help save a life in your city."
                                }
                            } else {
                                if (isSd) {
                                    "مهرباني ڪري ٻيو اسپتال نالو، علائقو يا بلڊ گروپ ڳوليو."
                                } else {
                                    "Try clearing your search or choosing a different blood group filter."
                                }
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (donors.isEmpty()) {
                            Button(
                                onClick = onSwitchToRegister,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("empty_state_register_button")
                            ) {
                                Icon(Icons.Filled.VolunteerActivism, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSd) "ڊونر طور رجسٽر ٿيو" else "Register as a Donor")
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    bloodGroupFilter = "ALL"
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (isSd) "فلٽر صاف ڪريو" else "Reset Search & Filter")
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredDonors, key = { it.id }) { donor ->
                BloodDonorCard(
                    donor = donor,
                    language = language,
                    onCallClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${donor.phone.trim()}"))
                        runCatching { context.startActivity(intent) }
                            .onFailure {
                                Toast.makeText(
                                    context,
                                    if (isSd) "فون ڊائلر نه مليو" else "No dialer app available",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    },
                    onEmailClick = {
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${donor.email.trim()}"))
                        runCatching { context.startActivity(intent) }
                            .onFailure {
                                Toast.makeText(
                                    context,
                                    if (isSd) "اي ميل ايپ نه ملي" else "No email app available",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    },
                    onDeleteClick = { onDeleteRequest(donor) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun BloodDonorCard(
    donor: BloodDonor,
    language: AppLanguage,
    onCallClick: () -> Unit,
    onEmailClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isSd = language == AppLanguage.SINDHI
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("donor_card_${donor.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Bold Blood Group Badge + Name + Delete icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WrongRed,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        LtrText(
                            text = donor.bloodGroup,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 19.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = donor.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (donor.area.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = GoldDeep,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = donor.area,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_donor_${donor.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = if (isSd) "ڊونر هٽايو" else "Remove donor",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Hospital pill
            if (donor.nearestHospital.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(0.6.dp, EmeraldMid.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalHospital,
                            contentDescription = null,
                            tint = WrongRed,
                            modifier = Modifier.size(17.dp)
                        )
                        LtrText(
                            text = donor.nearestHospital,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Contact info lines
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(15.dp))
                    LtrText(
                        text = donor.phone,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
                if (donor.email.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(15.dp))
                        LtrText(
                            text = donor.email,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Direct Call & Email Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("call_donor_${donor.id}")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSd) "ڪال ڪريو" else "Call",
                        fontWeight = FontWeight.Bold
                    )
                }
                if (donor.email.isNotBlank()) {
                    OutlinedButton(
                        onClick = onEmailClick,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, EmeraldPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("email_donor_${donor.id}")
                    ) {
                        Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSd) "اي ميل" else "Email",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
