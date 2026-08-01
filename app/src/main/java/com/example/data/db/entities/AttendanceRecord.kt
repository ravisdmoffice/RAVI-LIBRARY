package com.example.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val seatNumber: Int = 0,
    val checkInTime: Long = System.currentTimeMillis(),
    val checkOutTime: Long? = null,
    val date: String, // "2026-08-01"
    val status: String = "In" // "In", "Checked Out"
)
