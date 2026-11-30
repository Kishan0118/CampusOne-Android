package com.campusone.app.feature.academic.lifecycle.presentation.promotion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.AcademicStateResponse
import com.campusone.app.feature.academic.lifecycle.data.dto.PromotionOperationResponse
import com.campusone.app.feature.academic.lifecycle.data.dto.PromotionRequest
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AdminPromotionViewModel @Inject constructor(
    private val repository: AcademicLifecycleRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val studentId: String = checkNotNull(savedStateHandle["studentId"])

    private val _state = MutableStateFlow<Resource<AcademicStateResponse>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _targetSectionId = MutableStateFlow("")
    val targetSectionId = _targetSectionId.asStateFlow()

    private val _reason = MutableStateFlow("Yearly Promotion")
    val reason = _reason.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _promotionResult = MutableStateFlow<Resource<PromotionOperationResponse>?>(null)
    val promotionResult = _promotionResult.asStateFlow()

    init {
        loadCurrentState()
    }

    fun loadCurrentState() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getStudentState(studentId)
        }
    }

    fun onSectionIdChange(id: String) { _targetSectionId.value = id }
    fun onReasonChange(value: String) { _reason.value = value }

    fun promote() {
        val currentState = (_state.value as? Resource.Success)?.data ?: return
        
        viewModelScope.launch {
            _isSubmitting.value = true
            val request = PromotionRequest(
                idempotencyKey = UUID.randomUUID().toString(),
                expectedSourceStateId = currentState.id,
                expectedSourceVersion = currentState.version,
                targetSemesterId = null, // Backend auto-calculates if null
                targetSectionId = if (_targetSectionId.value.isBlank()) null else _targetSectionId.value,
                reason = _reason.value
            )
            
            val result = repository.promote(studentId, request)
            _promotionResult.value = result
            _isSubmitting.value = false
        }
    }

    fun resetResult() {
        _promotionResult.value = null
    }
}
