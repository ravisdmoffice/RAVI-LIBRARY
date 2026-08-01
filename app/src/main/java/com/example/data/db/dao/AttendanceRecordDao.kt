package com.example.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.db.entities.AttendanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceRecordDao {
    @Query("SELECT * FROM attendance WHERE date = :date ORDER BY checkInTime DESC")
    fun getAttendanceForDate(date: String): Flow<List<AttendanceRecord>>

    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date AND status = 'In'")
    fun getCurrentlyInCount(date: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date")
    fun getTodayCheckInsCount(date: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun recordCheckIn(record: AttendanceRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<AttendanceRecord>)

    @Update
    suspend fun updateAttendance(record: AttendanceRecord)

    @Query("UPDATE attendance SET checkOutTime = :checkOutTime, status = 'Checked Out' WHERE studentId = :studentId AND status = 'In'")
    suspend fun checkOutStudent(studentId: Long, checkOutTime: Long = System.currentTimeMillis())
}
