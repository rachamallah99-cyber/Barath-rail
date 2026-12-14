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
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.state.GameUiState
import com.example.ui.components.GlassTopHudBar
import com.example.ui.theme.*

@Composable
fun RewardsWalletScreen(
    uiState: GameUiState,
    onConvertCoins: (Int) -> Unit,
    onClaimMission: (String) -> Unit,
    onOpenBooking: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf("Wallet & Convert", "Missions", "Events", "Levels & XP", "Store", "History")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        GlassTopHudBar(
            title = "Rewards & Bharat Cash Wallet",
            subtitle = "100 Bharat Coins = ₹100 Bharat Cash • Virtual In-Game Currency Only (Non-Withdrawable)",
            needs = uiState.needs,
            onBack = onBack,
            onAudioToggle = onToggleAudio,
            audioEnabled = uiState.masterAudioEnabled
        )

        // Horizontal Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = activeTab == idx
                val badge = if (idx == 1 && uiState.claimableMissionsCount > 0) " (${uiState.claimableMissionsCount})" else ""
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) RailSaffron else RailSlateSurface)
                        .border(1.dp, if (active) RailSaffron else RailBorder, RoundedCornerShape(10.dp))
                        .clickable { activeTab = idx }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("wallet_tab_$idx")
                ) {
                    Text(
                        "$label$badge",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) Color(0xFF1A0E00) else RailCream,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            when (activeTab) {
                0 -> WalletOverviewTab(uiState, onConvertCoins, onOpenBooking)
                1 -> MissionsTab(uiState, onClaimMission)
                2 -> SeasonalEventsTab()
                3 -> LevelsAndXpTab(uiState)
                4 -> BillingStorePreviewTab()
                5 -> TransactionHistoryTab(uiState)
            }
        }
    }
}

