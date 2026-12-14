package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.state.GameUiState
import com.example.ui.components.GlassTopHudBar
import com.example.ui.theme.*
import kotlin.math.hypot

@Composable
fun IndiaMapScreen(
    uiState: GameUiState,
    onSelectStation: (String) -> Unit,
    onStartVerticalSlice: () -> Unit,
    onExploreDestination: (DestinationEnvironment, String) -> Unit,
    onBookFromMap: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    var selectedRegion by remember { mutableStateOf<IndiaRegion?>(null) }
    val filteredStations = remember(selectedRegion) {
        if (selectedRegion == null) IndiaRailRepository.stations
        else IndiaRailRepository.stations.filter { it.region == selectedRegion }
    }
    val selectedStation = remember(uiState.selectedStationCode) {
        IndiaRailRepository.stations.find { it.code == uiState.selectedStationCode }
            ?: IndiaRailRepository.stations.first { it.code == "HAS" }
    }

    val liveProgress = (uiState.journey.distanceCoveredKm / uiState.journey.totalDistanceKm).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        GlassTopHudBar(
            title = "All-India Railway Network",
            subtitle = "Interactive Map • 28 States & 8 UTs • Simulated Route Overlay",
            needs = uiState.needs,
            onBack = onBack,
            onAudioToggle = onToggleAudio,
            audioEnabled = uiState.masterAudioEnabled
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Interactive India Map Canvas
            Box(
                modifier = Modifier
                    .weight(1.55f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF143154), Color(0xFF0A1728))
                        )
                    )
                    .border(1.dp, RailBorder, RoundedCornerShape(18.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .pointerInput(filteredStations) {
                            detectTapGestures { tap ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                val nearest = filteredStations.minByOrNull { st ->
                                    hypot(tap.x - st.mapX * w, tap.y - st.mapY * h)
                                }
                                if (nearest != null) {
                                    val dist = hypot(tap.x - nearest.mapX * w, tap.y - nearest.mapY * h)
                                    if (dist < 75f) onSelectStation(nearest.code)
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // Subtle lat/long grid
                    for (i in 1..6) {
                        drawLine(
                            color = RailBorder.copy(alpha = 0.22f),
                            start = Offset(0f, h * i / 7f),
                            end = Offset(w, h * i / 7f),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = RailBorder.copy(alpha = 0.22f),
                            start = Offset(w * i / 7f, 0f),
                            end = Offset(w * i / 7f, h),
                            strokeWidth = 1f
                        )
                    }

                    // Stylized accurate silhouette of India
                    val indiaPath = Path().apply {
                        moveTo(w * 0.34f, h * 0.06f) // Kashmir top
                        lineTo(w * 0.48f, h * 0.11f) // Ladakh
                        lineTo(w * 0.46f, h * 0.23f) // Himachal/Uttarakhand
                        lineTo(w * 0.57f, h * 0.31f) // Nepal border indent
                        lineTo(w * 0.72f, h * 0.32f) // Sikkim/WB north
                        lineTo(w * 0.90f, h * 0.26f) // Arunachal
                        lineTo(w * 0.87f, h * 0.45f) // Nagaland/Manipur/Mizoram
                        lineTo(w * 0.76f, h * 0.44f) // Meghalaya/Bangladesh border
                        lineTo(w * 0.70f, h * 0.51f) // Kolkata delta
                        lineTo(w * 0.63f, h * 0.62f) // Odisha coast
                        lineTo(w * 0.50f, h * 0.77f) // Andhra/Chennai
                        lineTo(w * 0.41f, h * 0.98f) // Kanyakumari
                        lineTo(w * 0.32f, h * 0.87f) // Kerala coast
                        lineTo(w * 0.26f, h * 0.71f) // Goa/Konkan
                        lineTo(w * 0.21f, h * 0.56f) // Mumbai/Gujarat gulf
                        lineTo(w * 0.11f, h * 0.52f) // Saurashtra
                        lineTo(w * 0.15f, h * 0.40f) // Rajasthan desert
                        lineTo(w * 0.26f, h * 0.22f) // Punjab
                        close()
                    }

                    drawPath(
                        path = indiaPath,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF1D3E5E), Color(0xFF122840))
                        )
                    )
                    drawPath(
                        path = indiaPath,
                        color = RailCyan.copy(alpha = 0.38f),
                        style = Stroke(width = 2.5f)
                    )

                    // Draw rail corridors
                    val stationMap = IndiaRailRepository.stations.associateBy { it.code }
                    IndiaRailRepository.corridors.forEach { corridor ->
                        val pts = corridor.stationCodes.mapNotNull { stationMap[it] }
                        for (i in 0 until pts.size - 1) {
                            val a = Offset(pts[i].mapX * w, pts[i].mapY * h)
                            val b = Offset(pts[i + 1].mapX * w, pts[i + 1].mapY * h)
                            drawLine(
                                color = when {
                                    corridor.isHighlighted -> RailAmber
                                    corridor.isSimulatedData -> RailGoldSoft.copy(alpha = 0.45f)
                                    else -> RailCyan.copy(alpha = 0.48f)
                                },
                                start = a,
                                end = b,
                                strokeWidth = if (corridor.isHighlighted) 5f else 2.2f,
                                pathEffect = if (corridor.isSimulatedData) {
                                    PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                                } else null
                            )
                        }
                    }

                    // Live moving train dot along HAS -> SBC
                    val has = stationMap["HAS"]
                    val sbc = stationMap["SBC"]
                    if (has != null && sbc != null) {
                        val tx = (has.mapX + (sbc.mapX - has.mapX) * liveProgress) * w
                        val ty = (has.mapY + (sbc.mapY - has.mapY) * liveProgress) * h
                        drawCircle(color = RailSaffron.copy(alpha = 0.35f), radius = 14f, center = Offset(tx, ty))
                        drawCircle(color = RailCream, radius = 5.5f, center = Offset(tx, ty))
                    }

                    // Draw stations
                    filteredStations.forEach { st ->
                        val pos = Offset(st.mapX * w, st.mapY * h)
                        val isSel = st.code == selectedStation.code
                        val dotColor = when {
                            st.isVerticalSlice -> RailSaffron
                            st.connectivity == ConnectivityType.DIRECT_RAIL -> RailEmerald
                            st.connectivity == ConnectivityType.HERITAGE_RAIL -> RailAmber
                            else -> RailCyan
                        }
                        if (isSel) {
                            drawCircle(color = RailAmber.copy(alpha = 0.35f), radius = 18f, center = pos)
                        }
                        drawCircle(
                            color = dotColor,
                            radius = if (isSel) 8.5f else if (st.isVerticalSlice) 7f else 5f,
                            center = pos
                        )
                        drawCircle(
                            color = RailNavyDeep,
                            radius = if (isSel) 3.5f else 2f,
                            center = pos
                        )
                    }
                }

                // Region Filter Chips at top-left
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MapFilterChip("All", selectedRegion == null) { selectedRegion = null }
                    IndiaRegion.entries.forEach { reg ->
                        MapFilterChip(reg.label, selectedRegion == reg) { selectedRegion = reg }
                    }
                }

                // Map Legend bottom-left
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(RailNavyDeep.copy(alpha = 0.85f))
                        .border(1.dp, RailBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot("Vertical Slice", RailSaffron)
                    LegendDot("Direct Rail", RailEmerald)
                    LegendDot("Road/Ferry Link", RailCyan)
                    LegendDot("Heritage Rail", RailAmber)
                }
            }

            // Right: Station & Route Inspector Panel
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(RailSlateSurface)
                    .border(1.dp, RailBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selectedStation.isVerticalSlice) RailSaffron else RailCyanDark)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                selectedStation.code,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedStation.isVerticalSlice) Color(0xFF1A0E00) else RailCream,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            selectedStation.connectivity.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = RailEmerald
                        )
                    }

                    Text(
                        selectedStation.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = RailCream
                    )
                    Text(
                        "${selectedStation.stateOrUt} • ${selectedStation.region.label} India",
                        style = MaterialTheme.typography.labelMedium,
                        color = RailAmber
                    )

                    HorizontalDivider(color = RailBorder.copy(alpha = 0.6f))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RailNavy.copy(alpha = 0.7f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("CONNECTIVITY", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                        Text(selectedStation.transferNote, style = MaterialTheme.typography.bodyMedium, color = RailCream)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RailNavy.copy(alpha = 0.7f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("TOURIST HIGHLIGHTS", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                        Text(selectedStation.highlights, style = MaterialTheme.typography.bodyMedium, color = RailCream)
                    }

                    // Live Hassan->Bengaluru tracker chip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(RailEmeraldDark.copy(alpha = 0.5f))
                            .border(1.dp, RailEmerald.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Live Slice: HAS → SBC", style = MaterialTheme.typography.labelSmall, color = RailCream)
                        Text(
                            "${uiState.journey.distanceCoveredKm.toInt()} / ${uiState.journey.totalDistanceKm.toInt()} km",
                            style = MaterialTheme.typography.labelMedium,
                            color = RailEmerald
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onStartVerticalSlice,
                            colors = ButtonDefaults.buttonColors(containerColor = RailSaffron, contentColor = Color(0xFF1A0E00)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("map_start_slice_btn")
                        ) {
                            Icon(Icons.Default.Train, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Play HAS→SBC", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onBookFromMap,
                            border = androidx.compose.foundation.BorderStroke(1.dp, RailBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("map_book_btn")
                        ) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp), tint = RailAmber)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Book Ticket", style = MaterialTheme.typography.labelLarge, color = RailCream)
                        }
                    }

                    Button(
                        onClick = { onExploreDestination(selectedStation.environment, selectedStation.name) },
                        colors = ButtonDefaults.buttonColors(containerColor = RailCyanDark, contentColor = RailCream),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("map_explore_dest_btn")
                    ) {
                        Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp), tint = RailCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Explore ${selectedStation.environment.label} Scene", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun MapFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) RailSaffron else RailNavyDeep.copy(alpha = 0.85f))
            .border(1.dp, if (selected) RailSaffron else RailBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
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
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = RailMuted)
    }
}
