package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.db.entities.Seat
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.DarkNavyCard
import com.example.ui.theme.PrimaryBlue

@Composable
fun SeatMapScreen(
    seats: List<Seat>,
    onSeatClick: (Seat) -> Unit
) {
    var statusFilter by remember { mutableStateOf("All") }
    var shiftFilter by remember { mutableStateOf("All") }

    val filteredSeats = seats.filter { seat ->
        val matchesStatus = when (statusFilter) {
            "Available" -> seat.status == "Available"
            "Occupied" -> seat.status == "Occupied"
            "Reserved" -> seat.status == "Reserved"
            else -> true
        }
        val matchesShift = when (shiftFilter) {
            "Morning" -> seat.shift == "Morning"
            "Evening" -> seat.shift == "Evening"
            "Full Day" -> seat.shift == "Full Day"
            else -> true
        }
        matchesStatus && matchesShift
    }

    val openCount = seats.count { it.status == "Available" }
    val occupiedCount = seats.count { it.status == "Occupied" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Text(
            text = "🪑 Library Seat Mapping",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Interactive layout map for seat allocation & shift management",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Legend & Summary Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendIndicator("Open (${openCount})", AccentGreen)
                LegendIndicator("Occupied (${occupiedCount})", PrimaryBlue)
                LegendIndicator("Reserved", AccentOrange)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filters Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val statusFilters = listOf("All", "Available", "Occupied", "Reserved")
            items(statusFilters) { filter ->
                FilterChip(
                    selected = statusFilter == filter,
                    onClick = { statusFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val shiftFilters = listOf("All", "Full Day", "Morning", "Evening")
            items(shiftFilters) { shift ->
                FilterChip(
                    selected = shiftFilter == shift,
                    onClick = { shiftFilter = shift },
                    label = { Text("Shift: $shift") }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Showing ${filteredSeats.size} seats",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        // SEAT MATRIX GRID (4 Columns)
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredSeats) { seat ->
                val seatColor = when (seat.status) {
                    "Available" -> AccentGreen
                    "Occupied" -> PrimaryBlue
                    else -> AccentOrange
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkNavyCard),
                    modifier = Modifier
                        .border(
                            width = 1.5.dp,
                            color = seatColor,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSeatClick(seat) }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(seatColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chair,
                                contentDescription = null,
                                tint = seatColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Seat ${seat.seatNumber}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Text(
                            text = if (seat.status == "Occupied") seat.occupantName?.take(8) ?: "Occupied" else "Open",
                            fontSize = 10.sp,
                            maxLines = 1,
                            color = if (seat.status == "Available") AccentGreen else AccentCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LegendIndicator(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SeatDetailsDialog(
    seat: Seat,
    onDismiss: () -> Unit,
    onAssignClick: () -> Unit,
    onUnseatClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🪑 Seat #${seat.seatNumber} Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (seat.status == "Available") AccentGreen else PrimaryBlue)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(seat.status, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Category: ${seat.category}", style = MaterialTheme.typography.bodyMedium)
                Text("Shift Plan: ${seat.shift}", style = MaterialTheme.typography.bodyMedium)
                Text("Monthly Tariff: ₹${seat.priceMonthly.toInt()}", style = MaterialTheme.typography.bodyMedium)

                if (seat.status == "Occupied") {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Current Occupant: ${seat.occupantName ?: "Student"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Close")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (seat.status == "Occupied" && seat.occupantStudentId != null) {
                        OutlinedButton(
                            onClick = onUnseatClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Unseat")
                        }
                    } else {
                        Button(
                            onClick = onAssignClick,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Assign Student")
                        }
                    }
                }
            }
        }
    }
}
