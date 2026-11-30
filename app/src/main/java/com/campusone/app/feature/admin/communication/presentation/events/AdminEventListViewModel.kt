package com.campusone.app.feature.admin.communication.presentation.events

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
class AdminEventListViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<PageEventDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _status = MutableStateFlow<String?>(null)
    val status = _status.asStateFlow()

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getAllEvents(status = _status.value)
        }
    }

    fun onStatusChange(newStatus: String?) {
        _status.value = newStatus
        loadEvents()
    }

    fun publishEvent(eventId: String) {
        viewModelScope.launch {
            val result = repository.publishEvent(eventId)
            if (result is Resource.Success) {
                loadEvents()
            }
        }
    }

    fun cancelEvent(eventId: String) {
        viewModelScope.launch {
            val result = repository.adminCancelEvent(eventId)
            if (result is Resource.Success) {
                loadEvents()
            }
        }
    }
}
