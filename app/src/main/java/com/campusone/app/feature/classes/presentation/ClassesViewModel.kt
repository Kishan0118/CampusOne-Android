package com.campusone.app.feature.classes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.classes.data.ClassSessionDto
import com.campusone.app.feature.classes.domain.ClassesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class ClassesViewModel @Inject constructor(
    private val repository: ClassesRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate = _selectedDate.asStateFlow()

    private val _classesState = MutableStateFlow<Resource<List<ClassSessionDto>>>(Resource.Loading())
    val classesState = _classesState.asStateFlow()

    init {
        loadClasses()
    }

    fun onDateSelected(date: LocalDate) {
        _selectedDate.value = date
        loadClasses()
    }

    fun loadClasses() {
        viewModelScope.launch {
            _classesState.value = Resource.Loading()
            val dateStr = _selectedDate.value.format(DateTimeFormatter.ISO_DATE)
            _classesState.value = repository.getSessions(dateStr)
        }
    }
}
