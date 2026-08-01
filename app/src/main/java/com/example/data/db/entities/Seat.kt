package com.example.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "seats")
data class Seat(
    @PrimaryKey val seatNumber: Int,
    val status: String = "Available", // "Available", "Occupied", "Reserved", "Maintenance"
    val occupantStudentId: Long? = null,
    val occupantName: String? = null,
    val shift: String = "Full Day", // "Full Day", "Morning", "Evening", "Night"
    val category: String = "General", // "General", "AC Hall", "Quiet Zone"
    val priceMonthly: Double = 600.0
)
