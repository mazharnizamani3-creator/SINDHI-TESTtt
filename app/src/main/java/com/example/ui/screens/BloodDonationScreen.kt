package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.util.Patterns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.window.Dialog
import com.example.data.AppLanguage
import com.example.data.BloodDonor
import com.example.data.SINDH_BLOOD_GROUPS
import com.example.data.SINDH_CIVIL_HOSPITALS
import com.example.ui.components.EnglishText
import com.example.ui.components.SindhiText
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedDark
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.WrongRed
import java.net.URLEncoder

@Composable
fun BloodDonationScreen(
    language: AppLanguage,
    donors: List<BloodDonor>,
    onRegisterDonor: (BloodDonor) -> Unit,
    onDeleteDonor: (String) -> Unit,
    onBack: () -> Unit,
    isCloudSynced: Boolean = false
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("ALL") }
    var selectedHospital by remember { mutableStateOf("All Hospitals") }
    var showHospitalDropdown by remember { mutableStateOf(false) }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var donorToDelete by remember { mutableStateOf<BloodDonor?>(null) }

    val filteredDonors = remember(donors, searchQuery, selectedGroup, selectedHospital) {
        donors.filter { donor ->
            val groupMatch = selectedGroup == "ALL" || donor.bloodGroup.equals(selectedGroup, ignoreCase = true)
            val hospitalMatch = selectedHospital == "All Hospitals" ||
                donor.nearestHospital.contains(selectedHospital.removePrefix("Civil Hospital "), ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                donor.fullName.lowercase().contains(q) ||
                donor.area.lowercase().contains(q) ||
                donor.nearestHospital.lowercase().contains(q) ||
                donor.bloodGroup.lowercase().contains(q)
            groupMatch && hospitalMatch && queryMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("blood_donation_screen")
    ) {
        // Curved Emerald Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary)),
                    shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
                )
                .padding(top = topInset + 8.dp, bottom = 14.dp, start = 8.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EnglishText(
                        text = "Blood Donation",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    SindhiText(
                        text = "بلڊ ڊونيشن ۽ انساني خدمت",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isCloudSynced) EmeraldBright.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, GoldBright.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isCloudSynced) Color(0xFF4ADE80) else GoldBright)
                        )
                        EnglishText(
                            text = if (isCloudSynced) "LIVE" else "FREE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("blood_needed_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = bottomInset + 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bold Ajrak Red Emergency Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.72f)),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(listOf(AjrakRedDark, AjrakRed, Color(0xFFC24A3E)))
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
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bloodtype,
                                    contentDescription = "Emergency Blood",
                                    tint = GoldBright,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                EnglishText(
                                    text = "Need Blood Urgently?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                SindhiText(
                                    text = "رت جي ضرورت آهي؟",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Prominent Register as Donor button
                        Button(
                            onClick = { showRegisterDialog = true },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = AjrakRedDark
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_register_donor_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolunteerActivism,
                                contentDescription = null,
                                tint = AjrakRed,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            EnglishText(
                                text = "Register as Donor",
                                style = MaterialTheme.typography.labelLarge,
                                color = AjrakRedDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            SindhiText(
                                text = "بلڊ ڊونر بڻجو",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Quick Blood Group Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedGroup == "ALL",
                        onClick = { selectedGroup = "ALL" },
                        label = {
                            EnglishText(
                                text = "All (${donors.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedGroup == "ALL") Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                    SINDH_BLOOD_GROUPS.forEach { bg ->
                        val active = selectedGroup == bg
                        FilterChip(
                            selected = active,
                            onClick = { selectedGroup = bg },
                            label = {
                                EnglishText(
                                    text = bg,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else AjrakRed,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AjrakRed,
                                selectedLabelColor = Color.White,
                                containerColor = AjrakRed.copy(alpha = 0.08f)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = AjrakRed.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("filter_group_$bg")
                        )
                    }
                }
            }

            // Elevated Hospital Dropdown + Search Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            EnglishText(
                                text = "Search donor name, district, or area...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Search", tint = EmeraldPrimary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = CreamOutline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("blood_donor_search_input")
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { showHospitalDropdown = true },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, CreamOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalHospital,
                                        contentDescription = null,
                                        tint = AjrakRed,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    EnglishText(
                                        text = selectedHospital,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = "Choose Hospital",
                                    tint = EmeraldPrimary
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showHospitalDropdown,
                            onDismissRequest = { showHospitalDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { EnglishText("All Hospitals", style = MaterialTheme.typography.bodyMedium) },
                                onClick = {
                                    selectedHospital = "All Hospitals"
                                    showHospitalDropdown = false
                                }
                            )
                            SINDH_CIVIL_HOSPITALS.forEach { hospital ->
                                DropdownMenuItem(
                                    text = { EnglishText(hospital, style = MaterialTheme.typography.bodyMedium) },
                                    onClick = {
                                        selectedHospital = hospital
                                        showHospitalDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Donor List / Empty State
            if (filteredDonors.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("blood_donors_empty_state")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(AjrakRed.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bloodtype,
                                    contentDescription = null,
                                    tint = AjrakRed,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            EnglishText(
                                text = if (donors.isEmpty()) "No Donors Registered Yet" else "No Matching Donors",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            SindhiText(
                                text = if (donors.isEmpty()) "پهريون بلڊ ڊونر بڻجي ڪنهن جي جان بچايو"
                                else "ٻيو بلڊ گروپ يا اسپتال چونڊيو",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    if (donors.isEmpty()) showRegisterDialog = true
                                    else {
                                        searchQuery = ""
                                        selectedGroup = "ALL"
                                        selectedHospital = "All Hospitals"
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.height(48.dp)
                            ) {
                                EnglishText(
                                    text = if (donors.isEmpty()) "Register as Donor" else "Reset Filters",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                items(filteredDonors, key = { it.id }) { donor ->
                    ModernDonorCard(
                        donor = donor,
                        onCallClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${donor.phone.trim()}")))
                            }.onFailure {
                                Toast.makeText(context, "No dialer app available", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onWhatsAppClick = {
                            val raw = donor.phone.filter(Char::isDigit)
                            val waNum = if (raw.startsWith("0") && raw.length == 11) "92${raw.drop(1)}" else raw
                            val msg = URLEncoder.encode(
                                "Assalam-o-Alaikum ${donor.fullName}, we urgently need ${donor.bloodGroup} blood near ${donor.nearestHospital}.",
                                "UTF-8"
                            )
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNum?text=$msg")))
                            }.onFailure {
                                Toast.makeText(context, "WhatsApp not available", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDeleteClick = { donorToDelete = donor }
                    )
                }
            }
        }
    }

    if (showRegisterDialog) {
        RegisterDonorDialog(
            onDismiss = { showRegisterDialog = false },
            onSubmit = { donor ->
                onRegisterDonor(donor)
                showRegisterDialog = false
            }
        )
    }

    donorToDelete?.let { donor ->
        AlertDialog(
            onDismissRequest = { donorToDelete = null },
            title = { EnglishText("Remove Donor?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                EnglishText(
                    "Remove ${donor.fullName} (${donor.bloodGroup}) from the directory?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDonor(donor.id)
                        donorToDelete = null
                    }
                ) {
                    EnglishText("Remove", style = MaterialTheme.typography.labelLarge, color = WrongRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { donorToDelete = null }) {
                    EnglishText("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }
}

@Composable
private fun ModernDonorCard(
    donor: BloodDonor,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CreamOutline),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Circular Ajrak Red Blood Group Badge
                Surface(
                    shape = CircleShape,
                    color = AjrakRed,
                    border = BorderStroke(2.dp, GoldBright.copy(alpha = 0.6f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        EnglishText(
                            text = donor.bloodGroup,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EnglishText(
                            text = donor.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        // Availability status dot + badge
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF16A34A).copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF16A34A))
                                )
                                EnglishText(
                                    text = "Available",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF15803D),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(14.dp))
                        EnglishText(
                            text = donor.area.ifBlank { "Sindh" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (donor.nearestHospital.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.LocalHospital, contentDescription = null, tint = AjrakRed, modifier = Modifier.size(14.dp))
                            EnglishText(
                                text = donor.nearestHospital,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove Donor",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Direct Call & WhatsApp Pill Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("call_donor_${donor.id}")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    EnglishText("Call", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onWhatsAppClick,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, Color(0xFF128C4E)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF128C4E)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("whatsapp_donor_${donor.id}")
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    EnglishText("WhatsApp", style = MaterialTheme.typography.labelLarge, color = Color(0xFF128C4E), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RegisterDonorDialog(
    onDismiss: () -> Unit,
    onSubmit: (BloodDonor) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("O+") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var hospital by remember { mutableStateOf(SINDH_CIVIL_HOSPITALS.first()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.72f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EnglishText(
                    text = "Register as Blood Donor",
                    style = MaterialTheme.typography.titleMedium,
                    color = AjrakRed,
                    fontWeight = FontWeight.ExtraBold
                )
                SindhiText(
                    text = "بلڊ ڊونر طور پنهنجو نالو رجسٽر ڪريو",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorMsg = null },
                    label = { Text("Full Name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SINDH_BLOOD_GROUPS.forEach { bg ->
                        val active = selectedGroup == bg
                        FilterChip(
                            selected = active,
                            onClick = { selectedGroup = bg },
                            label = {
                                EnglishText(
                                    text = bg,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else AjrakRed,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AjrakRed,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; errorMsg = null },
                    label = { Text("Phone / WhatsApp Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it; errorMsg = null },
                    label = { Text("City / District / Area") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = hospital,
                    onValueChange = { hospital = it; errorMsg = null },
                    label = { Text("Nearest Civil Hospital") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = null },
                    label = { Text("Email (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                errorMsg?.let { msg ->
                    EnglishText(msg, style = MaterialTheme.typography.bodySmall, color = WrongRed, fontWeight = FontWeight.SemiBold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(0.8f)
                            .height(48.dp)
                    ) {
                        EnglishText("Cancel", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            when {
                                fullName.isBlank() -> errorMsg = "Please enter your full name."
                                phone.filter(Char::isDigit).length < 7 -> errorMsg = "Enter a valid phone number."
                                area.isBlank() -> errorMsg = "Enter your city or area."
                                hospital.isBlank() -> errorMsg = "Enter nearest Civil Hospital."
                                email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> errorMsg = "Enter a valid email address."
                                else -> {
                                    onSubmit(
                                        BloodDonor(
                                            fullName = fullName.trim(),
                                            bloodGroup = selectedGroup,
                                            phone = phone.trim(),
                                            email = email.trim(),
                                            area = area.trim(),
                                            nearestHospital = hospital.trim()
                                        )
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = AjrakRed, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("save_donor_button")
                    ) {
                        EnglishText("Save Live", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
