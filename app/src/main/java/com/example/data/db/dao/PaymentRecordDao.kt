package com.example.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.db.entities.PaymentRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentRecordDao {
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<PaymentRecord>>

    @Query("SELECT * FROM payments WHERE monthYear = :monthYear ORDER BY timestamp DESC")
    fun getPaymentsByMonth(monthYear: String): Flow<List<PaymentRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<PaymentRecord>)

    @Query("SELECT SUM(amount) FROM payments WHERE dateFormatted LIKE :datePrefix || '%'")
    fun getDailyRevenue(datePrefix: String): Flow<Double?>

    @Query("SELECT SUM(amount) FROM payments WHERE monthYear = :monthYear")
    fun getMonthlyRevenue(monthYear: String): Flow<Double?>

    @Query("SELECT SUM(amount) FROM payments WHERE monthYear = :monthYear AND paymentMode = 'Cash'")
    fun getMonthlyCashRevenue(monthYear: String): Flow<Double?>

    @Query("SELECT SUM(amount) FROM payments WHERE monthYear = :monthYear AND (paymentMode = 'Digital' OR paymentMode = 'UPI')")
    fun getMonthlyDigitalRevenue(monthYear: String): Flow<Double?>
}
