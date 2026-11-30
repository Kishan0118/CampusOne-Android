package com.campusone.app.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.auth.domain.AuthRepository
import com.campusone.app.feature.profile.data.UserProfileResponseDto
import com.campusone.app.feature.profile.domain.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<UserProfileResponseDto>>(Resource.Loading())
    val state = _state.asStateFlow()
    private val _logoutCompleted = MutableSharedFlow<Unit>()
    val logoutCompleted = _logoutCompleted.asSharedFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getProfile()
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _logoutCompleted.emit(Unit)
        }
    }
}
