package com.campusone.app.feature.academic.lifecycle.presentation.operation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.PromotionOperationResponse
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminPromotionOperationViewModel @Inject constructor(
    private val repository: AcademicLifecycleRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val operationId: String = checkNotNull(savedStateHandle["operationId"])

    private val _state = MutableStateFlow<Resource<PromotionOperationResponse>>(Resource.Loading())
    val state = _state.asStateFlow()

    init {
        loadOperation()
    }

    fun loadOperation() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getOperation(operationId)
        }
    }
}
