package com.atb.smartattendance.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atb.smartattendance.domain.model.AttendanceStatus
import com.atb.smartattendance.ui.theme.*

/**
 * Status indicator chip showing attendance status.
 */
@Composable
fun StatusChip(
    status: AttendanceStatus,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, text, icon) = when (status) {
        AttendanceStatus.SAFE -> listOf(SafeGreenLight, SafeGreen, "Safe", Icons.Default.CheckCircle)
        AttendanceStatus.WARNING -> listOf(WarningAmberLight, WarningAmber, "Warning", Icons.Default.Warning)
        AttendanceStatus.CRITICAL -> listOf(CriticalRedLight, CriticalRed, "Critical", Icons.Default.Error)
    }
    
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor as Color
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon as ImageVector,
                contentDescription = null,
                tint = textColor as Color,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text as String,
                style = MaterialTheme.typography.labelMedium,
                color = textColor
            )
        }
    }
}

/**
 * Animated circular progress indicator for attendance percentage.
 */
@Composable
fun AttendanceCircle(
    percentage: Float,
    status: AttendanceStatus,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    val animatedProgress by animateFloatAsState(
        targetValue = percentage / 100f,
        animationSpec = tween(durationMillis = 1000),
        label = "progress"
    )
    
    val progressColor by animateColorAsState(
        targetValue = when (status) {
            AttendanceStatus.SAFE -> SafeGreen
            AttendanceStatus.WARNING -> WarningAmber
            AttendanceStatus.CRITICAL -> CriticalRed
        },
        animationSpec = tween(durationMillis = 500),
        label = "color"
    )
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxSize(),
            color = progressColor,
            strokeWidth = 8.dp,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        
        if (showLabel) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${percentage.toInt()}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Attendance",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Subject card with attendance information.
 */
@Composable
fun SubjectCard(
    subjectName: String,
    attendedClasses: Int,
    totalClasses: Int,
    percentage: Float,
    status: AttendanceStatus,
    colorHex: String,
    onClick: () -> Unit,
    onMarkPresent: () -> Unit,
    onMarkAbsent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subjectColor = try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }
    
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Color indicator
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(subjectColor)
                    )
                    Text(
                        text = subjectName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                StatusChip(status = status)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stats
                Column {
                    Text(
                        text = "$attendedClasses / $totalClasses classes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${String.format("%.1f", percentage)}%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (status) {
                            AttendanceStatus.SAFE -> SafeGreen
                            AttendanceStatus.WARNING -> WarningAmber
                            AttendanceStatus.CRITICAL -> CriticalRed
                        }
                    )
                }
                
                // Quick actions
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(
                        onClick = onMarkAbsent,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = CriticalRedLight,
                            contentColor = CriticalRed
                        )
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Mark Absent")
                    }
                    FilledIconButton(
                        onClick = onMarkPresent,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = SafeGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Mark Present")
                    }
                }
            }
        }
    }
}

/**
 * Stat card for dashboard.
 */
@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradient))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = value,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

/**
 * Prediction card for bunk/recovery info.
 */
@Composable
fun PredictionCard(
    title: String,
    value: String,
    description: String,
    status: AttendanceStatus,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status) {
        AttendanceStatus.SAFE -> SafeGreenLight to SafeGreen
        AttendanceStatus.WARNING -> WarningAmberLight to WarningAmber
        AttendanceStatus.CRITICAL -> CriticalRedLight to CriticalRed
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.8f)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}
