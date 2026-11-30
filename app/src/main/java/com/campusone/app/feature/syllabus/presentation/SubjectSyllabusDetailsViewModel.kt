package com.campusone.app.feature.syllabus.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.SubjectDetailDto
import com.campusone.app.feature.syllabus.domain.SyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubjectSyllabusDetailsViewModel @Inject constructor(
    private val repository: SyllabusRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val subjectId: String = checkNotNull(savedStateHandle["subjectId"])

    private val _state = MutableStateFlow<Resource<SubjectDetailDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _mutationInProgress = MutableStateFlow<String?>(null)
    val mutationInProgress = _mutationInProgress.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getSubjectDetails(subjectId)
        }
    }

    fun toggleTopicCompletion(topicId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            if (_mutationInProgress.value != null) return@launch
            _mutationInProgress.value = topicId
            
            val result = if (isCompleted) {
                repository.markTopicIncomplete(topicId)
            } else {
                repository.markTopicComplete(topicId)
            }

            if (result is Resource.Success) {
                // Refresh data from server to ensure authoritative progress
                _state.value = repository.getSubjectDetails(subjectId)
            }
            _mutationInProgress.value = null
        }
    }
}
