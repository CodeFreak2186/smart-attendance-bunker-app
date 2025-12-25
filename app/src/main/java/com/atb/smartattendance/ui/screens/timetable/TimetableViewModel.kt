package com.atb.smartattendance.ui.screens.timetable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atb.smartattendance.data.database.entities.Subject
import com.atb.smartattendance.data.database.entities.TimetableEntry
import com.atb.smartattendance.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class TimetableViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TimetableUiState())
    val uiState: StateFlow<TimetableUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            combine(
                repository.allTimetableEntries,
                repository.allSubjects
            ) { entries, subjects ->
                TimetableUiState(
                    isLoading = false,
                    entries = entries,
                    subjects = subjects,
                    selectedDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    fun selectDay(day: Int) {
        _uiState.update { it.copy(selectedDay = day) }
    }
    
    fun addEntry(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.insertTimetableEntry(entry)
        }
    }
    
    fun deleteEntry(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.deleteTimetableEntry(entry)
        }
    }
    
    class Factory(private val repository: AttendanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TimetableViewModel(repository) as T
        }
    }
}

data class TimetableUiState(
    val isLoading: Boolean = true,
    val entries: List<TimetableEntry> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val selectedDay: Int = 1 // Monday
)
