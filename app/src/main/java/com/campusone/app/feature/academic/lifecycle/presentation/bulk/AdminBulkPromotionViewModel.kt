package com.campusone.app.feature.academic.lifecycle.presentation.bulk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.*
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AdminBulkPromotionViewModel @Inject constructor(
    private val repository: AcademicLifecycleRepository
) : ViewModel() {

    private val _searchState = MutableStateFlow<Resource<PageAdminStudentSummary>>(Resource.Loading())
    val searchState = _searchState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedStudents = MutableStateFlow<Set<AdminStudentSummaryResponse>>(emptySet())
    val selectedStudents = _selectedStudents.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _submissionResult = MutableStateFlow<Resource<PromotionOperationResponse>?>(null)
    val submissionResult = _submissionResult.asStateFlow()

    private var searchJob: Job? = null

    init {
        search()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500)
            search()
        }
    }

    fun search(page: Int = 0) {
        viewModelScope.launch {
            _searchState.value = Resource.Loading()
            val result = repository.searchStudents(
                query = if (_searchQuery.value.isNotBlank()) _searchQuery.value else null,
                page = page
            )
            _searchState.value = result
        }
    }

    fun toggleStudentSelection(student: AdminStudentSummaryResponse) {
        val current = _selectedStudents.value.toMutableSet()
        if (current.any { it.studentId == student.studentId }) {
            current.removeIf { it.studentId == student.studentId }
        } else {
            current.add(student)
        }
        _selectedStudents.value = current
    }

    fun clearSelection() {
        _selectedStudents.value = emptySet()
    }

    fun submitBulkPromotion(reason: String) {
        val selected = _selectedStudents.value
        if (selected.isEmpty()) return

        viewModelScope.launch {
            _isSubmitting.value = true
            
            // For V1, we need to fetch academic state for each selected student to get version/id
            // This might be inefficient if done individually, but let's see if search response already has it.
            // Search response AdminStudentSummaryResponse has studentId, sectionId, programId, semesterId.
            // But it doesn't have the stateId and version.
            // I'll need to fetch them. This is a bit of an N+1 concern if not careful.
            // However, individual state lookup is what I have right now.
            
            val studentRequests = selected.mapNotNull { summary ->
                val stateResult = repository.getStudentState(summary.studentId)
                if (stateResult is Resource.Success) {
                    val state = stateResult.data!!
                    PromotionStudentRequest(
                        studentId = summary.studentId,
                        expectedSourceStateId = state.id,
                        expectedSourceVersion = state.version,
                        targetSemesterId = null,
                        targetSectionId = null
                    )
                } else null
            }

            if (studentRequests.size == selected.size) {
                val request = BulkPromotionRequest(
                    idempotencyKey = UUID.randomUUID().toString(),
                    students = studentRequests,
                    reason = reason
                )
                val result = repository.bulkPromote(request)
                _submissionResult.value = result
            } else {
                _submissionResult.value = Resource.Error("Failed to fetch academic state for all selected students")
            }
            
            _isSubmitting.value = false
        }
    }
    
    fun resetResult() {
        _submissionResult.value = null
    }
}
