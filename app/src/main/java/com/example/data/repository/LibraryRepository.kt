package com.example.data.repository

import com.example.data.db.AppDatabase
import com.example.data.db.entities.AttendanceRecord
import com.example.data.db.entities.Expense
import com.example.data.db.entities.NotificationLog
import com.example.data.db.entities.PaymentRecord
import com.example.data.db.entities.Seat
import com.example.data.db.entities.Student
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LibraryRepository(private val database: AppDatabase) {

    private val studentDao = database.studentDao()
    private val seatDao = database.seatDao()
    private val paymentDao = database.paymentRecordDao()
    private val attendanceDao = database.attendanceRecordDao()
    private val notificationLogDao = database.notificationLogDao()
    private val expenseDao = database.expenseDao()

    val allStudents: Flow<List<Student>> = studentDao.getAllStudents()
    val activeStudents: Flow<List<Student>> = studentDao.getActiveStudents()
    val pendingStudents: Flow<List<Student>> = studentDao.getPendingStudents()
    val unseatedStudents: Flow<List<Student>> = studentDao.getUnseatedStudents()
    val demoStudents: Flow<List<Student>> = studentDao.getDemoStudents()

    val allSeats: Flow<List<Seat>> = seatDao.getAllSeats()
    val availableSeats: Flow<List<Seat>> = seatDao.getAvailableSeats()

    val allPayments: Flow<List<PaymentRecord>> = paymentDao.getAllPayments()
    val allNotificationLogs: Flow<List<NotificationLog>> = notificationLogDao.getAllLogs()
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()

    fun getTodayAttendance(date: String): Flow<List<AttendanceRecord>> =
        attendanceDao.getAttendanceForDate(date)

    fun getCurrentlyInCount(date: String): Flow<Int> =
        attendanceDao.getCurrentlyInCount(date)

    fun getTodayCheckInsCount(date: String): Flow<Int> =
        attendanceDao.getTodayCheckInsCount(date)

    fun searchStudents(query: String): Flow<List<Student>> =
        studentDao.searchStudents(query)

    suspend fun addStudent(student: Student): Long = withContext(Dispatchers.IO) {
        val id = studentDao.insertStudent(student)
        if (student.assignedSeatNo > 0) {
            val seat = seatDao.getSeatByNumber(student.assignedSeatNo)
            if (seat != null) {
                seatDao.updateSeat(seat.copy(
                    status = "Occupied",
                    occupantStudentId = id,
                    occupantName = student.name
                ))
            }
        }
        id
    }

    suspend fun updateStudent(student: Student) = withContext(Dispatchers.IO) {
        studentDao.updateStudent(student)
    }

    suspend fun deleteStudent(student: Student) = withContext(Dispatchers.IO) {
        if (student.assignedSeatNo > 0) {
            seatDao.unseatStudent(student.id)
        }
        studentDao.deleteStudent(student)
    }

    suspend fun assignSeat(studentId: Long, seatNo: Int) = withContext(Dispatchers.IO) {
        val student = studentDao.getStudentById(studentId) ?: return@withContext
        // Unseat from previous seat if any
        if (student.assignedSeatNo > 0) {
            val oldSeat = seatDao.getSeatByNumber(student.assignedSeatNo)
            if (oldSeat != null) {
                seatDao.updateSeat(oldSeat.copy(status = "Available", occupantStudentId = null, occupantName = null))
            }
        }
        // Assign new seat
        if (seatNo > 0) {
            val newSeat = seatDao.getSeatByNumber(seatNo)
            if (newSeat != null) {
                seatDao.updateSeat(newSeat.copy(status = "Occupied", occupantStudentId = studentId, occupantName = student.name))
            }
        }
        studentDao.updateStudent(student.copy(assignedSeatNo = seatNo))
    }

    suspend fun unseatStudent(studentId: Long) = withContext(Dispatchers.IO) {
        val student = studentDao.getStudentById(studentId) ?: return@withContext
        if (student.assignedSeatNo > 0) {
            val seat = seatDao.getSeatByNumber(student.assignedSeatNo)
            if (seat != null) {
                seatDao.updateSeat(seat.copy(status = "Available", occupantStudentId = null, occupantName = null))
            }
        }
        studentDao.updateStudent(student.copy(assignedSeatNo = 0))
    }

    suspend fun recordPayment(studentId: Long, amount: Double, paymentMode: String, notes: String = "") = withContext(Dispatchers.IO) {
        val student = studentDao.getStudentById(studentId)
        val studentName = student?.name ?: "Unknown Student"

        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val monthSdf = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        val now = Date()

        val record = PaymentRecord(
            studentId = studentId,
            studentName = studentName,
            amount = amount,
            paymentMode = paymentMode,
            timestamp = System.currentTimeMillis(),
            dateFormatted = sdf.format(now),
            monthYear = monthSdf.format(now),
            notes = notes
        )

        paymentDao.insertPayment(record)

        // Clear or reduce student due amount & extend validity
        if (student != null) {
            val remainingDue = (student.amountDue - amount).coerceAtLeast(0.0)
            studentDao.updateStudent(student.copy(
                amountDue = remainingDue,
                status = if (remainingDue == 0.0) "Active" else student.status,
                expiryDate = "2026-08-31"
            ))
        }
    }

    suspend fun checkInStudent(studentId: Long) = withContext(Dispatchers.IO) {
        val student = studentDao.getStudentById(studentId) ?: return@withContext
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val record = AttendanceRecord(
            studentId = studentId,
            studentName = student.name,
            seatNumber = student.assignedSeatNo,
            checkInTime = System.currentTimeMillis(),
            date = today,
            status = "In"
        )
        attendanceDao.recordCheckIn(record)
    }

    suspend fun checkOutStudent(studentId: Long) = withContext(Dispatchers.IO) {
        attendanceDao.checkOutStudent(studentId)
    }

    suspend fun logNotification(studentId: Long, studentName: String, phone: String, message: String, type: String = "WhatsApp") = withContext(Dispatchers.IO) {
        val log = NotificationLog(
            studentId = studentId,
            studentName = studentName,
            phone = phone,
            message = message,
            type = type,
            timestamp = System.currentTimeMillis()
        )
        notificationLogDao.insertLog(log)
    }

    suspend fun addExpense(title: String, amount: Double, category: String) = withContext(Dispatchers.IO) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val expense = Expense(
            title = title,
            amount = amount,
            category = category,
            date = today
        )
        expenseDao.insertExpense(expense)
    }

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val count = studentDao.getStudentCount().firstOrNull() ?: 0
        if (count > 0) return@withContext

        // Seed Seats 1 to 60
        val seats = (1..60).map { seatNo ->
            val isAvailable = seatNo == 42 || seatNo == 48 || seatNo == 49 || seatNo == 51 || seatNo > 52
            Seat(
                seatNumber = seatNo,
                status = if (isAvailable) "Available" else "Occupied",
                shift = if (seatNo % 3 == 0) "Morning" else if (seatNo % 3 == 1) "Evening" else "Full Day",
                category = if (seatNo <= 20) "AC Hall" else "General",
                priceMonthly = 600.0
            )
        }
        seatDao.insertAll(seats)

        // Pending Payment Students (matching user screenshot)
        val pendingList = listOf(
            Student(id = 1, name = "KUNAL khushi", phone = "+91 98765 43210", gender = "Boy", status = "Expired", assignedSeatNo = 12, monthlyFee = 800.0, amountDue = 800.0, expiryDate = "2026-07-01"),
            Student(id = 2, name = "MD KAIF", phone = "+91 98123 45678", gender = "Boy", status = "Expired", assignedSeatNo = 15, monthlyFee = 850.0, amountDue = 850.0, expiryDate = "2026-07-20"),
            Student(id = 3, name = "SANDHYA KUMARI", phone = "+91 97654 32109", gender = "Girl", status = "Expired", assignedSeatNo = 21, monthlyFee = 600.0, amountDue = 600.0, expiryDate = "2026-07-20"),
            Student(id = 4, name = "safiya jaki", phone = "+91 96543 21098", gender = "Girl", status = "Expired", assignedSeatNo = 24, monthlyFee = 600.0, amountDue = 600.0, expiryDate = "2026-07-20"),
            Student(id = 5, name = "KUNDAN KUMAR", phone = "+91 95432 10987", gender = "Boy", status = "Expired", assignedSeatNo = 28, monthlyFee = 600.0, amountDue = 350.0, expiryDate = "2026-07-22"),
            Student(id = 6, name = "AADITYA KUMAR", phone = "+91 94321 09876", gender = "Boy", status = "Expired", assignedSeatNo = 33, monthlyFee = 600.0, amountDue = 300.0, expiryDate = "2026-07-23"),
            Student(id = 7, name = "MD SADARE ALAM", phone = "+91 93210 98765", gender = "Boy", status = "Expired", assignedSeatNo = 37, monthlyFee = 600.0, amountDue = 350.0, expiryDate = "2026-07-25")
        )

        // Recent Paying / Active Students
        val activeList = listOf(
            Student(id = 8, name = "Md Iqbalkhan", phone = "+91 92109 87654", gender = "Boy", status = "Active", assignedSeatNo = 5, monthlyFee = 600.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 9, name = "MOHIT KUMAR", phone = "+91 91098 76543", gender = "Boy", status = "Active", assignedSeatNo = 8, monthlyFee = 500.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 10, name = "AAFIYA KHAN GIRL", phone = "+91 90987 65432", gender = "Girl", status = "Active", assignedSeatNo = 11, monthlyFee = 600.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 11, name = "md belal", phone = "+91 89876 54321", gender = "Boy", status = "Active", assignedSeatNo = 14, monthlyFee = 600.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 12, name = "ABHISHEK KUMAR", phone = "+91 88765 43210", gender = "Boy", status = "Active", assignedSeatNo = 18, monthlyFee = 600.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 13, name = "Zeeshan", phone = "+91 87654 32109", gender = "Boy", status = "Active", assignedSeatNo = 22, monthlyFee = 600.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 14, name = "Ashu", phone = "+91 86543 21098", gender = "Boy", status = "Active", assignedSeatNo = 25, monthlyFee = 650.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 15, name = "Priya Sharma", phone = "+91 85432 10987", gender = "Girl", status = "Active", assignedSeatNo = 30, monthlyFee = 800.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 16, name = "Rahul Verma", phone = "+91 84321 09876", gender = "Boy", status = "Active", assignedSeatNo = 31, monthlyFee = 600.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 17, name = "Neha Gupta", phone = "+91 83210 98765", gender = "Girl", status = "Active", assignedSeatNo = 35, monthlyFee = 600.0, amountDue = 0.0, expiryDate = "2026-08-31"),
            Student(id = 18, name = "Saurabh Raj", phone = "+91 82109 87654", gender = "Boy", status = "Demo", assignedSeatNo = 0, monthlyFee = 600.0, amountDue = 0.0, expiryDate = "2026-08-05", isDemo = true),
            Student(id = 19, name = "Aman Kumar", phone = "+91 81098 76543", gender = "Boy", status = "Pending", assignedSeatNo = 0, monthlyFee = 600.0, amountDue = 600.0, expiryDate = "2026-08-01")
        )

        studentDao.insertAll(pendingList + activeList)

        // Seed Payment Records matching recent payments in screenshot 3
        val payments = listOf(
            PaymentRecord(studentId = 8, studentName = "Md Iqbalkhan", amount = 600.0, paymentMode = "Cash", timestamp = System.currentTimeMillis() - 3600000, dateFormatted = "2026-08-01 18:02:34", monthYear = "Aug 2026"),
            PaymentRecord(studentId = 9, studentName = "MOHIT KUMAR", amount = 500.0, paymentMode = "Cash", timestamp = System.currentTimeMillis() - 86400000 * 2, dateFormatted = "2026-07-30 20:05:49", monthYear = "Jul 2026"),
            PaymentRecord(studentId = 10, studentName = "AAFIYA KHAN GIRL", amount = 300.0, paymentMode = "Cash", timestamp = System.currentTimeMillis() - 86400000 * 2 - 14000000, dateFormatted = "2026-07-30 16:08:11", monthYear = "Jul 2026"),
            PaymentRecord(studentId = 11, studentName = "md belal", amount = 300.0, paymentMode = "Cash", timestamp = System.currentTimeMillis() - 86400000 * 3, dateFormatted = "2026-07-29 11:57:14", monthYear = "Jul 2026"),
            PaymentRecord(studentId = 12, studentName = "ABHISHEK KUMAR NEHA BRO", amount = 300.0, paymentMode = "Cash", timestamp = System.currentTimeMillis() - 86400000 * 3 - 2000000, dateFormatted = "2026-07-29 11:25:10", monthYear = "Jul 2026"),
            PaymentRecord(studentId = 13, studentName = "Zeeshan", amount = 300.0, paymentMode = "Digital", timestamp = System.currentTimeMillis() - 86400000 * 4, dateFormatted = "2026-07-28 19:47:46", monthYear = "Jul 2026"),
            PaymentRecord(studentId = 14, studentName = "Ashu", amount = 650.0, paymentMode = "Digital", timestamp = System.currentTimeMillis() - 86400000 * 5, dateFormatted = "2026-07-27 11:38:29", monthYear = "Jul 2026")
        )
        paymentDao.insertAll(payments)

        // Update Seats to reflect occupied status
        (pendingList + activeList).forEach { student ->
            if (student.assignedSeatNo > 0) {
                val s = seatDao.getSeatByNumber(student.assignedSeatNo)
                if (s != null) {
                    seatDao.updateSeat(s.copy(status = "Occupied", occupantStudentId = student.id, occupantName = student.name))
                }
            }
        }
    }
}
