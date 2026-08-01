package com.example.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.db.entities.Student
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY id DESC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE status = 'Active'")
    fun getActiveStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE amountDue > 0 OR status = 'Expired'")
    fun getPendingStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE assignedSeatNo = 0")
    fun getUnseatedStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE isDemo = 1")
    fun getDemoStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getStudentById(id: Long): Student?

    @Query("SELECT * FROM students WHERE name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%' OR assignedSeatNo LIKE '%' || :query || '%'")
    fun searchStudents(query: String): Flow<List<Student>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<Student>)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("SELECT COUNT(*) FROM students")
    fun getStudentCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM students WHERE status = 'Active'")
    fun getActiveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM students WHERE gender = 'Boy'")
    fun getBoysCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM students WHERE gender = 'Girl'")
    fun getGirlsCount(): Flow<Int>
}
