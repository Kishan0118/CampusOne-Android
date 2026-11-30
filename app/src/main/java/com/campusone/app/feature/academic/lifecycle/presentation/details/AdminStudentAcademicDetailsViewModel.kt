package com.campusone.app.feature.academic.lifecycle.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.AcademicHistoryResponse
import com.campusone.app.feature.academic.lifecycle.data.dto.AcademicStateResponse
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminStudentAcademicDetailsViewModel @Inject constructor(
    private val repository: AcademicLifecycleRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val studentId: String = checkNotNull(savedStateHandle["studentId"])

    private val _state = MutableStateFlow<Resource<AcademicStateResponse>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _history = MutableStateFlow<Resource<List<AcademicHistoryResponse>>>(Resource.Loading())
    val history = _history.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _history.value = Resource.Loading()
            
            _state.value = repository.getStudentState(studentId)
            _history.value = repository.getStudentHistory(studentId)
        }
    }
}
