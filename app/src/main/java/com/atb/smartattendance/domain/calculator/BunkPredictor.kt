package com.atb.smartattendance.domain.calculator

import com.atb.smartattendance.domain.model.AttendanceStatus
import com.atb.smartattendance.domain.model.BunkPrediction
import com.atb.smartattendance.domain.model.SimulationResult
import kotlin.math.ceil
import kotlin.math.max

/**
 * Smart bunk prediction and recovery calculator.
 * All formulas are mathematically derived and exact.
 */
object BunkPredictor {
    
    /**
     * Calculate the maximum number of future classes that can be bunked
     * while staying at or above the minimum required attendance.
     * 
     * ## Formula Derivation
     * 
     * Let:
     * - A = attended classes
     * - T = total classes
     * - M = minimum attendance percentage (as fraction, e.g., 0.75)
     * - x = number of future classes to bunk
     * 
     * After bunking x classes:
     * - New attended = A (unchanged)
     * - New total = T + x
     * 
     * Condition: A / (T + x) >= M
     * 
     * Solving for x:
     * A >= M * (T + x)
     * A >= M*T + M*x
     * A - M*T >= M*x
     * (A - M*T) / M >= x
     * x <= (A - M*T) / M
     * x <= A/M - T
     * 
     * Simplifying with percentage:
     * x <= (A * 100) / minPercent - T
     * 
     * @param attended Current attended classes
     * @param total Current total classes
     * @param minPercent Minimum required attendance percentage (e.g., 75)
     * @return Maximum number of classes that can be bunked safely
     */
    fun maxBunkableClasses(attended: Int, total: Int, minPercent: Float): Int {
        if (minPercent <= 0f) return Int.MAX_VALUE
        if (total == 0) return 0 // Can't bunk if no classes yet
        
        // Current percentage check
        val currentPercent = AttendanceCalculator.calculatePercentage(attended, total)
        if (currentPercent < minPercent) return 0 // Already below minimum
        
        // Calculate max total classes possible while maintaining min attendance
        // attended / maxTotal = minPercent / 100
        // maxTotal = attended * 100 / minPercent
        val maxTotal = (attended * 100f) / minPercent
        
        // Bunkable = maxTotal - currentTotal
        val bunkable = (maxTotal - total).toInt()
        
        return max(0, bunkable)
    }
    
    /**
     * Calculate the minimum number of consecutive classes that must be attended
     * to reach the minimum required attendance.
     * 
     * ## Formula Derivation
     * 
     * Let:
     * - A = attended classes
     * - T = total classes
     * - M = minimum attendance percentage (as fraction)
     * - x = number of future classes to attend
     * 
     * After attending x classes:
     * - New attended = A + x
     * - New total = T + x
     * 
     * Condition: (A + x) / (T + x) >= M
     * 
     * Solving for x:
     * A + x >= M * (T + x)
     * A + x >= M*T + M*x
     * x - M*x >= M*T - A
     * x(1 - M) >= M*T - A
     * x >= (M*T - A) / (1 - M)
     * 
     * With percentage:
     * x >= (minPercent * T - A * 100) / (100 - minPercent)
     * 
     * @return Minimum classes to attend, or 0 if already at or above minimum
     */
    fun classesToRecover(attended: Int, total: Int, minPercent: Float): Int {
        if (total == 0) return 0
        
        val currentPercent = AttendanceCalculator.calculatePercentage(attended, total)
        if (currentPercent >= minPercent) return 0 // Already at or above minimum
        
        if (minPercent >= 100f) return Int.MAX_VALUE // Impossible to reach 100%
        
        // x >= (minPercent * T - A * 100) / (100 - minPercent)
        val numerator = (minPercent * total) - (attended * 100f)
        val denominator = 100f - minPercent
        
        val classesNeeded = ceil(numerator / denominator).toInt()
        return max(0, classesNeeded)
    }
    
    /**
     * Calculate how many classes need to be attended to reach a target percentage.
     * 
     * Formula: (A + x) / (T + x) = target/100
     * Solving: x = (target*T - A*100) / (100 - target)
     */
    fun classesToReachTarget(attended: Int, total: Int, targetPercent: Float): Int {
        if (total == 0) return 0
        
        val currentPercent = AttendanceCalculator.calculatePercentage(attended, total)
        if (currentPercent >= targetPercent) return 0
        
        if (targetPercent >= 100f) return Int.MAX_VALUE
        
        val numerator = (targetPercent * total) - (attended * 100f)
        val denominator = 100f - targetPercent
        
        return max(0, ceil(numerator / denominator).toInt())
    }
    
    /**
     * Simulate future attendance based on planned bunks.
     */
    fun simulateFuture(
        currentAttended: Int,
        currentTotal: Int,
        futureClasses: Int,
        plannedBunks: Int,
        minPercent: Float
    ): SimulationResult {
        val futureAttends = futureClasses - plannedBunks
        val finalAttended = currentAttended + max(0, futureAttends)
        val finalTotal = currentTotal + futureClasses
        val finalPercent = AttendanceCalculator.calculatePercentage(finalAttended, finalTotal)
        val status = AttendanceCalculator.getStatus(finalPercent, minPercent)
        
        return SimulationResult(
            finalPercent = finalPercent,
            finalAttended = finalAttended,
            finalTotal = finalTotal,
            status = status,
            meetsMinimum = finalPercent >= minPercent,
            surplusOrDeficit = finalPercent - minPercent
        )
    }
    
    /**
     * Generate comprehensive bunk prediction with recommendations.
     */
    fun generatePrediction(
        attended: Int,
        total: Int,
        minPercent: Float
    ): BunkPrediction {
        val maxBunks = maxBunkableClasses(attended, total, minPercent)
        val classesNeeded = classesToRecover(attended, total, minPercent)
        
        // Calculate percentage after each bunk (up to 10 bunks)
        val bunksMap = (0..minOf(maxBunks + 2, 10)).associateWith { bunks ->
            AttendanceCalculator.percentageAfterBunking(attended, total, bunks)
        }
        
        // Calculate percentage after each attendance (up to 10)
        val attendsMap = (0..minOf(classesNeeded + 3, 10)).associateWith { attends ->
            AttendanceCalculator.percentageAfterAttending(attended, total, attends)
        }
        
        // Generate recommendation
        val currentPercent = AttendanceCalculator.calculatePercentage(attended, total)
        val recommendation = when {
            total == 0 -> "Start attending classes to build your attendance record."
            currentPercent < minPercent -> 
                "⚠️ Critical: Attend next $classesNeeded classes to reach ${minPercent.toInt()}%."
            maxBunks == 0 -> 
                "⚠️ Warning: You cannot bunk any classes. Attend to build buffer."
            maxBunks <= 2 -> 
                "⚡ Caution: You can safely bunk only $maxBunks class${if (maxBunks > 1) "es" else ""}."
            else -> 
                "✅ Safe: You can bunk up to $maxBunks classes while staying above ${minPercent.toInt()}%."
        }
        
        return BunkPrediction(
            maxSafeBunks = maxBunks,
            percentAfterBunks = bunksMap,
            attendNeeded = classesNeeded,
            percentAfterAttends = attendsMap,
            recommendation = recommendation
        )
    }
}
