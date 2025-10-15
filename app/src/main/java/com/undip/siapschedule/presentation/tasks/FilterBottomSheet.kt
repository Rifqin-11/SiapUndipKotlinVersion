package com.undip.siapschedule.presentation.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.undip.siapschedule.data.model.SubjectEntity
import com.undip.siapschedule.data.model.TaskPriority
import com.undip.siapschedule.data.model.TaskStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    selectedStatus: TaskStatus?,
    selectedPriority: TaskPriority?,
    selectedSubjectId: String?,
    subjects: List<SubjectEntity>,
    sortBy: SortBy,
    onStatusChange: (TaskStatus?) -> Unit,
    onPriorityChange: (TaskPriority?) -> Unit,
    onSubjectChange: (String?) -> Unit,
    onSortByChange: (SortBy) -> Unit,
    onDismiss: () -> Unit,
    onClearFilters: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Filter & Sort",
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(onClick = onClearFilters) {
                    Text("Clear All")
                }
            }

            HorizontalDivider()

            // Status Filter
            Text(
                text = "Status",
                style = MaterialTheme.typography.titleMedium
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedStatus == null,
                    onClick = { onStatusChange(null) },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = selectedStatus == TaskStatus.PENDING,
                    onClick = { onStatusChange(TaskStatus.PENDING) },
                    label = { Text("Pending") },
                    leadingIcon = if (selectedStatus == TaskStatus.PENDING) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
                FilterChip(
                    selected = selectedStatus == TaskStatus.IN_PROGRESS,
                    onClick = { onStatusChange(TaskStatus.IN_PROGRESS) },
                    label = { Text("In Progress") },
                    leadingIcon = if (selectedStatus == TaskStatus.IN_PROGRESS) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
            }
            
            FilterChip(
                selected = selectedStatus == TaskStatus.COMPLETED,
                onClick = { onStatusChange(TaskStatus.COMPLETED) },
                label = { Text("Completed") },
                leadingIcon = if (selectedStatus == TaskStatus.COMPLETED) {
                    { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                } else null
            )

            HorizontalDivider()

            // Priority Filter
            Text(
                text = "Priority",
                style = MaterialTheme.typography.titleMedium
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedPriority == null,
                    onClick = { onPriorityChange(null) },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = selectedPriority == TaskPriority.HIGH,
                    onClick = { onPriorityChange(TaskPriority.HIGH) },
                    label = { Text("High") },
                    leadingIcon = if (selectedPriority == TaskPriority.HIGH) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
                FilterChip(
                    selected = selectedPriority == TaskPriority.MEDIUM,
                    onClick = { onPriorityChange(TaskPriority.MEDIUM) },
                    label = { Text("Medium") },
                    leadingIcon = if (selectedPriority == TaskPriority.MEDIUM) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
                FilterChip(
                    selected = selectedPriority == TaskPriority.LOW,
                    onClick = { onPriorityChange(TaskPriority.LOW) },
                    label = { Text("Low") },
                    leadingIcon = if (selectedPriority == TaskPriority.LOW) {
                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
            }

            HorizontalDivider()

            // Subject Filter
            Text(
                text = "Subject",
                style = MaterialTheme.typography.titleMedium
            )
            
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSubjectId == null,
                    onClick = { onSubjectChange(null) },
                    label = { Text("All Subjects") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                subjects.forEach { subject ->
                    FilterChip(
                        selected = selectedSubjectId == subject.id,
                        onClick = { onSubjectChange(subject.id) },
                        label = { Text(subject.name) },
                        leadingIcon = if (selectedSubjectId == subject.id) {
                            { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) }
                        } else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            HorizontalDivider()

            // Sort By
            Text(
                text = "Sort By",
                style = MaterialTheme.typography.titleMedium
            )
            
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SortOption(
                    text = "Due Date",
                    icon = Icons.Default.CalendarToday,
                    selected = sortBy == SortBy.DUE_DATE,
                    onClick = { onSortByChange(SortBy.DUE_DATE) }
                )
                SortOption(
                    text = "Priority",
                    icon = Icons.Default.Flag,
                    selected = sortBy == SortBy.PRIORITY,
                    onClick = { onSortByChange(SortBy.PRIORITY) }
                )
                SortOption(
                    text = "Creation Date",
                    icon = Icons.Default.Schedule,
                    selected = sortBy == SortBy.CREATION_DATE,
                    onClick = { onSortByChange(SortBy.CREATION_DATE) }
                )
                SortOption(
                    text = "Title",
                    icon = Icons.Default.Title,
                    selected = sortBy == SortBy.TITLE,
                    onClick = { onSortByChange(SortBy.TITLE) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SortOption(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
        leadingIcon = {
            Icon(
                imageVector = if (selected) Icons.Default.Check else icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
}
