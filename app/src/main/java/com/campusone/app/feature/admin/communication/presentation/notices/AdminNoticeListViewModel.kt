package com.campusone.app.feature.admin.communication.presentation.notices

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
class AdminNoticeListViewModel @Inject constructor(
    private val repository: NoticeRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<PageNoticeDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    private val _status = MutableStateFlow<String?>(null)
    val status = _status.asStateFlow()

    init {
        loadNotices()
    }

    fun loadNotices() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getAllNotices(status = _status.value)
        }
    }

    fun onStatusChange(newStatus: String?) {
        _status.value = newStatus
        loadNotices()
    }

    fun publishNotice(noticeId: String) {
        viewModelScope.launch {
            val result = repository.publishNotice(noticeId)
            if (result is Resource.Success) {
                loadNotices()
            }
        }
    }
}
