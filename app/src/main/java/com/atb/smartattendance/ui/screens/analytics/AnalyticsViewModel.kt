package com.atb.smartattendance.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atb.smartattendance.data.database.entities.Subject
import com.atb.smartattendance.data.repository.AttendanceRepository
import com.atb.smartattendance.domain.calculator.AttendanceCalculator
import com.atb.smartattendance.domain.model.AttendanceAnalysis
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AnalyticsViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            repository.allSubjects.collect { subjects ->
                val analyses = subjects.map { AttendanceCalculator.analyzeSubject(it) }
                _uiState.value = AnalyticsUiState(
                    isLoading = false,
                    subjects = subjects,
                    analyses = analyses,
                    overallAttendance = if (subjects.isEmpty()) 100f else {
                        val total = subjects.sumOf { it.totalClasses }
                        val attended = subjects.sumOf { it.attendedClasses }
                        if (total == 0) 100f else (attended.toFloat() / total * 100f)
                    }
                )
            }
        }
    }
    
    class Factory(private val repository: AttendanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AnalyticsViewModel(repository) as T
        }
    }
}

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val subjects: List<Subject> = emptyList(),
    val analyses: List<AttendanceAnalysis> = emptyList(),
    val overallAttendance: Float = 100f
)
