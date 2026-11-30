package com.campusone.app.feature.academic.lifecycle.presentation.correction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.AcademicStateResponse
import com.campusone.app.feature.academic.lifecycle.data.dto.CorrectionRequest
import com.campusone.app.feature.academic.lifecycle.data.dto.PromotionOperationResponse
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AdminCorrectionViewModel @Inject constructor(
    private val repository: AcademicLifecycleRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val studentId: String = checkNotNull(savedStateHandle["studentId"])
    private val historyId: String = checkNotNull(savedStateHandle["historyId"])

    private val _state = MutableStateFlow<Resource<AcademicStateResponse>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _reason = MutableStateFlow("Data Correction")
    val reason = _reason.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _result = MutableStateFlow<Resource<PromotionOperationResponse>?>(null)
    val result = _result.asStateFlow()

    init {
        loadCurrentState()
    }

    fun loadCurrentState() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getStudentState(studentId)
        }
    }

    fun onReasonChange(value: String) { _reason.value = value }

    fun submit() {
        val currentState = (_state.value as? Resource.Success)?.data ?: return

        viewModelScope.launch {
            _isSubmitting.value = true
            val request = CorrectionRequest(
                idempotencyKey = UUID.randomUUID().toString(),
                historyId = historyId,
                expectedSourceStateId = currentState.id,
                expectedSourceVersion = currentState.version,
                reason = _reason.value
            )
            val res = repository.correction(studentId, request)
            _result.value = res
            _isSubmitting.value = false
        }
    }
}
