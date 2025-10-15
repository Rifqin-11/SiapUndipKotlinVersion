package com.undip.siapschedule.presentation.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undip.siapschedule.data.model.*
import com.undip.siapschedule.data.remote.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class TasksUiState(
    val isLoading: Boolean = false,
    val tasks: List<TaskEntity> = emptyList(),
    val subjects: List<SubjectEntity> = emptyList(),
    val filteredTasks: List<TaskEntity> = emptyList(),
    val error: String? = null,
    
    // Filters
    val selectedStatus: TaskStatus? = TaskStatus.IN_PROGRESS,
    val selectedPriority: TaskPriority? = null,
    val selectedSubjectId: String? = null,
    val searchQuery: String = "",
    
    // Sort
    val sortBy: SortBy = SortBy.DUE_DATE,
    
    // Stats
    val totalTasks: Int = 0,
    val inProgressCount: Int = 0,
    val completedCount: Int = 0
)

enum class SortBy {
    DUE_DATE, PRIORITY, CREATION_DATE, TITLE
}

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val apiService: ApiService
) : ViewModel() {

    private val _state = MutableStateFlow(TasksUiState())
    val state: StateFlow<TasksUiState> = _state.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            try {
                // Fetch tasks
                val tasksResponse = apiService.getTasks()
                
                if (tasksResponse.isSuccessful && tasksResponse.body()?.success == true) {
                    val tasks = tasksResponse.body()?.tasks ?: emptyList()
                    
                    // Fetch subjects for dropdown
                    val subjectsResponse = apiService.getSubjects()
                    val subjects = if (subjectsResponse.isSuccessful && subjectsResponse.body()?.success == true) {
                        subjectsResponse.body()?.subjects ?: emptyList()
                    } else {
                        emptyList()
                    }
                    
                    _state.update { currentState ->
                        val stats = calculateStats(tasks)
                        currentState.copy(
                            tasks = tasks,
                            subjects = subjects,
                            isLoading = false,
                            totalTasks = stats.first,
                            inProgressCount = stats.second,
                            completedCount = stats.third
                        )
                    }
                    
                    applyFilters()
                } else {
                    _state.update { 
                        it.copy(
                            isLoading = false, 
                            error = tasksResponse.body()?.error ?: "Failed to fetch tasks"
                        ) 
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading tasks")
                _state.update { 
                    it.copy(
                        isLoading = false, 
                        error = e.message ?: "An error occurred"
                    ) 
                }
            }
        }
    }

    private fun calculateStats(tasks: List<TaskEntity>): Triple<Int, Int, Int> {
        val inProgress = tasks.count { it.status == "in-progress" }
        val completed = tasks.count { it.status == "completed" }
        val total = inProgress + completed
        return Triple(total, inProgress, completed)
    }

    fun setStatusFilter(status: TaskStatus?) {
        _state.update { it.copy(selectedStatus = status) }
        applyFilters()
    }

    fun setPriorityFilter(priority: TaskPriority?) {
        _state.update { it.copy(selectedPriority = priority) }
        applyFilters()
    }

    fun setSubjectFilter(subjectId: String?) {
        _state.update { it.copy(selectedSubjectId = subjectId) }
        applyFilters()
    }

    fun setSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setSortBy(sortBy: SortBy) {
        _state.update { it.copy(sortBy = sortBy) }
        applyFilters()
    }

    private fun applyFilters() {
        val currentState = _state.value
        var filtered = currentState.tasks

        // Apply status filter
        currentState.selectedStatus?.let { status ->
            filtered = filtered.filter { it.status == status.toApiString() }
        }

        // Apply priority filter
        currentState.selectedPriority?.let { priority ->
            filtered = filtered.filter { it.priority == priority.toApiString() }
        }

        // Apply subject filter
        currentState.selectedSubjectId?.let { subjectId ->
            filtered = filtered.filter { it.subjectId == subjectId }
        }

        // Apply search query
        if (currentState.searchQuery.isNotBlank()) {
            val query = currentState.searchQuery.lowercase()
            filtered = filtered.filter { task ->
                task.title.lowercase().contains(query) ||
                task.description?.lowercase()?.contains(query) == true
            }
        }

        // Apply sorting
        filtered = when (currentState.sortBy) {
            SortBy.DUE_DATE -> filtered.sortedBy { it.dueDate }
            SortBy.PRIORITY -> filtered.sortedBy { 
                when (it.priority) {
                    "high" -> 0
                    "medium" -> 1
                    "low" -> 2
                    else -> 3
                }
            }
            SortBy.CREATION_DATE -> filtered.sortedByDescending { it.createdAt }
            SortBy.TITLE -> filtered.sortedBy { it.title }
        }

        _state.update { it.copy(filteredTasks = filtered) }
    }

    fun createTask(
        title: String,
        description: String?,
        subjectId: String?,
        dueDate: String,
        priority: TaskPriority,
        status: TaskStatus,
        category: String
    ) {
        viewModelScope.launch {
            try {
                val request = TaskRequest(
                    title = title,
                    description = description,
                    subjectId = subjectId,
                    dueDate = dueDate,
                    priority = priority.toApiString(),
                    status = status.toApiString(),
                    category = category
                )

                val response = apiService.createTask(request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    loadData()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Failed to create task"
                    _state.update { 
                        it.copy(error = errorMsg) 
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error creating task")
                _state.update { 
                    it.copy(error = e.message ?: "An error occurred") 
                }
            }
        }
    }

    fun updateTask(
        id: String,
        title: String,
        description: String?,
        subjectId: String?,
        dueDate: String,
        priority: TaskPriority,
        status: TaskStatus,
        category: String
    ) {
        viewModelScope.launch {
            try {
                val request = TaskRequest(
                    title = title,
                    description = description,
                    subjectId = subjectId,
                    dueDate = dueDate,
                    priority = priority.toApiString(),
                    status = status.toApiString(),
                    category = category
                )

                val response = apiService.updateTask(id, request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    loadData()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Failed to update task"
                    _state.update { 
                        it.copy(error = errorMsg) 
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error updating task")
                _state.update { 
                    it.copy(error = e.message ?: "An error occurred") 
                }
            }
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            try {
                val response = apiService.deleteTask(id)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    loadData()
                } else {
                    val errorMsg = response.body()?.message ?: response.errorBody()?.string() ?: "Failed to delete task"
                    _state.update { 
                        it.copy(error = errorMsg) 
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error deleting task")
                _state.update { 
                    it.copy(error = e.message ?: "An error occurred") 
                }
            }
        }
    }

    fun toggleTaskStatus(task: TaskEntity) {
        val newStatus = if (task.status == "completed") {
            TaskStatus.IN_PROGRESS
        } else {
            TaskStatus.COMPLETED
        }
        
        updateTask(
            id = task.id,
            title = task.title,
            description = task.description,
            subjectId = task.subjectId,
            dueDate = task.dueDate,
            priority = TaskPriority.fromApiString(task.priority),
            status = newStatus,
            category = task.category
        )
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
