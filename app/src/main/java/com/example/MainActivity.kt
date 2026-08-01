package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.AddStudentDialog
import com.example.ui.components.BirthdayWishDialog
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.QuickRegDialog
import com.example.ui.components.RecordPaymentDialog
import com.example.ui.components.SeatAssignDialog
import com.example.ui.components.SendNotificationDialog
import com.example.ui.screens.AttendanceLogScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.OneWayRegisterScreen
import com.example.ui.screens.PendingFeeScreen
import com.example.ui.screens.RecentPaymentsScreen
import com.example.ui.screens.SeatDetailsDialog
import com.example.ui.screens.SeatMapScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.LibraryAdminTheme
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.LibraryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: LibraryViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            LibraryAdminTheme(darkTheme = isDarkTheme) {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: LibraryViewModel) {
    val context = LocalContext.current
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val currentSubScreen by viewModel.currentSubScreen.collectAsState()

    val pendingStudents by viewModel.pendingStudents.collectAsState()
    val availableSeats by viewModel.availableSeats.collectAsState()
    val allSeats by viewModel.allSeats.collectAsState()
    val allStudents by viewModel.filteredStudents.collectAsState()
    val allPayments by viewModel.allPayments.collectAsState()
    val todayAttendance by viewModel.todayAttendance.collectAsState()
    val currentlyInCount by viewModel.currentlyInCount.collectAsState()
    val todayCheckInsCount by viewModel.todayCheckInsCount.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // Dialog State Collectors
    val showQuickReg by viewModel.showQuickRegDialog.collectAsState()
    val showAddStudent by viewModel.showAddStudentDialog.collectAsState()
    val studentForPayment by viewModel.studentForPayment.collectAsState()
    val studentForNotification by viewModel.studentForNotification.collectAsState()
    val studentForSeatAssign by viewModel.studentForSeatAssign.collectAsState()
    val selectedSeatForDetails by viewModel.selectedSeatForDetails.collectAsState()
    val showQrScan by viewModel.showQrScanDialog.collectAsState()
    val showAddExpense by viewModel.showAddExpenseDialog.collectAsState()
    val studentForBirthday by viewModel.studentForBirthday.collectAsState()

    val toastMessage by viewModel.toastMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    if (!isLoggedIn) {
        LoginScreen(
            onLoginSuccess = { username, pin ->
                viewModel.login(username, pin)
            }
        )
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0 && currentSubScreen == null,
                    onClick = { viewModel.selectTab(0) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, indicatorColor = PrimaryBlue.copy(alpha = 0.15f))
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Students") },
                    label = { Text("Students", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, indicatorColor = PrimaryBlue.copy(alpha = 0.15f))
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = { Icon(Icons.Default.Bolt, contentDescription = "1-Way Register") },
                    label = { Text("1-Way Register", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, indicatorColor = PrimaryBlue.copy(alpha = 0.15f))
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (pendingStudents.isNotEmpty()) {
                                    Badge { Text("${pendingStudents.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.HourglassBottom, contentDescription = "Pending")
                        }
                    },
                    label = { Text("Pending", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, indicatorColor = PrimaryBlue.copy(alpha = 0.15f))
                )

                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { viewModel.selectTab(4) },
                    icon = { Icon(Icons.Default.Apps, contentDescription = "More") },
                    label = { Text("More", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, indicatorColor = PrimaryBlue.copy(alpha = 0.15f))
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen Content Router
            if (currentSubScreen != null) {
                when (currentSubScreen) {
                    "SeatsMap" -> SeatMapScreen(
                        seats = allSeats,
                        onSeatClick = { seat -> viewModel.selectedSeatForDetails.value = seat }
                    )
                    "RecentPayments" -> RecentPaymentsScreen(payments = allPayments)
                    "AttendanceLog" -> AttendanceLogScreen(
                        attendanceLogs = todayAttendance,
                        currentlyInCount = currentlyInCount,
                        todayCheckInsCount = todayCheckInsCount,
                        onOpenQrScanClick = { viewModel.showQrScanDialog.value = true },
                        onCheckOutClick = { id -> viewModel.checkOutStudent(id) }
                    )
                    "StudentList" -> StudentsScreen(
                        students = allStudents,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { q -> viewModel.updateSearchQuery(q) },
                        onAddStudentClick = { viewModel.showAddStudentDialog.value = true },
                        onRecordPaymentClick = { s -> viewModel.studentForPayment.value = s },
                        onAssignSeatClick = { s -> viewModel.studentForSeatAssign.value = s },
                        onSendNotificationClick = { s -> viewModel.studentForNotification.value = s }
                    )
                    "AddStudent" -> OneWayRegisterScreen(
                        availableSeats = availableSeats,
                        onRegisterSuccess = { name, phone, gender, shift, seatNo, fee, mode, demo ->
                            viewModel.addStudent(name, phone, gender, shift, seatNo, fee, mode, demo)
                            viewModel.navigateToSubScreen(null)
                        }
                    )
                    "PendingFee", "EarlyExpiry", "RemainingDue" -> PendingFeeScreen(
                        pendingStudents = pendingStudents,
                        onRecordPaymentClick = { s -> viewModel.studentForPayment.value = s },
                        onRemindNotificationClick = { s -> viewModel.studentForNotification.value = s },
                        onSendBulkRemindersClick = { viewModel.sendBulkOverdueNotifications() }
                    )
                    "QRScan" -> {
                        viewModel.showQrScanDialog.value = true
                        HomeScreen(
                            isDarkTheme = viewModel.isDarkTheme.collectAsState().value,
                            onToggleTheme = { viewModel.toggleTheme() },
                            onLogout = { viewModel.logout() },
                            pendingStudents = pendingStudents,
                            availableSeats = availableSeats,
                            recentPayments = allPayments,
                            currentlyInCount = currentlyInCount,
                            todayCheckInsCount = todayCheckInsCount,
                            onQuickRegClick = { viewModel.showQuickRegDialog.value = true },
                            onAddStudentClick = { viewModel.showAddStudentDialog.value = true },
                            onRecordPaymentClick = { s -> viewModel.studentForPayment.value = s },
                            onRemindNotificationClick = { s -> viewModel.studentForNotification.value = s },
                            onViewAllSeatsClick = { viewModel.navigateToSubScreen("SeatsMap") },
                            onViewAllPendingClick = { viewModel.selectTab(3) },
                            onViewAllPaymentsClick = { viewModel.navigateToSubScreen("RecentPayments") },
                            onBirthdayClick = { viewModel.studentForBirthday.value = allStudents.firstOrNull() },
                            onMessageClick = { viewModel.studentForNotification.value = allStudents.firstOrNull() }
                        )
                    }
                    else -> MoreScreen(
                        onNavigateAction = { key -> viewModel.navigateToSubScreen(key) },
                        onLogout = { viewModel.logout() }
                    )
                }
            } else {
                when (selectedTab) {
                    0 -> HomeScreen(
                        isDarkTheme = viewModel.isDarkTheme.collectAsState().value,
                        onToggleTheme = { viewModel.toggleTheme() },
                        onLogout = { viewModel.logout() },
                        pendingStudents = pendingStudents,
                        availableSeats = availableSeats,
                        recentPayments = allPayments,
                        currentlyInCount = currentlyInCount,
                        todayCheckInsCount = todayCheckInsCount,
                        onQuickRegClick = { viewModel.showQuickRegDialog.value = true },
                        onAddStudentClick = { viewModel.showAddStudentDialog.value = true },
                        onRecordPaymentClick = { s -> viewModel.studentForPayment.value = s },
                        onRemindNotificationClick = { s -> viewModel.studentForNotification.value = s },
                        onViewAllSeatsClick = { viewModel.navigateToSubScreen("SeatsMap") },
                        onViewAllPendingClick = { viewModel.selectTab(3) },
                        onViewAllPaymentsClick = { viewModel.navigateToSubScreen("RecentPayments") },
                        onBirthdayClick = { viewModel.studentForBirthday.value = allStudents.firstOrNull() },
                        onMessageClick = { viewModel.studentForNotification.value = allStudents.firstOrNull() }
                    )
                    1 -> StudentsScreen(
                        students = allStudents,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { q -> viewModel.updateSearchQuery(q) },
                        onAddStudentClick = { viewModel.showAddStudentDialog.value = true },
                        onRecordPaymentClick = { s -> viewModel.studentForPayment.value = s },
                        onAssignSeatClick = { s -> viewModel.studentForSeatAssign.value = s },
                        onSendNotificationClick = { s -> viewModel.studentForNotification.value = s }
                    )
                    2 -> OneWayRegisterScreen(
                        availableSeats = availableSeats,
                        onRegisterSuccess = { name, phone, gender, shift, seatNo, fee, mode, demo ->
                            viewModel.addStudent(name, phone, gender, shift, seatNo, fee, mode, demo)
                            viewModel.selectTab(0)
                        }
                    )
                    3 -> PendingFeeScreen(
                        pendingStudents = pendingStudents,
                        onRecordPaymentClick = { s -> viewModel.studentForPayment.value = s },
                        onRemindNotificationClick = { s -> viewModel.studentForNotification.value = s },
                        onSendBulkRemindersClick = { viewModel.sendBulkOverdueNotifications() }
                    )
                    4 -> MoreScreen(
                        onNavigateAction = { key -> viewModel.navigateToSubScreen(key) },
                        onLogout = { viewModel.logout() }
                    )
                }
            }

            // DIALOG OVERLAYS
            if (showQuickReg) {
                QuickRegDialog(
                    onDismiss = { viewModel.showQuickRegDialog.value = false },
                    onRegister = { name, phone, gender, fee, mode ->
                        viewModel.addStudent(name, phone, gender, "Full Day", 0, fee, mode)
                    }
                )
            }

            if (showAddStudent) {
                AddStudentDialog(
                    availableSeats = availableSeats,
                    onDismiss = { viewModel.showAddStudentDialog.value = false },
                    onAddStudent = { name, phone, gender, shift, seatNo, fee, mode, demo ->
                        viewModel.addStudent(name, phone, gender, shift, seatNo, fee, mode, demo)
                    }
                )
            }

            studentForPayment?.let { student ->
                RecordPaymentDialog(
                    student = student,
                    onDismiss = { viewModel.studentForPayment.value = null },
                    onRecord = { amount, mode, notes ->
                        viewModel.recordPayment(student, amount, mode, notes)
                    }
                )
            }

            studentForNotification?.let { student ->
                SendNotificationDialog(
                    student = student,
                    onDismiss = { viewModel.studentForNotification.value = null },
                    onSend = { msg, type ->
                        viewModel.sendOverdueNotification(student, msg, type)
                    }
                )
            }

            studentForSeatAssign?.let { student ->
                SeatAssignDialog(
                    student = student,
                    availableSeats = availableSeats,
                    onDismiss = { viewModel.studentForSeatAssign.value = null },
                    onAssignSeat = { seatNo ->
                        viewModel.assignSeat(student.id, seatNo)
                    }
                )
            }

            selectedSeatForDetails?.let { seat ->
                SeatDetailsDialog(
                    seat = seat,
                    onDismiss = { viewModel.selectedSeatForDetails.value = null },
                    onAssignClick = {
                        val firstUnseated = allStudents.firstOrNull { it.assignedSeatNo == 0 }
                        if (firstUnseated != null) {
                            viewModel.assignSeat(firstUnseated.id, seat.seatNumber)
                        } else {
                            viewModel.showAddStudentDialog.value = true
                        }
                    },
                    onUnseatClick = {
                        seat.occupantStudentId?.let { id ->
                            viewModel.unseatStudent(id)
                        }
                    }
                )
            }

            if (showQrScan) {
                QrScannerDialog(
                    studentsList = allStudents,
                    onDismiss = { viewModel.showQrScanDialog.value = false },
                    onCheckIn = { id -> viewModel.checkInStudent(id) }
                )
            }

            if (showAddExpense) {
                AddExpenseDialog(
                    onDismiss = { viewModel.showAddExpenseDialog.value = false },
                    onAddExpense = { title, amount, category ->
                        viewModel.addExpense(title, amount, category)
                    }
                )
            }

            studentForBirthday?.let { student ->
                BirthdayWishDialog(
                    student = student,
                    onDismiss = { viewModel.studentForBirthday.value = null },
                    onSendWish = { name, wish ->
                        viewModel.sendOverdueNotification(student, wish, "WhatsApp")
                    }
                )
            }
        }
    }
}
