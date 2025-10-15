package com.undip.siapschedule.presentation.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.undip.siapschedule.data.model.SubjectEntity
import com.undip.siapschedule.data.model.TaskEntity
import com.undip.siapschedule.data.model.TaskPriority
import com.undip.siapschedule.data.model.TaskStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailDrawer(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    task: TaskEntity?,
    subjects: List<SubjectEntity>,
    onEdit: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit,
    onToggleStatus: (TaskEntity) -> Unit
) {
    if (!open || task == null) return

    ModalBottomSheet(
        onDismissRequest = { onOpenChange(false) },
        dragHandle = { BottomSheetDefaults.DragHandle() },
        windowInsets = WindowInsets.ime
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                StatusBadge(TaskStatus.fromApiString(task.status))
            }

            // Subject
            subjects.find { it.id == task.subjectId }?.let { subject ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(6.dp))
                    Text(subject.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Description
            if (!task.description.isNullOrBlank()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Due Date, Priority, Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = try { LocalDate.parse(task.dueDate).format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) } catch (e: Exception) { task.dueDate },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                PriorityBadge(TaskPriority.fromApiString(task.priority))
            }
            Text(text = "Category: ${task.category}", style = MaterialTheme.typography.labelMedium)

            // Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onEdit(task) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                    OutlinedButton(
                        onClick = { onDelete(task) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF5350))
                    ) {
                        Icon(Icons.Default.Delete, null, tint = Color(0xFFEF5350), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
                Button(
                    onClick = { onToggleStatus(task) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        if (task.status == "completed") Icons.Default.Undo else Icons.Default.CheckCircle,
                        null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (task.status == "completed") "Mark In Progress" else "Mark Completed")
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
        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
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
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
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
