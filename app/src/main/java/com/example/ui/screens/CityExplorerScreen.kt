package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.state.GameUiState
import com.example.ui.components.AnalogWalkJoystick
import com.example.ui.components.GlassTopHudBar
import com.example.ui.components.HudActionChip
import com.example.ui.components.LedStationBoard
import com.example.ui.theme.*
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun CityExplorerScreen(
    uiState: GameUiState,
    onSelectTarget: (String) -> Unit,
    onMoveCity: (Float) -> Unit,
    onStartTransit: (String, LocalTransportMode) -> Unit,
    onCancelTransit: () -> Unit,
    onCollectStamp: () -> Unit,
    onTalkNpc: () -> Unit,
    onBuySnack: (String, Int) -> Unit,
    onCapturePhoto: (String, String, DestinationEnvironment) -> Unit,
    onBoardNextTrain: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    val city = uiState.cityExploration
    val current = MysuruCityRepository.findLandmark(city.currentLandmarkId)
    val target = MysuruCityRepository.findLandmark(city.selectedTargetId)
    val route = MysuruCityRepository.findRoute(city.currentLandmarkId, city.selectedTargetId)
    val activeTransit = city.activeTransit
    var showChecklist by remember { mutableStateOf(false) }

    val inf = rememberInfiniteTransition(label = "city_fx")
    val streetScroll by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "street_scroll"
    )
    val lampPulse by inf.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lamp_pulse"
    )

    Box(modifier = Modifier.fillMaxSize().background(RailNavyDeep)) {
        // Connected Street / Landmark Interactive Scene
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (activeTransit != null) {
                drawTransitStreetScene(w, h, streetScroll * activeTransit.mode.speedFactor, activeTransit.mode)
            } else {
                drawMysuruLandmarkScene(w, h, current.type, lampPulse, city.playerWalkX, city.facingRight)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD
            Column {
                GlassTopHudBar(
                    title = if (activeTransit != null) "En Route via ${activeTransit.mode.label}" else current.name,
                    subtitle = if (activeTransit != null) {
                        "${activeTransit.roadName} • ${"%.1f".format(activeTransit.remainingKm)} km left"
                    } else {
                        "${city.cityName}, ${city.stateName} • ${current.categoryTag} • ${city.collectedStamps.size}/6 Stamps"
                    },
                    needs = uiState.needs,
                    onBack = onBack,
                    onAudioToggle = onToggleAudio,
                    audioEnabled = uiState.masterAudioEnabled
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(RailNavy.copy(alpha = 0.9f))
                            .border(1.dp, RailAmber.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .clickable { showChecklist = !showChecklist }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                            .testTag("mysuru_checklist_btn")
                    ) {
                        Text("Tour ${city.completedMysuruSteps.size}/8", style = MaterialTheme.typography.labelSmall, color = RailAmber, fontWeight = FontWeight.Bold)
                    }
                }

                // Navigation LED cue strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LedStationBoard(
                        text = if (activeTransit != null) {
                            "${activeTransit.mode.label.uppercase()} → ${target.name.uppercase()} • ${(activeTransit.progress * 100).toInt()}%"
                        } else {
                            "NEXT: ${target.name} • ${route.distanceKm} km via ${route.roadName} (${route.crossingsCount} crossings)"
                        },
                        accent = if (activeTransit != null) RailCyan else RailAmber,
                        modifier = Modifier.weight(1f)
                    )
                    if (activeTransit != null) {
                        HudActionChip("Stop", Icons.Default.Stop, accentColor = RailCrimson) { onCancelTransit() }
                    }
                }
            }

            // Middle row: Floating Minimap + Optional Info/Route Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Interactive Mysuru Pedestrian Minimap
                Box(
                    modifier = Modifier
                        .size(width = 188.dp, height = 132.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RailNavyDeep.copy(alpha = 0.88f))
                        .border(1.dp, RailBorder, RoundedCornerShape(14.dp))
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { tap ->
                                    val nearest = MysuruCityRepository.landmarks.minByOrNull { lm ->
                                        hypot(tap.x - lm.mapX * size.width, tap.y - lm.mapY * size.height)
                                    }
                                    if (nearest != null) onSelectTarget(nearest.id)
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        // Connected pedestrian & road network
                        MysuruCityRepository.routes.forEach { edge ->
                            val a = MysuruCityRepository.findLandmark(edge.fromId)
                            val b = MysuruCityRepository.findLandmark(edge.toId)
                            val isSelected = (edge.fromId == city.currentLandmarkId && edge.toId == city.selectedTargetId) ||
                                (edge.toId == city.currentLandmarkId && edge.fromId == city.selectedTargetId)
                            drawLine(
                                color = if (isSelected) RailAmber else RailCyan.copy(alpha = 0.32f),
                                start = Offset(a.mapX * w, a.mapY * h),
                                end = Offset(b.mapX * w, b.mapY * h),
                                strokeWidth = if (isSelected) 4f else 1.8f
                            )
                        }
                        // Landmarks
                        MysuruCityRepository.landmarks.forEach { lm ->
                            val pos = Offset(lm.mapX * w, lm.mapY * h)
                            val isHere = lm.id == city.currentLandmarkId
                            val isTarget = lm.id == city.selectedTargetId
                            drawCircle(
                                color = when {
                                    isHere -> RailEmerald
                                    isTarget -> RailSaffron
                                    lm.id in city.visitedLandmarkIds -> RailCyan
                                    else -> RailMuted
                                },
                                radius = if (isHere || isTarget) 7.5f else 5f,
                                center = pos
                            )
                        }
                        // Moving dot during transit
                        if (activeTransit != null) {
                            val a = MysuruCityRepository.findLandmark(activeTransit.fromId)
                            val b = MysuruCityRepository.findLandmark(activeTransit.toId)
                            val tx = (a.mapX + (b.mapX - a.mapX) * activeTransit.progress) * w
                            val ty = (a.mapY + (b.mapY - a.mapY) * activeTransit.progress) * h
                            drawCircle(RailCream, radius = 5f, center = Offset(tx, ty))
                        }
                    }
                    Text(
                        "Mysuru Map (Tap)",
                        style = MaterialTheme.typography.labelSmall,
                        color = RailGoldSoft,
                        modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                    )
                }

                // Right card: Either Checklist or Selected Route & Transport Launcher
                if (showChecklist) {
                    Column(
                        modifier = Modifier
                            .width(250.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RailNavy.copy(alpha = 0.94f))
                            .border(1.dp, RailAmber, RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("MYSURU TOUR CHECKLIST", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = RailMuted, modifier = Modifier.size(16.dp).clickable { showChecklist = false })
                        }
                        MysuruCityRepository.mysuruTestChecklist.forEach { (num, lbl) ->
                            val done = num in city.completedMysuruSteps
                            Text("${if (done) "✓" else "○"} $num. $lbl", style = MaterialTheme.typography.labelSmall, color = if (done) RailEmerald else RailCream)
                        }
                    }
                } else if (activeTransit == null && target.id != current.id) {
                    Column(
                        modifier = Modifier
                            .width(255.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RailNavy.copy(alpha = 0.90f))
                            .border(1.dp, RailBorder, RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("ROUTE TO ${target.name.uppercase()}", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                        Text("${route.distanceKm} km • ~${route.walkMinutes} min walk • Pass ${route.landmarkCue}", style = MaterialTheme.typography.labelSmall, color = RailCream)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            LocalTransportMode.entries.forEach { mode ->
                                val fare = (route.distanceKm * mode.farePerKmCash).toInt()
                                val label = if (fare == 0) "Walk" else "${mode.label.substringBefore(" ")} ₹$fare"
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (mode == route.recommendedMode) RailSaffron else RailSlateSurface)
                                        .border(1.dp, if (mode == route.recommendedMode) RailSaffron else RailBorder, RoundedCornerShape(8.dp))
                                        .clickable { onStartTransit(target.id, mode) }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                        .testTag("transit_${mode.name.lowercase()}")
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (mode == route.recommendedMode) Color(0xFF1A0E00) else RailCream,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom: Landmark Selector Chips + Joystick + Local Interactions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, RailNavyDeep.copy(alpha = 0.94f))))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MysuruCityRepository.landmarks.forEach { lm ->
                        val isHere = lm.id == city.currentLandmarkId
                        val isTarget = lm.id == city.selectedTargetId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isHere) RailEmeraldDark else if (isTarget) RailSaffron else RailSlateSurface)
                                .border(1.dp, if (isHere) RailEmerald else if (isTarget) RailSaffron else RailBorder, RoundedCornerShape(8.dp))
                                .clickable { onSelectTarget(lm.id) }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                .testTag("city_lm_${lm.id}")
                        ) {
                            Text(
                                "${if (isHere) "● " else ""}${lm.name.substringBefore(" &")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isTarget && !isHere) Color(0xFF1A0E00) else RailCream,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AnalogWalkJoystick(onMoveX = onMoveCity)

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(start = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activeTransit != null) {
                            Box(
                                modifier = Modifier
                                    .width(180.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(RailNavy)
                                    .border(1.dp, RailCyan, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Column {
                                    Text("${activeTransit.mode.label} • ${(activeTransit.progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = RailCyan)
                                    LinearProgressIndicator(
                                        progress = { activeTransit.progress },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                        color = RailCyan,
                                        trackColor = RailNavyDeep
                                    )
                                }
                            }
                        } else {
                            HudActionChip("Talk (${current.localNpcRole.substringBefore(" ")})", Icons.Default.Forum, accentColor = RailCyan) { onTalkNpc() }
                            HudActionChip("${current.snackName} ₹${current.snackCostCash}", Icons.Default.Restaurant, accentColor = RailAmber) {
                                onBuySnack(current.snackName, current.snackCostCash)
                            }
                            HudActionChip(
                                if (current.stampName in city.collectedStamps) "Stamped ✓" else "Collect Stamp",
                                Icons.Default.Verified,
                                highlighted = current.stampName !in city.collectedStamps,
                                accentColor = RailEmerald,
                                testTag = "city_stamp_btn"
                            ) { onCollectStamp() }
                            HudActionChip("Photo", Icons.Default.CameraAlt, accentColor = RailGoldSoft) {
                                onCapturePhoto(current.name, "Mysuru City Tour", DestinationEnvironment.CITY_BENGALURU)
                            }
                            if (current.id == "mys_station") {
                                HudActionChip("BOARD TRAIN", Icons.Default.Train, highlighted = true, accentColor = RailSaffron, testTag = "city_board_train_btn") { onBoardNextTrain() }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawTransitStreetScene(w: Float, h: Float, scroll: Float, mode: LocalTransportMode) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF102542), Color(0xFF2B5876), Color(0xFFE0A458)), endY = h * 0.58f))
    // Passing city buildings & heritage arches
    for (i in 0..6) {
        val bx = w - (((scroll * w * 0.8f) + i * 240f) % (w + 260f))
        val bh = 110f + (i % 3) * 40f
        drawRect(Color(if (i % 2 == 0) 0xFF3D342F else 0xFF2F3E4E), Offset(bx, h * 0.58f - bh), Size(130f, bh))
    }
    // Road asphalt & moving dashes
    drawRect(Color(0xFF1E242B), Offset(0f, h * 0.58f), Size(w, h * 0.42f))
    for (i in 0..9) {
        val dx = w - (((scroll * w * 1.4f) + i * 160f) % (w + 160f))
        drawRect(RailAmber.copy(alpha = 0.85f), Offset(dx, h * 0.74f), Size(64f, 6f))
    }
    // Stylized vehicle or walking traveller
    val vx = w * 0.36f
    val vy = h * 0.70f
    when (mode) {
        LocalTransportMode.AUTO -> {
            drawRoundRect(Color(0xFF15803D), Offset(vx, vy - 26f), Size(86f, 44f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFFFACC15), Offset(vx + 6f, vy - 46f), Size(66f, 24f), CornerRadius(10f, 10f))
            drawCircle(Color.Black, 12f, Offset(vx + 18f, vy + 18f))
            drawCircle(Color.Black, 12f, Offset(vx + 70f, vy + 18f))
        }
        LocalTransportMode.CITY_BUS -> {
            drawRoundRect(Color(0xFFB91C1C), Offset(vx - 30f, vy - 56f), Size(160f, 74f), CornerRadius(10f, 10f))
            drawRect(Color(0xFFBAE6FD), Offset(vx - 14f, vy - 46f), Size(126f, 26f))
            drawCircle(Color.Black, 14f, Offset(vx + 8f, vy + 18f))
            drawCircle(Color.Black, 14f, Offset(vx + 96f, vy + 18f))
        }
        LocalTransportMode.TAXI -> {
            drawRoundRect(Color(0xFFF8FAFC), Offset(vx - 10f, vy - 22f), Size(118f, 36f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFF38BDF8), Offset(vx + 16f, vy - 40f), Size(64f, 20f), CornerRadius(8f, 8f))
            drawCircle(Color.Black, 12f, Offset(vx + 14f, vy + 14f))
            drawCircle(Color.Black, 12f, Offset(vx + 86f, vy + 14f))
        }
        LocalTransportMode.WALK -> {
            drawCircle(RailAmber.copy(alpha = 0.3f), 32f, Offset(vx + 20f, vy - 18f))
            drawRoundRect(RailSaffron, Offset(vx + 8f, vy - 28f), Size(24f, 34f), CornerRadius(8f, 8f))
            drawCircle(Color(0xFFE0B088), 11f, Offset(vx + 20f, vy - 42f))
        }
    }
}

private fun DrawScope.drawMysuruLandmarkScene(
    w: Float,
    h: Float,
    type: CityLandmarkType,
    lampPulse: Float,
    playerX: Float,
    facingRight: Boolean
) {
    // Twilight/Golden-hour Mysuru sky
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0F2540), Color(0xFF3A506B), Color(0xFFE8A855)), endY = h * 0.64f))

    when (type) {
        CityLandmarkType.PALACE -> {
            // Iconic golden Indo-Saracenic Mysore Palace facade
            drawRect(Color(0xFF6B4F35), Offset(w * 0.16f, h * 0.42f), Size(w * 0.68f, h * 0.28f))
            for (d in listOf(0.28f, 0.50f, 0.72f)) {
                val r = if (d == 0.50f) 66f else 42f
                drawCircle(RailAmber.copy(alpha = 0.28f * lampPulse), r * 1.4f, Offset(w * d, h * 0.40f))
                drawCircle(Color(0xFFEAB308), r, Offset(w * d, h * 0.42f))
            }
        }
        CityLandmarkType.MARKET -> {
            // Colorful Devaraja Market awnings & garlands
            val colors = listOf(Color(0xFFE76F51), Color(0xFFF4A261), Color(0xFF2A9D8F), Color(0xFF9B5DE5))
            for (i in 0..5) {
                val mx = w * (0.10f + i * 0.14f)
                drawRoundRect(colors[i % colors.size], Offset(mx, h * 0.48f), Size(w * 0.12f, h * 0.20f), CornerRadius(8f, 8f))
                drawRect(Color(0xFFFFE599), Offset(mx + 6f, h * 0.60f), Size(w * 0.10f, 10f))
            }
        }
        CityLandmarkType.CHURCH -> {
            // Twin towering Neo-Gothic spires of St. Philomena's Church
            for (sx in listOf(0.36f, 0.64f)) {
                val spire = Path().apply {
                    moveTo(w * sx - 32f, h * 0.68f)
                    lineTo(w * sx, h * 0.14f)
                    lineTo(w * sx + 32f, h * 0.68f)
                    close()
                }
                drawPath(spire, Color(0xFFCBD5E1))
            }
            drawRect(Color(0xFF94A3B8), Offset(w * 0.36f, h * 0.44f), Size(w * 0.28f, h * 0.24f))
            drawCircle(RailCyan.copy(alpha = 0.65f), 22f, Offset(w * 0.50f, h * 0.52f))
        }
        CityLandmarkType.LAKE_ZOO -> {
            // Shaded lake & lush trees
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0077B6), Color(0xFF00B4D8))), Offset(0f, h * 0.56f), Size(w, h * 0.18f))
            for (tx in listOf(0.18f, 0.34f, 0.70f, 0.84f)) {
                drawCircle(Color(0xFF1B4332), 54f, Offset(w * tx, h * 0.48f))
            }
        }
        CityLandmarkType.HILL_TEMPLE -> {
            // Chamundi hill + 7-tier Dravidian gopuram
            val hill = Path().apply {
                moveTo(0f, h * 0.70f)
                lineTo(w * 0.50f, h * 0.46f)
                lineTo(w, h * 0.70f)
                close()
            }
            drawPath(hill, Color(0xFF1B4332))
            for (tier in 0..6) {
                val tw = w * (0.18f - tier * 0.02f)
                drawRoundRect(
                    Color(if (tier % 2 == 0) 0xFFD97706 else 0xFFFDE68A),
                    Offset((w - tw) / 2f, h * (0.54f - tier * 0.045f)),
                    Size(tw, h * 0.042f),
                    CornerRadius(4f, 4f)
                )
            }
        }
        CityLandmarkType.RAILWAY_STATION -> {
            // Cream & terracotta Mysuru Junction facade
            drawRect(Color(0xFFE7DFD1), Offset(w * 0.18f, h * 0.42f), Size(w * 0.64f, h * 0.26f))
            drawRect(Color(0xFF9B2226), Offset(w * 0.16f, h * 0.39f), Size(w * 0.68f, 20f))
            for (arch in 0..4) {
                drawRoundRect(Color(0xFF264653), Offset(w * (0.24f + arch * 0.11f), h * 0.52f), Size(42f, 56f), CornerRadius(20f, 20f))
            }
        }
    }

    // Heritage footpath / cobblestone courtyard
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3A352F), Color(0xFF1F1C18)), startY = h * 0.68f, endY = h), Offset(0f, h * 0.68f), Size(w, h * 0.32f))

    // Glowing streetlamps
    for (lx in listOf(0.14f, 0.86f)) {
        drawCircle(RailAmber.copy(alpha = 0.25f * lampPulse), 44f, Offset(w * lx, h * 0.56f))
        drawLine(Color(0xFF475569), Offset(w * lx, h * 0.56f), Offset(w * lx, h * 0.72f), 5f)
    }

    // Explorer avatar
    val px = w * playerX
    val py = h * 0.78f
    drawOval(Color.Black.copy(alpha = 0.4f), Offset(px - 22f, py + 22f), Size(44f, 12f))
    val packX = if (facingRight) -15f else 5f
    drawRoundRect(RailSaffron, Offset(px + packX, py - 22f), Size(12f, 30f), CornerRadius(5f, 5f))
    drawRoundRect(RailCyanDark, Offset(px - 11f, py - 26f), Size(22f, 36f), CornerRadius(7f, 7f))
    drawCircle(Color(0xFFE0B088), 11f, Offset(px, py - 38f))
    drawArc(RailAmber, 180f, 180f, true, Offset(px - 12f, py - 50f), Size(24f, 18f))
}
