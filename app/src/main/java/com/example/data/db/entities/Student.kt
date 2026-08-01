package com.example.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val gender: String, // "Boy", "Girl"
    val status: String, // "Active", "Expired", "Pending", "Demo"
    val assignedSeatNo: Int = 0, // 0 = Unseated
    val shift: String = "Full Day", // "Full Day", "Morning", "Evening", "Night"
    val monthlyFee: Double = 600.0,
    val amountDue: Double = 0.0,
    val expiryDate: String = "2026-08-30",
    val joiningDate: String = "2026-07-01",
    val paymentMethod: String = "Cash", // "Cash", "Digital"
    val photoUri: String? = null,
    val isDemo: Boolean = false,
    val notes: String = ""
)
