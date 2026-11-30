package com.campusone.app.feature.syllabus.admin.presentation

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.data.AdminSyllabusSubjectDto
import com.campusone.app.feature.syllabus.data.AdminSyllabusVersionSummaryDto
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import javax.inject.Inject

@HiltViewModel
class AdminSyllabusUploadViewModel @Inject constructor(
    private val repository: AdminSyllabusRepository
) : ViewModel() {

    private val uploadMutex = Mutex()
    private val _subjectsState = MutableStateFlow<Resource<List<AdminSyllabusSubjectDto>>>(Resource.Loading())
    val subjectsState = _subjectsState.asStateFlow()

    private val _selectedSubject = MutableStateFlow<AdminSyllabusSubjectDto?>(null)
    val selectedSubject = _selectedSubject.asStateFlow()

    private val _selectedFileUri = MutableStateFlow<Uri?>(null)
    val selectedFileUri = _selectedFileUri.asStateFlow()

    private val _selectedFileName = MutableStateFlow<String?>(null)
    val selectedFileName = _selectedFileName.asStateFlow()

    private val _selectedFileSize = MutableStateFlow<Long?>(null)
    val selectedFileSize = _selectedFileSize.asStateFlow()

    private val _isUploading = MutableStateFlow(false)
    val isUploading = _isUploading.asStateFlow()

    private val _uploadResult = MutableStateFlow<Resource<AdminSyllabusVersionSummaryDto>?>(null)
    val uploadResult = _uploadResult.asStateFlow()

    init {
        loadSubjects()
    }

    fun loadSubjects() {
        viewModelScope.launch {
            _subjectsState.value = Resource.Loading()
            _subjectsState.value = repository.listSubjects()
        }
    }

    fun onSubjectSelected(subject: AdminSyllabusSubjectDto) {
        _selectedSubject.value = subject
    }

    fun onFileSelected(uri: Uri?, name: String?, size: Long?) {
        _selectedFileUri.value = uri
        _selectedFileName.value = name
        _selectedFileSize.value = size
    }

    fun upload(contentResolver: ContentResolver) {
        val subjectId = _selectedSubject.value?.subjectId ?: return
        val uri = _selectedFileUri.value ?: return
        val fileName = _selectedFileName.value ?: "syllabus.pdf"
        val fileSize = _selectedFileSize.value ?: 0L

        if (fileSize > 10 * 1024 * 1024) {
            _uploadResult.value = Resource.Error("File is too large (Max 10MB)")
            return
        }

        viewModelScope.launch {
            if (!uploadMutex.tryLock()) return@launch
            _isUploading.value = true
            try {
                val inputStream = contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    _uploadResult.value = Resource.Error("Could not read file")
                    return@launch
                }
                val bytes = inputStream.use { it.readBytes() }
                _uploadResult.value = repository.uploadSyllabus(subjectId, bytes, fileName)
            } catch (e: Exception) {
                _uploadResult.value = Resource.Error(e.message ?: "Failed to read file")
            } finally {
                _isUploading.value = false
                uploadMutex.unlock()
            }
        }
    }

    fun resetUploadResult() {
        _uploadResult.value = null
    }
}
