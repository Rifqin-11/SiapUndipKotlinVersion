package com.undip.siapschedule.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undip.siapschedule.data.local.SubjectDao
import com.undip.siapschedule.data.local.TaskDao
import com.undip.siapschedule.data.model.SubjectEntity
import com.undip.siapschedule.data.model.TaskEntity
import com.undip.siapschedule.data.remote.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*
import javax.inject.Inject

data class HomeState(
    val isLoading: Boolean = false,
    val todaySubjects: List<SubjectEntity> = emptyList(),
    val allSubjects: List<SubjectEntity> = emptyList(),
    val upcomingTasks: List<TaskEntity> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val apiService: ApiService,
    private val subjectDao: SubjectDao,
    private val taskDao: TaskDao
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState(isLoading = true))
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        loadData()
        fetchDataFromApi()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                // Get today's day name in Indonesian
                val today = LocalDate.now()
                val dayName = today.dayOfWeek.getDisplayName(
                    TextStyle.FULL,
                    Locale("id", "ID")
                )

                // Combine flows from local database
                combine(
                    subjectDao.getAllSubjects(),
                    taskDao.getAllTasks()
                ) { allSubjects, tasks ->
                    // Filter today's subjects manually using DayConverter
                    val todaySubjects = allSubjects.filter { subject ->
                        com.undip.siapschedule.utils.DayConverter.isSameDay(subject.day, dayName)
                    }
                    HomeState(
                        isLoading = false,
                        todaySubjects = todaySubjects.sortedBy { it.startTime },
                        allSubjects = allSubjects,
                        upcomingTasks = tasks
                            .filter { it.status != "completed" }
                            .sortedBy { it.dueDate }
                            .take(5),
                        error = null
                    )
                }.collect { newState ->
                    _state.value = newState
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading data from local database")
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    private fun fetchDataFromApi() {
        viewModelScope.launch {
            try {
                // Fetch subjects from API
                val subjectsResponse = apiService.getSubjects()

                if (subjectsResponse.isSuccessful && subjectsResponse.body()?.success == true) {
                    val subjects = subjectsResponse.body()?.subjects ?: emptyList()

                    // Convert to entities and save to database
                    val entities = subjects.map { subject ->
                        SubjectEntity(
                            id = subject.id,
                            userId = subject.userId,
                            name = subject.name,
                            day = subject.day,
                            specificDate = subject.specificDate,
                            room = subject.room,
                            startTime = subject.startTime,
                            endTime = subject.endTime,
                            lecturer = subject.lecturer,
                            meeting = subject.meeting,
                            startDate = subject.startDate,
                            meetingDates = subject.meetingDates,
                            attendanceDates = subject.attendanceDates,
                            category = subject.category,
                            createdAt = subject.createdAt,
                            updatedAt = subject.updatedAt,
                            isSynced = true,
                            lastSyncedAt = System.currentTimeMillis()
                        )
                    }

                    subjectDao.insertSubjects(entities)
                    Timber.d("Synced ${entities.size} subjects from API")
                }

                // Fetch tasks from API
                val tasksResponse = apiService.getTasks()
                if (tasksResponse.isSuccessful && tasksResponse.body()?.success == true) {
                    val tasks = tasksResponse.body()?.tasks ?: emptyList()

                    // Convert to entities and save to database
                    val entities = tasks.map { task ->
                        TaskEntity(
                            id = task.id,
                            userId = task.userId,
                            subjectId = task.subjectId,
                            title = task.title,
                            description = task.description,
                            dueDate = task.dueDate,
                            priority = task.priority,
                            status = task.status,
                            category = task.category,
                            createdAt = task.createdAt,
                            updatedAt = task.updatedAt,
                            isSynced = true,
                            lastSyncedAt = System.currentTimeMillis()
                        )
                    }

                    taskDao.insertTasks(entities)
                }
            } catch (e: Exception) {
                Timber.e(e, "Error syncing data from API")
                // Don't show error, just use local data
            }
        }
    }

    fun refresh() {
        _state.value = _state.value.copy(isLoading = true)
        fetchDataFromApi()
    }
}
