package com.example.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val amount: Double,
    val paymentMode: String, // "Cash", "Digital", "UPI"
    val timestamp: Long = System.currentTimeMillis(),
    val dateFormatted: String, // "2026-08-01 18:02:34"
    val monthYear: String = "Aug 2026", // "Aug 2026", "Jul 2026"
    val notes: String = ""
)
