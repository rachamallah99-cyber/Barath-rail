package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.state.GameUiState
import com.example.ui.components.AnalogWalkJoystick
import com.example.ui.components.GlassTopHudBar
import com.example.ui.components.HudActionChip
import com.example.ui.components.LedStationBoard
import com.example.ui.theme.*
import kotlin.math.abs

@Composable
fun StationScreen(
    uiState: GameUiState,
    onMoveAvatar: (Float) -> Unit,
    onWalkTo: (Float) -> Unit,
    onBoardTrain: () -> Unit,
    onOrderChai: () -> Unit,
    onOpenBooking: () -> Unit,
    onOpenWallet: () -> Unit,
    onHorn: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "station_anim")
    val steamOffset by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "steam"
    )
    val lampGlow by inf.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lamp"
    )

    // Interactive station hotspots along horizontal platform
    val ax = uiState.avatarX
    val nearHint = when {
        abs(ax - 0.18f) < 0.12f -> "Digital Departure Board • 16516 HAS→SBC • PF 1 • 08:15 On Time"
        abs(ax - 0.44f) < 0.12f -> "Platform Chai Stall • Hot Masala Chai (₹15 Cash) & Samosa (₹20 Cash)"
        abs(ax - 0.65f) < 0.10f -> "Waiting Bench & Foot Overbridge • Rest or inspect tickets"
        ax >= 0.75f -> "Coach S4 Boarding Door • 16516 Karwar – Yesvantpur Express"
        else -> "Walk right with joystick to explore Platform 1 and board Coach S4"
    }

    Box(modifier = Modifier.fillMaxSize().background(RailNavyDeep)) {
        // Generated golden-hour Hassan Junction platform scene
        Image(
            painter = painterResource(id = R.drawable.img_hassan_station_1797264519146),
            contentDescription = "Hassan Junction Platform 1",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric overlays: glowing platform lamps, chai steam, and movable player avatar
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft golden lamp bloom along canopy
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(RailAmber.copy(alpha = 0.22f * lampGlow), Color.Transparent),
                    center = Offset(w * 0.47f, h * 0.24f),
                    radius = w * 0.10f
                ),
                radius = w * 0.10f,
                center = Offset(w * 0.47f, h * 0.24f)
            )
            // Drifting steam puffs above chai stall
            for (i in 0..3) {
                val p = (steamOffset + i * 0.25f) % 1f
                drawCircle(
                    color = Color.White.copy(alpha = (1f - p) * 0.28f),
                    radius = 10f + p * 26f,
                    center = Offset(w * 0.44f + p * 18f, h * (0.56f - p * 0.14f))
                )
            }

            // Ground shadow & stylized player avatar silhouette walking along platform
            val px = w * uiState.avatarX
            val py = h * 0.79f
            drawOval(
                color = Color.Black.copy(alpha = 0.42f),
                topLeft = Offset(px - 26f, py + 26f),
                size = androidx.compose.ui.geometry.Size(52f, 14f)
            )
            // Backpack
            val packOffsetX = if (uiState.avatarFacingRight) -18f else 6f
            drawRoundRect(
                color = RailSaffron,
                topLeft = Offset(px + packOffsetX, py - 24f),
                size = androidx.compose.ui.geometry.Size(14f, 34f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
            )
            // Jacket / torso
            drawRoundRect(
                color = RailCyanDark,
                topLeft = Offset(px - 12f, py - 28f),
                size = androidx.compose.ui.geometry.Size(24f, 40f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
            )
            // Head
            drawCircle(
                color = Color(0xFFE0B088),
                radius = 12f,
                center = Offset(px, py - 42f)
            )
            // Traveller cap
            drawArc(
                color = RailAmber,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(px - 13f, py - 55f),
                size = androidx.compose.ui.geometry.Size(26f, 20f)
            )
            // Legs
            drawLine(RailNavyDeep, Offset(px - 6f, py + 12f), Offset(px - 8f, py + 31f), strokeWidth = 6f)
            drawLine(RailNavyDeep, Offset(px + 6f, py + 12f), Offset(px + 8f, py + 31f), strokeWidth = 6f)
        }

        // Top gradient scrim & HUD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                GlassTopHudBar(
                    title = "Hassan Junction (HAS)",
                    subtitle = "Platform 1 • Karnataka • ${uiState.bharatCoins} Coins",
                    needs = uiState.needs,
                    onBack = onBack,
                    onAudioToggle = onToggleAudio,
                    audioEnabled = uiState.masterAudioEnabled
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LedStationBoard("16516 KARWAR–YPR EXP  •  PF 1  •  DEP 08:15  •  ON TIME", RailAmber)
                    HudActionChip("Horn", Icons.Default.Campaign, accentColor = RailAmber, testTag = "station_horn_btn") { onHorn() }
                }
            }

            // Interactive hotspot pins directly above the platform
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                StationPin("Board", 0.18f, "Departure", Icons.Default.DepartureBoard, Modifier.align(Alignment.CenterStart).padding(start = 48.dp)) {
                    onWalkTo(0.18f)
                }
                StationPin("Chai", 0.44f, "₹15 Chai", Icons.Default.LocalCafe, Modifier.align(Alignment.Center).offset(x = (-32).dp)) {
                    onWalkTo(0.44f)
                    onOrderChai()
                }
                StationPin("Coach S4", 0.85f, "BOARD TRAIN", Icons.Default.Train, Modifier.align(Alignment.CenterEnd).padding(end = 36.dp), highlighted = true) {
                    onWalkTo(0.84f)
                    onBoardTrain()
                }
            }

            // Bottom gaming control bar: Joystick left, context hint + actions right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, RailNavyDeep.copy(alpha = 0.88f)))
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnalogWalkJoystick(onMoveX = onMoveAvatar)

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 16.dp)
                ) {
                    Text(
                        text = nearHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = RailGoldSoft,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(RailNavyDeep.copy(alpha = 0.82f))
                            .border(1.dp, RailBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HudActionChip("Masala Chai (₹15)", Icons.Default.LocalCafe, accentColor = RailAmber, testTag = "station_chai_btn") { onOrderChai() }
                        HudActionChip("Tickets", Icons.Default.ConfirmationNumber, accentColor = RailCyan, testTag = "station_tickets_btn") { onOpenBooking() }
                        HudActionChip("Wallet", Icons.Default.AccountBalanceWallet, accentColor = RailEmerald, testTag = "station_wallet_btn") { onOpenWallet() }
                        HudActionChip("BOARD COACH S4", Icons.Default.DirectionsTransit, highlighted = true, accentColor = RailSaffron, testTag = "station_board_btn") { onBoardTrain() }
                    }
                }
            }
        }
    }
}

@Composable
private fun StationPin(
    label: String,
    targetX: Float,
    actionLabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlighted) RailSaffron else RailNavyDeep.copy(alpha = 0.78f))
            .border(1.dp, if (highlighted) RailCream else RailAmber.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (highlighted) Color(0xFF1A0E00) else RailAmber, modifier = Modifier.size(16.dp))
        Text(actionLabel, style = MaterialTheme.typography.labelSmall, color = if (highlighted) Color(0xFF1A0E00) else RailCream, fontWeight = FontWeight.Bold)
    }
}
