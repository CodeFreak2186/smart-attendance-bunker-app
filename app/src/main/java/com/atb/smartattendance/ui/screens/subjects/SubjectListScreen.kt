package com.atb.smartattendance.ui.screens.subjects

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atb.smartattendance.ui.components.SubjectCard

/**
 * Subject List screen showing all subjects.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectListScreen(
    viewModel: SubjectListViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Subjects") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToAdd) {
                        Icon(Icons.Default.Add, contentDescription = "Add Subject")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.subjects.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No subjects added yet")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onNavigateToAdd) {
                        Text("Add Subject")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = modifier.padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.subjects, key = { it.id }) { subject ->
                    val analysis = uiState.analyses.find { it.subjectId == subject.id }
                    SubjectCard(
                        subjectName = subject.name,
                        attendedClasses = subject.attendedClasses,
                        totalClasses = subject.totalClasses,
                        percentage = subject.attendancePercent,
                        status = analysis?.status ?: com.atb.smartattendance.domain.model.AttendanceStatus.SAFE,
                        colorHex = subject.colorHex,
                        onClick = { onNavigateToDetail(subject.id) },
                        onMarkPresent = { viewModel.markPresent(subject.id) },
                        onMarkAbsent = { viewModel.markAbsent(subject.id) }
                    )
                }
            }
        }
    }
}
