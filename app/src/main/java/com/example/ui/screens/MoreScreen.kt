package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.PrimaryBlue

data class MenuGridItem(
    val title: String,
    val icon: ImageVector,
    val iconBg: Color,
    val actionKey: String
)

@Composable
fun MoreScreen(
    onNavigateAction: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        // Profile Header Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "R", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Ravi", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryBlue.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = "Manager", fontSize = 11.sp, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CATEGORY 1: STUDENTS
        CategoryMenuSection(
            title = "STUDENTS",
            items = listOf(
                MenuGridItem("Student List", Icons.Default.Group, Color(0xFF2563EB).copy(alpha = 0.15f), "StudentList"),
                MenuGridItem("Add Student", Icons.Default.PersonAdd, Color(0xFF7C3AED).copy(alpha = 0.15f), "AddStudent"),
                MenuGridItem("1-Way Register", Icons.Default.Bolt, Color(0xFF059669).copy(alpha = 0.15f), "1WayRegister"),
                MenuGridItem("Student Requests", Icons.Default.Assignment, Color(0xFF0EA5E9).copy(alpha = 0.15f), "Requests"),
                MenuGridItem("Unseated Students", Icons.Default.PersonOff, Color(0xFFF59E0B).copy(alpha = 0.15f), "Unseated"),
                MenuGridItem("Add Demo", Icons.Default.Science, Color(0xFF0EA5E9).copy(alpha = 0.15f), "AddDemo"),
                MenuGridItem("View Demo Students", Icons.Default.FormatListBulleted, Color(0xFF10B981).copy(alpha = 0.15f), "ViewDemo")
            ),
            onNavigateAction = onNavigateAction
        )

        Spacer(modifier = Modifier.height(20.dp))

        // CATEGORY 2: ATTENDANCE & SCAN
        CategoryMenuSection(
            title = "ATTENDANCE & SCAN",
            items = listOf(
                MenuGridItem("QR Scan", Icons.Default.QrCodeScanner, Color(0xFF059669).copy(alpha = 0.15f), "QRScan"),
                MenuGridItem("Attendance Log", Icons.Default.Fingerprint, Color(0xFF0EA5E9).copy(alpha = 0.15f), "AttendanceLog")
            ),
            onNavigateAction = onNavigateAction
        )

        Spacer(modifier = Modifier.height(20.dp))

        // CATEGORY 3: FEE & REVENUE
        CategoryMenuSection(
            title = "FEE & REVENUE",
            items = listOf(
                MenuGridItem("Manage Fee", Icons.Default.Payments, Color(0xFF10B981).copy(alpha = 0.15f), "ManageFee"),
                MenuGridItem("Pending Fee", Icons.Default.Warning, Color(0xFFEF4444).copy(alpha = 0.15f), "PendingFee"),
                MenuGridItem("Early Expiry", Icons.Default.HourglassBottom, Color(0xFFF59E0B).copy(alpha = 0.15f), "EarlyExpiry"),
                MenuGridItem("Remaining Due", Icons.Default.MoneyOff, Color(0xFFEC4899).copy(alpha = 0.15f), "RemainingDue"),
                MenuGridItem("Recent Payments", Icons.Default.History, Color(0xFF2563EB).copy(alpha = 0.15f), "RecentPayments"),
                MenuGridItem("Monthly Fee", Icons.Default.CalendarMonth, Color(0xFF8B5CF6).copy(alpha = 0.15f), "MonthlyFee")
            ),
            onNavigateAction = onNavigateAction
        )

        Spacer(modifier = Modifier.height(20.dp))

        // CATEGORY 4: LIBRARY
        CategoryMenuSection(
            title = "LIBRARY",
            items = listOf(
                MenuGridItem("Seats Map", Icons.Default.Chair, Color(0xFF10B981).copy(alpha = 0.15f), "SeatsMap"),
                MenuGridItem("Expenses", Icons.Default.Receipt, Color(0xFFF97316).copy(alpha = 0.15f), "Expenses")
            ),
            onNavigateAction = onNavigateAction
        )

        Spacer(modifier = Modifier.height(20.dp))

        // CATEGORY 5: COMMUNICATION
        CategoryMenuSection(
            title = "COMMUNICATION",
            items = listOf(
                MenuGridItem("Messages", Icons.Default.Chat, Color(0xFFEC4899).copy(alpha = 0.15f), "Messages"),
                MenuGridItem("Birthday Wish", Icons.Default.CardGiftcard, Color(0xFF8B5CF6).copy(alpha = 0.15f), "BirthdayWish")
            ),
            onNavigateAction = onNavigateAction
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CategoryMenuSection(
    title: String,
    items: List<MenuGridItem>,
    onNavigateAction: (String) -> Unit
) {
    Column {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 4 Columns Grid matching reference screenshots 4 & 5
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val rows = items.chunked(4)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .weight(1f)
                                .height(110.dp)
                                .clickable { onNavigateAction(item.actionKey) }
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(item.iconBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = PrimaryBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.title,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    lineHeight = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    // Fill remaining column slots in row if less than 4
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
