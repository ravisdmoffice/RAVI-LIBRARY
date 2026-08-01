package com.example.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.db.entities.Seat
import kotlinx.coroutines.flow.Flow

@Dao
interface SeatDao {
    @Query("SELECT * FROM seats ORDER BY seatNumber ASC")
    fun getAllSeats(): Flow<List<Seat>>

    @Query("SELECT * FROM seats WHERE status = 'Available'")
    fun getAvailableSeats(): Flow<List<Seat>>

    @Query("SELECT * FROM seats WHERE seatNumber = :seatNo")
    suspend fun getSeatByNumber(seatNo: Int): Seat?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(seats: List<Seat>)

    @Update
    suspend fun updateSeat(seat: Seat)

    @Query("UPDATE seats SET status = 'Available', occupantStudentId = NULL, occupantName = NULL WHERE occupantStudentId = :studentId")
    suspend fun unseatStudent(studentId: Long)

    @Query("SELECT COUNT(*) FROM seats WHERE status = 'Available'")
    fun getAvailableSeatsCount(): Flow<Int>
}
