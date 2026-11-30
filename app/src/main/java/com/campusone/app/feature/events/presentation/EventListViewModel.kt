package com.campusone.app.feature.events.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.events.data.PageEventDto
import com.campusone.app.feature.events.domain.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventListViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<PageEventDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getMyEvents(
                search = if (_searchQuery.value.isNotBlank()) _searchQuery.value else null
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        loadEvents()
    }
}
