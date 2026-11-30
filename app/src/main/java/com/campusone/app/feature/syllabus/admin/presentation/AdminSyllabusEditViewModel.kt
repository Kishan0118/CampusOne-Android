package com.campusone.app.feature.syllabus.admin.presentation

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
class AdminSyllabusEditViewModel @Inject constructor(
    private val repository: AdminSyllabusRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val unitId: String? = savedStateHandle["unitId"]
    val topicId: String? = savedStateHandle["topicId"]
    private val initialTitle: String = savedStateHandle["initialTitle"] ?: ""
    private val initialDescription: String = savedStateHandle["initialDescription"] ?: ""

    private val _title = MutableStateFlow(initialTitle)
    val title = _title.asStateFlow()

    private val _description = MutableStateFlow(initialDescription)
    val description = _description.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _result = MutableStateFlow<Resource<Unit>?>(null)
    val result = _result.asStateFlow()

    fun onTitleChange(value: String) { _title.value = value }
    fun onDescriptionChange(value: String) { _description.value = value }

    fun submit() {
        if (_title.value.isBlank()) return
        if (_isSubmitting.value) return

        _isSubmitting.value = true
        viewModelScope.launch {
            val res = when {
                unitId != null -> repository.updateUnit(unitId, _title.value)
                topicId != null -> repository.updateTopic(topicId, _title.value, _description.value)
                else -> Resource.Error("Invalid edit state")
            }
            _result.value = res
            _isSubmitting.value = false
        }
    }

    fun resetResult() {
        _result.value = null
    }
}
