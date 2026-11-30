package com.campusone.app.feature.attendance.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.attendance.data.AttendanceRosterDto
import com.campusone.app.feature.attendance.data.MarkAttendanceRequestDto
import com.campusone.app.feature.attendance.data.StudentAttendanceStatusDto
import com.campusone.app.feature.attendance.domain.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MarkAttendanceViewModel @Inject constructor(
    private val repository: AttendanceRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sessionId: String = checkNotNull(savedStateHandle["sessionId"])

    private val _state = MutableStateFlow<Resource<AttendanceRosterDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _editableRoster = MutableStateFlow<List<StudentAttendanceStatusDto>>(emptyList())
    val editableRoster = _editableRoster.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _submissionResult = MutableStateFlow<Resource<Unit>?>(null)
    val submissionResult = _submissionResult.asStateFlow()

    init {
        loadRoster()
    }

    fun loadRoster() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            val result = repository.getRoster(sessionId)
            _state.value = result
            if (result is Resource.Success) {
                _editableRoster.value = result.data?.students ?: emptyList()
            }
        }
    }

    fun onAttendanceChange(studentId: String, isPresent: Boolean) {
        _editableRoster.value = _editableRoster.value.map {
            if (it.studentId == studentId) it.copy(isPresent = isPresent) else it
        }
    }

    fun markAllPresent() {
        _editableRoster.value = _editableRoster.value.map {
            it.copy(isPresent = true)
        }
    }

    fun submitAttendance() {
        viewModelScope.launch {
            _isSubmitting.value = true
            val requests = _editableRoster.value.map {
                MarkAttendanceRequestDto(
                    studentId = it.studentId,
                    isPresent = it.isPresent ?: false,
                    remarks = it.remarks
                )
            }
            val result = repository.markAttendanceList(sessionId, requests)
            _submissionResult.value = result
            _isSubmitting.value = false
        }
    }

    fun resetSubmissionResult() {
        _submissionResult.value = null
    }
}
