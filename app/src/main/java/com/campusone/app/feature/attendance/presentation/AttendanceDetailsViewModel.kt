package com.campusone.app.feature.attendance.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.attendance.data.AttendanceRecordDto
import com.campusone.app.feature.attendance.domain.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AttendanceDetailsViewModel @Inject constructor(
    private val repository: AttendanceRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val subjectId: String? = savedStateHandle["subjectId"]

    private val _state = MutableStateFlow<Resource<List<AttendanceRecordDto>>>(Resource.Loading())
    val state = _state.asStateFlow()

    val filteredRecords = state.map { resource ->
        if (resource is Resource.Success && subjectId != null) {
            Resource.Success(resource.data!!.filter { it.subjectId == subjectId })
        } else {
            resource
        }
    }

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getMyDetails()
        }
    }
}
