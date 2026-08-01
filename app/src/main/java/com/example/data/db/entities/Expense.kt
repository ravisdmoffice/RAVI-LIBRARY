package com.example.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String = "Electricity", // "Electricity", "Maintenance", "Wifi", "Rent", "Other"
    val date: String, // "2026-08-01"
    val timestamp: Long = System.currentTimeMillis()
)
