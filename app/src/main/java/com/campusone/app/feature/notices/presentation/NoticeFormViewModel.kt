package com.campusone.app.feature.notices.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.notices.data.NoticeCreateRequestDto
import com.campusone.app.feature.notices.data.NoticeDto
import com.campusone.app.feature.notices.data.TargetRequestDto
import com.campusone.app.feature.notices.domain.NoticeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoticeFormViewModel @Inject constructor(
    private val repository: NoticeRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val noticeId: String? = savedStateHandle["noticeId"]
    val isEditing = noticeId != null

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _content = MutableStateFlow("")
    val content = _content.asStateFlow()

    private val _category = MutableStateFlow("GENERAL")
    val category = _category.asStateFlow()

    private val _isImportant = MutableStateFlow(false)
    val isImportant = _isImportant.asStateFlow()

    private val _target = MutableStateFlow(TargetRequestDto(isGlobalCollege = true))
    val target = _target.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _submissionResult = MutableStateFlow<Resource<NoticeDto>?>(null)
    val submissionResult = _submissionResult.asStateFlow()

    init {
        if (isEditing) {
            loadNotice(noticeId!!)
        }
    }

    private fun loadNotice(id: String) {
        viewModelScope.launch {
            val result = repository.getNotice(id)
            if (result is Resource.Success) {
                val notice = result.data!!
                _title.value = notice.title
                _content.value = notice.content
                _category.value = notice.category
                _isImportant.value = notice.isImportant
                // Note: Targeting details are not currently fully exposed in NoticeDto 
                // but for V1 we might just allow changing them if we add them to DTO.
                // Assuming for now the teacher will re-select if editing or we use existing if supported.
            }
        }
    }

    fun onTitleChange(value: String) { _title.value = value }
    fun onContentChange(value: String) { _content.value = value }
    fun onCategoryChange(value: String) { _category.value = value }
    fun onImportantChange(value: Boolean) { _isImportant.value = value }
    fun onTargetChange(value: TargetRequestDto) { _target.value = value }

    fun submit() {
        if (_title.value.isBlank() || _content.value.isBlank()) return
        
        viewModelScope.launch {
            _isSubmitting.value = true
            val request = NoticeCreateRequestDto(
                title = _title.value,
                content = _content.value,
                category = _category.value,
                isImportant = _isImportant.value,
                target = _target.value
            )
            
            val result = if (isEditing) {
                repository.updateNotice(noticeId!!, request)
            } else {
                repository.createNotice(request)
            }
            
            _submissionResult.value = result
            _isSubmitting.value = false
        }
    }
}