@Composable
private fun WalletOverviewTab(
    uiState: GameUiState,
    onConvertCoins: (Int) -> Unit,
    onOpenBooking: () -> Unit
) {
    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // Left: Currency Cards
        Column(modifier = Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF4A2B00), RailSlateSurface)))
                        .border(1.dp, RailAmber.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = RailAmber, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("BHARAT COINS", style = MaterialTheme.typography.labelSmall, color = RailGoldSoft)
                    Text("${uiState.bharatCoins}", style = MaterialTheme.typography.displayMedium, color = RailAmber)
                    Text("Earned: ${uiState.totalCoinsEarned} • Converted: ${uiState.totalCoinsConverted}", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(RailEmeraldDark, RailSlateSurface)))
                        .border(1.dp, RailEmerald.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = RailEmerald, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("BHARAT CASH (VIRTUAL)", style = MaterialTheme.typography.labelSmall, color = RailCream)
                    Text("₹${uiState.bharatCash}", style = MaterialTheme.typography.displayMedium, color = RailEmerald)
                    Text("For in-game tickets & services", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                }
            }

            // Virtual Currency Rule Notice
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RailNavy)
                    .border(1.dp, RailBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = RailCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Conversion Rate: 100 Bharat Coins = ₹100 Bharat Cash (1:1). Bharat Cash is virtual in-game currency only and cannot be withdrawn as real money. Anti-cheat: unique journey IDs prevent duplicate rewards.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RailMuted
                )
            }
        }

        // Right: Instant Converter
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(RailSlateSurface)
                .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CONVERT COINS → BHARAT CASH", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                Text("Turn your travel earnings into virtual cash for train tickets, Vande Bharat seats & pantry chai.", style = MaterialTheme.typography.bodyMedium, color = RailCream)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(25, 50, 100, 250).forEach { amt ->
                        val enabled = uiState.bharatCoins >= amt
                        Button(
                            onClick = { onConvertCoins(amt) },
                            enabled = enabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RailSaffron,
                                contentColor = Color(0xFF1A0E00),
                                disabledContainerColor = RailNavy
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).testTag("convert_$amt")
                        ) {
                            Text("$amt\n→₹$amt", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Button(
                onClick = onOpenBooking,
                colors = ButtonDefaults.buttonColors(containerColor = RailCyanDark, contentColor = RailCream),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp), tint = RailCyan)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Spend Bharat Cash on Tickets", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun MissionsTab(uiState: GameUiState, onClaimMission: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        items(uiState.missions) { m ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RailSlateSurface)
                    .border(1.dp, if (m.isComplete && !m.isClaimed) RailAmber else RailBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (m.isWeekly) RailCyanDark else RailEmeraldDark)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(if (m.isWeekly) "WEEKLY" else "DAILY", style = MaterialTheme.typography.labelSmall, color = RailCream)
                        }
                        Text(m.title, style = MaterialTheme.typography.titleMedium, color = RailCream)
                        Text(m.timeRemaining, style = MaterialTheme.typography.labelSmall, color = RailMuted)
                    }
                    Text(m.description, style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                    LinearProgressIndicator(
                        progress = { m.progress },
                        modifier = Modifier.fillMaxWidth(0.75f).height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = if (m.isComplete) RailEmerald else RailSaffron,
                        trackColor = RailNavyDeep
                    )
                    Text("${m.current} / ${m.target} • Reward: +${m.coinReward} Coins & +${m.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                }

                Button(
                    onClick = { onClaimMission(m.id) },
                    enabled = m.isComplete && !m.isClaimed,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RailSaffron,
                        contentColor = Color(0xFF1A0E00),
                        disabledContainerColor = RailNavy
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("claim_${m.id}")
                ) {
                    Text(
                        when {
                            m.isClaimed -> "Claimed"
                            m.isComplete -> "Claim"
                            else -> "${(m.progress * 100).toInt()}%"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SeasonalEventsTab() {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        items(EconomyRepository.seasonalEvents) { ev ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RailSlateSurface)
                    .border(1.dp, RailBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(ev.title, style = MaterialTheme.typography.titleMedium, color = RailCream)
                        Text("• ${ev.regionLabel}", style = MaterialTheme.typography.labelSmall, color = RailCyan)
                    }
                    Text(ev.description, style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                    LinearProgressIndicator(
                        progress = { ev.progress },
                        modifier = Modifier.fillMaxWidth(0.7f).height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = RailAmber,
                        trackColor = RailNavyDeep
                    )
                    Text("Badge: ${ev.badgeName} • Reward: +${ev.bonusCoins} Coins • ${ev.exclusiveReward}", style = MaterialTheme.typography.labelSmall, color = RailGoldSoft)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(RailNavy)
                        .border(1.dp, RailAmber.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(ev.timeRemaining, style = MaterialTheme.typography.labelSmall, color = RailAmber)
                }
            }
        }
    }
}

@Composable
private fun LevelsAndXpTab(uiState: GameUiState) {
    val milestones = listOf(
        1 to "New Traveller",
        5 to "Railway Explorer",
        10 to "City Explorer",
        20 to "Indian Traveller",
        30 to "Adventure Traveller",
        50 to "National Explorer",
        75 to "Railway Master",
        100 to "Bharat Legend"
    )
    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(RailSlateSurface)
                .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("PLAYER LEVEL & XP", style = MaterialTheme.typography.labelSmall, color = RailAmber)
            Text("Level ${uiState.playerLevel}", style = MaterialTheme.typography.displayMedium, color = RailCream)
            Text(uiState.levelTitle, style = MaterialTheme.typography.headlineMedium, color = RailCyan)
            LinearProgressIndicator(
                progress = { uiState.levelProgress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = RailCyan,
                trackColor = RailNavyDeep
            )
            Text("${uiState.xp} Total XP • ${uiState.xpToNextLevel} XP to Level ${uiState.playerLevel + 1}", style = MaterialTheme.typography.labelSmall, color = RailMuted)
            Text("XP raises your Explorer Level independently from Bharat Coins.", style = MaterialTheme.typography.bodyMedium, color = RailMuted)
        }

        LazyColumn(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(RailSlateSurface)
                .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item { Text("100-LEVEL MILESTONES", style = MaterialTheme.typography.labelSmall, color = RailAmber) }
            items(milestones) { (lvl, title) ->
                val unlocked = uiState.playerLevel >= lvl
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (unlocked) RailEmeraldDark.copy(alpha = 0.45f) else RailNavy)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Level $lvl — $title", style = MaterialTheme.typography.titleMedium, color = if (unlocked) RailEmerald else RailCream)
                    Text(if (unlocked) "UNLOCKED" else "Locked", style = MaterialTheme.typography.labelSmall, color = if (unlocked) RailEmerald else RailMuted)
                }
            }
        }
    }
}

@Composable
private fun BillingStorePreviewTab() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(RailCyanDark.copy(alpha = 0.45f))
                .border(1.dp, RailCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = RailCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Planned Google Play Billing Store: Real-money purchases are disabled in this prototype until Play Console product IDs and server-side purchase validation are connected.",
                style = MaterialTheme.typography.bodyMedium,
                color = RailCream
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(EconomyRepository.storePackages) { pkg ->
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
                    Column {
                        Text(pkg.name, style = MaterialTheme.typography.titleMedium, color = RailCream)
                        Text("₹${pkg.bharatCashAmount} Bharat Cash • ${pkg.bonusNote}", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                        Text("Product ID: ${pkg.productId}", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                    }
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("${pkg.priceLabel} • Billing Setup Pending", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionHistoryTab(uiState: GameUiState) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxSize()) {
        items(uiState.transactions) { tx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RailSlateSurface)
                    .border(1.dp, RailBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tx.title, style = MaterialTheme.typography.titleMedium, color = RailCream)
                    Text("${tx.type.label} • ${tx.id} • ${tx.timestampLabel}", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (tx.coinsDelta != 0) {
                        Text(
                            "${if (tx.coinsDelta > 0) "+" else ""}${tx.coinsDelta} Coins",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tx.coinsDelta > 0) RailAmber else RailMuted
                        )
                    }
                    if (tx.cashDelta != 0) {
                        Text(
                            "${if (tx.cashDelta > 0) "+₹" else "-₹"}${kotlin.math.abs(tx.cashDelta)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tx.cashDelta > 0) RailEmerald else RailCrimson
                        )
                    }
                }
            }
        }
    }
}
