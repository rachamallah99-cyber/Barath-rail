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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.state.GameUiState
import com.example.ui.components.AnalogWalkJoystick
import com.example.ui.components.CoachInteriorCanvas
import com.example.ui.components.GlassTopHudBar
import com.example.ui.components.HudActionChip
import com.example.ui.components.LedStationBoard
import com.example.ui.theme.*
import kotlin.math.abs

@Composable
fun TrainJourneyScreen(
    uiState: GameUiState,
    onToggleMove: () -> Unit,
    onSetSpeed: (Int) -> Unit,
    onSwitchCoach: (CoachClass) -> Unit,
    onSetViewMode: (TrainViewMode) -> Unit,
    onSetWeather: (WeatherMode) -> Unit,
    onSelectBerth: (BerthPreference) -> Unit,
    onToggleSleep: () -> Unit,
    onOrderFood: (String, Int, Float, Float) -> Unit,
    onUseWashroom: () -> Unit,
    onTalkPassenger: () -> Unit,
    onHorn: () -> Unit,
    onJumpToArrival: () -> Unit,
    onExploreBengaluru: () -> Unit,
    onTakeWindowPhoto: () -> Unit,
    // Advanced movement & camera callbacks
    onMoveInsideCoach: (Float) -> Unit,
    onSetMovementSpeedMode: (Int) -> Unit,
    onToggleBend: () -> Unit,
    onSetCameraMode: (CameraMode) -> Unit,
    onRotateCamera: (Float, Float) -> Unit,
    onZoomCamera: (Float) -> Unit,
    onSitAtBerth: (Int) -> Unit,
    onStandUp: () -> Unit,
    onSleepOnBerth: (Int) -> Unit,
    onWakeUp: () -> Unit,
    onHoldDoorSafeView: () -> Unit,
    onToggleDoor: () -> Unit,
    onToggleShutter: () -> Unit,
    onToggleCurtain: () -> Unit,
    onToggleFan: () -> Unit,
    onToggleLight: () -> Unit,
    onToggleLuggage: () -> Unit,
    onSwitchConnectedCoach: (Int) -> Unit,
    onExitTrain: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    val j = uiState.journey
    val exp = uiState.coachExploration
    var showChecklist by remember { mutableStateOf(false) }
    var showPantry by remember { mutableStateOf(false) }
    var scrollPhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(j.isMoving, j.currentSpeedKmh) {
        while (true) {
            if (j.isMoving && j.currentSpeedKmh > 1f) {
                scrollPhase = (scrollPhase + j.currentSpeedKmh * 0.00055f) % 1000f
            }
            kotlinx.coroutines.delay(16L)
        }
    }

    val stops = IndiaRailRepository.hassanToBengaluruStops
    val progress = (j.distanceCoveredKm / j.totalDistanceKm).coerceIn(0f, 1f)
    val nextStop = stops.getOrElse(j.currentStopIndex + 1) { stops.last() }
    val activeUnit = CoachExplorationRepository.defaultConsist.getOrElse(exp.activeCoachIndex) {
        CoachExplorationRepository.defaultConsist.first()
    }

    // Find nearest contextual interactive object inside coach
    val nearbyObj = remember(exp.playerX) {
        CoachExplorationRepository.coachObjects.minByOrNull { abs(it.xPos - exp.playerX) }
    }
    val completedCount = exp.completedTestStepIds.size

    Box(modifier = Modifier.fillMaxSize().background(RailNavyDeep)) {
        // Fully Interactive Coach Cutaway + Physics + 10 Camera Modes
        CoachInteriorCanvas(
            exploration = exp,
            journey = j,
            scrollPhase = scrollPhase,
            onRotateCamera = onRotateCamera,
            onZoomCamera = onZoomCamera,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP HUD
            Column {
                GlassTopHudBar(
                    title = "${activeUnit.label} • ${exp.posture.label}",
                    subtitle = "${j.currentSpeedKmh.toInt()} km/h  •  ${j.distanceCoveredKm.toInt()}/${j.totalDistanceKm.toInt()} km  •  Next: ${nextStop.stationName}",
                    needs = uiState.needs,
                    onBack = onBack,
                    onAudioToggle = onToggleAudio,
                    audioEnabled = uiState.masterAudioEnabled
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(RailNavy.copy(alpha = 0.9f))
                                .border(1.dp, RailAmber.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .clickable { showChecklist = !showChecklist }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                .testTag("toggle_test_checklist_btn")
                        ) {
                            Text("Test $completedCount/20", style = MaterialTheme.typography.labelSmall, color = RailAmber, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Live Announcement + Connected Coach Gangway Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LedStationBoard(
                        text = if (j.inTunnel) "ENTERING TUNNEL • HEADLIGHT ON" else if (j.onBridge) "CROSSING RAILWAY VIADUCT" else "${nearbyObj?.label ?: ""}  •  ${j.lastAnnouncement}",
                        accent = if (j.inTunnel) RailCyan else RailAmber,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        CompactChip("← Prev Coach", false) { onSwitchConnectedCoach(-1) }
                        CompactChip("Next Coach →", false, RailCyan) { onSwitchConnectedCoach(1) }
                    }
                }

                // 10 Camera Modes Selector Strip + Weather
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CameraMode.entries.forEach { cam ->
                        CompactChip(cam.shortLabel, exp.cameraMode == cam, RailSaffron) {
                            onSetCameraMode(cam)
                        }
                    }
                    Text("|", color = RailBorder)
                    WeatherMode.entries.forEach { wm ->
                        CompactChip(wm.label, j.weather == wm, RailEmerald) { onSetWeather(wm) }
                    }
                }
            }

            // Optional floating 20-step gameplay test checklist panel
            if (showChecklist) {
                val items = remember(exp.completedTestStepIds) {
                    CoachExplorationRepository.buildChecklist(exp.completedTestStepIds)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(horizontal = 14.dp)
                        .width(280.dp)
                        .height(190.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RailNavy.copy(alpha = 0.94f))
                        .border(1.dp, RailAmber, RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("20-STEP GAMEPLAY TEST ($completedCount/20)", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = RailMuted, modifier = Modifier.size(16.dp).clickable { showChecklist = false })
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        items(items) { step ->
                            Text(
                                "${if (step.done) "✓" else "○"} ${step.number}. ${step.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (step.done) RailEmerald else RailCream
                            )
                        }
                    }
                }
            }

            // Optional Pantry Order Popover
            if (showPantry) {
                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(horizontal = 14.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RailNavy.copy(alpha = 0.94f))
                        .border(1.dp, RailAmber, RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudActionChip("Chai ₹15", Icons.Default.LocalCafe, accentColor = RailAmber) { onOrderFood("Masala Chai", 15, 0.05f, 0.2f); showPantry = false }
                    HudActionChip("Water ₹20", Icons.Default.WaterDrop, accentColor = RailCyan) { onOrderFood("Water Bottle", 20, 0f, 0.35f); showPantry = false }
                    HudActionChip("Thali ₹90", Icons.Default.Restaurant, accentColor = RailEmerald) { onOrderFood("Veg Thali", 90, 0.45f, 0.15f); showPantry = false }
                }
            }

            // BOTTOM MOBILE LANDSCAPE CONTROLS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, RailNavyDeep.copy(alpha = 0.94f))))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // LEFT: Joystick + Slow / Walk / Run / Bend
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnalogWalkJoystick(onMoveX = onMoveInsideCoach)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CompactChip("Slow", exp.movementSpeedMode == 0, RailCyan) { onSetMovementSpeedMode(0) }
                            CompactChip("Walk", exp.movementSpeedMode == 1, RailSaffron) { onSetMovementSpeedMode(1) }
                            CompactChip("Run", exp.movementSpeedMode == 2, RailAmber) { onSetMovementSpeedMode(2) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CompactChip(if (exp.isBending) "Stand Straight" else "Bend", exp.isBending, RailGoldSoft) { onToggleBend() }
                            CompactChip("Swipe=Look • Pinch=Zoom", false) {}
                        }
                    }
                }

                // RIGHT: Contextual Object Interactions + Train Controls
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                    // Contextual actions row based on posture & nearby object
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        when (exp.posture) {
                            PlayerPosture.SLEEPING -> {
                                HudActionChip("WAKE UP", Icons.Default.WbSunny, highlighted = true, accentColor = RailAmber, testTag = "ctx_wake_btn") { onWakeUp() }
                                HudActionChip("STAND UP", Icons.Default.AccessibilityNew, accentColor = RailEmerald, testTag = "ctx_stand_btn") { onStandUp() }
                            }
                            PlayerPosture.SITTING -> {
                                HudActionChip("LOOK WINDOW", Icons.Default.Window, accentColor = RailCyan) { onSetCameraMode(CameraMode.WINDOW_VIEW) }
                                HudActionChip("SLEEP", Icons.Default.Bedtime, accentColor = RailGoldSoft, testTag = "ctx_sleep_btn") { onSleepOnBerth(exp.activeBerthLevel) }
                                HudActionChip("STAND UP", Icons.Default.AccessibilityNew, highlighted = true, accentColor = RailSaffron, testTag = "ctx_stand_btn") { onStandUp() }
                            }
                            else -> {
                                when (nearbyObj?.type) {
                                    CoachObjectType.DOOR -> {
                                        HudActionChip("Hold Handrail", Icons.Default.PanTool, accentColor = RailAmber, testTag = "ctx_door_hold") { onHoldDoorSafeView() }
                                        HudActionChip(if (exp.doorOpen) "Close Door" else "Open Door", Icons.Default.DoorFront, accentColor = RailCyan) { onToggleDoor() }
                                        if (j.arrivalComplete || !j.isMoving) {
                                            HudActionChip("EXIT TRAIN", Icons.Default.ExitToApp, highlighted = true, accentColor = RailSaffron, testTag = "ctx_exit_train") { onExitTrain() }
                                        }
                                    }
                                    CoachObjectType.LOWER_BERTH, CoachObjectType.WINDOW_SEAT -> {
                                        HudActionChip("SIT", Icons.Default.AirlineSeatReclineNormal, highlighted = true, accentColor = RailSaffron, testTag = "ctx_sit_btn") { onSitAtBerth(0) }
                                        HudActionChip("SLEEP", Icons.Default.Bedtime, accentColor = RailGoldSoft, testTag = "ctx_sleep_btn") { onSleepOnBerth(0) }
                                        HudActionChip(if (exp.windowShutterOpen) "Shutter ↓" else "Shutter ↑", Icons.Default.Blinds, accentColor = RailCyan) { onToggleShutter() }
                                        HudActionChip(if (exp.curtainClosed) "Open Curtain" else "Curtain", Icons.Default.Curtains, accentColor = RailAmber) { onToggleCurtain() }
                                    }
                                    CoachObjectType.UPPER_BERTH -> {
                                        HudActionChip("Climb & Sleep (UB)", Icons.Default.Bedtime, highlighted = true, accentColor = RailGoldSoft) { onSleepOnBerth(2) }
                                        HudActionChip("Sleep (MB)", Icons.Default.Bedtime, accentColor = RailAmber) { onSleepOnBerth(1) }
                                    }
                                    CoachObjectType.LUGGAGE_RACK -> {
                                        HudActionChip(if (exp.luggageStored) "Retrieve Bag" else "Store Bag", Icons.Default.Luggage, highlighted = true, accentColor = RailSaffron) { onToggleLuggage() }
                                    }
                                    CoachObjectType.FAN_LIGHT -> {
                                        HudActionChip(if (exp.fanOn) "Fan OFF" else "Fan ON", Icons.Default.Toys, accentColor = RailCyan) { onToggleFan() }
                                        HudActionChip(if (exp.lightOn) "Light OFF" else "Light ON", Icons.Default.Lightbulb, accentColor = RailAmber) { onToggleLight() }
                                    }
                                    CoachObjectType.WASHROOM -> {
                                        HudActionChip("Use Washroom", Icons.Default.Wc, accentColor = RailCyan) { onUseWashroom() }
                                    }
                                    CoachObjectType.WATER_PANTRY -> {
                                        HudActionChip("Pantry & Water", Icons.Default.Restaurant, highlighted = true, accentColor = RailAmber) { showPantry = !showPantry }
                                    }
                                    CoachObjectType.GANGWAY -> {
                                        HudActionChip("Enter Next Coach →", Icons.Default.DirectionsWalk, highlighted = true, accentColor = RailCyan) { onSwitchConnectedCoach(1) }
                                    }
                                    null -> {}
                                }
                            }
                        }
                    }

                    // Persistent utility bar
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                        CompactChip("Talk NPC", false, RailCyan) { onTalkPassenger() }
                        CompactChip("Photo", false, RailEmerald) { onTakeWindowPhoto() }
                        CompactChip("Horn", false, RailAmber) { onHorn() }
                        CompactChip(if (j.isMoving) "Brake" else "Depart", !j.isMoving, if (j.isMoving) RailCrimson else RailEmerald) { onToggleMove() }
                        if (j.arrivalComplete) {
                            HudActionChip("EXIT TO BENGALURU", Icons.Default.Explore, highlighted = true, accentColor = RailSaffron) { onExitTrain() }
                        } else {
                            CompactChip("Fast Arrive", false, RailCyan) { onJumpToArrival() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactChip(
    label: String,
    active: Boolean,
    activeColor: Color = RailSaffron,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) activeColor else RailNavyDeep.copy(alpha = 0.82f))
            .border(1.dp, if (active) activeColor else RailBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Color(0xFF0A1422) else RailCream,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
