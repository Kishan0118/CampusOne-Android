package com.campusone.app.feature.notices.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.notices.data.PageNoticeDto
import com.campusone.app.feature.notices.domain.NoticeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoticeListViewModel @Inject constructor(
    private val repository: NoticeRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<PageNoticeDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _isImportantOnly = MutableStateFlow(false)
    val isImportantOnly = _isImportantOnly.asStateFlow()

    init {
        loadNotices()
    }

    fun loadNotices() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getMyNotices(
                category = _selectedCategory.value,
                important = if (_isImportantOnly.value) true else null,
                search = if (_searchQuery.value.isNotBlank()) _searchQuery.value else null
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        loadNotices()
    }

    fun onCategoryChange(category: String?) {
        _selectedCategory.value = category
        loadNotices()
    }

    fun onImportantOnlyChange(importantOnly: Boolean) {
        _isImportantOnly.value = importantOnly
        loadNotices()
    }
}
