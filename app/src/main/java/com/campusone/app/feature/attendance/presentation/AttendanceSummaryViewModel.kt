package com.campusone.app.feature.attendance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.attendance.data.AttendanceSummaryDto
import com.campusone.app.feature.attendance.domain.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AttendanceSummaryViewModel @Inject constructor(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<AttendanceSummaryDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    init {
        loadSummary()
    }

    fun loadSummary() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getMySummary()
        }
    }
}
