package com.campusone.app.feature.academic.lifecycle.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.academic.lifecycle.data.dto.AdminStudentSummaryResponse
import com.campusone.app.feature.academic.lifecycle.data.dto.PageAdminStudentSummary
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminStudentSearchViewModel @Inject constructor(
    private val repository: AcademicLifecycleRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<PageAdminStudentSummary>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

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
            _state.value = Resource.Loading()
            val result = repository.searchStudents(
                query = if (_searchQuery.value.isNotBlank()) _searchQuery.value else null,
                page = page
            )
            _state.value = result
        }
    }
}
