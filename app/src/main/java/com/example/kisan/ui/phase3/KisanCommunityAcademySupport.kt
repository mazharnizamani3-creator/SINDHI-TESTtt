package com.example.kisan.ui.phase3

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.VideoItem
import com.example.kisan.data.KisanAnnouncement
import com.example.kisan.data.KisanCatalog
import com.example.kisan.data.KisanCommunityPost
import com.example.kisan.data.KisanDistrict
import com.example.kisan.data.MandiDateHelper
import com.example.kisan.ui.components.KisanListenButton
import com.example.kisan.ui.components.KisanRtlText
import com.example.kisan.ui.components.KisanSourceBadge
import com.example.kisan.ui.components.rememberKisanSpeaker
import com.example.ui.screens.InAppVideoPlayerDialog
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.AjrakRedSoft
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun KisanCommunityTab(
    selectedDistrict: KisanDistrict,
    currentUid: String?,
    isSindhi: Boolean,
    posts: List<KisanCommunityPost>,
    onCreatePost: (cropType: String, question: String, photoUri: Uri?) -> Unit,
    onToggleLike: (KisanCommunityPost) -> Unit,
    onAddComment: (KisanCommunityPost, String) -> Unit,
    onMarkHelpful: (KisanCommunityPost, String) -> Unit,
    onReportPost: (KisanCommunityPost) -> Unit
) {
    val cropChoices = remember { listOf("General") + KisanCatalog.cropCalendars.map { it.nameEn } }
    var selectedCrop by remember { mutableStateOf("General") }
    var questionText by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var filterDistrictOnly by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri
    }

    val visiblePosts = remember(posts, filterDistrictOnly, selectedDistrict) {
        if (filterDistrictOnly) posts.filter { it.district.equals(selectedDistrict.nameEn, ignoreCase = true) }
        else posts
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Forum, contentDescription = null, tint = GoldAccent)
                        KisanRtlText(
                            text = if (isSindhi) "ڪسان ڪميونٽي (سوال ۽ جواب)" else "Kisan Community Q&A",
                            isRtl = isSindhi,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        "Ask fellow Sindh farmers, share field photos, vote helpful answers, and report misinformation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Ask Question Composer
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isSindhi) "پنهنجو سوال پڇو" else "Ask a Farming Question", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        cropChoices.forEach { crop ->
                            FilterChip(
                                selected = selectedCrop == crop,
                                onClick = { selectedCrop = crop },
                                label = { Text(crop) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        placeholder = { Text(if (isSindhi) "فصل جو مسئلو لکو..." else "Share your crop question or local experience...") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("kisan_community_input")
                    )
                    photoUri?.let { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = "Attached field photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(10.dp))
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Attach photo", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (photoUri != null) "Change Photo" else "Photo")
                        }
                        Button(
                            onClick = {
                                onCreatePost(selectedCrop, questionText.trim(), photoUri)
                                questionText = ""
                                photoUri = null
                            },
                            enabled = questionText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("kisan_community_post_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isSindhi) "پوسٽ ڪريو" else "Post Question", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !filterDistrictOnly,
                    onClick = { filterDistrictOnly = false },
                    label = { Text("All Sindh (${posts.size})") },
                    modifier = Modifier.height(48.dp)
                )
                FilterChip(
                    selected = filterDistrictOnly,
                    onClick = { filterDistrictOnly = true },
                    label = { Text(selectedDistrict.nameEn) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        if (visiblePosts.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No community posts yet in this filter. Be the first farmer to ask a question!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(visiblePosts, key = { it.id }) { post ->
                CommunityPostCard(
                    post = post,
                    currentUid = currentUid,
                    isSindhi = isSindhi,
                    onToggleLike = { onToggleLike(post) },
                    onAddComment = { txt -> onAddComment(post, txt) },
                    onMarkHelpful = { cid -> onMarkHelpful(post, cid) },
                    onReport = { onReportPost(post) }
                )
            }
        }
    }
}

@Composable
private fun CommunityPostCard(
    post: KisanCommunityPost,
    currentUid: String?,
    isSindhi: Boolean,
    onToggleLike: () -> Unit,
    onAddComment: (String) -> Unit,
    onMarkHelpful: (String) -> Unit,
    onReport: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var replyDraft by remember { mutableStateOf("") }
    val liked = currentUid != null && post.likedBy.contains(currentUid)

    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.authorName.ifBlank { "Sindh Farmer" }, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Text("${post.district} • ${post.cropType} • ${MandiDateHelper.formatUpdatedLabel(post.updatedAt).take(11)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onReport, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Flag, contentDescription = "Report misinformation", tint = if (post.reportsCount > 0) AjrakRed else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }

            KisanRtlText(text = post.questionText, isRtl = isSindhi, style = MaterialTheme.typography.bodyMedium)

            if (post.photoUrl.isNotBlank()) {
                AsyncImage(
                    model = post.photoUrl,
                    contentDescription = "Farmer post photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onToggleLike, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Rounded.ThumbUp, contentDescription = "Like", tint = if (liked) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${post.likesCount}", color = if (liked) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = { expanded = !expanded }, modifier = Modifier.height(48.dp)) {
                    Text("${post.comments.size} Replies")
                    Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = "Toggle replies")
                }
            }

            if (expanded) {
                HorizontalDivider(color = CreamOutline)
                post.comments.forEach { c ->
                    val isHelpful = c.id == post.helpfulCommentId && post.helpfulCommentId.isNotBlank()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isHelpful) EmeraldLightContainer else Color.White,
                        border = BorderStroke(1.dp, if (isHelpful) EmeraldPrimary else CreamOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(c.authorName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                if (c.isVerifiedExpert) {
                                    Icon(Icons.Rounded.Verified, contentDescription = "Verified expert", tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                                    Text("Expert", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                }
                                if (isHelpful) {
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Helpful", tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                                    Text("Helpful", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(c.text, style = MaterialTheme.typography.bodySmall)
                            if (!isHelpful && currentUid == post.authorUid && currentUid != null) {
                                TextButton(onClick = { onMarkHelpful(c.id) }, modifier = Modifier.height(48.dp)) {
                                    Text("Mark Helpful", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        placeholder = { Text("Write reply...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onAddComment(replyDraft)
                            replyDraft = ""
                        },
                        enabled = replyDraft.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Send")
                    }
                }
            }
        }
    }
}

@Composable
fun KisanAcademyTab(
    isSindhi: Boolean,
    academyVideos: List<VideoItem>
) {
    val speak = rememberKisanSpeaker()
    val dailyTip = remember { KisanCatalog.todayTip() }
    var playingVideo by remember { mutableStateOf<VideoItem?>(null) }
    var expandedGuideId by remember { mutableStateOf<String?>(KisanCatalog.academyGuides.firstOrNull()?.id) }

    val kisanVideos = remember(academyVideos) {
        val agri = academyVideos.filter { v ->
            val blob = "${v.title} ${v.description} ${v.category.name}".lowercase()
            listOf("kisan", "crop", "farm", "agri", "cotton", "wheat", "mango", "soil", "drip", "زراعت", "فصل").any { blob.contains(it) }
        }
        agri.ifEmpty { academyVideos.take(6) }
    }

    playingVideo?.let { vid ->
        InAppVideoPlayerDialog(video = vid, onDismiss = { playingVideo = null })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = GoldAccent)
                        KisanRtlText(
                            text = if (isSindhi) "ڪسان سکيا اڪيڊمي" else "Kisan Academy",
                            isRtl = isSindhi,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    KisanRtlText(
                        text = if (isSindhi) "1 منٽ جي روزاني زرعي صلاح: ${dailyTip.first}" else "1-Minute Daily Tip: ${dailyTip.second}",
                        isRtl = isSindhi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    KisanListenButton(
                        label = if (isSindhi) "صلاح ٻڌو" else "Listen to Daily Tip",
                        onClick = { speak(if (isSindhi) dailyTip.first else dailyTip.second, isSindhi) }
                    )
                }
            }
        }

        item {
            Text(
                if (isSindhi) "سکيا وڊيوز (اندرين پليئر ۾ هلايو)" else "Training Videos (In-App Player)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark
            )
        }

        if (kisanVideos.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No Kisan training videos added yet. Admins can upload videos in Admin Panel → Library.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(kisanVideos, key = { it.id }) { vid ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, CreamOutline),
                    modifier = Modifier.fillMaxWidth().clickable { playingVideo = vid }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = "Play video", tint = AjrakRed, modifier = Modifier.size(40.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            KisanRtlText(
                                text = vid.title,
                                isRtl = isSindhi && vid.title.any { it in '\u0600'..'\u06FF' },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldDark
                            )
                            Text(
                                text = listOfNotNull(vid.creator.takeIf { it.isNotBlank() }, vid.durationLabel.takeIf { it.isNotBlank() }).joinToString(" • ").ifBlank { vid.category.name },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                if (isSindhi) "مٽي، آرگينڪ، ڊرپ ۽ جديد مشينري گائيڊ" else "Practical Farming Guides (Offline Saved)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark
            )
        }

        items(KisanCatalog.academyGuides, key = { it.id }) { guide ->
            val isOpen = expandedGuideId == guide.id
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, if (isOpen) EmeraldPrimary else CreamOutline),
                modifier = Modifier.fillMaxWidth().clickable { expandedGuideId = if (isOpen) null else guide.id }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(guide.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            KisanRtlText(
                                text = if (isSindhi) guide.titleSd else guide.titleEn,
                                isRtl = isSindhi,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldDark
                            )
                        }
                        Icon(if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                    }
                    KisanRtlText(
                        text = if (isSindhi) guide.summarySd else guide.summaryEn,
                        isRtl = isSindhi,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (isOpen) {
                        HorizontalDivider(color = CreamOutline)
                        val steps = if (isSindhi) guide.keyStepsSd else guide.keyStepsEn
                        steps.forEachIndexed { idx, s ->
                            KisanRtlText(text = "${idx + 1}. $s", isRtl = isSindhi, style = MaterialTheme.typography.bodySmall)
                        }
                        KisanListenButton(
                            label = if (isSindhi) "گائيڊ ٻڌو" else "Listen to Guide",
                            onClick = { speak(steps.joinToString(". "), isSindhi) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KisanSupportTab(
    selectedDistrict: KisanDistrict,
    isSindhi: Boolean,
    announcements: List<KisanAnnouncement>,
    defaultFarmerName: String,
    onSubmitComplaint: (name: String, phone: String, category: String, subject: String, details: String) -> Unit
) {
    var farmerName by remember(defaultFarmerName) { mutableStateOf(defaultFarmerName) }
    var phone by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Subsidy / Hari Card") }
    var subject by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    val categories = listOf("Subsidy / Hari Card", "Canal Water", "Seed/Fertilizer Quality", "Mandi Rate Dispute", "App Issue")

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = GoldAccent)
                        KisanRtlText(
                            text = if (isSindhi) "سرڪاري مدد، سبسڊي ۽ شڪايتون" else "Official Support & Complaints",
                            isRtl = isSindhi,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        "Verified Sindh Agriculture programs, live official announcements & direct complaint submission.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        if (announcements.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = AjrakRed)
                    Text(if (isSindhi) "تازا سرڪاري اعلان" else "Live Official Announcements", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                }
            }
            items(announcements, key = { it.id }) { ann ->
                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ann.category, style = MaterialTheme.typography.labelSmall, color = AjrakRed, fontWeight = FontWeight.Bold)
                            KisanSourceBadge(ann.isOfficialVerified, if (ann.isOfficialVerified) "Official Verified" else "Admin Notice")
                        }
                        KisanRtlText(if (isSindhi && ann.titleSd.isNotBlank()) ann.titleSd else ann.titleEn, isRtl = isSindhi && ann.titleSd.isNotBlank(), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldDark)
                        KisanRtlText(if (isSindhi && ann.bodySd.isNotBlank()) ann.bodySd else ann.bodyEn, isRtl = isSindhi && ann.bodySd.isNotBlank(), style = MaterialTheme.typography.bodySmall)
                        if (ann.sourceLabel.isNotBlank()) {
                            Text("Source: ${ann.sourceLabel} • ${MandiDateHelper.formatUpdatedLabel(ann.updatedAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            Text(if (isSindhi) "تصديق ٿيل سرڪاري سهولتون" else "Verified Government Support Directory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
        }
        items(KisanCatalog.officialSupportResources) { res ->
            Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    KisanRtlText(if (isSindhi) res.titleSd else res.titleEn, isRtl = isSindhi, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldDark)
                    KisanRtlText(if (isSindhi) res.descriptionSd else res.descriptionEn, isRtl = isSindhi, style = MaterialTheme.typography.bodySmall)
                    Surface(shape = RoundedCornerShape(8.dp), color = EmeraldLightContainer) {
                        Text(res.actionInfo, style = MaterialTheme.typography.labelSmall, color = EmeraldDark, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.5.dp, AjrakRed.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isSindhi) "شڪايت درج ڪرايو (${selectedDistrict.nameEn})" else "Submit Farmer Complaint (${selectedDistrict.nameEn})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) }, modifier = Modifier.height(48.dp))
                        }
                    }
                    OutlinedTextField(value = farmerName, onValueChange = { farmerName = it }, label = { Text("Farmer Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Complaint Details") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSubmitComplaint(farmerName.ifBlank { "Sindh Farmer" }, phone, category, subject, details)
                            subject = ""
                            details = ""
                        },
                        enabled = subject.isNotBlank() && details.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AjrakRed),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("kisan_complaint_submit_btn")
                    ) {
                        Text("Submit Complaint", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
