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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.state.GameUiState
import com.example.ui.components.GlassTopHudBar
import com.example.ui.theme.*

@Composable
fun BookingScreen(
    uiState: GameUiState,
    onBookTicket: (String, String, TrainService, CoachClass, BerthPreference, Int, String, Boolean) -> TicketBooking?,
    onCancelBooking: (String) -> Unit,
    onBoardBooking: (TicketBooking) -> Unit,
    onOpenWallet: () -> Unit,
    onBack: () -> Unit,
    onToggleAudio: () -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Book, 1 = History
    var selectedTrain by remember { mutableStateOf(IndiaRailRepository.trains.first()) }
    var selectedCoach by remember { mutableStateOf(CoachClass.SLEEPER) }
    var selectedBerth by remember { mutableStateOf(BerthPreference.SIDE_LOWER) }
    var passengers by remember { mutableIntStateOf(1) }
    var isTatkal by remember { mutableStateOf(false) }
    var travelDate by remember { mutableStateOf("14 Dec 2026") }

    val dates = listOf("14 Dec 2026", "15 Dec 2026", "18 Dec 2026", "22 Dec 2026")
    val farePerPax = EconomyRepository.gameCoachBasePrice(selectedCoach) + if (isTatkal) 75 else 0
    val totalFare = farePerPax * passengers
    val remainingBalance = uiState.bharatCash - totalFare

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RailNavyDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        GlassTopHudBar(
            title = "Simulated Railway Ticket Desk",
            subtitle = "In-Game Booking Only • Not Real IRCTC • Paid with Virtual Bharat Cash",
            needs = uiState.needs,
            onBack = onBack,
            onAudioToggle = onToggleAudio,
            audioEnabled = uiState.masterAudioEnabled
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookingTabChip("Book Ticket", activeTab == 0, Icons.Default.ConfirmationNumber) { activeTab = 0 }
            BookingTabChip("My Bookings (${uiState.bookings.size})", activeTab == 1, Icons.Default.History) { activeTab = 1 }
            Spacer(modifier = Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RailSlateSurface)
                    .border(1.dp, RailAmber.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenWallet)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = RailAmber, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("${uiState.bharatCoins} Coins • Convert to Cash", style = MaterialTheme.typography.labelSmall, color = RailGoldSoft)
            }
        }

        if (activeTab == 0) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left: Trains list
                LazyColumn(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(RailSlateSurface)
                        .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text("SELECT TRAIN SERVICE", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                    }
                    items(IndiaRailRepository.trains) { train ->
                        val isSel = train.number == selectedTrain.number
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSel) RailNavy else RailNavyDeep.copy(alpha = 0.55f))
                                .border(1.dp, if (isSel) RailSaffron else RailBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedTrain = train
                                    if (selectedCoach !in train.supportedClasses) {
                                        selectedCoach = train.supportedClasses.first()
                                    }
                                }
                                .padding(10.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(if (train.isVerticalSlice) RailSaffron else RailCyanDark)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            train.number,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (train.isVerticalSlice) Color(0xFF1A0E00) else RailCream,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(train.name, style = MaterialTheme.typography.titleMedium, color = RailCream)
                                }
                                Text("PF ${train.platform}", style = MaterialTheme.typography.labelSmall, color = RailEmerald)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${train.originCode} ${train.departureTime} → ${train.destCode} ${train.arrivalTime}", style = MaterialTheme.typography.labelMedium, color = RailAmber)
                                Text("${train.durationLabel} • ${train.distanceKm} km", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(train.routeNote, style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                        }
                    }
                }

                // Right: Class, Berth, Passengers & Bharat Cash Checkout
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(RailSlateSurface)
                        .border(1.dp, RailBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("COACH CLASS (GAME ECONOMY FARES)", style = MaterialTheme.typography.labelSmall, color = RailAmber)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectedTrain.supportedClasses.forEach { cls ->
                                val active = selectedCoach == cls
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) RailSaffron else RailNavyDeep)
                                        .border(1.dp, if (active) RailSaffron else RailBorder, RoundedCornerShape(10.dp))
                                        .clickable { selectedCoach = cls }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(cls.code, style = MaterialTheme.typography.labelLarge, color = if (active) Color(0xFF1A0E00) else RailCream, fontWeight = FontWeight.Bold)
                                    Text("₹${EconomyRepository.gameCoachBasePrice(cls)}", style = MaterialTheme.typography.labelSmall, color = if (active) Color(0xFF2E1900) else RailAmber)
                                }
                            }
                        }

                        Text("BERTH / SEAT PREFERENCE", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BerthPreference.entries.forEach { berth ->
                                val active = selectedBerth == berth
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) RailCyanDark else RailNavyDeep)
                                        .border(1.dp, if (active) RailCyan else RailBorder, RoundedCornerShape(8.dp))
                                        .clickable { selectedBerth = berth }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text(berth.code, style = MaterialTheme.typography.labelMedium, color = if (active) RailCream else RailMuted)
                                }
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Pax:", style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                                OutlinedButton(
                                    onClick = { if (passengers > 1) passengers-- },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(30.dp)
                                ) { Text("-", color = RailCream) }
                                Text("$passengers", style = MaterialTheme.typography.titleMedium, color = RailCream)
                                OutlinedButton(
                                    onClick = { if (passengers < 4) passengers++ },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(30.dp)
                                ) { Text("+", color = RailCream) }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isTatkal) RailCrimsonDark else RailNavyDeep)
                                    .border(1.dp, if (isTatkal) RailCrimson else RailBorder, RoundedCornerShape(8.dp))
                                    .clickable { isTatkal = !isTatkal }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(if (isTatkal) "Tatkal ON (+₹75)" else "Normal Quota", style = MaterialTheme.typography.labelSmall, color = RailCream)
                            }
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            dates.forEach { d ->
                                val active = travelDate == d
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (active) RailEmeraldDark else RailNavyDeep)
                                        .border(1.dp, if (active) RailEmerald else RailBorder, RoundedCornerShape(7.dp))
                                        .clickable { travelDate = d }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(d, style = MaterialTheme.typography.labelSmall, color = RailCream)
                                }
                            }
                        }
                    }

                    // Fare Summary & Purchase
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RailNavy)
                            .border(1.dp, RailBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Ticket Price ($passengers × ₹$farePerPax)", style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                            Text("₹$totalFare Cash", style = MaterialTheme.typography.titleMedium, color = RailAmber)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bharat Cash Balance", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                            Text("₹${uiState.bharatCash} → ₹${remainingBalance.coerceAtLeast(0)}", style = MaterialTheme.typography.labelMedium, color = if (remainingBalance >= 0) RailEmerald else RailCrimson)
                        }

                        if (remainingBalance >= 0) {
                            Button(
                                onClick = {
                                    val booked = onBookTicket(
                                        selectedTrain.originCode,
                                        selectedTrain.destCode,
                                        selectedTrain,
                                        selectedCoach,
                                        selectedBerth,
                                        passengers,
                                        travelDate,
                                        isTatkal
                                    )
                                    if (booked != null) activeTab = 1
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RailSaffron, contentColor = Color(0xFF1A0E00)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("confirm_booking_btn")
                            ) {
                                Text("CONFIRM SIMULATED TICKET (₹$totalFare)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = onOpenWallet,
                                colors = ButtonDefaults.buttonColors(containerColor = RailCyanDark, contentColor = RailCream),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("EARN / CONVERT COINS IN WALLET", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.bookings) { booking ->
                    val statusColor = when (booking.status) {
                        TicketStatus.CONFIRMED -> RailEmerald
                        TicketStatus.RAC -> RailAmber
                        TicketStatus.WAITLIST -> RailSaffron
                        TicketStatus.CANCELLED -> RailCrimson
                    }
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("PNR ${booking.pnr}", style = MaterialTheme.typography.labelMedium, color = RailAmber, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(statusColor.copy(alpha = 0.2f))
                                        .border(1.dp, statusColor, RoundedCornerShape(5.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(booking.status.label, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold)
                                }
                                Text("SIMULATED TICKET", style = MaterialTheme.typography.labelSmall, color = RailMuted)
                            }
                            Text("${booking.trainNumber} ${booking.trainName}", style = MaterialTheme.typography.titleMedium, color = RailCream)
                            Text("${booking.originName} (${booking.originCode}) → ${booking.destName} (${booking.destCode}) • ${booking.travelDate}", style = MaterialTheme.typography.bodyMedium, color = RailMuted)
                            Text("Coach ${booking.coachNumber} (${booking.coachClass.code}) • Seat ${booking.seatNumbers} • PF ${booking.platform} • Paid ₹${booking.farePaid} Cash", style = MaterialTheme.typography.labelSmall, color = RailCyan)
                        }

                        if (booking.status != TicketStatus.CANCELLED) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onCancelBooking(booking.pnr) },
                                    border = androidx.compose.foundation.BorderStroke(1.dp, RailCrimson.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Cancel", color = RailCrimson, style = MaterialTheme.typography.labelLarge)
                                }
                                Button(
                                    onClick = { onBoardBooking(booking) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RailSaffron, contentColor = Color(0xFF1A0E00)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("board_ticket_btn")
                                ) {
                                    Text("Board Train", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingTabChip(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) RailSaffron else RailSlateSurface)
            .border(1.dp, if (active) RailSaffron else RailBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (active) Color(0xFF1A0E00) else RailAmber, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) Color(0xFF1A0E00) else RailCream, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
    }
}
