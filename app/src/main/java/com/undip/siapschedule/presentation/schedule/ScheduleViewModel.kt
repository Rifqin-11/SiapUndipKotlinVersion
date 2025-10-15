package com.undip.siapschedule.presentation.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undip.siapschedule.data.local.SubjectDao
import com.undip.siapschedule.data.model.SubjectEntity
import com.undip.siapschedule.data.model.SubjectResponse
import com.undip.siapschedule.data.remote.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*
import javax.inject.Inject

data class ScheduleUiState(
    val isLoading: Boolean = false,
    val subjects: List<SubjectEntity> = emptyList(),
    val filteredSubjects: List<SubjectEntity> = emptyList(),
    val error: String? = null,
    val selectedDay: String = getCurrentDayName(),
    val selectedSemester: Int? = null,
    val availableSemesters: List<Int> = emptyList()
)

fun getCurrentDayName(): String {
    return LocalDate.now().dayOfWeek.getDisplayName(TextStyle.FULL, Locale("id", "ID"))
}

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val apiService: ApiService,
    private val subjectDao: SubjectDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        loadSubjects()
    }

    fun loadSubjects(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                if (forceRefresh) {
                    // Fetch from API
                    fetchSubjectsFromApi()
                } else {
                    // Load from local database first
                    subjectDao.getAllSubjects().collect { localSubjects ->
                        if (localSubjects.isEmpty()) {
                            // If no local data, fetch from API
                            fetchSubjectsFromApi()
                        } else {
                            // Use local data
                            updateSubjectsState(localSubjects)
                            
                            // Fetch in background to update
                            fetchSubjectsFromApi()
                        }
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading subjects")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Gagal memuat data: ${e.message}"
                )
            }
        }
    }

    private suspend fun fetchSubjectsFromApi() {
        try {
            val response = apiService.getSubjects()

            if (response.isSuccessful && response.body()?.success == true) {
                val subjects = response.body()?.subjects ?: emptyList()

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

                // Save to local database
                subjectDao.insertSubjects(entities)

                updateSubjectsState(entities)
            } else {
                val errorMsg = response.body()?.error ?: "Gagal mengambil data"
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = errorMsg
                )
                Timber.e("API error: $errorMsg (code: ${response.code()})")
            }
        } catch (e: Exception) {
            Timber.e(e, "Network error fetching subjects")

            // If network error, try to use local data
            subjectDao.getAllSubjects().collect { localSubjects ->
                if (localSubjects.isNotEmpty()) {
                    updateSubjectsState(localSubjects)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                    )
                }
            }
        }
    }

    private fun updateSubjectsState(subjects: List<SubjectEntity>) {
        val currentDay = _uiState.value.selectedDay
        val currentSemester = _uiState.value.selectedSemester
        
        val filtered = filterSubjects(subjects, currentDay, currentSemester)
        
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            subjects = subjects,
            filteredSubjects = filtered,
            availableSemesters = emptyList(), // No semester in new schema
            error = null
        )
    }    fun selectDay(day: String) {
        _uiState.value = _uiState.value.copy(selectedDay = day)
        applyFilters()
    }

    fun selectSemester(semester: Int?) {
        _uiState.value = _uiState.value.copy(selectedSemester = semester)
        applyFilters()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun applyFilters() {
        val filtered = filterSubjects(
            _uiState.value.subjects,
            _uiState.value.selectedDay,
            _uiState.value.selectedSemester
        )
        _uiState.value = _uiState.value.copy(filteredSubjects = filtered)
    }

    private fun filterSubjects(
        subjects: List<SubjectEntity>,
        day: String,
        semester: Int?
    ): List<SubjectEntity> {
        // Use flexible day matching (supports both Indonesian and English)
        return subjects
            .filter { subject ->
                com.undip.siapschedule.utils.DayConverter.isSameDay(subject.day, day)
            }
            .sortedBy { it.startTime }
    }

    fun refreshSubjects() {
        loadSubjects(forceRefresh = true)
    }
}
