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
class TeacherNoticeListViewModel @Inject constructor(
    private val repository: NoticeRepository
) : ViewModel() {

    private val _state = MutableStateFlow<Resource<PageNoticeDto>>(Resource.Loading())
    val state = _state.asStateFlow()

    init {
        loadMyNotices()
    }

    fun loadMyNotices() {
        viewModelScope.launch {
            _state.value = Resource.Loading()
            _state.value = repository.getMyCreatedNotices()
        }
    }
}
