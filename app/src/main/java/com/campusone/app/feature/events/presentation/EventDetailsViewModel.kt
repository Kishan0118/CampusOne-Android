package com.campusone.app.feature.events.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.events.data.EventDto
import com.campusone.app.feature.events.domain.EventRepository
import com.campusone.app.feature.profile.domain.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventDetailsViewModel @Inject constructor(
    private val repository: EventRepository,
    private val profileRepository: ProfileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])

    private val _state = MutableStateFlow<Resource<EventDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin = _isAdmin.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating = _isMutating.asStateFlow()

    private val _mutationResult = MutableStateFlow<Resource<Unit>?>(null)
    val mutationResult = _mutationResult.asStateFlow()

    init {
        loadEvent()
        checkAdminRole()
    }

    private fun checkAdminRole() {
        viewModelScope.launch {
            val profile = profileRepository.getProfile()
            if (profile is Resource.Success) {
                _isAdmin.value = profile.data?.roles?.contains("ROLE_ADMIN") ?: false
            }
        }
    }

    fun loadEvent() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getEvent(eventId)
        }
    }
    
    fun register() {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.register(eventId)
            handleMutationResult(if (result is Resource.Success) Resource.Success(Unit) else Resource.Error(result.message ?: "Error"))
            _isMutating.value = false
        }
    }

    fun cancelRegistration() {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.cancelRegistration(eventId)
            handleMutationResult(result)
            _isMutating.value = false
        }
    }

    fun publishEvent() {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.publishEvent(eventId)
            handleMutationResult(result)
            _isMutating.value = false
        }
    }

    fun adminCancelEvent() {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.adminCancelEvent(eventId)
            handleMutationResult(result)
            _isMutating.value = false
        }
    }

    private fun handleMutationResult(result: Resource<Unit>) {
        if (result is Resource.Success) {
            _mutationResult.value = Resource.Success(Unit)
            loadEvent()
        } else {
            _mutationResult.value = Resource.Error(result.message ?: "Operation failed")
        }
    }
    
    fun resetMutationResult() {
        _mutationResult.value = null
    }
}
