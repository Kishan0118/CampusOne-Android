package com.campusone.app.feature.syllabus.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.SyllabusResponseDto
import com.campusone.app.feature.syllabus.domain.SyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SyllabusOverviewViewModel @Inject constructor(
    private val repository: SyllabusRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<SyllabusResponseDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    init {
        loadSyllabus()
    }

    fun loadSyllabus() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getMySyllabus()
        }
    }
}
