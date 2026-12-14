package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.*
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CoachInteriorCanvas(
    exploration: CoachExplorationState,
    journey: JourneyState,
    scrollPhase: Float,
    onRotateCamera: (Float, Float) -> Unit,
    onZoomCamera: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "coach_fx")
    val fanSpin by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing)),
        label = "fan_spin"
    )
    val walkCycle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing)),
        label = "walk_cycle"
    )
    val cinemaSweep by inf.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cinema_sweep"
    )

    val unit = CoachExplorationRepository.defaultConsist.getOrElse(exploration.activeCoachIndex) {
        CoachExplorationRepository.defaultConsist.first()
    }

    val usePhotorealisticFirstPerson = exploration.cameraMode == CameraMode.FIRST_PERSON ||
        exploration.cameraMode == CameraMode.WINDOW_VIEW ||
        exploration.cameraMode == CameraMode.BERTH_VIEW ||
        exploration.cameraMode == CameraMode.FREE_LOOK

    if (usePhotorealisticFirstPerson) {
        PhotorealisticFirstPersonCoachView(
            exploration = exploration,
            journey = journey,
            unit = unit,
            scrollPhase = scrollPhase,
            onRotateCamera = onRotateCamera,
            onZoomCamera = onZoomCamera,
            modifier = modifier
        )
        return
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (abs(pan.x) > 0.5f || abs(pan.y) > 0.5f) {
                        onRotateCamera(pan.x, pan.y)
                    }
                    if (abs(zoom - 1f) > 0.005f) {
                        onZoomCamera(zoom)
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height

        // Apply camera mode transform (zoom + focal pan + moving-train physics micro-sway)
        val baseZoom = when (exploration.cameraMode) {
            CameraMode.FIRST_PERSON -> 1.38f
            CameraMode.SHOULDER -> 1.24f
            CameraMode.WINDOW_VIEW -> 1.45f
            CameraMode.BERTH_VIEW -> 1.35f
            CameraMode.DOOR_VIEW -> 1.32f
            CameraMode.STATION_VIEW -> 0.86f
            CameraMode.FREE_ROAM -> 0.90f
            CameraMode.CINEMATIC -> 1.12f
            else -> 1.0f
        } * exploration.cameraZoom

        val targetFocusX = when (exploration.cameraMode) {
            CameraMode.DOOR_VIEW -> w * 0.14f
            CameraMode.WINDOW_VIEW -> w * 0.52f
            CameraMode.BERTH_VIEW -> w * (0.29f + (if (exploration.activeBerthLevel > 0) 0.12f else 0f))
            CameraMode.FIRST_PERSON, CameraMode.SHOULDER -> w * exploration.playerX
            CameraMode.CINEMATIC -> w * (0.5f + cinemaSweep * 0.18f)
            else -> w * 0.5f
        }

        val lookShiftX = -exploration.lookYaw * w * 0.14f + exploration.curveSwayX
        val lookShiftY = -exploration.lookPitch * h * 0.10f + exploration.vibrationOffsetY

        // 1. Always render synchronized moving outside landscape behind windows / exterior
        drawOutsideWorld(w, h, scrollPhase, journey.weather, journey.inTunnel, journey.onBridge)

        // 2. Render camera-mode specific framing
        withTransform({
            translate(left = w / 2f - targetFocusX + lookShiftX, top = lookShiftY)
            scale(scaleX = baseZoom, scaleY = baseZoom, pivot = Offset(targetFocusX, h * 0.56f))
        }) {
            val isAC = unit.coachClass in listOf(CoachClass.AC_3A, CoachClass.AC_2A, CoachClass.AC_1A, CoachClass.AC_3E)
            val isVistadome = unit.coachClass == CoachClass.VISTADOME
            val isVande = unit.coachClass == CoachClass.VANDE_BHARAT

            val wallColor = when {
                isVande -> Color(0xFFDCE6F2)
                isVistadome -> Color(0xFFE3F2ED)
                isAC -> Color(0xFFE6DFD3)
                else -> Color(0xFFD8CFAF)
            }
            val berthColor = when {
                isVande -> Color(0xFF1D4E89)
                isVistadome -> Color(0xFF1B7F6E)
                isAC -> Color(0xFF2B4C7E)
                else -> Color(0xFF26547C)
            }
            val exteriorLivery = when {
                isVande -> Color(0xFF0B4F9C)
                isVistadome -> Color(0xFF0F766E)
                else -> Color(0xFF1E3A8A)
            }

            // Coach shell bounds
            val cx = w * 0.03f
            val cw = w * 0.94f
            val cy = h * 0.19f
            val ch = h * 0.62f
            val floorY = cy + ch * 0.88f

            // Roof & bogie/wheel undercarriage (visible in Station / Free Roam views)
            drawRoundRect(exteriorLivery, Offset(cx - 8f, cy - 18f), Size(cw + 16f, 24f), CornerRadius(12f, 12f))
            drawRect(Color(0xFF1F2937), Offset(cx, cy + ch), Size(cw, 20f))
            for (wx in listOf(0.14f, 0.21f, 0.79f, 0.86f)) {
                drawCircle(Color(0xFF334155), radius = 15f, center = Offset(w * wx, cy + ch + 18f))
                drawCircle(Color(0xFF64748B), radius = 6f, center = Offset(w * wx, cy + ch + 18f))
            }

            // Coach back wall cutaway with transparent window slots
            drawRect(
                color = if (isVistadome) wallColor.copy(alpha = 0.28f) else wallColor.copy(alpha = 0.86f),
                topLeft = Offset(cx, cy),
                size = Size(cw, ch)
            )
            // Floor corridor deck
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)), startY = floorY, endY = cy + ch),
                topLeft = Offset(cx, floorY),
                size = Size(cw, cy + ch - floorY)
            )
            // Dark lighting tint if cabin light toggled OFF
            if (!exploration.lightOn) {
                drawRect(Color(0x77050A14), Offset(cx, cy), Size(cw, ch))
            }

            // Panoramic coach windows showing moving world clearly
            val windowCenters = listOf(0.28f, 0.41f, 0.53f, 0.66f, 0.79f)
            windowCenters.forEach { wx ->
                val winW = if (isVistadome) w * 0.115f else w * 0.095f
                val winH = if (isVistadome) ch * 0.52f else ch * 0.36f
                val winX = w * wx - winW / 2f
                val winY = cy + ch * 0.18f

                // Re-draw crisp sky/land peep through window rectangle
                drawWindowCutout(winX, winY, winW, winH, scrollPhase, journey.weather, journey.inTunnel, journey.onBridge)

                // Lowered shutter overlay
                if (!exploration.windowShutterOpen) {
                    drawRect(Color(0xFF475569), Offset(winX, winY), Size(winW, winH * 0.78f))
                }
                // Sleeper horizontal window safety bars
                if (!isAC && !isVande && !isVistadome) {
                    drawLine(Color(0xFF64748B), Offset(winX, winY + winH * 0.42f), Offset(winX + winW, winY + winH * 0.42f), 3.5f)
                    drawLine(Color(0xFF64748B), Offset(winX, winY + winH * 0.72f), Offset(winX + winW, winY + winH * 0.72f), 3.5f)
                }
                // Rain droplets on glass in Monsoon
                if (journey.weather == WeatherMode.MONSOON) {
                    for (r in 0..8) {
                        val rx = winX + ((r * 19f + scrollPhase * 150f) % winW)
                        val ry = winY + ((r * 23f) % winH)
                        drawCircle(Color(0xBBFFFFFF), radius = 2.2f, center = Offset(rx, ry))
                    }
                }
                // Window frame border
                drawRect(Color(0xFF334155), Offset(winX, winY), Size(winW, winH), style = Stroke(width = 4f))

                // AC Curtains
                if (isAC) {
                    val curW = if (exploration.curtainClosed) winW * 0.48f else winW * 0.14f
                    drawRect(Color(0xFF7C2D12).copy(alpha = 0.88f), Offset(winX, winY), Size(curW, winH))
                    drawRect(Color(0xFF7C2D12).copy(alpha = 0.88f), Offset(winX + winW - curW, winY), Size(curW, winH))
                }
            }

            // Entrance Door (left vestibule) + Handrail
            val doorX = w * 0.055f
            val doorW = w * 0.055f
            val doorSlide = if (exploration.doorOpen) doorW * 0.65f else 0f
            drawRect(
                color = if (exploration.doorOpen) Color.Transparent else Color(0xFF94A3B8),
                topLeft = Offset(doorX - doorSlide, cy + ch * 0.16f),
                size = Size(doorW, ch * 0.72f)
            )
            drawRect(Color(0xFF1E293B), Offset(doorX, cy + ch * 0.16f), Size(doorW, ch * 0.72f), style = Stroke(width = 4f))
            // Safety yellow grab handrail
            drawLine(RailAmber, Offset(doorX + doorW + 4f, cy + ch * 0.34f), Offset(doorX + doorW + 4f, cy + ch * 0.76f), strokeWidth = 5f)

            // Toilet / Washbasin cubicle
            val wcX = w * 0.125f
            drawRoundRect(Color(0xFF64748B), Offset(wcX, cy + ch * 0.14f), Size(w * 0.065f, ch * 0.74f), CornerRadius(6f, 6f))
            drawCircle(Color(0xFFCBD5E1), radius = 8f, center = Offset(wcX + w * 0.032f, cy + ch * 0.48f))

            // Berths (Lower, Middle, Upper, Side Lower)
            val berthYs = listOf(floorY - 34f, cy + ch * 0.46f, cy + ch * 0.25f)
            listOf(0.29f, 0.41f, 0.53f).forEachIndexed { idx, bx ->
                val berthW = w * 0.095f
                val left = w * bx - berthW / 2f
                // Lower berth always present
                drawRoundRect(berthColor, Offset(left, berthYs[0]), Size(berthW, 14f), CornerRadius(4f, 4f))
                // Upper & middle berths in sleeper/AC
                if (!isVande && !isVistadome) {
                    drawRoundRect(berthColor.copy(alpha = 0.92f), Offset(left, berthYs[2]), Size(berthW, 12f), CornerRadius(4f, 4f))
                    if (idx == 1) {
                        drawRoundRect(berthColor.copy(alpha = 0.92f), Offset(left, berthYs[1]), Size(berthW, 12f), CornerRadius(4f, 4f))
                    }
                    // Steel ladder
                    drawLine(Color(0xFF94A3B8), Offset(left + berthW + 3f, floorY), Offset(left + berthW + 3f, berthYs[2]), 3f)
                }
            }

            // Luggage Rack & player suitcase
            val rackX = w * 0.58f
            val rackY = cy + ch * 0.14f
            drawRect(Color(0xFF475569), Offset(rackX, rackY), Size(w * 0.09f, 8f))
            if (exploration.luggageStored) {
                drawRoundRect(RailSaffron, Offset(rackX + 10f, rackY - 22f), Size(34f, 22f), CornerRadius(5f, 5f))
                drawRoundRect(Color(0xFF78350F), Offset(rackX + 50f, rackY - 18f), Size(26f, 18f), CornerRadius(4f, 4f))
            }

            // Rotating Ceiling Fans + Cabin Lights
            listOf(0.28f, 0.48f, 0.68f).forEach { fx ->
                val fpx = w * fx
                val fpy = cy + 20f
                drawLine(Color(0xFF334155), Offset(fpx, cy), Offset(fpx, fpy), 3f)
                val bladeLen = if (exploration.fanOn) 14f + sin(fanSpin) * 14f else 20f
                drawLine(Color(0xFFCBD5E1), Offset(fpx - bladeLen, fpy), Offset(fpx + bladeLen, fpy), 4f)
                // Cabin lamp glow
                if (exploration.lightOn) {
                    drawCircle(RailAmber.copy(alpha = 0.20f), radius = 48f, center = Offset(fpx + 34f, cy + 12f))
                    drawRoundRect(Color(0xFFFFF3B0), Offset(fpx + 24f, cy + 4f), Size(22f, 6f), CornerRadius(3f, 3f))
                }
            }

            // Pantry / Water Table
            val pX = w * 0.77f
            drawRoundRect(Color(0xFF475569), Offset(pX, floorY - 36f), Size(w * 0.08f, 36f), CornerRadius(5f, 5f))
            // Blue water bottle on table
            drawRoundRect(RailCyan, Offset(pX + 18f, floorY - 56f), Size(10f, 20f), CornerRadius(3f, 3f))

            // Right Gangway Connector Door
            drawRect(Color(0xFF1E293B), Offset(w * 0.90f, cy + ch * 0.16f), Size(w * 0.055f, ch * 0.72f))
            drawLine(RailCyan, Offset(w * 0.927f, cy + ch * 0.18f), Offset(w * 0.927f, cy + ch * 0.86f), 2.5f)

            // Diverse Populated Indian NPCs
            exploration.npcs.forEach { npc ->
                val nx = w * npc.xPos
                val ny = when (npc.berthLevel) {
                    2 -> berthYs[2] - 12f
                    1 -> berthYs[1] - 12f
                    else -> floorY - 26f
                }
                drawHumanCharacter(
                    x = nx,
                    y = ny,
                    shirtColor = Color(npc.shirtColorHex),
                    posture = when (npc.activity) {
                        NpcActivity.SLEEPING -> PlayerPosture.SLEEPING
                        NpcActivity.WALKING -> PlayerPosture.WALKING
                        else -> PlayerPosture.SITTING
                    },
                    facingRight = npc.walkDir >= 0f,
                    walkPhase = walkCycle + npc.xPos * 4f,
                    isPlayer = false
                )
            }

            // Playable Human Character (hidden only in pure First-Person / Window close-up)
            if (exploration.cameraMode != CameraMode.FIRST_PERSON &&
                exploration.cameraMode != CameraMode.WINDOW_VIEW &&
                exploration.cameraMode != CameraMode.BERTH_VIEW
            ) {
                val px = w * exploration.playerX
                val py = when (exploration.posture) {
                    PlayerPosture.SLEEPING -> berthYs[exploration.activeBerthLevel.coerceIn(0, 2)] - 10f
                    PlayerPosture.SITTING -> floorY - 36f
                    PlayerPosture.CROUCHING -> floorY - 18f
                    else -> floorY - 26f
                }
                drawHumanCharacter(
                    x = px,
                    y = py,
                    shirtColor = RailSaffron,
                    posture = exploration.posture,
                    facingRight = exploration.facingRight,
                    walkPhase = walkCycle,
                    isPlayer = true
                )
            }
        }

        // Camera Mode Subtle Vignette (for Door / Window / Berth realism)
        if (exploration.cameraMode == CameraMode.BERTH_VIEW) {
            drawRect(Brush.verticalGradient(listOf(Color(0x88050A14), Color.Transparent, Color(0x88050A14))))
        }
    }
}

