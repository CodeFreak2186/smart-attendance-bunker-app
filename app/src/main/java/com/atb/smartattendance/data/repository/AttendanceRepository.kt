package com.atb.smartattendance.data.repository

import com.atb.smartattendance.data.database.dao.AttendanceDao
import com.atb.smartattendance.data.database.dao.SubjectDao
import com.atb.smartattendance.data.database.dao.TimetableDao
import com.atb.smartattendance.data.database.entities.AttendanceRecord
import com.atb.smartattendance.data.database.entities.Subject
import com.atb.smartattendance.data.database.entities.TimetableEntry
import kotlinx.coroutines.flow.Flow

/**
 * Repository that acts as a single source of truth for attendance data.
 * Abstracts the data sources from the rest of the app.
 */
class AttendanceRepository(
    private val subjectDao: SubjectDao,
    private val attendanceDao: AttendanceDao,
    private val timetableDao: TimetableDao
) {
    // ==================== Subject Operations ====================
    
    val allSubjects: Flow<List<Subject>> = subjectDao.getAllSubjects()
    
    val subjectsByAttendance: Flow<List<Subject>> = subjectDao.getSubjectsByAttendance()
    
    val criticalSubjects: Flow<List<Subject>> = subjectDao.getCriticalSubjects()
    
    fun getSubjectById(id: Long): Flow<Subject?> = subjectDao.getSubjectById(id)
    
    suspend fun getSubjectByIdOnce(id: Long): Subject? = subjectDao.getSubjectByIdOnce(id)
    
    suspend fun insertSubject(subject: Subject): Long = subjectDao.insertSubject(subject)
    
    suspend fun updateSubject(subject: Subject) = subjectDao.updateSubject(subject)
    
    suspend fun deleteSubject(subject: Subject) = subjectDao.deleteSubject(subject)
    
    suspend fun deleteSubjectById(id: Long) = subjectDao.deleteSubjectById(id)
    
    suspend fun getOverallAttendance(): Float = subjectDao.getOverallAttendancePercent()
    
    suspend fun getSubjectCount(): Int = subjectDao.getSubjectCount()
    
    // ==================== Attendance Operations ====================
    
    /**
     * Mark attendance for a subject.
     * Updates subject totals and creates a detailed record.
     */
    suspend fun markAttendance(
        subjectId: Long,
        wasPresent: Boolean,
        date: Long = normalizeToMidnight(System.currentTimeMillis()),
        note: String? = null
    ) {
        // Update subject totals
        subjectDao.markAttendance(subjectId, wasPresent)
        
        // Create detailed record
        val record = AttendanceRecord(
            subjectId = subjectId,
            date = date,
            wasPresent = wasPresent,
            note = note
        )
        attendanceDao.insertRecord(record)
    }
    
    /**
     * Quick mark: increment classes without creating detailed records.
     * Useful for bulk updates.
     */
    suspend fun quickMarkAttendance(subjectId: Long, wasPresent: Boolean) {
        subjectDao.markAttendance(subjectId, wasPresent)
    }
    
    fun getRecordsForSubject(subjectId: Long): Flow<List<AttendanceRecord>> =
        attendanceDao.getRecordsForSubject(subjectId)
    
    fun getRecentRecords(subjectId: Long, limit: Int = 30): Flow<List<AttendanceRecord>> =
        attendanceDao.getRecentRecords(subjectId, limit)
    
    suspend fun getRecordForDate(subjectId: Long, date: Long): AttendanceRecord? =
        attendanceDao.getRecordForSubjectOnDate(subjectId, normalizeToMidnight(date))
    
    suspend fun updateRecord(record: AttendanceRecord) = attendanceDao.updateRecord(record)
    
    suspend fun deleteRecord(record: AttendanceRecord) = attendanceDao.deleteRecord(record)
    
    // ==================== Timetable Operations ====================
    
    val allTimetableEntries: Flow<List<TimetableEntry>> = timetableDao.getAllEntries()
    
    fun getEntriesForDay(dayOfWeek: Int): Flow<List<TimetableEntry>> =
        timetableDao.getEntriesForDay(dayOfWeek)
    
    fun getEntriesForSubject(subjectId: Long): Flow<List<TimetableEntry>> =
        timetableDao.getEntriesForSubject(subjectId)
    
    suspend fun getEntriesForDayOnce(dayOfWeek: Int): List<TimetableEntry> =
        timetableDao.getEntriesForDayOnce(dayOfWeek)
    
    suspend fun insertTimetableEntry(entry: TimetableEntry): Long =
        timetableDao.insertEntry(entry)
    
    suspend fun updateTimetableEntry(entry: TimetableEntry) =
        timetableDao.updateEntry(entry)
    
    suspend fun deleteTimetableEntry(entry: TimetableEntry) =
        timetableDao.deleteEntry(entry)
    
    suspend fun getWeeklyClassCount(subjectId: Long): Int =
        timetableDao.getWeeklyClassCount(subjectId)
    
    // ==================== Utility Functions ====================
    
    /**
     * Normalize a timestamp to midnight of that day.
     * This ensures consistent date comparisons.
     */
    private fun normalizeToMidnight(timestamp: Long): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    companion object {
        @Volatile
        private var INSTANCE: AttendanceRepository? = null
        
        fun getInstance(
            subjectDao: SubjectDao,
            attendanceDao: AttendanceDao,
            timetableDao: TimetableDao
        ): AttendanceRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = AttendanceRepository(subjectDao, attendanceDao, timetableDao)
                INSTANCE = instance
                instance
            }
        }
    }
}
