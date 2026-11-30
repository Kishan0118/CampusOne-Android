package com.campusone.app.feature.classes.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.classes.data.ClassSessionDto
import com.campusone.app.feature.classes.domain.ClassesRepository
import com.campusone.app.feature.profile.domain.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClassDetailsViewModel @Inject constructor(
    private val repository: ClassesRepository,
    private val profileRepository: ProfileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sessionId: String = checkNotNull(savedStateHandle["sessionId"])

    private val _state = MutableStateFlow<Resource<ClassSessionDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _canManage = MutableStateFlow(false)
    val canManage = _canManage.asStateFlow()

    private val _mutationState = MutableStateFlow<Resource<Unit>?>(null)
    val mutationState = _mutationState.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            val sessionResult = repository.getSession(sessionId)
            _state.value = sessionResult

            if (sessionResult is Resource.Success) {
                val profileResult = profileRepository.getProfile()
                if (profileResult is Resource.Success) {
                    val profile = profileResult.data
                    val teacherId = profile?.teacherProfile?.profileId
                    _canManage.value = teacherId?.toString() == sessionResult.data?.actualTeacherId
                }
            }
        }
    }

    fun requestCancellation(reason: String) {
        viewModelScope.launch {
            _mutationState.value = Resource.Loading()
            val result = repository.requestCancellation(sessionId, reason)
            _mutationState.value = result
            if (result is Resource.Success) {
                loadDetails()
            }
        }
    }
}
