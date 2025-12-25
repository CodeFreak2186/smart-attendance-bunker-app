package com.atb.smartattendance.domain.calculator

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for BunkPredictor.
 * Validates all bunk prediction formulas.
 */
class BunkPredictorTest {
    
    // ==================== maxBunkableClasses Tests ====================
    
    @Test
    fun `maxBunkableClasses returns 0 when already at minimum`() {
        // 15/20 = 75%, at exactly 75% threshold
        val result = BunkPredictor.maxBunkableClasses(15, 20, 75f)
        assertEquals(0, result)
    }
    
    @Test
    fun `maxBunkableClasses returns 0 when below minimum`() {
        // 14/20 = 70%, below 75%
        val result = BunkPredictor.maxBunkableClasses(14, 20, 75f)
        assertEquals(0, result)
    }
    
    @Test
    fun `maxBunkableClasses calculates correctly when above minimum`() {
        // 18/20 = 90%
        // To stay at 75%: 18/maxTotal = 0.75
        // maxTotal = 18/0.75 = 24
        // Bunkable = 24 - 20 = 4
        val result = BunkPredictor.maxBunkableClasses(18, 20, 75f)
        assertEquals(4, result)
    }
    
    @Test
    fun `maxBunkableClasses returns 0 for zero total classes`() {
        val result = BunkPredictor.maxBunkableClasses(0, 0, 75f)
        assertEquals(0, result)
    }
    
    @Test
    fun `maxBunkableClasses handles perfect attendance`() {
        // 20/20 = 100%
        // To stay at 75%: 20/maxTotal = 0.75
        // maxTotal = 20/0.75 = 26.67
        // Bunkable = floor(26.67) - 20 = 6
        val result = BunkPredictor.maxBunkableClasses(20, 20, 75f)
        assertEquals(6, result)
    }
    
    // ==================== classesToRecover Tests ====================
    
    @Test
    fun `classesToRecover returns 0 when already at minimum`() {
        // 15/20 = 75%, already at 75%
        val result = BunkPredictor.classesToRecover(15, 20, 75f)
        assertEquals(0, result)
    }
    
    @Test
    fun `classesToRecover returns 0 when above minimum`() {
        // 18/20 = 90%, above 75%
        val result = BunkPredictor.classesToRecover(18, 20, 75f)
        assertEquals(0, result)
    }
    
    @Test
    fun `classesToRecover calculates correctly when below minimum`() {
        // 14/20 = 70%, need to reach 75%
        // (14+x)/(20+x) = 0.75
        // 14 + x = 0.75 * (20 + x)
        // 14 + x = 15 + 0.75x
        // 0.25x = 1
        // x = 4
        val result = BunkPredictor.classesToRecover(14, 20, 75f)
        assertEquals(4, result)
    }
    
    @Test
    fun `classesToRecover handles edge case of 0 attended`() {
        // 0/10 = 0%, need to reach 75%
        // x/(10+x) = 0.75
        // x = 0.75 * (10 + x)
        // x = 7.5 + 0.75x
        // 0.25x = 7.5
        // x = 30
        val result = BunkPredictor.classesToRecover(0, 10, 75f)
        assertEquals(30, result)
    }
    
    // ==================== simulateFuture Tests ====================
    
    @Test
    fun `simulateFuture correctly simulates attending all future classes`() {
        // Current: 15/20, Future: 5 classes, 0 bunks
        // Final: 20/25 = 80%
        val result = BunkPredictor.simulateFuture(15, 20, 5, 0, 75f)
        assertEquals(80f, result.finalPercent, 0.01f)
        assertEquals(20, result.finalAttended)
        assertEquals(25, result.finalTotal)
        assertTrue(result.meetsMinimum)
    }
    
    @Test
    fun `simulateFuture correctly simulates bunking all future classes`() {
        // Current: 15/20, Future: 5 classes, 5 bunks
        // Final: 15/25 = 60%
        val result = BunkPredictor.simulateFuture(15, 20, 5, 5, 75f)
        assertEquals(60f, result.finalPercent, 0.01f)
        assertEquals(15, result.finalAttended)
        assertEquals(25, result.finalTotal)
        assertFalse(result.meetsMinimum)
    }
    
    @Test
    fun `simulateFuture handles mixed scenario`() {
        // Current: 18/20, Future: 10 classes, 3 bunks
        // Attends: 10 - 3 = 7
        // Final: 25/30 = 83.33%
        val result = BunkPredictor.simulateFuture(18, 20, 10, 3, 75f)
        assertEquals(83.33f, result.finalPercent, 0.01f)
        assertEquals(25, result.finalAttended)
        assertEquals(30, result.finalTotal)
    }
    
    // ==================== Verification of Formula Accuracy ====================
    
    @Test
    fun `formula verification - bunk then verify remaining percentage`() {
        // Start: 18/20 = 90%
        // Bunk 4 classes: 18/24 = 75%
        val maxBunks = BunkPredictor.maxBunkableClasses(18, 20, 75f)
        assertEquals(4, maxBunks)
        
        // Verify the percentage after bunking max
        val percentAfter = AttendanceCalculator.percentageAfterBunking(18, 20, maxBunks)
        assertTrue(percentAfter >= 75f)
        
        // Verify that bunking one more would go below
        val percentIfBunkMore = AttendanceCalculator.percentageAfterBunking(18, 20, maxBunks + 1)
        assertTrue(percentIfBunkMore < 75f)
    }
    
    @Test
    fun `formula verification - recover then verify reached minimum`() {
        // Start: 14/20 = 70%
        val classesNeeded = BunkPredictor.classesToRecover(14, 20, 75f)
        assertEquals(4, classesNeeded)
        
        // Verify the percentage after attending those classes
        val percentAfter = AttendanceCalculator.percentageAfterAttending(14, 20, classesNeeded)
        assertTrue(percentAfter >= 75f)
    }
}
