package com.campusone.app.feature.syllabus.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.PageAdminSyllabusVersionSummaryDto
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminSyllabusVersionListViewModel @Inject constructor(
    private val repository: AdminSyllabusRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<PageAdminSyllabusVersionSummaryDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _status = MutableStateFlow<String?>(null)
    val status = _status.asStateFlow()

    private val _currentPage = MutableStateFlow(0)
    val currentPage = _currentPage.asStateFlow()

    init {
        loadVersions()
    }

    fun loadVersions(page: Int = _currentPage.value) {
        if (_state.value is Resource.Loading && page == _currentPage.value && _state.value.data != null) return
        
        viewModelScope.launch {
            _state.value = Resource.Loading(_state.value.data)
            val result = repository.listVersions(status = _status.value, page = page)
            _state.value = result
            if (result is Resource.Success) {
                _currentPage.value = result.data?.number ?: page
            }
        }
    }

    fun onStatusChange(newStatus: String?) {
        _status.value = newStatus
        _currentPage.value = 0
        loadVersions(0)
    }

    fun nextPage() {
        val current = _state.value.data ?: return
        if (_currentPage.value < current.totalPages - 1) {
            loadVersions(_currentPage.value + 1)
        }
    }

    fun previousPage() {
        if (_currentPage.value > 0) {
            loadVersions(_currentPage.value - 1)
        }
    }
}
