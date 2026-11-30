package com.campusone.app.feature.events.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campusone.app.core.common.Resource
import com.campusone.app.feature.events.data.EventCreateRequestDto
import com.campusone.app.feature.events.data.EventDto
import com.campusone.app.feature.notices.data.TargetRequestDto
import com.campusone.app.feature.events.domain.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class EventFormViewModel @Inject constructor(
    private val repository: EventRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventId: String? = savedStateHandle["eventId"]
    val isEditing = eventId != null

    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _venueName = MutableStateFlow("")
    val venueName = _venueName.asStateFlow()

    private val _capacity = MutableStateFlow("100")
    val capacity = _capacity.asStateFlow()

    private val _startTime = MutableStateFlow(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0))
    val startTime = _startTime.asStateFlow()

    private val _endTime = MutableStateFlow(LocalDateTime.now().plusDays(1).withHour(12).withMinute(0))
    val endTime = _endTime.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _submissionResult = MutableStateFlow<Resource<EventDto>?>(null)
    val submissionResult = _submissionResult.asStateFlow()

    init {
        if (isEditing) {
            loadEvent(eventId!!)
        }
    }

    private fun loadEvent(id: String) {
        viewModelScope.launch {
            val result = repository.getEvent(id)
            if (result is Resource.Success) {
                val event = result.data!!
                _title.value = event.title
                _description.value = event.description
                _venueName.value = event.venueName
                _capacity.value = event.capacity.toString()
                // Parsing logic for start/end time would go here
            }
        }
    }

    fun onTitleChange(value: String) { _title.value = value }
    fun onDescriptionChange(value: String) { _description.value = value }
    fun onVenueChange(value: String) { _venueName.value = value }
    fun onCapacityChange(value: String) { _capacity.value = value }

    fun submit() {
        if (_title.value.isBlank() || _description.value.isBlank()) return
        
        viewModelScope.launch {
            _isSubmitting.value = true
            
            // Simple default times for V1 MVP creation
            val formatter = DateTimeFormatter.ISO_DATE_TIME
            val now = LocalDateTime.now()
            
            val request = EventCreateRequestDto(
                title = _title.value,
                description = _description.value,
                capacity = _capacity.value.toIntOrNull() ?: 100,
                venueId = null, // V1 simple text-based or null
                regOpenTime = now.format(formatter),
                regCloseTime = _startTime.value.minusHours(1).format(formatter),
                startTime = _startTime.value.format(formatter),
                endTime = _endTime.value.format(formatter),
                target = TargetRequestDto(isGlobalCollege = true)
            )
            
            val result = if (isEditing) {
                repository.updateEvent(eventId!!, request)
            } else {
                repository.createEvent(request)
            }
            
            _submissionResult.value = result
            _isSubmitting.value = false
        }
    }
}
