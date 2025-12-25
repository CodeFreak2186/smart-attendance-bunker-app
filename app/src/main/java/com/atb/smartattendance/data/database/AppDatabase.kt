package com.atb.smartattendance.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.atb.smartattendance.data.database.dao.AttendanceDao
import com.atb.smartattendance.data.database.dao.SubjectDao
import com.atb.smartattendance.data.database.dao.TimetableDao
import com.atb.smartattendance.data.database.entities.AttendanceRecord
import com.atb.smartattendance.data.database.entities.Subject
import com.atb.smartattendance.data.database.entities.TimetableEntry

/**
 * Room Database for Smart Attendance app.
 * 
 * Manages all local data storage including subjects, attendance records,
 * and timetable entries.
 */
@Database(
    entities = [
        Subject::class,
        AttendanceRecord::class,
        TimetableEntry::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun subjectDao(): SubjectDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun timetableDao(): TimetableDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_attendance_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
