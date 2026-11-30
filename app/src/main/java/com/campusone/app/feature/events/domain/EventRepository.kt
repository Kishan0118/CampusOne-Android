package com.campusone.app.feature.events.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.events.data.EventCreateRequestDto
import com.campusone.app.feature.events.data.EventDto
import com.campusone.app.feature.events.data.PageEventDto
import com.campusone.app.feature.events.data.RegistrationResponseDto

interface EventRepository {
    suspend fun getMyEvents(search: String? = null, page: Int = 0): Resource<PageEventDto>
    suspend fun getEvent(eventId: String): Resource<EventDto>
    suspend fun register(eventId: String): Resource<RegistrationResponseDto>
    suspend fun cancelRegistration(eventId: String): Resource<Unit>

    suspend fun getMyCreatedEvents(page: Int = 0): Resource<PageEventDto>
    suspend fun createEvent(request: EventCreateRequestDto): Resource<EventDto>
    suspend fun updateEvent(eventId: String, request: EventCreateRequestDto): Resource<EventDto>

    suspend fun getAllEvents(
        status: String? = null,
        search: String? = null,
        page: Int = 0
    ): Resource<PageEventDto>

    suspend fun publishEvent(eventId: String): Resource<Unit>

    suspend fun adminCancelEvent(eventId: String): Resource<Unit>
}
