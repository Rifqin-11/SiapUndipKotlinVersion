package com.undip.siapschedule.presentation.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.undip.siapschedule.data.model.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun TasksScreen(
    navController: NavController,
    viewModel: TasksViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var detailOpen by remember { mutableStateOf(false) }
    var selectedTask by remember { mutableStateOf<TaskEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tasks") },
                actions = {
                    // Filter button
                    BadgedBox(
                        badge = {
                            if (state.selectedStatus != null || 
                                state.selectedPriority != null || 
                                state.selectedSubjectId != null) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ) {
                                    Text("!", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    ) {
                        IconButton(onClick = { showFilterSheet = true }) {
                            Icon(Icons.Default.FilterList, "Filter")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, "Add Task")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Stats Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Total",
                    value = state.totalTasks.toString(),
                    icon = Icons.Default.Book,
                    color = MaterialTheme.colorScheme.primary
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "In Progress",
                    value = state.inProgressCount.toString(),
                    icon = Icons.Default.Schedule,
                    color = Color(0xFFFFA726)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Completed",
                    value = state.completedCount.toString(),
                    icon = Icons.Default.CheckCircle,
                    color = Color(0xFF66BB6A)
                )
            }

            // Search Bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Search tasks...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, "Clear")
                        }
                    }
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tasks List
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (state.filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Assignment,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = if (state.searchQuery.isNotEmpty()) "No tasks found" else "No tasks yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline
                        )
                        if (state.searchQuery.isEmpty()) {
                            Text(
                                text = "Tap + to add a new task",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.filteredTasks,
                        key = { it.id }
                    ) { task ->
                        TaskCard(
                            task = task,
                            subjects = state.subjects,
                            onTaskClick = {
                                selectedTask = it
                                detailOpen = true
                            },
                            onToggleStatus = { viewModel.toggleTaskStatus(it) },
                            onDelete = { taskToDelete = it }
                        )
                    }
                }
            }
        }

        // Error Snackbar
        state.error?.let { error ->
            LaunchedEffect(error) {
                // Show snackbar here if needed
                viewModel.clearError()
            }
        }
    }


    // Add/Edit Dialog
    if (showAddDialog || editingTask != null) {
        AddEditTaskDialog(
            task = editingTask,
            subjects = state.subjects,
            onDismiss = {
                showAddDialog = false
                editingTask = null
            },
            onConfirm = { title, description, subjectId, dueDate, priority, status, category ->
                if (editingTask != null) {
                    viewModel.updateTask(
                        id = editingTask!!.id,
                        title = title,
                        description = description,
                        subjectId = subjectId,
                        dueDate = dueDate,
                        priority = priority,
                        status = status,
                        category = category
                    )
                } else {
                    viewModel.createTask(
                        title = title,
                        description = description,
                        subjectId = subjectId,
                        dueDate = dueDate,
                        priority = priority,
                        status = status,
                        category = category
                    )
                }
                showAddDialog = false
                editingTask = null
            }
        )
    }

    // Task Detail Drawer
    TaskDetailDrawer(
        open = detailOpen && selectedTask != null,
        onOpenChange = { open ->
            detailOpen = open
            if (!open) selectedTask = null
        },
        task = selectedTask,
        subjects = state.subjects,
        onEdit = {
            editingTask = it
            detailOpen = false
        },
        onDelete = {
            taskToDelete = it
            detailOpen = false
        },
        onToggleStatus = { viewModel.toggleTaskStatus(it) }
    )

    // Delete Confirmation Dialog
    taskToDelete?.let { task ->
        DeleteConfirmDialog(
            taskTitle = task.title,
            onDismiss = { taskToDelete = null },
            onConfirm = {
                viewModel.deleteTask(task.id)
                taskToDelete = null
            }
        )
    }

    // Filter Bottom Sheet
    if (showFilterSheet) {
        FilterBottomSheet(
            selectedStatus = state.selectedStatus,
            selectedPriority = state.selectedPriority,
            selectedSubjectId = state.selectedSubjectId,
            subjects = state.subjects,
            sortBy = state.sortBy,
            onStatusChange = { viewModel.setStatusFilter(it) },
            onPriorityChange = { viewModel.setPriorityFilter(it) },
            onSubjectChange = { viewModel.setSubjectFilter(it) },
            onSortByChange = { viewModel.setSortBy(it) },
            onDismiss = { showFilterSheet = false },
            onClearFilters = {
                viewModel.setStatusFilter(null)
                viewModel.setPriorityFilter(null)
                viewModel.setSubjectFilter(null)
            }
        )
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
