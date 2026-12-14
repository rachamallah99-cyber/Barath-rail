package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.state.GameUiState
import com.example.ui.components.GlassTopHudBar
import com.example.ui.theme.*

@Composable
fun TourismGuideScreen(
    uiState: GameUiState,
    onExploreDestination: (DestinationEnvironment, String) -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    var selectedRegion by remember { mutableStateOf<IndiaRegion?>(null) }
    val filtered = remember(selectedRegion) {
        if (selectedRegion == null) IndiaRailRepository.allStatesAndUTs
        else IndiaRailRepository.allStatesAndUTs.filter { it.region == selectedRegion }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        GlassTopHudBar(
            title = "India Tourism Guide",
            subtitle = "All 28 States & 8 Union Territories • Rail & Last-Mile Connectivity",
            needs = uiState.needs,
            onBack = onBack,
            onAudioToggle = onToggleAudio,
            audioEnabled = uiState.masterAudioEnabled
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill("All (36)", selectedRegion == null) { selectedRegion = null }
            IndiaRegion.entries.forEach { reg ->
                FilterPill(reg.label, selectedRegion == reg) { selectedRegion = reg }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(RailSlateSurface)
                        .border(1.dp, RailBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium, color = RailCream)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (item.isUnionTerritory) RailCyanDark else RailEmeraldDark)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(if (item.isUnionTerritory) "UT" else "STATE", style = MaterialTheme.typography.labelSmall, color = RailCream)
                            }
                            Text(item.connectivity.label, style = MaterialTheme.typography.labelSmall, color = RailAmber)
                        }
                        Text(item.keySpots, style = MaterialTheme.typography.bodyMedium, color = RailCream)
                        Text("Nearest Rail: ${item.nearestStation} • ${item.transferDetail}", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                    }

                    Button(
                        onClick = { onExploreDestination(item.environment, "${item.name} Highlight") },
                        colors = ButtonDefaults.buttonColors(containerColor = RailSaffron, contentColor = Color(0xFF1A0E00)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Explore", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineMapsScreen(
    uiState: GameUiState,
    onTogglePack: (String) -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    val totalDownloadedMb = uiState.offlinePacks.filter { it.isDownloaded }.sumOf { it.sizeMb }
    val storageCapMb = 12000

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        GlassTopHudBar(
            title = "Offline Maps & Region Packs",
            subtitle = "Asset Streaming Cache • Simulated Download Manager",
            needs = uiState.needs,
            onBack = onBack,
            onAudioToggle = onToggleAudio,
            audioEnabled = uiState.masterAudioEnabled
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RailSlateSurface)
                .border(1.dp, RailBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(Icons.Default.Storage, contentDescription = null, tint = RailCyan, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Offline World Cache: ${totalDownloadedMb} MB / ${storageCapMb / 1000} GB", style = MaterialTheme.typography.titleMedium, color = RailCream)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (totalDownloadedMb.toFloat() / storageCapMb).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                    color = RailCyan,
                    trackColor = RailNavyDeep
                )
            }
            Text("${uiState.offlinePacks.count { it.isDownloaded }}/${uiState.offlinePacks.size} Ready", style = MaterialTheme.typography.labelMedium, color = RailEmerald)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.offlinePacks) { pack ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(RailSlateSurface)
                        .border(1.dp, if (pack.isDownloaded) RailEmerald.copy(alpha = 0.5f) else RailBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(pack.title, style = MaterialTheme.typography.titleMedium, color = RailCream)
                            Text("• ${pack.category}", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                            Text("${pack.sizeMb} MB", style = MaterialTheme.typography.labelSmall, color = RailCyan)
                        }
                        Text(pack.description, style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                        if (pack.isDownloading) {
                            LinearProgressIndicator(
                                progress = { pack.progress },
                                modifier = Modifier.fillMaxWidth(0.7f).height(5.dp).clip(RoundedCornerShape(3.dp)),
                                color = RailSaffron,
                                trackColor = RailNavyDeep
                            )
                        }
                    }

                    Button(
                        onClick = { onTogglePack(pack.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pack.isDownloaded) RailNavy else RailSaffron,
                            contentColor = if (pack.isDownloaded) RailCrimson else Color(0xFF1A0E00)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("pack_btn_${pack.id}")
                    ) {
                        Text(
                            when {
                                pack.isDownloaded -> "Remove"
                                pack.isDownloading -> "${(pack.progress * 100).toInt()}%"
                                else -> "Download"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAchievementsScreen(
    uiState: GameUiState,
    onOpenWallet: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        GlassTopHudBar(
            title = "Traveller Profile & Achievements",
            subtitle = "${uiState.playerId} • Level ${uiState.playerLevel} (${uiState.levelTitle})",
            needs = uiState.needs,
            onBack = onBack,
            onAudioToggle = onToggleAudio,
            audioEnabled = uiState.masterAudioEnabled
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Profile Summary & Postcard Album
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RailSlateSurface)
                    .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(RailSaffron),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1A0E00), modifier = Modifier.size(28.dp))
                        }
                        Column {
                            Text(uiState.playerName, style = MaterialTheme.typography.headlineMedium, color = RailCream)
                            Text("Lvl ${uiState.playerLevel} • ${uiState.levelTitle}", style = MaterialTheme.typography.labelSmall, color = RailCyan)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { uiState.levelProgress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = RailCyan,
                        trackColor = RailNavyDeep
                    )
                    Text("${uiState.xp} XP • ${uiState.xpToNextLevel} XP to next level", style = MaterialTheme.typography.labelSmall, color = RailMuted)

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatMini("Coins", "${uiState.bharatCoins}", RailAmber)
                        StatMini("Cash", "₹${uiState.bharatCash}", RailEmerald)
                        StatMini("Distance", "${uiState.totalKmTravelled} km", RailCyan)
                        StatMini("Photos", "${uiState.photos.size}", RailGoldSoft)
                    }

                    HorizontalDivider(color = RailBorder.copy(alpha = 0.6f))
                    Text("POSTCARD ALBUM (${uiState.photos.size})", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                    if (uiState.photos.isEmpty()) {
                        Text("Capture photos at stations, train windows, or tourist destinations to build your travel album.", style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                    } else {
                        uiState.photos.take(3).forEach { ph ->
                            Text("• ${ph.title} (${ph.weather})", style = MaterialTheme.typography.bodyMedium, color = RailCream)
                        }
                    }
                }

                Button(
                    onClick = onOpenWallet,
                    colors = ButtonDefaults.buttonColors(containerColor = RailSaffron, contentColor = Color(0xFF1A0E00)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Rewards & Wallet", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }

            // Right: Achievements List
            LazyColumn(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.achievements) { ach ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (ach.isUnlocked) RailEmeraldDark.copy(alpha = 0.35f) else RailSlateSurface)
                            .border(1.dp, if (ach.isUnlocked) RailEmerald else RailBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(ach.title, style = MaterialTheme.typography.titleMedium, color = if (ach.isUnlocked) RailEmerald else RailCream)
                            Text(ach.description, style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                            Text("Reward: +${ach.rewardRupees / 10} Bharat Coins & +80 XP", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                        }
                        Icon(
                            if (ach.isUnlocked) Icons.Default.Verified else Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = if (ach.isUnlocked) RailEmerald else RailSubtle,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    uiState: GameUiState,
    onSetMasterAudio: (Boolean) -> Unit,
    onSetHornAudio: (Boolean) -> Unit,
    onSetAmbienceAudio: (Boolean) -> Unit,
    onSetGraphics: (String) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        GlassTopHudBar(
            title = "Settings & Roadmap",
            subtitle = "Audio, Graphics & Production Development Checklist",
            needs = uiState.needs,
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Controls & Audio
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RailSlateSurface)
                    .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AUDIO & SIMULATION", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                    SettingSwitchRow("Master Audio", uiState.masterAudioEnabled, onSetMasterAudio)
                    SettingSwitchRow("WAP-7 Horn Effects", uiState.hornAudioEnabled, onSetHornAudio)
                    SettingSwitchRow("Rail-Joint Ambience", uiState.ambienceAudioEnabled, onSetAmbienceAudio)

                    HorizontalDivider(color = RailBorder.copy(alpha = 0.6f))
                    Text("GRAPHICS PRESET", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Low", "Medium", "High", "Ultra").forEach { tier ->
                            FilterPill(tier, uiState.graphicsQuality == tier) { onSetGraphics(tier) }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onResetProgress,
                    border = androidx.compose.foundation.BorderStroke(1.dp, RailCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reset_progress_btn")
                ) {
                    Text("Reset Simulation Progress", color = RailCrimson, style = MaterialTheme.typography.labelLarge)
                }
            }

            // Right: Development Status Checklist + Real-World Accuracy Registry
            var showRegistry by remember { mutableStateOf(false) }
            LazyColumn(
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RailSlateSurface)
                    .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilterPill("Roadmap Checklist", !showRegistry) { showRegistry = false }
                        FilterPill("ICF / LHB & Licences", showRegistry) { showRegistry = true }
                    }
                }
                if (!showRegistry) {
                    items(IndiaRailRepository.developmentRoadmap) { row ->
                        val badgeColor = when (row.status) {
                            "Implemented" -> RailEmerald
                            "Simulated" -> RailAmber
                            else -> RailCyan
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(RailNavy)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${row.phase}: ${row.feature}", style = MaterialTheme.typography.bodyMedium, color = RailCream, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(badgeColor.copy(alpha = 0.2f))
                                    .border(1.dp, badgeColor, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(row.status, style = MaterialTheme.typography.labelSmall, color = badgeColor)
                            }
                        }
                    }
                } else {
                    item {
                        Text("VERIFIED COACH FAMILIES (NO ICF/LHB MIXING)", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                    }
                    items(RealWorldRegistry.coachSpecs) { spec ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(RailNavy)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${spec.name} [${spec.family.label}]", style = MaterialTheme.typography.labelMedium, color = RailCream, fontWeight = FontWeight.Bold)
                                Text(spec.status.label, style = MaterialTheme.typography.labelSmall, color = RailEmerald)
                            }
                            Text("${spec.lengthMm}×${spec.widthMm}mm • ${spec.bogieType} • Max ${spec.maxSpeedKmh} km/h • ${spec.berthOrSeatCount}", style = MaterialTheme.typography.labelSmall, color = RailCyan)
                            Text("Source: ${spec.sourceRef} • Verified ${spec.lastVerifiedDate}", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("SOURCE & LICENCE ATTRIBUTION LOG", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                    }
                    items(RealWorldRegistry.attributions) { attr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(RailNavy)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(attr.subject, style = MaterialTheme.typography.labelMedium, color = RailCream)
                                Text("${attr.sourceName} • ${attr.licenceType} (${attr.dateAccessed})", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                            }
                            Text(attr.status.label.substringAfter(". "), style = MaterialTheme.typography.labelSmall, color = RailGoldSoft)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) RailSaffron else RailNavy)
            .border(1.dp, if (selected) RailSaffron else RailBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color(0xFF1A0E00) else RailCream,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun StatMini(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = RailMuted)
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = RailCream)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
