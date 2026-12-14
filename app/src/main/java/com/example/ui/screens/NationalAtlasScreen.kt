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
fun NationalAtlasScreen(
    uiState: GameUiState,
    onOpenMysuruLandmark: (String) -> Unit,
    onExploreDestination: (DestinationEnvironment, String) -> Unit,
    onOpenBooking: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf<IndiaRegion?>(null) }
    var selectedCategory by remember { mutableStateOf<AtlasCategory?>(null) }
    var railConnectedOnly by remember { mutableStateOf(false) }

    val stats = remember { NationalAtlasDatabase.computeStats() }
    val results = remember(searchQuery, selectedRegion, selectedCategory, railConnectedOnly) {
        NationalAtlasDatabase.search(searchQuery, selectedRegion, selectedCategory, railConnectedOnly)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        GlassTopHudBar(
            title = "All-India National Atlas",
            subtitle = "Searchable Database • ${stats.statesAndUtsCovered} States & UTs • Real Coverage Status (No Fake 3D Claims)",
            needs = uiState.needs,
            onBack = onBack,
            onAudioToggle = onToggleAudio,
            audioEnabled = uiState.masterAudioEnabled
        )

        // Dynamic Coverage Telemetry Strip (No Fake Coverage Rule)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CoverageMetricChip("Total Indexed", "${stats.totalRecords}", RailCream)
            CoverageMetricChip("States/UTs", "${stats.statesAndUtsCovered}/36", RailCyan)
            CoverageMetricChip("Coords Verified", "${stats.verifiedCoordinatesCount}", RailEmerald)
            CoverageMetricChip("Direct Rail", "${stats.directRailCount}", RailAmber)
            CoverageMetricChip("Last-Mile Road/Ferry", "${stats.lastMileCount}", RailGoldSoft)
            CoverageMetricChip("UNESCO", "${stats.unescoCount}", RailSaffron)
            CoverageMetricChip("Playable Now", "${stats.playableNowCount}", RailEmerald)
            CoverageMetricChip("3D Pending", "${stats.pending3dCount}", RailMuted)
        }

        // Search Bar + Quick Queries
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search state, district, temple, fort, UNESCO, station (e.g. Karnataka, Fort, Tirupati)...", style = MaterialTheme.typography.bodyMedium, color = RailMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RailAmber, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = RailMuted, modifier = Modifier.size(18.dp).clickable { searchQuery = "" })
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = RailCream),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RailSaffron,
                    unfocusedBorderColor = RailBorder,
                    focusedContainerColor = RailNavy,
                    unfocusedContainerColor = RailNavy
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("atlas_search_input")
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (railConnectedOnly) RailEmeraldDark else RailSlateSurface)
                    .border(1.dp, if (railConnectedOnly) RailEmerald else RailBorder, RoundedCornerShape(10.dp))
                    .clickable { railConnectedOnly = !railConnectedOnly }
                    .padding(horizontal = 10.dp, vertical = 12.dp)
            ) {
                Text(if (railConnectedOnly) "Rail Only ✓" else "All Links", style = MaterialTheme.typography.labelSmall, color = RailCream, fontWeight = FontWeight.Bold)
            }
        }

        // Category & Region Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AtlasChip("All Regions", selectedRegion == null, RailSaffron) { selectedRegion = null }
            IndiaRegion.entries.forEach { reg ->
                AtlasChip(reg.label, selectedRegion == reg, RailCyan) { selectedRegion = if (selectedRegion == reg) null else reg }
            }
            Text("|", color = RailBorder, modifier = Modifier.align(Alignment.CenterVertically))
            AtlasChip("All Types", selectedCategory == null, RailAmber) { selectedCategory = null }
            AtlasCategory.entries.forEach { cat ->
                AtlasChip(cat.label, selectedCategory == cat, RailEmerald) { selectedCategory = if (selectedCategory == cat) null else cat }
            }
        }

        // Search Results List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Showing ${results.size} destination(s) • Sources: Incredible India, ASI, UNESCO, Indian Railways, OpenStreetMap",
                    style = MaterialTheme.typography.labelSmall,
                    color = RailMuted
                )
            }
            items(results, key = { it.id }) { item ->
                val statusColor = when (item.status) {
                    VisualisationStatus.DETAILED_REGIONAL_3D -> RailEmerald
                    VisualisationStatus.BASIC_EXPLORABLE -> RailCyan
                    VisualisationStatus.PENDING_3D_WORLD -> RailAmber
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(RailSlateSurface)
                        .border(1.dp, RailBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium, color = RailCream)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(statusColor.copy(alpha = 0.2f))
                                    .border(1.dp, statusColor, RoundedCornerShape(5.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(item.status.label, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            "${item.cityOrTown}, ${item.district} District • ${item.stateOrUt} (${item.category.label}) • ${"%.4f".format(item.lat)}°N, ${"%.4f".format(item.lng)}°E",
                            style = MaterialTheme.typography.labelSmall,
                            color = RailMuted
                        )
                        Text(
                            "${if (item.hasDirectRail) "Direct Rail" else "Last-Mile Required"} • Nearest: ${item.nearestStationName} (${item.nearestStationCode}) • ${item.distanceFromStationKm} km via ${item.lastMileMode} (${item.estimatedTravelNote})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RailGoldSoft
                        )
                        Text("Source: ${item.sourceAttribution} • ID: ${item.id}", style = MaterialTheme.typography.labelSmall, color = RailSubtle)
                    }

                    Spacer(modifier = Modifier.width(10.dp))
                    when {
                        item.launchMysuruId != null -> Button(
                            onClick = { onOpenMysuruLandmark(item.launchMysuruId) },
                            colors = ButtonDefaults.buttonColors(containerColor = RailSaffron, contentColor = Color(0xFF1A0E00)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Explore City", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                        item.launchEnv != null -> Button(
                            onClick = { onExploreDestination(item.launchEnv, item.name) },
                            colors = ButtonDefaults.buttonColors(containerColor = RailCyanDark, contentColor = RailCream),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Open Scene", style = MaterialTheme.typography.labelLarge)
                        }
                        else -> OutlinedButton(
                            onClick = onOpenBooking,
                            border = androidx.compose.foundation.BorderStroke(1.dp, RailBorder),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Plan Rail", style = MaterialTheme.typography.labelSmall, color = RailCream)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoverageMetricChip(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(RailNavy)
            .border(1.dp, RailBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(value, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = RailMuted)
    }
}

@Composable
private fun AtlasChip(label: String, selected: Boolean, activeColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) activeColor else RailNavy)
            .border(1.dp, if (selected) activeColor else RailBorder, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color(0xFF0A1422) else RailCream,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
