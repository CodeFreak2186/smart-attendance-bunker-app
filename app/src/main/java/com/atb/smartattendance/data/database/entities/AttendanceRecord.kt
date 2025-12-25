package com.atb.smartattendance.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a single attendance record for a specific class session.
 * 
 * @property id Auto-generated primary key
 * @property subjectId Foreign key reference to the Subject
 * @property date Date of the class (stored as epoch millis, normalized to midnight)
 * @property wasPresent Whether the student was present
 * @property note Optional note (e.g., "Medical leave", "Late arrival")
 * @property createdAt Timestamp when this record was created
 */
@Entity(
    tableName = "attendance_records",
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
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long,
    val date: Long,
    val wasPresent: Boolean,
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
