package com.atb.smartattendance.ui.screens.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atb.smartattendance.data.database.entities.Subject
import com.atb.smartattendance.data.repository.AttendanceRepository
import com.atb.smartattendance.domain.calculator.AttendanceCalculator
import com.atb.smartattendance.domain.calculator.BunkPredictor
import com.atb.smartattendance.domain.model.AttendanceAnalysis
import com.atb.smartattendance.domain.model.BunkPrediction
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for Subject List screen.
 */
class SubjectListViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SubjectListUiState())
    val uiState: StateFlow<SubjectListUiState> = _uiState.asStateFlow()
    
    init {
        loadSubjects()
    }
    
    private fun loadSubjects() {
        viewModelScope.launch {
            repository.allSubjects.collect { subjects ->
                val analyses = subjects.map { AttendanceCalculator.analyzeSubject(it) }
                _uiState.value = SubjectListUiState(
                    isLoading = false,
                    subjects = subjects,
                    analyses = analyses
                )
            }
        }
    }
    
    fun markPresent(subjectId: Long) {
        viewModelScope.launch {
            repository.quickMarkAttendance(subjectId, wasPresent = true)
        }
    }
    
    fun markAbsent(subjectId: Long) {
        viewModelScope.launch {
            repository.quickMarkAttendance(subjectId, wasPresent = false)
        }
    }
    
    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }
    
    class Factory(private val repository: AttendanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SubjectListViewModel(repository) as T
        }
    }
}

data class SubjectListUiState(
    val isLoading: Boolean = true,
    val subjects: List<Subject> = emptyList(),
    val analyses: List<AttendanceAnalysis> = emptyList()
)

/**
 * ViewModel for Subject Detail/Predictor screen.
 */
class SubjectDetailViewModel(
    private val repository: AttendanceRepository,
    private val subjectId: Long
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SubjectDetailUiState())
    val uiState: StateFlow<SubjectDetailUiState> = _uiState.asStateFlow()
    
    init {
        loadSubjectDetails()
    }
    
    private fun loadSubjectDetails() {
        viewModelScope.launch {
            repository.getSubjectById(subjectId).collect { subject ->
                if (subject != null) {
                    val analysis = AttendanceCalculator.analyzeSubject(subject)
                    val prediction = BunkPredictor.generatePrediction(
                        subject.attendedClasses,
                        subject.totalClasses,
                        subject.minAttendancePercent
                    )
                    
                    _uiState.value = SubjectDetailUiState(
                        isLoading = false,
                        subject = subject,
                        analysis = analysis,
                        prediction = prediction
                    )
                }
            }
        }
    }
    
    fun markPresent() {
        viewModelScope.launch {
            repository.quickMarkAttendance(subjectId, wasPresent = true)
        }
    }
    
    fun markAbsent() {
        viewModelScope.launch {
            repository.quickMarkAttendance(subjectId, wasPresent = false)
        }
    }
    
    fun updateSubject(subject: Subject) {
        viewModelScope.launch {
            repository.updateSubject(subject)
        }
    }
    
    fun deleteSubject() {
        viewModelScope.launch {
            repository.deleteSubjectById(subjectId)
        }
    }
    
    class Factory(
        private val repository: AttendanceRepository,
        private val subjectId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SubjectDetailViewModel(repository, subjectId) as T
        }
    }
}

data class SubjectDetailUiState(
    val isLoading: Boolean = true,
    val subject: Subject? = null,
    val analysis: AttendanceAnalysis? = null,
    val prediction: BunkPrediction? = null,
    val error: String? = null
)

/**
 * ViewModel for Add/Edit Subject screen.
 */
class AddEditSubjectViewModel(
    private val repository: AttendanceRepository,
    private val subjectId: Long? = null
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AddEditSubjectUiState())
    val uiState: StateFlow<AddEditSubjectUiState> = _uiState.asStateFlow()
    
    init {
        if (subjectId != null) {
            loadSubject(subjectId)
        }
    }
    
    private fun loadSubject(id: Long) {
        viewModelScope.launch {
            val subject = repository.getSubjectByIdOnce(id)
            if (subject != null) {
                _uiState.value = AddEditSubjectUiState(
                    isEditing = true,
                    name = subject.name,
                    totalClasses = subject.totalClasses.toString(),
                    attendedClasses = subject.attendedClasses.toString(),
                    minAttendance = subject.minAttendancePercent.toString(),
                    colorHex = subject.colorHex,
                    existingSubject = subject
                )
            }
        }
    }
    
    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }
    
    fun updateTotalClasses(value: String) {
        _uiState.update { it.copy(totalClasses = value) }
    }
    
    fun updateAttendedClasses(value: String) {
        _uiState.update { it.copy(attendedClasses = value) }
    }
    
    fun updateMinAttendance(value: String) {
        _uiState.update { it.copy(minAttendance = value) }
    }
    
    fun updateColor(hex: String) {
        _uiState.update { it.copy(colorHex = hex) }
    }
    
    fun save(onSuccess: () -> Unit) {
        val state = _uiState.value
        
        // Validation
        if (state.name.isBlank()) {
            _uiState.update { it.copy(nameError = "Name is required") }
            return
        }
        
        val total = state.totalClasses.toIntOrNull() ?: 0
        val attended = state.attendedClasses.toIntOrNull() ?: 0
        val minAtt = state.minAttendance.toFloatOrNull() ?: 75f
        
        if (attended > total) {
            _uiState.update { it.copy(attendedError = "Cannot exceed total classes") }
            return
        }
        
        viewModelScope.launch {
            val subject = Subject(
                id = state.existingSubject?.id ?: 0,
                name = state.name.trim(),
                totalClasses = total,
                attendedClasses = attended,
                minAttendancePercent = minAtt.coerceIn(0f, 100f),
                colorHex = state.colorHex,
                createdAt = state.existingSubject?.createdAt ?: System.currentTimeMillis()
            )
            
            if (state.isEditing) {
                repository.updateSubject(subject)
            } else {
                repository.insertSubject(subject)
            }
            
            onSuccess()
        }
    }
    
    class Factory(
        private val repository: AttendanceRepository,
        private val subjectId: Long? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddEditSubjectViewModel(repository, subjectId) as T
        }
    }
}

data class AddEditSubjectUiState(
    val isEditing: Boolean = false,
    val name: String = "",
    val totalClasses: String = "0",
    val attendedClasses: String = "0",
    val minAttendance: String = "75",
    val colorHex: String = "#6366F1",
    val existingSubject: Subject? = null,
    val nameError: String? = null,
    val attendedError: String? = null,
    val isSaving: Boolean = false
)
