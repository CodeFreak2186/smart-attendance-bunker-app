package com.atb.smartattendance.data.database.dao

import androidx.room.*
import com.atb.smartattendance.data.database.entities.Subject
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Subject entity.
 * Provides all database operations for subjects.
 */
@Dao
interface SubjectDao {
    
    /**
     * Get all subjects ordered by name.
     */
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): Flow<List<Subject>>
    
    /**
     * Get all subjects ordered by attendance percentage (ascending - worst first).
     */
    @Query("SELECT * FROM subjects ORDER BY (CAST(attendedClasses AS REAL) / CASE WHEN totalClasses = 0 THEN 1 ELSE totalClasses END) ASC")
    fun getSubjectsByAttendance(): Flow<List<Subject>>
    
    /**
     * Get subjects that are below minimum attendance threshold.
     */
    @Query("SELECT * FROM subjects WHERE totalClasses > 0 AND (CAST(attendedClasses AS REAL) * 100 / totalClasses) < minAttendancePercent ORDER BY name ASC")
    fun getCriticalSubjects(): Flow<List<Subject>>
    
    /**
     * Get a single subject by ID.
     */
    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    fun getSubjectById(subjectId: Long): Flow<Subject?>
    
    /**
     * Get a single subject by ID (non-Flow for one-time queries).
     */
    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    suspend fun getSubjectByIdOnce(subjectId: Long): Subject?
    
    /**
     * Insert a new subject.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long
    
    /**
     * Update an existing subject.
     */
    @Update
    suspend fun updateSubject(subject: Subject)
    
    /**
     * Delete a subject.
     */
    @Delete
    suspend fun deleteSubject(subject: Subject)
    
    /**
     * Delete a subject by ID.
     */
    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubjectById(subjectId: Long)
    
    /**
     * Increment total classes for a subject.
     */
    @Query("UPDATE subjects SET totalClasses = totalClasses + 1 WHERE id = :subjectId")
    suspend fun incrementTotalClasses(subjectId: Long)
    
    /**
     * Increment attended classes for a subject.
     */
    @Query("UPDATE subjects SET attendedClasses = attendedClasses + 1 WHERE id = :subjectId")
    suspend fun incrementAttendedClasses(subjectId: Long)
    
    /**
     * Mark attendance: increment total and optionally attended.
     */
    @Transaction
    suspend fun markAttendance(subjectId: Long, wasPresent: Boolean) {
        incrementTotalClasses(subjectId)
        if (wasPresent) {
            incrementAttendedClasses(subjectId)
        }
    }
    
    /**
     * Get count of all subjects.
     */
    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun getSubjectCount(): Int
    
    /**
     * Calculate overall attendance across all subjects.
     */
    @Query("SELECT CASE WHEN SUM(totalClasses) = 0 THEN 100.0 ELSE (CAST(SUM(attendedClasses) AS REAL) * 100 / SUM(totalClasses)) END FROM subjects")
    suspend fun getOverallAttendancePercent(): Float
}
