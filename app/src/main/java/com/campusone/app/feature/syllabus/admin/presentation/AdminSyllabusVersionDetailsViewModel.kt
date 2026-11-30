package com.campusone.app.feature.syllabus.admin.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.AdminSyllabusVersionDetailDto
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminSyllabusVersionDetailsViewModel @Inject constructor(
    private val repository: AdminSyllabusRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val versionId: String = checkNotNull(savedStateHandle["versionId"])

    private val _state = MutableStateFlow<Resource<AdminSyllabusVersionDetailDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating = _isMutating.asStateFlow()

    private val _mutationResult = MutableStateFlow<Resource<Unit>?>(null)
    val mutationResult = _mutationResult.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getVersionDetails(versionId)
        }
    }

    fun publish(reason: String? = null) {
        if (_isMutating.value) return

        _isMutating.value = true
        viewModelScope.launch {
            val result = repository.publishVersion(versionId, reason)
            _mutationResult.value = result
            if (result is Resource.Success) {
                loadDetails()
            }
            _isMutating.value = false
        }
    }

    fun resetMutationResult() {
        _mutationResult.value = null
    }
}
