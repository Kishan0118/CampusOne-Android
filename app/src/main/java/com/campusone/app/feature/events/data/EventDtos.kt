package com.campusone.app.feature.events.data

import kotlinx.serialization.Serializable
import com.campusone.app.feature.notices.data.TargetRequestDto

@Serializable
data class EventDto(
    val id: String,
    val title: String,
    val description: String,
    val venueName: String,
    val capacity: Int,
    val regOpenTime: String,
    val regCloseTime: String,
    val startTime: String,
    val endTime: String,
    val status: String,
    val registration: RegistrationSummaryDto? = null
)

@Serializable
data class RegistrationSummaryDto(
    val confirmedCount: Long,
    val userStatus: String? = null, // CONFIRMED, WAITLISTED, null
    val waitlistPosition: Int? = null,
    val seatNumber: String? = null
)

@Serializable
data class RegistrationResponseDto(
    val id: String,
    val eventId: String,
    val status: String,
    val seatNumber: String? = null,
    val waitlistPosition: Int? = null,
    val createdAt: String
)

@Serializable
data class PageEventDto(
    val content: List<EventDto>,
    val totalElements: Long,
    val totalPages: Int,
    val size: Int,
    val number: Int
)

@Serializable
data class EventCreateRequestDto(
    val title: String,
    val description: String,
    val venueId: String? = null,
    val capacity: Int,
    val regOpenTime: String,
    val regCloseTime: String,
    val startTime: String,
    val endTime: String,
    val target: TargetRequestDto
)