private fun DrawScope.drawOutsideWorld(
    w: Float,
    h: Float,
    scrollPhase: Float,
    weather: WeatherMode,
    inTunnel: Boolean,
    onBridge: Boolean
) {
    if (inTunnel) {
        drawRect(Color(0xFF0A0D12))
        for (i in 0..4) {
            val lx = w - ((scrollPhase * 900f + i * 290f) % (w + 300f))
            drawCircle(RailAmber.copy(alpha = 0.25f), radius = 16f, center = Offset(lx, h * 0.30f))
        }
        return
    }
    val skyColors = when (weather) {
        WeatherMode.GOLDEN_HOUR -> listOf(Color(0xFF1F4E78), Color(0xFFE09F3E), Color(0xFFFFD166))
        WeatherMode.SUNNY_DAY -> listOf(Color(0xFF1B6CA8), Color(0xFF56CCF2), Color(0xFFCDEEFB))
        WeatherMode.MONSOON -> listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF64748B))
        WeatherMode.SUNSET -> listOf(Color(0xFF2B1055), Color(0xFFB5179E), Color(0xFFF48C06))
        WeatherMode.NIGHT -> listOf(Color(0xFF050A14), Color(0xFF0F1E3A), Color(0xFF1D3557))
        WeatherMode.FOGGY -> listOf(Color(0xFF475569), Color(0xFF94A3B8), Color(0xFFCBD5E1))
    }
    drawRect(Brush.verticalGradient(skyColors, endY = h * 0.65f))
    val hillColor = if (weather == WeatherMode.NIGHT) Color(0xFF0E221D) else Color(0xFF1F543D)
    val hillPath = Path().apply {
        moveTo(0f, h * 0.62f)
        var x = 0f
        while (x <= w + 60f) {
            val y = h * 0.45f + sin((x * 0.005f) + scrollPhase * 0.18f).toFloat() * 38f
            lineTo(x, y)
            x += 32f
        }
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(hillPath, hillColor)
    if (onBridge) {
        drawRect(Color(0xFF2A6F97), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
    } else {
        drawRect(if (weather == WeatherMode.NIGHT) Color(0xFF102A1E) else Color(0xFF2D7A46), Offset(0f, h * 0.62f), Size(w, h * 0.38f))
    }
}

private fun DrawScope.drawWindowCutout(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    scrollPhase: Float,
    weather: WeatherMode,
    inTunnel: Boolean,
    onBridge: Boolean
) {
    if (inTunnel) {
        drawRect(Color(0xFF0B0E14), Offset(x, y), Size(w, h))
        return
    }
    val sky = when (weather) {
        WeatherMode.NIGHT -> Color(0xFF0F1E3A)
        WeatherMode.MONSOON -> Color(0xFF475569)
        WeatherMode.SUNSET -> Color(0xFFD97706)
        WeatherMode.SUNNY_DAY -> Color(0xFF38BDF8)
        else -> Color(0xFFE0A458)
    }
    drawRect(sky, Offset(x, y), Size(w, h * 0.56f))
    drawRect(if (onBridge) Color(0xFF2A6F97) else Color(0xFF2D7A46), Offset(x, y + h * 0.56f), Size(w, h * 0.44f))
    // Passing palm silhouettes
    val treeOffset = ((scrollPhase * 320f) % w)
    val tx = x + w - treeOffset
    drawLine(Color(0xFF1B4332), Offset(tx, y + h * 0.85f), Offset(tx, y + h * 0.35f), strokeWidth = 5f)
}

private fun DrawScope.drawHumanCharacter(
    x: Float,
    y: Float,
    shirtColor: Color,
    posture: PlayerPosture,
    facingRight: Boolean,
    walkPhase: Float,
    isPlayer: Boolean
) {
    val dir = if (facingRight) 1f else -1f
    if (posture == PlayerPosture.SLEEPING) {
        // Horizontal lying down body on berth
        drawRoundRect(shirtColor, Offset(x - 24f, y - 6f), Size(48f, 12f), CornerRadius(6f, 6f))
        drawCircle(Color(0xFFE0B088), radius = 7.5f, center = Offset(x - 28f * dir, y))
        return
    }

    val stride = when (posture) {
        PlayerPosture.RUNNING -> sin(walkPhase * 1.4f) * 12f
        PlayerPosture.WALKING -> sin(walkPhase) * 8f
        PlayerPosture.SLOW_WALK -> sin(walkPhase * 0.6f) * 5f
        else -> 0f
    }
    val bendOffset = if (posture == PlayerPosture.CROUCHING) 9f else 0f

    // Player highlight ring
    if (isPlayer) {
        drawCircle(RailAmber.copy(alpha = 0.25f), radius = 26f, center = Offset(x, y - 10f))
    }

    // Legs
    if (posture == PlayerPosture.SITTING) {
        drawLine(Color(0xFF1E293B), Offset(x, y + 6f), Offset(x + 14f * dir, y + 10f), strokeWidth = 5f)
        drawLine(Color(0xFF1E293B), Offset(x + 14f * dir, y + 10f), Offset(x + 14f * dir, y + 26f), strokeWidth = 5f)
    } else {
        drawLine(Color(0xFF1E293B), Offset(x - 4f, y + 6f), Offset(x - 4f + stride, y + 26f), strokeWidth = 5f)
        drawLine(Color(0xFF1E293B), Offset(x + 4f, y + 6f), Offset(x + 4f - stride, y + 26f), strokeWidth = 5f)
    }

    // Torso
    drawRoundRect(shirtColor, Offset(x - 9f, y - 20f + bendOffset), Size(18f, 28f - bendOffset * 0.4f), CornerRadius(6f, 6f))
    // Head
    drawCircle(Color(0xFFE0B088), radius = 8.5f, center = Offset(x + dir * bendOffset * 0.3f, y - 30f + bendOffset))
    if (isPlayer) {
        drawArc(RailCream, 180f, 180f, true, Offset(x - 9f, y - 39f + bendOffset), Size(18f, 14f))
    }
    // Arm holding handrail if in Door Hold mode
    if (posture == PlayerPosture.DOOR_HOLDING) {
        drawLine(shirtColor, Offset(x, y - 10f), Offset(x + 18f * dir, y - 16f), strokeWidth = 4.5f)
    }
}
