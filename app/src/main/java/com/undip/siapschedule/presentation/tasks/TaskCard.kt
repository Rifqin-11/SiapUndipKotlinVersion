package com.undip.siapschedule.presentation.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.undip.siapschedule.data.model.SubjectEntity
import com.undip.siapschedule.data.model.TaskEntity
import com.undip.siapschedule.data.model.TaskPriority
import com.undip.siapschedule.data.model.TaskStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs

// Vibrant theme colors
data class VibrantTheme(
    val bg: Color,
    val text: Color,
    val muted: Color,
    val icon: Color,
    val chip: Color,
    val chipText: Color,
    val action: Color,
    val border: Color
)

private val vibrantThemes = listOf(
    VibrantTheme(
        bg = Color(0xFF694cf1),
        text = Color.White,
        muted = Color.White.copy(alpha = 0.8f),
        icon = Color.White,
        chip = Color.White.copy(alpha = 0.2f),
        chipText = Color.White,
        action = Color.White.copy(alpha = 0.2f),
        border = Color.White.copy(alpha = 0.4f)
    ),
    VibrantTheme(
        bg = Color(0xFFfdc743),
        text = Color(0xFF1a1a1a),
        muted = Color(0xFF1a1a1a).copy(alpha = 0.8f),
        icon = Color.White,
        chip = Color.Black.copy(alpha = 0.1f),
        chipText = Color(0xFF1a1a1a),
        action = Color.Black.copy(alpha = 0.1f),
        border = Color.Black.copy(alpha = 0.4f)
    ),
    VibrantTheme(
        bg = Color(0xFFcbd87d),
        text = Color(0xFF1a1a1a),
        muted = Color(0xFF1a1a1a).copy(alpha = 0.8f),
        icon = Color.White,
        chip = Color.Black.copy(alpha = 0.1f),
        chipText = Color(0xFF1a1a1a),
        action = Color.Black.copy(alpha = 0.1f),
        border = Color.Black.copy(alpha = 0.4f)
    ),
    VibrantTheme(
        bg = Color(0xFF1e1e1e),
        text = Color.White,
        muted = Color.White.copy(alpha = 0.7f),
        icon = Color.White,
        chip = Color.White.copy(alpha = 0.1f),
        chipText = Color.White,
        action = Color.White.copy(alpha = 0.1f),
        border = Color.White.copy(alpha = 0.3f)
    )
)

private fun getThemeForTask(taskId: String): VibrantTheme {
    val index = abs(taskId.hashCode()) % vibrantThemes.size
    return vibrantThemes[index]
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: TaskEntity,
    subjects: List<SubjectEntity>,
    onTaskClick: (TaskEntity) -> Unit,
    onToggleStatus: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit
) {
    var show by remember { mutableStateOf(true) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    // Toggle completion
                    onToggleStatus(task)
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    // Delete
                    show = false
                    true
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    AnimatedVisibility(
        visible = show,
        exit = shrinkVertically(
            animationSpec = tween(300),
            shrinkTowards = Alignment.Top
        ) + fadeOut()
    ) {
        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                val color = when (dismissState.dismissDirection) {
                    SwipeToDismissBoxValue.StartToEnd -> Color(0xFF66BB6A) // Green for complete
                    SwipeToDismissBoxValue.EndToStart -> Color(0xFFEF5350) // Red for delete
                    else -> Color.Transparent
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color, RoundedCornerShape(12.dp))
                        .padding(horizontal = 20.dp),
                    contentAlignment = when (dismissState.dismissDirection) {
                        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                        SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                        else -> Alignment.Center
                    }
                ) {
                    Icon(
                        imageVector = when (dismissState.dismissDirection) {
                            SwipeToDismissBoxValue.StartToEnd -> Icons.Default.CheckCircle
                            SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
                            else -> Icons.Default.Close
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        ) {
            TaskCardContent(
                task = task,
                subjects = subjects,
                onTaskClick = onTaskClick
            )
        }
    }

    LaunchedEffect(show) {
        if (!show) {
            kotlinx.coroutines.delay(300)
            onDelete(task)
        }
    }
}

@Composable
private fun TaskCardContent(
    task: TaskEntity,
    subjects: List<SubjectEntity>,
    onTaskClick: (TaskEntity) -> Unit
) {
    val subject = subjects.find { it.id == task.subjectId }
    val priority = TaskPriority.fromApiString(task.priority)
    val status = TaskStatus.fromApiString(task.status)
    val isCompleted = status == TaskStatus.COMPLETED
    val theme = getThemeForTask(task.id)
    
    // Calculate days until due
    val dueDate = try {
        LocalDate.parse(task.dueDate)
    } catch (e: Exception) {
        null
    }
    val today = LocalDate.now()
    val daysUntil = dueDate?.let { ChronoUnit.DAYS.between(today, it).toInt() }
    val isOverdue = daysUntil != null && daysUntil < 0
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) 
                theme.bg.copy(alpha = 0.4f)
            else 
                theme.bg
        ),
        onClick = { onTaskClick(task) }
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top row: Category icon and Mark Done button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Category icon with circular background
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(theme.icon.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = null,
                        tint = theme.icon,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                // Mark Done button (only if not completed)
                if (!isCompleted) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = theme.action,
                        modifier = Modifier.clip(RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Mark Done",
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.text
                            )
                        }
                    }
                }
            }

            // Title
            Text(
                text = task.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = theme.text,
                textDecoration = if (isCompleted) TextDecoration.LineThrough else null
            )

            // Bottom row: Due date and Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Due Date with border pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, theme.border),
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = theme.text
                        )
                        Text(
                            text = dueDate?.format(DateTimeFormatter.ofPattern("EEE, MMM dd")) ?: "No time",
                            style = MaterialTheme.typography.labelMedium,
                            color = theme.text
                        )
                    }
                }

                // Status badge (for overdue)
                if (isOverdue) {
                    Text(
                        text = "(Overdue)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFEF5350)
                    )
                }
            }
        }
    }
}

@Composable
private fun PriorityBadge(priority: TaskPriority) {
    val (color, text) = when (priority) {
        TaskPriority.HIGH -> Color(0xFFEF5350) to "HIGH"
        TaskPriority.MEDIUM -> Color(0xFFFFA726) to "MEDIUM"
        TaskPriority.LOW -> Color(0xFF66BB6A) to "LOW"
    }
    
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StatusBadge(status: TaskStatus) {
    val (color, text, icon) = when (status) {
        TaskStatus.PENDING -> Triple(Color(0xFF9E9E9E), "Pending", Icons.Default.Schedule)
        TaskStatus.IN_PROGRESS -> Triple(Color(0xFF2196F3), "In Progress", Icons.Default.PlayArrow)
        TaskStatus.COMPLETED -> Triple(Color(0xFF4CAF50), "Completed", Icons.Default.CheckCircle)
    }
    
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
