package com.campusone.app.feature.admin.oversight.data

import kotlinx.serialization.Serializable

@Serializable
data class AdminClassSessionSummaryDto(
    val id: String,
    val sessionDate: String,
    val startTime: String,
    val endTime: String,
    val subjectName: String,
    val sectionName: String,
    val programName: String,
    val cohortStartYear: Int,
    val teacherName: String,
    val roomName: String,
    val status: String
)

@Serializable
data class AdminClassSessionPageDto(
    val sessions: List<AdminClassSessionSummaryDto>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)

@Serializable
data class AdminAttendanceEntryDto(
    val studentId: String,
    val fullName: String,
    val enrollmentNumber: String,
    val present: Boolean,
    val recordedAt: String
)

@Serializable
data class AdminAttendanceSessionDetailsDto(
    val session: AdminClassSessionSummaryDto,
    val presentCount: Long,
    val absentCount: Long,
    val records: List<AdminAttendanceEntryDto>
)
