package com.example.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_logs")
data class NotificationLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val phone: String,
    val message: String,
    val type: String = "WhatsApp", // "WhatsApp", "SMS"
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Sent" // "Sent", "Delivered"
)
