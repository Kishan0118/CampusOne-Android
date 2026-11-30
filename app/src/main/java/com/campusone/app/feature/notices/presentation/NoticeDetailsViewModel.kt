package com.campusone.app.feature.notices.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.notices.data.NoticeDto
import com.campusone.app.feature.notices.domain.NoticeRepository
import com.campusone.app.feature.profile.domain.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoticeDetailsViewModel @Inject constructor(
    private val repository: NoticeRepository,
    private val profileRepository: ProfileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val noticeId: String = checkNotNull(savedStateHandle["noticeId"])

    private val _state = MutableStateFlow<Resource<NoticeDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin = _isAdmin.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating = _isMutating.asStateFlow()

    init {
        loadNotice()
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

    fun loadNotice() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getNotice(noticeId)
        }
    }

    fun publishNotice() {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.publishNotice(noticeId)
            if (result is Resource.Success) {
                loadNotice()
            }
            _isMutating.value = false
        }
    }
}
