package com.campusone.app.feature.classes.data

import kotlinx.serialization.Serializable

@Serializable
data class ClassSessionDto(
    val id: String,
    val slotId: String? = null,
    val sessionDate: String,
    val startTime: String,
    val endTime: String,
    val sectionId: String,
    val sectionName: String,
    val semesterId: String,
    val subjectId: String,
    val subjectName: String,
    val actualTeacherId: String,
    val teacherName: String,
    val actualRoomId: String,
    val roomName: String,
    val status: String
)

@Serializable
data class CancelRequestDto(
    val reason: String
)

@Serializable
data class RescheduleRequestDto(
    val newDate: String,
    val newStartTime: String,
    val newEndTime: String,
    val reason: String
)

@Serializable
data class RoomChangeRequestDto(
    val newRoomId: String,
    val reason: String
)

@Serializable
data class TeacherChangeRequestDto(
    val newTeacherId: String,
    val isSubstitute: Boolean,
    val reason: String
)
