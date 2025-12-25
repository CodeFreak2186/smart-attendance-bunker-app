package com.atb.smartattendance.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a timetable entry for a recurring class.
 * 
 * @property id Auto-generated primary key
 * @property subjectId Foreign key reference to the Subject
 * @property dayOfWeek Day of week (0 = Sunday, 1 = Monday, ..., 6 = Saturday)
 * @property startTime Start time in HH:mm format (24-hour)
 * @property endTime End time in HH:mm format (24-hour)
 * @property roomNumber Optional room/location information
 * @property isReminderEnabled Whether to send reminder notification
 * @property reminderMinutesBefore Minutes before class to send reminder
 */
@Entity(
    tableName = "timetable_entries",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["subjectId"])]
)
data class TimetableEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val roomNumber: String? = null,
    val isReminderEnabled: Boolean = true,
    val reminderMinutesBefore: Int = 15
) {
    companion object {
        val DAY_NAMES = listOf(
            "Sunday", "Monday", "Tuesday", "Wednesday", 
            "Thursday", "Friday", "Saturday"
        )
        
        val DAY_SHORT_NAMES = listOf(
            "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
        )
    }
    
    val dayName: String
        get() = DAY_NAMES.getOrElse(dayOfWeek) { "Unknown" }
    
    val dayShortName: String
        get() = DAY_SHORT_NAMES.getOrElse(dayOfWeek) { "?" }
}
