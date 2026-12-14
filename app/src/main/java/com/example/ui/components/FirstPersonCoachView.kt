package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.sin

/**
 * Photorealistic First-Person Human Eye-Level View inside an Indian Railways coach.
 * Uses our generated Indian Railways bay interior layered with:
 * - Natural eye-height shift (Standing vs Seated vs Lying on Berth)
 * - Human walking head-bob & subtle breathing motion
 * - Swipe-to-look & pinch-to-zoom camera control
 * - Moving-train micro-vibration & curve sway physics
 * - Dynamic Day/Sunset/Night/Monsoon/Fog/Tunnel lighting & window rain droplets
 * - Authentic diegetic Indian Railways seat badge & safety notice
 */
@Composable
fun PhotorealisticFirstPersonCoachView(
    exploration: CoachExplorationState,
    journey: JourneyState,
    unit: CoachConsistUnit,
    scrollPhase: Float,
    onRotateCamera: (Float, Float) -> Unit,
    onZoomCamera: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "fp_motion")
    val headBobPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(680, easing = LinearEasing)),
        label = "head_bob"
    )
    val breathPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing)),
        label = "breath"
    )

    val isWalking = exploration.posture == PlayerPosture.WALKING ||
        exploration.posture == PlayerPosture.RUNNING ||
        exploration.posture == PlayerPosture.SLOW_WALK

    // Natural human eye-level camera height & FOV zoom per posture and camera mode
    val targetEyeOffsetY = when {
        exploration.cameraMode == CameraMode.BERTH_VIEW || exploration.posture == PlayerPosture.SLEEPING -> 62f
        exploration.posture == PlayerPosture.SITTING -> 28f
        exploration.posture == PlayerPosture.CROUCHING -> 42f
        else -> -8f // Standing tall human eye level
    }
    val smoothEyeY by animateFloatAsState(
        targetValue = targetEyeOffsetY,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "eye_height"
    )

    val baseScale = when (exploration.cameraMode) {
        CameraMode.WINDOW_VIEW -> 1.48f
        CameraMode.BERTH_VIEW -> 1.28f
        CameraMode.FREE_LOOK -> 1.22f
        else -> 1.18f
    } * exploration.cameraZoom

    val windowBiasX = if (exploration.cameraMode == CameraMode.WINDOW_VIEW) -210f else 0f
    val headBobY = if (isWalking) sin(headBobPhase * if (exploration.posture == PlayerPosture.RUNNING) 1.5f else 1f) * 9f else sin(breathPhase) * 2f
    val walkStrafeX = (exploration.playerX - 0.35f) * -180f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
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
        // Core photorealistic Indian Railways bay art with human-perspective transforms
        Image(
            painter = painterResource(id = R.drawable.img_coach_interior_1797264519391),
            contentDescription = "First-Person Indian Railways Coach Interior",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = baseScale
                    scaleY = baseScale
                    translationX = (exploration.lookYaw * -220f) + windowBiasX + walkStrafeX + exploration.curveSwayX * 2.2f
                    translationY = (exploration.lookPitch * -110f) + smoothEyeY + headBobY + exploration.vibrationOffsetY * 2.0f
                    rotationZ = exploration.curveSwayX * 0.14f + (if (exploration.cameraMode == CameraMode.BERTH_VIEW) -3.5f else 0f)
                }
        )

        // Physically motivated lighting, weather, curtain & coach-class atmosphere
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Tunnel darkness overlay
            if (journey.inTunnel) {
                drawRect(Color(0xDD06090F))
                val lampX = w - ((scrollPhase * 900f) % (w + 260f))
                drawCircle(RailAmber.copy(alpha = 0.18f), radius = 120f, center = Offset(lampX, h * 0.42f))
            } else {
                // Weather & Time-of-Day Color Grading
                when (journey.weather) {
                    WeatherMode.NIGHT -> drawRect(Color(0x88071124))
                    WeatherMode.SUNSET -> drawRect(Color(0x28D97706))
                    WeatherMode.MONSOON -> drawRect(Color(0x401E293B))
                    WeatherMode.FOGGY -> drawRect(Color(0x3894A3B8))
                    else -> {}
                }
                // Warm cabin light bloom when lights ON at night or monsoon
                if (exploration.lightOn && (journey.weather == WeatherMode.NIGHT || journey.weather == WeatherMode.MONSOON)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(RailAmber.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(w * 0.48f, h * 0.14f),
                            radius = w * 0.35f
                        ),
                        radius = w * 0.35f,
                        center = Offset(w * 0.48f, h * 0.14f)
                    )
                }
                // Dimmed interior when player switches cabin light OFF
                if (!exploration.lightOn) {
                    drawRect(Color(0x66050A14))
                }
            }

            // Rain droplets sliding down right-side coach window glass in Monsoon
            if (journey.weather == WeatherMode.MONSOON && !journey.inTunnel) {
                for (i in 0..28) {
                    val rx = w * (0.64f + ((i * 37f) % 34f) / 100f)
                    val ry = h * (((i * 19f + scrollPhase * 90f) % 72f) / 100f + 0.12f)
                    drawLine(
                        color = Color(0x99E2E8F0),
                        start = Offset(rx, ry),
                        end = Offset(rx - 14f, ry + 26f),
                        strokeWidth = 2f
                    )
                }
            }

            // Lowered metal window shutter overlay
            if (!exploration.windowShutterOpen) {
                drawRect(Color(0xCC334155), topLeft = Offset(w * 0.62f, h * 0.10f), size = Size(w * 0.38f, h * 0.66f))
            }

            // AC Curtain Privacy Overlay when closed
            if (exploration.curtainClosed) {
                drawRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xCC7C2D12), Color(0xE85C1F0C))),
                    topLeft = Offset(w * 0.60f, 0f),
                    size = Size(w * 0.40f, h)
                )
            }

            // Subtle vignette matching natural human peripheral vision
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x55050A14)),
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.68f
                )
            )
        }

        // Authentic Indian Railways diegetic coach/seat plate (top-right subtle metal plaque)
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 104.dp, end = 16.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xBB0D1B2A))
                .border(1.dp, RailAmber.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                "${unit.code} • SEAT 31 (SL)",
                style = MaterialTheme.typography.labelSmall,
                color = RailAmber,
                fontWeight = FontWeight.Bold
            )
            Text(
                if (exploration.posture == PlayerPosture.SITTING) "SEATED EYE LEVEL" else "1P EYE LEVEL",
                style = MaterialTheme.typography.labelSmall,
                color = RailCream.copy(alpha = 0.85f)
            )
        }

        // Sleeping eye-rest overlay when lying down on berth
        if (exploration.posture == PlayerPosture.SLEEPING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66050911)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Bedtime, contentDescription = null, tint = RailAmber, modifier = Modifier.size(38.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Resting on ${when (exploration.activeBerthLevel) { 2 -> "Upper"; 1 -> "Middle"; else -> "Lower" }} Berth",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RailCream
                    )
                    Text("Swipe gently to look at the ceiling fan or window", style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                }
            }
        }
    }
}
