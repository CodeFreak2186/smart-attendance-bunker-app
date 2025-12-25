package com.atb.smartattendance.ui.screens.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.atb.smartattendance.ui.theme.ChartColors

/**
 * Add/Edit Subject screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSubjectScreen(
    viewModel: AddEditSubjectViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditing) "Edit Subject" else "Add Subject") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.save(onNavigateBack) },
                        enabled = uiState.name.isNotBlank()
                    ) {
                        Text("Save")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Subject Name
            OutlinedTextField(
                value = uiState.name,
                onValueChange = { viewModel.updateName(it) },
                label = { Text("Subject Name") },
                placeholder = { Text("e.g., Data Structures") },
                isError = uiState.nameError != null,
                supportingText = uiState.nameError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            // Color Picker
            Text(
                text = "Color",
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val colors = listOf(
                    "#6366F1", "#8B5CF6", "#EC4899", "#EF4444",
                    "#F97316", "#F59E0B", "#10B981", "#14B8A6"
                )
                colors.forEach { hex ->
                    val color = Color(android.graphics.Color.parseColor(hex))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (uiState.colorHex == hex) 3.dp else 0.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                            .clickable { viewModel.updateColor(hex) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Classes Section
            Text(
                text = "Current Attendance",
                style = MaterialTheme.typography.titleMedium
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.totalClasses,
                    onValueChange = { viewModel.updateTotalClasses(it.filter { c -> c.isDigit() }) },
                    label = { Text("Total Classes") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = uiState.attendedClasses,
                    onValueChange = { viewModel.updateAttendedClasses(it.filter { c -> c.isDigit() }) },
                    label = { Text("Attended") },
                    isError = uiState.attendedError != null,
                    supportingText = uiState.attendedError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Minimum Attendance
            OutlinedTextField(
                value = uiState.minAttendance,
                onValueChange = { viewModel.updateMinAttendance(it.filter { c -> c.isDigit() || c == '.' }) },
                label = { Text("Minimum Required (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                trailingIcon = { Text("%") },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Preview Card
            val total = uiState.totalClasses.toIntOrNull() ?: 0
            val attended = uiState.attendedClasses.toIntOrNull() ?: 0
            val percentage = if (total > 0) (attended.toFloat() / total * 100) else 100f
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Preview",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${String.format("%.1f", percentage)}%",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "$attended / $total classes",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
