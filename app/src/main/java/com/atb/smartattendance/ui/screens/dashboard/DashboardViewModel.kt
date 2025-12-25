package com.atb.smartattendance.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atb.smartattendance.data.database.entities.Subject
import com.atb.smartattendance.data.repository.AttendanceRepository
import com.atb.smartattendance.domain.calculator.AttendanceCalculator
import com.atb.smartattendance.domain.model.AttendanceAnalysis
import com.atb.smartattendance.domain.model.DashboardStats
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the Dashboard screen.
 * Manages dashboard state and subject operations.
 */
class DashboardViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {
    
    // UI State
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            repository.allSubjects.collect { subjects ->
                val stats = AttendanceCalculator.generateDashboardStats(subjects)
                val analyses = subjects.map { AttendanceCalculator.analyzeSubject(it) }
                
                _uiState.value = DashboardUiState(
                    isLoading = false,
                    subjects = subjects,
                    analyses = analyses,
                    stats = stats
                )
            }
        }
    }
    
    /**
     * Mark attendance for a subject (present).
     */
    fun markPresent(subjectId: Long) {
        viewModelScope.launch {
            repository.quickMarkAttendance(subjectId, wasPresent = true)
        }
    }
    
    /**
     * Mark attendance for a subject (absent).
     */
    fun markAbsent(subjectId: Long) {
        viewModelScope.launch {
            repository.quickMarkAttendance(subjectId, wasPresent = false)
        }
    }
    
    /**
     * Delete a subject.
     */
    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }
    
    /**
     * Factory for creating DashboardViewModel with dependencies.
     */
    class Factory(private val repository: AttendanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                return DashboardViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

/**
 * UI State for Dashboard screen.
 */
data class DashboardUiState(
    val isLoading: Boolean = true,
    val subjects: List<Subject> = emptyList(),
    val analyses: List<AttendanceAnalysis> = emptyList(),
    val stats: DashboardStats = DashboardStats(
        totalSubjects = 0,
        overallAttendance = 100f,
        safeCount = 0,
        warningCount = 0,
        criticalCount = 0,
        prioritySubjects = emptyList()
    ),
    val error: String? = null
)
