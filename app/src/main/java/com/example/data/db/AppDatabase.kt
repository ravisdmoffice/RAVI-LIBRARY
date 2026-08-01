package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.db.dao.AttendanceRecordDao
import com.example.data.db.dao.ExpenseDao
import com.example.data.db.dao.NotificationLogDao
import com.example.data.db.dao.PaymentRecordDao
import com.example.data.db.dao.SeatDao
import com.example.data.db.dao.StudentDao
import com.example.data.db.entities.AttendanceRecord
import com.example.data.db.entities.Expense
import com.example.data.db.entities.NotificationLog
import com.example.data.db.entities.PaymentRecord
import com.example.data.db.entities.Seat
import com.example.data.db.entities.Student

@Database(
    entities = [
        Student::class,
        Seat::class,
        PaymentRecord::class,
        AttendanceRecord::class,
        NotificationLog::class,
        Expense::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun seatDao(): SeatDao
    abstract fun paymentRecordDao(): PaymentRecordDao
    abstract fun attendanceRecordDao(): AttendanceRecordDao
    abstract fun notificationLogDao(): NotificationLogDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "library_admin_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
