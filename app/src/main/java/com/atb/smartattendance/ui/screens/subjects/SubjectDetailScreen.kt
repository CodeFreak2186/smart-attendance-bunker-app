package com.atb.smartattendance.ui.screens.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atb.smartattendance.domain.model.AttendanceStatus
import com.atb.smartattendance.ui.components.AttendanceCircle
import com.atb.smartattendance.ui.components.PredictionCard
import com.atb.smartattendance.ui.components.StatusChip
import com.atb.smartattendance.ui.theme.*

/**
 * Subject Detail screen with bunk predictions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    viewModel: SubjectDetailViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.subject?.name ?: "Subject Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    uiState.subject?.let { subject ->
                        IconButton(onClick = { onNavigateToEdit(subject.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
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
        } else if (uiState.subject != null && uiState.analysis != null && uiState.prediction != null) {
            val subject = uiState.subject!!
            val analysis = uiState.analysis!!
            val prediction = uiState.prediction!!
            
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Main Stats Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                StatusChip(status = analysis.status)
                            }
                            AttendanceCircle(
                                percentage = analysis.currentPercent,
                                status = analysis.status,
                                modifier = Modifier.size(100.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem("Attended", "${subject.attendedClasses}")
                            StatItem("Total", "${subject.totalClasses}")
                            StatItem("Required", "${subject.minAttendancePercent.toInt()}%")
                        }
                    }
                }
                
                // Quick Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.markPresent() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Present")
                    }
                    OutlinedButton(
                        onClick = { viewModel.markAbsent() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Absent")
                    }
                }
                
                // Bunk Prediction Section
                Text(
                    text = "Bunk Predictor",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                // Recommendation Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = when (analysis.status) {
                            AttendanceStatus.SAFE -> SafeGreenLight
                            AttendanceStatus.WARNING -> WarningAmberLight
                            AttendanceStatus.CRITICAL -> CriticalRedLight
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (analysis.status) {
                                AttendanceStatus.SAFE -> Icons.Default.CheckCircle
                                AttendanceStatus.WARNING -> Icons.Default.Warning
                                AttendanceStatus.CRITICAL -> Icons.Default.Error
                            },
                            contentDescription = null,
                            tint = when (analysis.status) {
                                AttendanceStatus.SAFE -> SafeGreen
                                AttendanceStatus.WARNING -> WarningAmber
                                AttendanceStatus.CRITICAL -> CriticalRed
                            },
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = prediction.recommendation,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                
                // Prediction Cards
                if (analysis.status != AttendanceStatus.CRITICAL) {
                    PredictionCard(
                        title = "Can Bunk",
                        value = "${prediction.maxSafeBunks}",
                        description = "classes while staying safe",
                        status = AttendanceStatus.SAFE
                    )
                }
                
                if (analysis.status == AttendanceStatus.CRITICAL) {
                    PredictionCard(
                        title = "Need to Attend",
                        value = "${prediction.attendNeeded}",
                        description = "consecutive classes to recover",
                        status = AttendanceStatus.CRITICAL
                    )
                }
                
                // Preview after bunking/attending
                Text(
                    text = "What If?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        prediction.percentAfterBunks.entries
                            .filter { it.key in 1..5 }
                            .forEach { (bunks, percent) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("After bunking $bunks class${if (bunks > 1) "es" else ""}")
                                    Text(
                                        text = "${String.format("%.1f", percent)}%",
                                        color = if (percent >= subject.minAttendancePercent) SafeGreen else CriticalRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (bunks < 5) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                    }
                }
            }
        }
    }
    
    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Subject?") },
            text = { Text("This will permanently delete ${uiState.subject?.name} and all its attendance records.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSubject()
                        showDeleteDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text("Delete", color = CriticalRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
