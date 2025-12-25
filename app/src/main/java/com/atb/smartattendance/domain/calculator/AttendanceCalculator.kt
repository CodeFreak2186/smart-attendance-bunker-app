package com.atb.smartattendance.domain.calculator

import com.atb.smartattendance.data.database.entities.Subject
import com.atb.smartattendance.domain.model.AttendanceAnalysis
import com.atb.smartattendance.domain.model.AttendanceStatus
import com.atb.smartattendance.domain.model.DashboardStats

/**
 * Core attendance calculation engine.
 * All methods are pure functions with no side effects.
 * Formulas are mathematically exact.
 */
object AttendanceCalculator {
    
    /**
     * Calculate attendance percentage.
     * 
     * Formula: (attended / total) * 100
     * 
     * @param attended Number of classes attended
     * @param total Total classes conducted
     * @return Attendance percentage (0-100). Returns 100 if no classes conducted.
     */
    fun calculatePercentage(attended: Int, total: Int): Float {
        if (total <= 0) return 100f
        return (attended.toFloat() / total.toFloat()) * 100f
    }
    
    /**
     * Determine attendance status based on current percentage and minimum required.
     * 
     * - SAFE: >= minRequired + 5%
     * - WARNING: >= minRequired but < minRequired + 5%
     * - CRITICAL: < minRequired
     */
    fun getStatus(currentPercent: Float, minRequired: Float): AttendanceStatus {
        return when {
            currentPercent < minRequired -> AttendanceStatus.CRITICAL
            currentPercent < minRequired + 5f -> AttendanceStatus.WARNING
            else -> AttendanceStatus.SAFE
        }
    }
    
    /**
     * Calculate percentage after attending future classes.
     * 
     * Formula: ((attended + futureAttends) / (total + futureClasses)) * 100
     */
    fun percentageAfterAttending(
        currentAttended: Int,
        currentTotal: Int,
        futureClasses: Int,
        futureAttends: Int = futureClasses
    ): Float {
        val newAttended = currentAttended + futureAttends
        val newTotal = currentTotal + futureClasses
        return calculatePercentage(newAttended, newTotal)
    }
    
    /**
     * Calculate percentage after bunking future classes.
     * 
     * @param bunkCount Number of classes to bunk (not attend)
     */
    fun percentageAfterBunking(
        currentAttended: Int,
        currentTotal: Int,
        bunkCount: Int
    ): Float {
        // Bunking means: total increases, attended stays same
        return calculatePercentage(currentAttended, currentTotal + bunkCount)
    }
    
    /**
     * Analyze a subject's attendance comprehensively.
     */
    fun analyzeSubject(subject: Subject): AttendanceAnalysis {
        val currentPercent = subject.attendancePercent
        val status = getStatus(currentPercent, subject.minAttendancePercent)
        
        return AttendanceAnalysis(
            subjectId = subject.id,
            subjectName = subject.name,
            totalClasses = subject.totalClasses,
            attendedClasses = subject.attendedClasses,
            currentPercent = currentPercent,
            minRequired = subject.minAttendancePercent,
            status = status,
            maxBunkable = BunkPredictor.maxBunkableClasses(
                subject.attendedClasses, 
                subject.totalClasses, 
                subject.minAttendancePercent
            ),
            classesToRecover = BunkPredictor.classesToRecover(
                subject.attendedClasses, 
                subject.totalClasses, 
                subject.minAttendancePercent
            ),
            percentAfterOneBunk = percentageAfterBunking(
                subject.attendedClasses, 
                subject.totalClasses, 
                1
            ),
            percentAfterOneAttend = percentageAfterAttending(
                subject.attendedClasses, 
                subject.totalClasses, 
                1
            )
        )
    }
    
    /**
     * Generate dashboard statistics from a list of subjects.
     */
    fun generateDashboardStats(subjects: List<Subject>): DashboardStats {
        val analyses = subjects.map { analyzeSubject(it) }
        
        val totalAttended = subjects.sumOf { it.attendedClasses }
        val totalClasses = subjects.sumOf { it.totalClasses }
        val overallAttendance = calculatePercentage(totalAttended, totalClasses)
        
        val safeCount = analyses.count { it.status == AttendanceStatus.SAFE }
        val warningCount = analyses.count { it.status == AttendanceStatus.WARNING }
        val criticalCount = analyses.count { it.status == AttendanceStatus.CRITICAL }
        
        // Priority subjects: critical first, then warning, then by lowest attendance
        val prioritySubjects = analyses
            .sortedWith(
                compareBy<AttendanceAnalysis> { 
                    when (it.status) {
                        AttendanceStatus.CRITICAL -> 0
                        AttendanceStatus.WARNING -> 1
                        AttendanceStatus.SAFE -> 2
                    }
                }.thenBy { it.currentPercent }
            )
            .take(5)
        
        return DashboardStats(
            totalSubjects = subjects.size,
            overallAttendance = overallAttendance,
            safeCount = safeCount,
            warningCount = warningCount,
            criticalCount = criticalCount,
            prioritySubjects = prioritySubjects
        )
    }
}
