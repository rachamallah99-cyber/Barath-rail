package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameScreen
import com.example.state.GameUiState
import com.example.ui.theme.*

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    onStartVerticalSlice: () -> Unit,
    onContinueJourney: () -> Unit,
    onNavigate: (GameScreen) -> Unit,
    onToggleAudio: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "menu_shimmer")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Sweeping generated Indian Express key art
        Image(
            painter = painterResource(id = R.drawable.img_hero_menu_1797264518239),
            contentDescription = "Bharat Rail Odyssey Key Art",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic directional scrim for crisp landscape readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to RailNavyDeep.copy(alpha = 0.92f),
                        0.50f to RailNavyDeep.copy(alpha = 0.62f),
                        1.0f to RailNavyDeep.copy(alpha = 0.25f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to RailNavyDeep.copy(alpha = 0.45f),
                        0.55f to Color.Transparent,
                        1.0f to RailNavyDeep.copy(alpha = 0.92f)
                    )
                )
        )

        // Soft animated golden horizon glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(RailAmber.copy(alpha = glowAlpha * 0.22f), Color.Transparent),
                        radius = 900f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: player pill + budget + settings/audio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(RailNavy.copy(alpha = 0.78f))
                        .border(1.dp, RailBorder, RoundedCornerShape(14.dp))
                        .clickable { onNavigate(GameScreen.PROFILE_ACHIEVEMENTS) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("menu_profile_pill")
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(RailSaffron),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color(0xFF1A0E00), modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(uiState.playerName, style = MaterialTheme.typography.titleMedium, color = RailCream)
                        Text(
                            "${uiState.journeysCompleted} Trips • ${uiState.totalKmTravelled} km",
                            style = MaterialTheme.typography.labelSmall,
                            color = RailMuted
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(RailNavy.copy(alpha = 0.85f))
                            .border(1.dp, RailAmber.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .clickable { onNavigate(GameScreen.REWARDS_WALLET) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("menu_wallet_pill")
                    ) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = "Coins", tint = RailAmber, modifier = Modifier.size(15.dp))
                        Text("${uiState.bharatCoins}", style = MaterialTheme.typography.labelMedium, color = RailAmber, fontWeight = FontWeight.Bold)
                        Text("|", color = RailBorder)
                        Text("₹${uiState.bharatCash}", style = MaterialTheme.typography.labelMedium, color = RailEmerald, fontWeight = FontWeight.Bold)
                        if (uiState.claimableMissionsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(RailSaffron)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(RailNavy.copy(alpha = 0.78f))
                            .border(1.dp, RailBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text("LVL ${uiState.playerLevel} • ${uiState.levelTitle}", style = MaterialTheme.typography.labelSmall, color = RailCyan)
                    }

                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(RailNavy.copy(alpha = 0.8f))
                            .border(1.dp, RailBorder, CircleShape)
                    ) {
                        Icon(
                            if (uiState.masterAudioEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Audio",
                            tint = if (uiState.masterAudioEnabled) RailAmber else RailMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { onNavigate(GameScreen.SETTINGS) },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(RailNavy.copy(alpha = 0.8f))
                            .border(1.dp, RailBorder, CircleShape)
                            .testTag("menu_settings_btn")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = RailCream, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Center hero title & CTAs
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1.35f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(RailSaffron)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "PLAYABLE VERTICAL SLICE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1A0E00),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "HAS → SBC • 181 KM",
                            style = MaterialTheme.typography.labelSmall,
                            color = RailGoldSoft
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "BHARAT RAIL\nODYSSEY",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp, lineHeight = 38.sp),
                        color = RailCream
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "One Train. One India. Endless Journeys.",
                        style = MaterialTheme.typography.titleMedium,
                        color = RailAmber
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onStartVerticalSlice,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RailSaffron,
                                contentColor = Color(0xFF1A0E00)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("start_vertical_slice_btn")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("NEW JOURNEY", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                        }

                        OutlinedButton(
                            onClick = onContinueJourney,
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, RailGoldSoft.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = RailNavy.copy(alpha = 0.65f),
                                contentColor = RailCream
                            ),
                            modifier = Modifier.testTag("continue_journey_btn")
                        ) {
                            Icon(Icons.Default.Train, contentDescription = null, modifier = Modifier.size(18.dp), tint = RailAmber)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (uiState.hasActiveJourney) "CONTINUE" else "ENTER COACH",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Right floating quick info card for vertical slice
                Column(
                    modifier = Modifier
                        .width(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(RailNavy.copy(alpha = 0.80f))
                        .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("FEATURED ROUTE", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                    Text("16516 Karwar – Yesvantpur Express", style = MaterialTheme.typography.titleMedium, color = RailCream, maxLines = 2)
                    HorizontalDivider(color = RailBorder.copy(alpha = 0.6f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("ORIGIN", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                            Text("Hassan (HAS)", style = MaterialTheme.typography.labelLarge, color = RailCream)
                        }
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = RailAmber, modifier = Modifier.size(16.dp).align(Alignment.CenterVertically))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("DEST", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                            Text("Bengaluru (SBC)", style = MaterialTheme.typography.labelLarge, color = RailCream)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PF 1 • 08:15", style = MaterialTheme.typography.labelSmall, color = RailEmerald)
                        Text("Coach S4 (SL)", style = MaterialTheme.typography.labelSmall, color = RailCyan)
                    }
                }
            }

            // Bottom landscape dock rail
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuDockTile("Ticket Desk", "Simulated PNR", Icons.Default.ConfirmationNumber, RailSaffron, Modifier.weight(1f), "dock_booking") {
                    onNavigate(GameScreen.BOOKING)
                }
                MenuDockTile("India Map", "All 28+8 Regions", Icons.Default.Map, RailCyan, Modifier.weight(1f), "dock_map") {
                    onNavigate(GameScreen.INDIA_MAP)
                }
                MenuDockTile("Mysuru City", "Connected Walk", Icons.Default.LocationCity, RailEmerald, Modifier.weight(1f), "dock_mysuru") {
                    onNavigate(GameScreen.CITY_EXPLORER)
                }
                MenuDockTile("Tourism", "36 States/UTs", Icons.Default.Landscape, RailGoldSoft, Modifier.weight(1f), "dock_tourism") {
                    onNavigate(GameScreen.TOURISM_GUIDE)
                }
                MenuDockTile("Offline Packs", "Region Cache", Icons.Default.CloudDownload, RailAmber, Modifier.weight(1f), "dock_downloads") {
                    onNavigate(GameScreen.OFFLINE_MAPS)
                }
                MenuDockTile("Achievements", "${uiState.achievements.count { it.isUnlocked }}/${uiState.achievements.size} Done", Icons.Default.EmojiEvents, RailGoldSoft, Modifier.weight(1f), "dock_achievements") {
                    onNavigate(GameScreen.PROFILE_ACHIEVEMENTS)
                }
            }
        }
    }
}

@Composable
private fun MenuDockTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(RailNavy.copy(alpha = 0.84f))
            .border(1.dp, RailBorder.copy(alpha = 0.9f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = RailCream, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = RailMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
