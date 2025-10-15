package com.undip.siapschedule.presentation.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.undip.siapschedule.data.model.SubjectEntity
import com.undip.siapschedule.data.model.TaskEntity
import com.undip.siapschedule.data.model.TaskPriority
import com.undip.siapschedule.data.model.TaskStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskDialog(
    task: TaskEntity?,
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        description: String?,
        subjectId: String?,
        dueDate: String,
        priority: TaskPriority,
        status: TaskStatus,
        category: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var selectedSubjectId by remember { mutableStateOf(task?.subjectId) }
    var selectedPriority by remember { mutableStateOf(TaskPriority.fromApiString(task?.priority ?: "medium")) }
    var selectedStatus by remember { mutableStateOf(TaskStatus.fromApiString(task?.status ?: "in-progress")) }
    var category by remember { mutableStateOf(task?.category ?: "Assignment") }
    var dueDate by remember { 
        mutableStateOf(
            task?.dueDate?.let { 
                try {
                    LocalDate.parse(it)
                } catch (e: Exception) {
                    LocalDate.now()
                }
            } ?: LocalDate.now()
        )
    }
    
    var showDatePicker by remember { mutableStateOf(false) }
    var showPriorityMenu by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var showSubjectMenu by remember { mutableStateOf(false) }
    
    var titleError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        windowInsets = WindowInsets.ime
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                text = if (task != null) "Edit Task" else "Add New Task",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            
            // Title
            OutlinedTextField(
                    value = title,
                    onValueChange = { 
                        title = it
                        titleError = false
                    },
                    label = { Text("Title *") },
                    placeholder = { Text("Enter task title") },
                    isError = titleError,
                    supportingText = if (titleError) {
                        { Text("Title is required") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Title, null) }
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Enter task description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    leadingIcon = { Icon(Icons.Default.Description, null) }
                )

                // Subject Dropdown
                ExposedDropdownMenuBox(
                    expanded = showSubjectMenu,
                    onExpandedChange = { showSubjectMenu = it }
                ) {
                    OutlinedTextField(
                        value = subjects.find { it.id == selectedSubjectId }?.name ?: "None",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Subject") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showSubjectMenu) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        leadingIcon = { Icon(Icons.Default.Book, null) }
                    )
                    
                    ExposedDropdownMenu(
                        expanded = showSubjectMenu,
                        onDismissRequest = { showSubjectMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None") },
                            onClick = {
                                selectedSubjectId = null
                                showSubjectMenu = false
                            }
                        )
                        subjects.forEach { subject ->
                            DropdownMenuItem(
                                text = { Text(subject.name) },
                                onClick = {
                                    selectedSubjectId = subject.id
                                    showSubjectMenu = false
                                }
                            )
                        }
                    }
                }

                // Category
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    placeholder = { Text("e.g., Assignment, Quiz, Project") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Category, null) }
                )

                // Due Date
                OutlinedTextField(
                    value = dueDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Due Date *") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.Edit, "Change Date")
                        }
                    }
                )

                // Priority Dropdown
                ExposedDropdownMenuBox(
                    expanded = showPriorityMenu,
                    onExpandedChange = { showPriorityMenu = it }
                ) {
                    OutlinedTextField(
                        value = selectedPriority.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Priority") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showPriorityMenu) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        leadingIcon = { Icon(Icons.Default.Flag, null) }
                    )
                    
                    ExposedDropdownMenu(
                        expanded = showPriorityMenu,
                        onDismissRequest = { showPriorityMenu = false }
                    ) {
                        TaskPriority.values().forEach { priority ->
                            DropdownMenuItem(
                                text = { Text(priority.name) },
                                onClick = {
                                    selectedPriority = priority
                                    showPriorityMenu = false
                                }
                            )
                        }
                    }
                }

                // Status Dropdown
                ExposedDropdownMenuBox(
                    expanded = showStatusMenu,
                    onExpandedChange = { showStatusMenu = it }
                ) {
                    OutlinedTextField(
                        value = when (selectedStatus) {
                            TaskStatus.PENDING -> "Pending"
                            TaskStatus.IN_PROGRESS -> "In Progress"
                            TaskStatus.COMPLETED -> "Completed"
                        },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showStatusMenu) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        leadingIcon = { Icon(Icons.Default.Schedule, null) }
                    )
                    
                    ExposedDropdownMenu(
                        expanded = showStatusMenu,
                        onDismissRequest = { showStatusMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Pending") },
                            onClick = {
                                selectedStatus = TaskStatus.PENDING
                                showStatusMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("In Progress") },
                            onClick = {
                                selectedStatus = TaskStatus.IN_PROGRESS
                                showStatusMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Completed") },
                            onClick = {
                                selectedStatus = TaskStatus.COMPLETED
                                showStatusMenu = false
                            }
                        )
                    }
                }
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                            return@Button
                        }
                        
                        onConfirm(
                            title.trim(),
                            description.takeIf { it.isNotBlank() },
                            selectedSubjectId,
                            dueDate.toString(), // ISO format: YYYY-MM-DD
                            selectedPriority,
                            selectedStatus,
                            category.trim()
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (task != null) "Update" else "Add")
                }
            }
        }
    }
    
    // Date Picker Dialog (outside ModalBottomSheet)
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dueDate = LocalDate.ofEpochDay(millis / (1000 * 60 * 60 * 24))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
