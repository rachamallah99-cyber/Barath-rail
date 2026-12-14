package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerNeeds
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.hypot

@Composable
fun GlassTopHudBar(
    title: String,
    subtitle: String? = null,
    needs: PlayerNeeds,
    onBack: (() -> Unit)? = null,
    onAudioToggle: (() -> Unit)? = null,
    audioEnabled: Boolean = true,
    trailingContent: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(RailNavyDeep.copy(alpha = 0.90f), RailNavyDeep.copy(alpha = 0.55f))
                )
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(RailSlateSurface.copy(alpha = 0.85f))
                        .border(1.dp, RailBorder, CircleShape)
                        .testTag("hud_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = RailCream,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = RailCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = RailAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Needs Pill Cluster (compact landscape style)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniNeedMeter(Icons.Default.Bolt, needs.energy, RailAmber)
            MiniNeedMeter(Icons.Default.Restaurant, needs.hunger, RailEmerald)
            MiniNeedMeter(Icons.Default.WaterDrop, needs.thirst, RailCyan)
            MiniNeedMeter(Icons.Default.Bedtime, needs.sleep, RailGoldSoft)

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RailEmeraldDark.copy(alpha = 0.9f))
                    .border(1.dp, RailEmerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "₹${needs.budgetRupees}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RailCream,
                    fontWeight = FontWeight.Bold
                )
            }

            trailingContent()

            if (onAudioToggle != null) {
                IconButton(
                    onClick = onAudioToggle,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(RailSlateSurface.copy(alpha = 0.85f))
                        .border(1.dp, RailBorder, CircleShape)
                        .testTag("hud_audio_toggle")
                ) {
                    Icon(
                        imageVector = if (audioEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = "Toggle audio",
                        tint = if (audioEnabled) RailAmber else RailMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniNeedMeter(icon: ImageVector, value: Float, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(RailSlateSurface.copy(alpha = 0.78f))
            .border(1.dp, RailBorder.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .width(26.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(RailNavyDeep)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(value.coerceIn(0.05f, 1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun AnalogWalkJoystick(
    onMoveX: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadius = 46f

    LaunchedEffect(knobOffset) {
        while (kotlin.math.abs(knobOffset.x) > 4f) {
            val normalized = (knobOffset.x / maxRadius).coerceIn(-1f, 1f)
            onMoveX(normalized * 0.011f)
            delay(16L)
        }
    }

    Box(
        modifier = modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(RailNavyDeep.copy(alpha = 0.55f))
            .border(1.5.dp, RailCream.copy(alpha = 0.35f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { knobOffset = Offset.Zero },
                    onDragCancel = { knobOffset = Offset.Zero }
                ) { change, dragAmount ->
                    change.consume()
                    val candidate = knobOffset + dragAmount
                    val dist = hypot(candidate.x, candidate.y)
                    knobOffset = if (dist > maxRadius) {
                        Offset(candidate.x / dist * maxRadius, candidate.y / dist * maxRadius)
                    } else {
                        candidate
                    }
                }
            }
            .testTag("virtual_joystick"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = RailSaffron.copy(alpha = 0.85f),
                radius = 18.dp.toPx(),
                center = center + knobOffset
            )
            drawCircle(
                color = RailCream.copy(alpha = 0.9f),
                radius = 18.dp.toPx(),
                center = center + knobOffset,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
fun GameToastBanner(message: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(RailNavy.copy(alpha = 0.95f))
                    .border(1.dp, RailAmber.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = RailAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium,
                    color = RailCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LedStationBoard(
    text: String,
    accent: Color = RailAmber,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0A0F14))
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun HudActionChip(
    label: String,
    icon: ImageVector,
    highlighted: Boolean = false,
    accentColor: Color = RailSaffron,
    testTag: String = "",
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (highlighted) accentColor else RailSlateSurface.copy(alpha = 0.88f)
            )
            .border(
                1.dp,
                if (highlighted) accentColor else RailBorder,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlighted) Color(0xFF1A0E00) else accentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (highlighted) Color(0xFF1A0E00) else RailCream,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
