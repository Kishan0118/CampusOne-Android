package com.campusone.app.feature.admin.oversight.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.oversight.data.AdminAttendanceSessionDetailsDto
import com.campusone.app.feature.admin.oversight.data.AdminClassSessionSummaryDto
import com.campusone.app.feature.admin.oversight.domain.AdminOversightRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminOversightUiState(
    val rangeDays: Int = 7,
    val status: String? = null,
    val sessions: List<AdminClassSessionSummaryDto> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 0,
    val totalElements: Long = 0,
    val loading: Boolean = false,
    val error: String? = null,
    val attendanceDetails: AdminAttendanceSessionDetailsDto? = null,
    val loadingAttendance: Boolean = false,
    val attendanceError: String? = null
)

@HiltViewModel
class AdminOversightViewModel @Inject constructor(
    private val repository: AdminOversightRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AdminOversightUiState())
    val state = _state.asStateFlow()
    private var classesJob: Job? = null
    private var attendanceJob: Job? = null

    init {
        loadClasses()
    }

    fun selectRange(days: Int) {
        if (days != 1 && days != 7 && days != 30) return
        _state.update { it.copy(rangeDays = days, page = 0) }
        loadClasses()
    }

    fun selectStatus(status: String?) {
        _state.update { it.copy(status = status, page = 0) }
        loadClasses()
    }

    fun changePage(page: Int) {
        val current = _state.value
        if (page < 0 || page >= current.totalPages || current.loading) return
        _state.update { it.copy(page = page) }
        loadClasses()
    }

    fun loadClasses() {
        classesJob?.cancel()
        classesJob = viewModelScope.launch {
            val current = _state.value
            val to = LocalDate.now()
            val from = to.minusDays((current.rangeDays - 1).toLong())
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.getClasses(
                from.toString(),
                to.toString(),
                current.status,
                current.page
            )) {
                is Resource.Success -> {
                    val data = result.data
                    if (data == null) {
                        _state.update { it.copy(loading = false, error = "Class sessions response was empty") }
                    } else {
                        _state.update {
                            it.copy(
                                sessions = data.sessions,
                                page = data.page,
                                totalPages = data.totalPages,
                                totalElements = data.totalElements,
                                loading = false
                            )
                        }
                    }
                }
                is Resource.Error -> _state.update {
                    it.copy(loading = false, error = result.message ?: "Failed to load class sessions")
                }
                is Resource.Loading -> _state.update {
                    it.copy(loading = false, error = "Class session loading did not complete")
                }
            }
        }
    }

    fun loadAttendance(sessionId: String) {
        attendanceJob?.cancel()
        attendanceJob = viewModelScope.launch {
            _state.update {
                it.copy(loadingAttendance = true, attendanceDetails = null, attendanceError = null)
            }
            when (val result = repository.getAttendance(sessionId)) {
                is Resource.Success -> _state.update {
                    it.copy(loadingAttendance = false, attendanceDetails = result.data)
                }
                is Resource.Error -> _state.update {
                    it.copy(
                        loadingAttendance = false,
                        attendanceError = result.message ?: "Failed to load attendance details"
                    )
                }
                is Resource.Loading -> _state.update {
                    it.copy(loadingAttendance = false, attendanceError = "Attendance loading did not complete")
                }
            }
        }
    }

    fun clearAttendance() {
        attendanceJob?.cancel()
        _state.update {
            it.copy(
                loadingAttendance = false,
                attendanceDetails = null,
                attendanceError = null
            )
        }
    }
}
