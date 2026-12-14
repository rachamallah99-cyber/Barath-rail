package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DestinationEnvironment
import com.example.state.GameUiState
import com.example.ui.components.AnalogWalkJoystick
import com.example.ui.components.GlassTopHudBar
import com.example.ui.components.HudActionChip
import com.example.ui.theme.*
import kotlin.math.sin

@Composable
fun DestinationScreen(
    uiState: GameUiState,
    onSelectEnvironment: (DestinationEnvironment, String) -> Unit,
    onMoveAvatar: (Float) -> Unit,
    onCapturePhoto: (String, String, DestinationEnvironment) -> Unit,
    onOrderSnack: (String, Int, Float, Float) -> Unit,
    onOpenWallet: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    val env = uiState.activeDestinationEnv
    val inf = rememberInfiniteTransition(label = "dest_anim")
    val wavePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing)),
        label = "wave"
    )
    val mistPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
        label = "mist"
    )

    val envSubtitle = when (env) {
        DestinationEnvironment.CITY_BENGALURU -> "Bengaluru • Vidhana Soudha & Cubbon Park • Metro Linked"
        DestinationEnvironment.BEACH -> "Gokarna / Goa • Gentle Ocean Waves & Safe Swim Zone"
        DestinationEnvironment.WATERFALL -> "Jog Falls / Cherrapunji • Mist Deck & Basalt Gorge"
        DestinationEnvironment.MOUNTAIN -> "Munnar / Shimla • Misty Tea Hills & Sunrise Trail"
        DestinationEnvironment.PILGRIMAGE -> "Puri / Rameswaram • Heritage Gopuram Courtyard"
    }

    Box(modifier = Modifier.fillMaxSize().background(RailNavyDeep)) {
        if (env == DestinationEnvironment.CITY_BENGALURU) {
            Image(
                painter = painterResource(id = R.drawable.img_dest_bengaluru_1797264519538),
                contentDescription = "Bengaluru Heritage District",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                when (env) {
                    DestinationEnvironment.BEACH -> {
                        // Sunset ocean sky
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF1D3557), Color(0xFFE76F51), Color(0xFFF4A261)), endY = h * 0.50f))
                        drawCircle(Color(0xFFFFE599).copy(alpha = 0.35f), radius = 90f, center = Offset(w * 0.70f, h * 0.38f))
                        drawCircle(Color(0xFFFFF3B0), radius = 38f, center = Offset(w * 0.70f, h * 0.38f))
                        // Ocean
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF0077B6), Color(0xFF00B4D8)), startY = h * 0.48f, endY = h * 0.76f))
                        // Animated lapping waves
                        val waveOffset = sin(wavePhase) * 20f
                        val foamPath = Path().apply {
                            moveTo(0f, h * 0.72f + waveOffset)
                            var x = 0f
                            while (x <= w + 40f) {
                                lineTo(x, h * 0.72f + waveOffset + sin(x * 0.015f + wavePhase) * 10f)
                                x += 24f
                            }
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(foamPath, Color(0xFFD9C5A3))
                        drawLine(Color.White.copy(alpha = 0.75f), Offset(0f, h * 0.72f + waveOffset), Offset(w, h * 0.72f + waveOffset), strokeWidth = 7f)
                        // Coconut palms on left
                        drawLine(Color(0xFF4A2E1B), Offset(w * 0.10f, h * 0.85f), Offset(w * 0.16f, h * 0.30f), strokeWidth = 14f)
                        for (a in -2..2) {
                            drawLine(Color(0xFF1B4332), Offset(w * 0.16f, h * 0.30f), Offset(w * 0.16f + a * 44f, h * 0.36f + kotlin.math.abs(a) * 12f), strokeWidth = 9f)
                        }
                    }

                    DestinationEnvironment.WATERFALL -> {
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF0D2B24), Color(0xFF1E5443), Color(0xFF2D6A4F))))
                        // Basalt cliff
                        drawRect(Color(0xFF1E2429), topLeft = Offset(0f, h * 0.18f), size = Size(w * 0.30f, h * 0.75f))
                        drawRect(Color(0xFF1E2429), topLeft = Offset(w * 0.70f, h * 0.18f), size = Size(w * 0.30f, h * 0.75f))
                        // Flowing waterfall cascade
                        drawRect(Brush.verticalGradient(listOf(Color(0xFFCAF0F8), Color(0xFF48CAE4), Color(0xFFE0F7FA))), topLeft = Offset(w * 0.34f, h * 0.16f), size = Size(w * 0.32f, h * 0.64f))
                        for (i in 0..8) {
                            val sx = w * (0.36f + i * 0.035f)
                            val sy = ((mistPhase * h + i * 95f) % (h * 0.62f)) + h * 0.16f
                            drawLine(Color.White.copy(alpha = 0.7f), Offset(sx, sy), Offset(sx, sy + 50f), strokeWidth = 4f)
                        }
                        // Mist clouds at base
                        for (i in 0..5) {
                            val p = (mistPhase + i * 0.17f) % 1f
                            drawCircle(Color.White.copy(alpha = (1f - p) * 0.32f), radius = 38f + p * 75f, center = Offset(w * (0.28f + i * 0.09f), h * (0.80f - p * 0.12f)))
                        }
                        drawRect(Color(0xFF2C3E50), topLeft = Offset(0f, h * 0.80f), size = Size(w, h * 0.20f))
                    }

                    DestinationEnvironment.MOUNTAIN -> {
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF1B4332), Color(0xFF74C69D), Color(0xFFFFE5B4)), endY = h * 0.56f))
                        drawCircle(Color(0xFFFFF3B0), radius = 36f, center = Offset(w * 0.75f, h * 0.26f))
                        val ridge1 = Path().apply {
                            moveTo(0f, h * 0.60f)
                            lineTo(w * 0.22f, h * 0.30f)
                            lineTo(w * 0.48f, h * 0.54f)
                            lineTo(w * 0.72f, h * 0.25f)
                            lineTo(w, h * 0.50f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(ridge1, Color(0xFF2D6A4F))
                        val ridge2 = Path().apply {
                            moveTo(0f, h * 0.72f)
                            lineTo(w * 0.35f, h * 0.48f)
                            lineTo(w * 0.65f, h * 0.68f)
                            lineTo(w, h * 0.56f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(ridge2, Color(0xFF1B4332))
                        // Drifting fog band
                        drawRect(Color.White.copy(alpha = 0.18f), topLeft = Offset(0f, h * 0.50f + sin(wavePhase) * 14f), size = Size(w, h * 0.10f))
                    }

                    DestinationEnvironment.PILGRIMAGE -> {
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF240B36), Color(0xFFC31432), Color(0xFFF48C06)), endY = h * 0.70f))
                        // Stylized South/East Indian temple gopuram tiers
                        for (tier in 0..5) {
                            val tw = w * (0.36f - tier * 0.045f)
                            val tx = (w - tw) / 2f
                            val ty = h * (0.68f - tier * 0.085f)
                            drawRoundRect(
                                Color(if (tier % 2 == 0) 0xFF9C6644 else 0xFFDDA15E),
                                topLeft = Offset(tx, ty),
                                size = Size(tw, h * 0.08f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                        drawRect(Color(0xFF2C221E), topLeft = Offset(0f, h * 0.76f), size = Size(w, h * 0.24f))
                        // Glowing courtyard oil diyas
                        for (i in 0..7) {
                            val dx = w * (0.12f + i * 0.11f)
                            drawCircle(RailAmber.copy(alpha = 0.45f), radius = 16f + sin(wavePhase + i) * 3f, center = Offset(dx, h * 0.79f))
                            drawCircle(Color(0xFFFFF3B0), radius = 5f, center = Offset(dx, h * 0.79f))
                        }
                    }

                    else -> {}
                }
            }
        }

        // Player Explorer Avatar overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val px = size.width * uiState.avatarX
            val py = size.height * 0.80f
            drawOval(Color.Black.copy(alpha = 0.45f), topLeft = Offset(px - 26f, py + 26f), size = Size(52f, 14f))
            val packX = if (uiState.avatarFacingRight) -18f else 6f
            drawRoundRect(RailSaffron, topLeft = Offset(px + packX, py - 24f), size = Size(14f, 34f), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(RailCyanDark, topLeft = Offset(px - 12f, py - 28f), size = Size(24f, 40f), cornerRadius = CornerRadius(8f, 8f))
            drawCircle(Color(0xFFE0B088), radius = 12f, center = Offset(px, py - 42f))
            drawArc(RailAmber, 180f, 180f, true, Offset(px - 13f, py - 55f), Size(26f, 20f))
            drawLine(RailNavyDeep, Offset(px - 6f, py + 12f), Offset(px - 8f, py + 31f), strokeWidth = 6f)
            drawLine(RailNavyDeep, Offset(px + 6f, py + 12f), Offset(px + 8f, py + 31f), strokeWidth = 6f)
        }

        // HUD Overlay
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                GlassTopHudBar(
                    title = uiState.activeDestinationName,
                    subtitle = envSubtitle,
                    needs = uiState.needs,
                    onBack = onBack,
                    onAudioToggle = onToggleAudio,
                    audioEnabled = uiState.masterAudioEnabled
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(RailNavy.copy(alpha = 0.9f))
                            .border(1.dp, RailAmber.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text("${uiState.photos.size} Photos", style = MaterialTheme.typography.labelSmall, color = RailAmber, fontWeight = FontWeight.Bold)
                    }
                }

                // Switch between all 5 tourist destination environments
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(
                        Triple(DestinationEnvironment.CITY_BENGALURU, "Bengaluru", "Bengaluru Heritage District"),
                        Triple(DestinationEnvironment.BEACH, "Gokarna Beach", "Gokarna Om Beach"),
                        Triple(DestinationEnvironment.WATERFALL, "Waterfall", "Jog Falls Viewpoint"),
                        Triple(DestinationEnvironment.MOUNTAIN, "Hills", "Munnar Tea Peaks"),
                        Triple(DestinationEnvironment.PILGRIMAGE, "Temple", "Puri Jagannath Courtyard")
                    )
                    options.forEach { (e, shortLabel, fullName) ->
                        val active = env == e
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) RailSaffron else RailNavyDeep.copy(alpha = 0.80f))
                                .border(1.dp, if (active) RailSaffron else RailBorder, RoundedCornerShape(10.dp))
                                .clickable { onSelectEnvironment(e, fullName) }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(shortLabel, style = MaterialTheme.typography.labelSmall, color = if (active) Color(0xFF1A0E00) else RailCream, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Bottom Joystick + Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, RailNavyDeep.copy(alpha = 0.88f))))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnalogWalkJoystick(onMoveX = onMoveAvatar)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HudActionChip("Filter Coffee ₹25", Icons.Default.Coffee, accentColor = RailAmber) {
                        onOrderSnack("Filter Coffee", 25, 0.08f, 0.25f)
                    }
                    HudActionChip("Wallet", Icons.Default.AccountBalanceWallet, accentColor = RailEmerald) {
                        onOpenWallet()
                    }
                    HudActionChip(
                        "Take Photo (+5 Coins)",
                        Icons.Default.CameraAlt,
                        highlighted = true,
                        accentColor = RailSaffron,
                        testTag = "dest_photo_btn"
                    ) {
                        onCapturePhoto(uiState.activeDestinationName, envSubtitle, env)
                    }
                }
            }
        }
    }
}
