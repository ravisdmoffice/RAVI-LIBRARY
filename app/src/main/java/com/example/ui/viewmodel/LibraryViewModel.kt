package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.entities.AttendanceRecord
import com.example.data.db.entities.Expense
import com.example.data.db.entities.NotificationLog
import com.example.data.db.entities.PaymentRecord
import com.example.data.db.entities.Seat
import com.example.data.db.entities.Student
import com.example.data.repository.LibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LibraryRepository(AppDatabase.getInstance(application))

    // Theme & Navigation State
    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true) // Auto logged in as Ravi Manager, user can logout
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Home, 1: Students, 2: 1-Way Register, 3: Pending, 4: More
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _currentSubScreen = MutableStateFlow<String?>(null) // e.g. "SeatMap", "RecentPayments", "AttendanceLog", "Expenses", etc.
    val currentSubScreen: StateFlow<String?> = _currentSubScreen.asStateFlow()

    // Search & Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSeatFilter = MutableStateFlow("All") // "All", "Available", "Occupied"
    val selectedSeatFilter: StateFlow<String> = _selectedSeatFilter.asStateFlow()

    private val _selectedSeatShift = MutableStateFlow("All") // "All", "Full Day", "Morning", "Evening"
    val selectedSeatShift: StateFlow<String> = _selectedSeatShift.asStateFlow()

    // Dialog & UI State Trigger
    val showQuickRegDialog = MutableStateFlow(false)
    val showAddStudentDialog = MutableStateFlow(false)
    val studentForPayment = MutableStateFlow<Student?>(null)
    val studentForNotification = MutableStateFlow<Student?>(null)
    val studentForSeatAssign = MutableStateFlow<Student?>(null)
    val selectedSeatForDetails = MutableStateFlow<Seat?>(null)
    val showQrScanDialog = MutableStateFlow(false)
    val showAddExpenseDialog = MutableStateFlow(false)
    val studentForBirthday = MutableStateFlow<Student?>(null)
    val studentForMessage = MutableStateFlow<Student?>(null)

    val toastMessage = MutableStateFlow<String?>(null)

    // Data Flows from Repository
    val allStudents: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingStudents: StateFlow<List<Student>> = repository.pendingStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unseatedStudents: StateFlow<List<Student>> = repository.unseatedStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val demoStudents: StateFlow<List<Student>> = repository.demoStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSeats: StateFlow<List<Seat>> = repository.allSeats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableSeats: StateFlow<List<Seat>> = repository.availableSeats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentRecord>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotificationLogs: StateFlow<List<NotificationLog>> = repository.allNotificationLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val todayDate: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val todayAttendance: StateFlow<List<AttendanceRecord>> = repository.getTodayAttendance(todayDate)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentlyInCount: StateFlow<Int> = repository.getCurrentlyInCount(todayDate)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayCheckInsCount: StateFlow<Int> = repository.getTodayCheckInsCount(todayDate)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Filtered Students list based on search
    val filteredStudents: StateFlow<List<Student>> = combine(allStudents, searchQuery) { students, query ->
        if (query.isBlank()) students
        else students.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.phone.contains(query, ignoreCase = true) ||
            it.assignedSeatNo.toString() == query
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    // Actions
    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
        _currentSubScreen.value = null
    }

    fun navigateToSubScreen(screenName: String?) {
        _currentSubScreen.value = screenName
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSeatFilter(filter: String) {
        _selectedSeatFilter.value = filter
    }

    fun updateSeatShift(shift: String) {
        _selectedSeatShift.value = shift
    }

    fun login(username: String, pin: String) {
        _isLoggedIn.value = true
        toastMessage.value = "Welcome back, $username!"
    }

    fun logout() {
        _isLoggedIn.value = false
        toastMessage.value = "Signed out successfully"
    }

    fun addStudent(
        name: String,
        phone: String,
        gender: String,
        shift: String,
        assignedSeatNo: Int,
        monthlyFee: Double,
        paymentMethod: String,
        isDemo: Boolean = false
    ) {
        viewModelScope.launch {
            val student = Student(
                name = name,
                phone = phone,
                gender = gender,
                status = if (isDemo) "Demo" else "Active",
                shift = shift,
                assignedSeatNo = assignedSeatNo,
                monthlyFee = monthlyFee,
                amountDue = 0.0,
                paymentMethod = paymentMethod,
                isDemo = isDemo
            )
            val id = repository.addStudent(student)
            // Record initial payment if not demo
            if (!isDemo) {
                repository.recordPayment(id, monthlyFee, paymentMethod, "Registration fee")
            }
            showAddStudentDialog.value = false
            showQuickRegDialog.value = false
            toastMessage.value = "Student '${name}' registered successfully!"
        }
    }

    fun recordPayment(student: Student, amount: Double, paymentMode: String, notes: String) {
        viewModelScope.launch {
            repository.recordPayment(student.id, amount, paymentMode, notes)
            studentForPayment.value = null
            toastMessage.value = "Payment of ₹${amount.toInt()} recorded for ${student.name}!"
        }
    }

    fun assignSeat(studentId: Long, seatNo: Int) {
        viewModelScope.launch {
            repository.assignSeat(studentId, seatNo)
            studentForSeatAssign.value = null
            selectedSeatForDetails.value = null
            toastMessage.value = "Seat $seatNo assigned successfully!"
        }
    }

    fun unseatStudent(studentId: Long) {
        viewModelScope.launch {
            repository.unseatStudent(studentId)
            selectedSeatForDetails.value = null
            toastMessage.value = "Student unseated successfully!"
        }
    }

    fun sendOverdueNotification(student: Student, messageText: String, type: String = "WhatsApp") {
        viewModelScope.launch {
            repository.logNotification(student.id, student.name, student.phone, messageText, type)
            studentForNotification.value = null
            studentForMessage.value = null
            toastMessage.value = "$type notification queued & sent to ${student.name}!"
        }
    }

    fun sendBulkOverdueNotifications() {
        viewModelScope.launch {
            val list = pendingStudents.value
            list.forEach { student ->
                val msg = "Dear ${student.name}, your library fee ₹${student.amountDue.toInt()} for Seat ${student.assignedSeatNo} is overdue (${student.expiryDate}). Please clear your dues."
                repository.logNotification(student.id, student.name, student.phone, msg, "WhatsApp")
            }
            toastMessage.value = "Bulk Overdue Reminders dispatched to ${list.size} students!"
        }
    }

    fun checkInStudent(studentId: Long) {
        viewModelScope.launch {
            repository.checkInStudent(studentId)
            showQrScanDialog.value = false
            toastMessage.value = "Student check-in recorded!"
        }
    }

    fun checkOutStudent(studentId: Long) {
        viewModelScope.launch {
            repository.checkOutStudent(studentId)
            toastMessage.value = "Student check-out recorded!"
        }
    }

    fun addExpense(title: String, amount: Double, category: String) {
        viewModelScope.launch {
            repository.addExpense(title, amount, category)
            showAddExpenseDialog.value = false
            toastMessage.value = "Expense of ₹${amount.toInt()} recorded!"
        }
    }

    fun clearToast() {
        toastMessage.value = null
    }
}
