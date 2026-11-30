package com.campusone.app.feature.events.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.events.domain.EventRepository
import javax.inject.Inject

class EventRepositoryImpl @Inject constructor(
    private val api: EventApiService,
    private val adminApi: AdminEventApiService
) : EventRepository {

    override suspend fun getMyEvents(search: String?, page: Int): Resource<PageEventDto> {
        return try {
            val response = api.getMyEvents(search, page)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load events")
        }
    }

    override suspend fun getEvent(eventId: String): Resource<EventDto> {
        return try {
            val response = api.getEvent(eventId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load event details")
        }
    }

    override suspend fun register(eventId: String): Resource<RegistrationResponseDto> {
        return try {
            val response = api.register(eventId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Registration failed")
        }
    }

    override suspend fun cancelRegistration(eventId: String): Resource<Unit> {
        return try {
            api.cancelRegistration(eventId)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to cancel registration")
        }
    }

    override suspend fun getMyCreatedEvents(page: Int): Resource<PageEventDto> {
        return try {
            val response = adminApi.getMyCreatedEvents(page)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load your events")
        }
    }

    override suspend fun createEvent(request: EventCreateRequestDto): Resource<EventDto> {
        return try {
            val response = adminApi.createEvent(request)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create event")
        }
    }

    override suspend fun updateEvent(eventId: String, request: EventCreateRequestDto): Resource<EventDto> {
        return try {
            val response = adminApi.updateEvent(eventId, request)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update event")
        }
    }

    override suspend fun getAllEvents(status: String?, search: String?, page: Int): Resource<PageEventDto> {
        return try {
            val response = adminApi.getAllEvents(status, search, page)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load events")
        }
    }

    override suspend fun publishEvent(eventId: String): Resource<Unit> {
        return try {
            val response = adminApi.publishEvent(eventId)
            if (response.isSuccessful) Resource.Success(Unit)
            else Resource.Error("Failed to publish event")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An error occurred")
        }
    }

    override suspend fun adminCancelEvent(eventId: String): Resource<Unit> {
        return try {
            val response = adminApi.cancelEvent(eventId)
            if (response.isSuccessful) Resource.Success(Unit)
            else Resource.Error("Failed to cancel event")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An error occurred")
        }
    }
}
