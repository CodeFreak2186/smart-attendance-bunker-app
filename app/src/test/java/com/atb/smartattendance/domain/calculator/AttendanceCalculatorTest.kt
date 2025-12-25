package com.atb.smartattendance.domain.calculator

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for AttendanceCalculator.
 * Tests all core calculation functions.
 */
class AttendanceCalculatorTest {
    
    @Test
    fun `calculatePercentage returns 100 when no classes`() {
        val result = AttendanceCalculator.calculatePercentage(0, 0)
        assertEquals(100f, result, 0.01f)
    }
    
    @Test
    fun `calculatePercentage returns correct percentage`() {
        // 15/20 = 75%
        val result = AttendanceCalculator.calculatePercentage(15, 20)
        assertEquals(75f, result, 0.01f)
    }
    
    @Test
    fun `calculatePercentage handles 100 percent attendance`() {
        val result = AttendanceCalculator.calculatePercentage(20, 20)
        assertEquals(100f, result, 0.01f)
    }
    
    @Test
    fun `calculatePercentage handles 0 percent attendance`() {
        val result = AttendanceCalculator.calculatePercentage(0, 20)
        assertEquals(0f, result, 0.01f)
    }
    
    @Test
    fun `getStatus returns CRITICAL when below minimum`() {
        val result = AttendanceCalculator.getStatus(70f, 75f)
        assertEquals(com.atb.smartattendance.domain.model.AttendanceStatus.CRITICAL, result)
    }
    
    @Test
    fun `getStatus returns WARNING when at minimum`() {
        val result = AttendanceCalculator.getStatus(75f, 75f)
        assertEquals(com.atb.smartattendance.domain.model.AttendanceStatus.WARNING, result)
    }
    
    @Test
    fun `getStatus returns WARNING when within 5 percent of minimum`() {
        val result = AttendanceCalculator.getStatus(78f, 75f)
        assertEquals(com.atb.smartattendance.domain.model.AttendanceStatus.WARNING, result)
    }
    
    @Test
    fun `getStatus returns SAFE when well above minimum`() {
        val result = AttendanceCalculator.getStatus(85f, 75f)
        assertEquals(com.atb.smartattendance.domain.model.AttendanceStatus.SAFE, result)
    }
    
    @Test
    fun `percentageAfterBunking decreases correctly`() {
        // 15/20 = 75%, after bunking 1: 15/21 = 71.43%
        val result = AttendanceCalculator.percentageAfterBunking(15, 20, 1)
        assertEquals(71.43f, result, 0.01f)
    }
    
    @Test
    fun `percentageAfterAttending increases correctly`() {
        // 15/20 = 75%, after attending 1: 16/21 = 76.19%
        val result = AttendanceCalculator.percentageAfterAttending(15, 20, 1)
        assertEquals(76.19f, result, 0.01f)
    }
}
