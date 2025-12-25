package com.atb.smartattendance.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a subject/course that the student is enrolled in.
 * 
 * @property id Auto-generated primary key
 * @property name Name of the subject (e.g., "Data Structures", "Mathematics")
 * @property totalClasses Total number of classes conducted so far
 * @property attendedClasses Number of classes the student has attended
 * @property minAttendancePercent Minimum required attendance percentage (default 75%)
 * @property createdAt Timestamp when the subject was added
 * @property colorHex Optional color for visual identification (e.g., "#FF5722")
 */
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val totalClasses: Int = 0,
    val attendedClasses: Int = 0,
    val minAttendancePercent: Float = 75f,
    val createdAt: Long = System.currentTimeMillis(),
    val colorHex: String = "#6200EE"
) {
    /**
     * Calculate current attendance percentage.
     * Returns 100% if no classes have been conducted yet.
     */
    val attendancePercent: Float
        get() = if (totalClasses == 0) 100f else (attendedClasses.toFloat() / totalClasses.toFloat()) * 100f

    /**
     * Check if attendance is above minimum required.
     */
    val isSafe: Boolean
        get() = attendancePercent >= minAttendancePercent

    /**
     * Check if attendance is in warning zone (within 5% of minimum).
     */
    val isWarning: Boolean
        get() = attendancePercent >= minAttendancePercent && attendancePercent < minAttendancePercent + 5f

    /**
     * Check if attendance is critically low (below minimum).
     */
    val isCritical: Boolean
        get() = attendancePercent < minAttendancePercent
}
