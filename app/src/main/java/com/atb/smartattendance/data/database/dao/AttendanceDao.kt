package com.atb.smartattendance.data.database.dao

import androidx.room.*
import com.atb.smartattendance.data.database.entities.AttendanceRecord
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for AttendanceRecord entity.
 * Provides operations for managing daily attendance records.
 */
@Dao
interface AttendanceDao {
    
    /**
     * Get all attendance records for a subject, ordered by date descending.
     */
    @Query("SELECT * FROM attendance_records WHERE subjectId = :subjectId ORDER BY date DESC")
    fun getRecordsForSubject(subjectId: Long): Flow<List<AttendanceRecord>>
    
    /**
     * Get attendance records for a subject within a date range.
     */
    @Query("SELECT * FROM attendance_records WHERE subjectId = :subjectId AND date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getRecordsForSubjectInRange(subjectId: Long, startDate: Long, endDate: Long): Flow<List<AttendanceRecord>>
    
    /**
     * Get all attendance records for all subjects on a specific date.
     */
    @Query("SELECT * FROM attendance_records WHERE date = :date ORDER BY subjectId")
    fun getRecordsForDate(date: Long): Flow<List<AttendanceRecord>>
    
    /**
     * Get a single attendance record.
     */
    @Query("SELECT * FROM attendance_records WHERE id = :recordId")
    suspend fun getRecordById(recordId: Long): AttendanceRecord?
    
    /**
     * Check if attendance record exists for subject on a specific date.
     */
    @Query("SELECT * FROM attendance_records WHERE subjectId = :subjectId AND date = :date LIMIT 1")
    suspend fun getRecordForSubjectOnDate(subjectId: Long, date: Long): AttendanceRecord?
    
    /**
     * Insert a new attendance record.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: AttendanceRecord): Long
    
    /**
     * Insert multiple attendance records.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<AttendanceRecord>)
    
    /**
     * Update an existing record.
     */
    @Update
    suspend fun updateRecord(record: AttendanceRecord)
    
    /**
     * Delete a record.
     */
    @Delete
    suspend fun deleteRecord(record: AttendanceRecord)
    
    /**
     * Delete all records for a subject.
     */
    @Query("DELETE FROM attendance_records WHERE subjectId = :subjectId")
    suspend fun deleteRecordsForSubject(subjectId: Long)
    
    /**
     * Get count of present days for a subject.
     */
    @Query("SELECT COUNT(*) FROM attendance_records WHERE subjectId = :subjectId AND wasPresent = 1")
    suspend fun getPresentCount(subjectId: Long): Int
    
    /**
     * Get count of absent days for a subject.
     */
    @Query("SELECT COUNT(*) FROM attendance_records WHERE subjectId = :subjectId AND wasPresent = 0")
    suspend fun getAbsentCount(subjectId: Long): Int
    
    /**
     * Get attendance streak (consecutive present days) for a subject.
     * Note: This is a simplified implementation that should be calculated in the domain layer
     * for more complex streak logic. Returns 0 for now as a placeholder.
     */
    @Query("""
        SELECT CASE 
            WHEN (SELECT wasPresent FROM attendance_records WHERE subjectId = :subjectId ORDER BY date DESC LIMIT 1) = 0 
            THEN 0
            ELSE (
                SELECT COUNT(*) 
                FROM attendance_records 
                WHERE subjectId = :subjectId 
                AND wasPresent = 1 
                AND date >= (
                    SELECT COALESCE(
                        (SELECT MAX(date) FROM attendance_records WHERE subjectId = :subjectId AND wasPresent = 0),
                        0
                    )
                )
            )
        END
    """)
    suspend fun getCurrentStreak(subjectId: Long): Int
    
    /**
     * Get last N attendance records for a subject.
     */
    @Query("SELECT * FROM attendance_records WHERE subjectId = :subjectId ORDER BY date DESC LIMIT :limit")
    fun getRecentRecords(subjectId: Long, limit: Int): Flow<List<AttendanceRecord>>
}
