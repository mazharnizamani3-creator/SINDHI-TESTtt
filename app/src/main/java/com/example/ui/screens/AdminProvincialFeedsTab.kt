package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NoticeDoc
import com.example.data.OpportunityDoc
import com.example.kisan.data.MandiDateHelper
import com.example.provincial.data.ProvincialRepository
import com.example.provincial.data.RssFeedSource
import com.example.provincial.data.RssPendingItem
import com.example.ui.theme.AjrakRed
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.launch

@Composable
fun AdminProvincialFeedsTab(
    onSaveNotice: (String?, NoticeDoc) -> Unit,
    onSaveOpportunity: (String?, OpportunityDoc) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val repo = remember(context) { ProvincialRepository(context) }
    val scope = rememberCoroutineScope()

    var feeds by remember { mutableStateOf<List<RssFeedSource>>(emptyList()) }
    var queue by remember { mutableStateOf<List<RssPendingItem>>(emptyList()) }
    var syncing by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://") }
    var targetCat by remember { mutableStateOf("Notice") }

    fun reload() {
        scope.launch {
            feeds = repo.loadRssFeeds()
            queue = repo.loadPendingQueue()
        }
    }

    LaunchedEffect(Unit) { reload() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(shape = RoundedCornerShape(16.dp), color = EmeraldPrimary, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.RssFeed, contentDescription = null, tint = GoldAccent)
                    Text("RSS Auto-Sync & Review Queue", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text("Fetch official HTTPS feeds → review → 1-click approve & publish. Daily Mandi reset window: 07:00 AM PKT (${MandiDateHelper.currentActiveDateKey()}).", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
            }
        }

        // Add Feed Form
        Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Verified HTTPS RSS Feed", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
                OutlinedTextField(name, { name = it }, label = { Text("Feed Name (e.g., Sindh Govt Press)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(url, { url = it }, label = { Text("HTTPS Feed URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Notice", "Govt Job", "Scholarship").forEach { c ->
                        FilterChip(selected = targetCat == c, onClick = { targetCat = c }, label = { Text(c) }, modifier = Modifier.height(48.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                repo.saveRssFeed(RssFeedSource(name = name, url = url, targetCategory = targetCat))
                                    .onSuccess {
                                        onToast("RSS feed saved.")
                                        name = ""; url = "https://"
                                        reload()
                                    }
                                    .onFailure { onToast(it.localizedMessage ?: "Failed.") }
                            }
                        },
                        enabled = name.isNotBlank() && url.startsWith("https://"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Save Feed") }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                syncing = true
                                var total = 0
                                feeds.filter { it.enabled }.forEach { f ->
                                    repo.fetchFeedIntoQueue(f).onSuccess { total += it }
                                }
                                syncing = false
                                onToast("Fetched $total items into Pending Review Queue.")
                                reload()
                            }
                        },
                        enabled = !syncing && feeds.isNotEmpty(),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = "Fetch all feeds", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (syncing) "Syncing..." else "Fetch All")
                    }
                }
            }
        }

        // Configured Feeds
        if (feeds.isNotEmpty()) {
            Text("Configured Feeds (${feeds.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            feeds.forEach { f ->
                Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${f.name} • ${f.targetCategory}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(f.url, style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(
                            onClick = {
                                scope.launch {
                                    repo.deleteRssFeed(f.id)
                                    onToast("Feed deleted.")
                                    reload()
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete feed", tint = AjrakRed)
                        }
                    }
                }
            }
        }

        // Pending Review Queue
        Text("Pending Review Queue (${queue.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
        if (queue.isEmpty()) {
            Surface(shape = RoundedCornerShape(12.dp), color = CreamCard, border = BorderStroke(1.dp, CreamOutline), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Queue is clear. Add an official HTTPS RSS feed above and tap 'Fetch All' — or use the AI Assistant tab to extract announcements from photos/PDFs.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            queue.forEach { item ->
                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, GoldAccent), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Surface(shape = RoundedCornerShape(50), color = EmeraldLightContainer) {
                                Text("${item.feedName} → ${item.targetCategory}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                            Text(item.sourcePubDate.take(16), style = MaterialTheme.typography.labelSmall)
                        }
                        Text(item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        if (item.summary.isNotBlank()) Text(item.summary.take(240), style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (item.targetCategory == "Govt Job" || item.targetCategory == "Scholarship") {
                                        onSaveOpportunity(
                                            null,
                                            OpportunityDoc(
                                                type = if (item.targetCategory == "Scholarship") "SCHOLARSHIP" else "JOB",
                                                category = item.targetCategory,
                                                titleEn = item.title,
                                                titleSd = item.title,
                                                organizationEn = item.feedName,
                                                organizationSd = item.feedName,
                                                locationEn = "All Sindh",
                                                locationSd = "سڄي سنڌ",
                                                lastDate = item.sourcePubDate.ifBlank { "Check official link" },
                                                applyUrl = item.link,
                                                detailsEn = item.summary,
                                                detailsSd = item.summary,
                                                featured = false,
                                                active = true
                                            )
                                        )
                                    } else {
                                        onSaveNotice(
                                            null,
                                            NoticeDoc(
                                                titleEn = item.title,
                                                titleSd = item.title,
                                                bodyEn = item.summary,
                                                bodySd = item.summary,
                                                badgeText = "OFFICIAL",
                                                active = true
                                            )
                                        )
                                    }
                                    scope.launch {
                                        repo.resolvePendingItem(item.id, "approved")
                                        onToast("Approved & published: ${item.title.take(40)}")
                                        reload()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve & Publish")
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        repo.resolvePendingItem(item.id, "rejected")
                                        onToast("Rejected item.")
                                        reload()
                                    }
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Reject", tint = AjrakRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject", color = AjrakRed)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
