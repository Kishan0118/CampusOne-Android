package com.campusone.app.feature.syllabus.presentation.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminTopicEditViewModel @Inject constructor(
    private val repository: AdminSyllabusRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val topicId: String = checkNotNull(savedStateHandle["topicId"])
    private val initialTitle: String = savedStateHandle["initialTitle"] ?: ""
    private val initialDesc: String = savedStateHandle["initialDesc"] ?: ""

    private val _title = MutableStateFlow(initialTitle)
    val title = _title.asStateFlow()

    private val _description = MutableStateFlow(initialDesc)
    val description = _description.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _result = MutableStateFlow<Resource<Unit>?>(null)
    val result = _result.asStateFlow()

    fun onTitleChange(value: String) { _title.value = value }
    fun onDescChange(value: String) { _description.value = value }

    fun submit() {
        if (_title.value.isBlank()) return
        viewModelScope.launch {
            _isSubmitting.value = true
            _result.value = repository.updateTopic(topicId, _title.value, _description.value)
            _isSubmitting.value = false
        }
    }
}
