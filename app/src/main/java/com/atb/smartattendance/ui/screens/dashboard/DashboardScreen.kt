package com.atb.smartattendance.ui.screens.dashboard

import androidx.compose.animation.*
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
import com.atb.smartattendance.domain.model.AttendanceStatus
import com.atb.smartattendance.ui.components.*
import com.atb.smartattendance.ui.theme.*

/**
 * Dashboard screen - Main entry point showing attendance overview.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToSubjects: () -> Unit,
    onNavigateToAddSubject: () -> Unit,
    onNavigateToSubjectDetail: (Long) -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToTimetable: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Smart Attendance",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Track • Predict • Succeed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddSubject,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Subject") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { paddingValues ->
        
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Overall Stats Cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            title = "Overall",
                            value = "${uiState.stats.overallAttendance.toInt()}%",
                            subtitle = "${uiState.stats.totalSubjects} subjects",
                            icon = Icons.Default.School,
                            gradient = GradientPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .height(120.dp)
                        )
                        StatCard(
                            title = "Needing Attention",
                            value = "${uiState.stats.criticalCount + uiState.stats.warningCount}",
                            subtitle = "${uiState.stats.criticalCount} critical",
                            icon = Icons.Default.Warning,
                            gradient = if (uiState.stats.criticalCount > 0) GradientDanger else GradientWarning,
                            modifier = Modifier
                                .weight(1f)
                                .height(120.dp)
                        )
                    }
                }
                
                // Quick Actions
                item {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.Default.List,
                            label = "All Subjects",
                            onClick = onNavigateToSubjects,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Default.Analytics,
                            label = "Analytics",
                            onClick = onNavigateToAnalytics,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Default.Schedule,
                            label = "Timetable",
                            onClick = onNavigateToTimetable,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                // Priority Subjects Section
                if (uiState.stats.prioritySubjects.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Priority Subjects",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(onClick = onNavigateToSubjects) {
                                Text("View All")
                            }
                        }
                    }
                    
                    items(
                        items = uiState.stats.prioritySubjects.take(3),
                        key = { it.subjectId }
                    ) { analysis ->
                        val subject = uiState.subjects.find { it.id == analysis.subjectId }
                        if (subject != null) {
                            SubjectCard(
                                subjectName = subject.name,
                                attendedClasses = subject.attendedClasses,
                                totalClasses = subject.totalClasses,
                                percentage = analysis.currentPercent,
                                status = analysis.status,
                                colorHex = subject.colorHex,
                                onClick = { onNavigateToSubjectDetail(subject.id) },
                                onMarkPresent = { viewModel.markPresent(subject.id) },
                                onMarkAbsent = { viewModel.markAbsent(subject.id) }
                            )
                        }
                    }
                }
                
                // Empty State
                if (uiState.subjects.isEmpty()) {
                    item {
                        EmptyStateCard(
                            onAddSubject = onNavigateToAddSubject
                        )
                    }
                }
                
                // Bottom spacing for FAB
                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.height(80.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EmptyStateCard(
    onAddSubject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No Subjects Yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Add your first subject to start tracking attendance",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onAddSubject) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Subject")
            }
        }
    }
}
