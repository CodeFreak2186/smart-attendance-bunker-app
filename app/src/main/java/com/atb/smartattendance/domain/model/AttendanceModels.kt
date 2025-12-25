package com.atb.smartattendance.domain.model

/**
 * Represents the attendance status level for a subject.
 */
enum class AttendanceStatus {
    /**
     * Attendance is above minimum + 5% buffer.
     * Student has room to bunk safely.
     */
    SAFE,
    
    /**
     * Attendance is at or slightly above minimum (within 5%).
     * Student should be cautious about bunking.
     */
    WARNING,
    
    /**
     * Attendance is below minimum required.
     * Student needs to attend classes to recover.
     */
    CRITICAL
}

/**
 * Complete attendance analysis for a subject.
 */
data class AttendanceAnalysis(
    val subjectId: Long,
    val subjectName: String,
    val totalClasses: Int,
    val attendedClasses: Int,
    val currentPercent: Float,
    val minRequired: Float,
    val status: AttendanceStatus,
    val maxBunkable: Int,
    val classesToRecover: Int,
    val percentAfterOneBunk: Float,
    val percentAfterOneAttend: Float
)

/**
 * Result of a future attendance simulation.
 */
data class SimulationResult(
    val finalPercent: Float,
    val finalAttended: Int,
    val finalTotal: Int,
    val status: AttendanceStatus,
    val meetsMinimum: Boolean,
    val surplusOrDeficit: Float
)

/**
 * Prediction details for bunk planning.
 */
data class BunkPrediction(
    val maxSafeBunks: Int,
    val percentAfterBunks: Map<Int, Float>, // bunks count -> resulting percentage
    val attendNeeded: Int,
    val percentAfterAttends: Map<Int, Float>, // attends count -> resulting percentage
    val recommendation: String
)

/**
 * Overall dashboard stats.
 */
data class DashboardStats(
    val totalSubjects: Int,
    val overallAttendance: Float,
    val safeCount: Int,
    val warningCount: Int,
    val criticalCount: Int,
    val prioritySubjects: List<AttendanceAnalysis>
)
