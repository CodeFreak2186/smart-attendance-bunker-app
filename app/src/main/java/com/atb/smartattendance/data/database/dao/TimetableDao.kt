package com.atb.smartattendance.data.database.dao

import androidx.room.*
import com.atb.smartattendance.data.database.entities.TimetableEntry
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for TimetableEntry entity.
 * Provides operations for managing the weekly class schedule.
 */
@Dao
interface TimetableDao {
    
    /**
     * Get all timetable entries ordered by day and time.
     */
    @Query("SELECT * FROM timetable_entries ORDER BY dayOfWeek, startTime")
    fun getAllEntries(): Flow<List<TimetableEntry>>
    
    /**
     * Get timetable entries for a specific day.
     */
    @Query("SELECT * FROM timetable_entries WHERE dayOfWeek = :dayOfWeek ORDER BY startTime")
    fun getEntriesForDay(dayOfWeek: Int): Flow<List<TimetableEntry>>
    
    /**
     * Get timetable entries for a specific subject.
     */
    @Query("SELECT * FROM timetable_entries WHERE subjectId = :subjectId ORDER BY dayOfWeek, startTime")
    fun getEntriesForSubject(subjectId: Long): Flow<List<TimetableEntry>>
    
    /**
     * Get a single entry by ID.
     */
    @Query("SELECT * FROM timetable_entries WHERE id = :entryId")
    suspend fun getEntryById(entryId: Long): TimetableEntry?
    
    /**
     * Get today's classes (non-Flow for WorkManager).
     */
    @Query("SELECT * FROM timetable_entries WHERE dayOfWeek = :dayOfWeek ORDER BY startTime")
    suspend fun getEntriesForDayOnce(dayOfWeek: Int): List<TimetableEntry>
    
    /**
     * Get entries with reminders enabled.
     */
    @Query("SELECT * FROM timetable_entries WHERE isReminderEnabled = 1 ORDER BY dayOfWeek, startTime")
    fun getEntriesWithReminders(): Flow<List<TimetableEntry>>
    
    /**
     * Insert a new timetable entry.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: TimetableEntry): Long
    
    /**
     * Insert multiple timetable entries.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<TimetableEntry>)
    
    /**
     * Update an existing entry.
     */
    @Update
    suspend fun updateEntry(entry: TimetableEntry)
    
    /**
     * Delete an entry.
     */
    @Delete
    suspend fun deleteEntry(entry: TimetableEntry)
    
    /**
     * Delete all entries for a subject.
     */
    @Query("DELETE FROM timetable_entries WHERE subjectId = :subjectId")
    suspend fun deleteEntriesForSubject(subjectId: Long)
    
    /**
     * Count classes per week for a subject.
     */
    @Query("SELECT COUNT(*) FROM timetable_entries WHERE subjectId = :subjectId")
    suspend fun getWeeklyClassCount(subjectId: Long): Int
    
    /**
     * Get total classes per week.
     */
    @Query("SELECT COUNT(*) FROM timetable_entries")
    suspend fun getTotalWeeklyClasses(): Int
}
