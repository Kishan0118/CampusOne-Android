package com.campusone.app.feature.attendance.data

import kotlinx.serialization.Serializable

@Serializable
data class AttendanceRosterDto(
    val sessionId: String,
    val subjectName: String,
    val sessionDate: String,
    val students: List<StudentAttendanceStatusDto>
)

@Serializable
data class StudentAttendanceStatusDto(
    val studentId: String,
    val studentName: String,
    val enrollmentNumber: String,
    val isPresent: Boolean? = null,
    val remarks: String? = null
)

@Serializable
data class MarkAttendanceRequestDto(
    val studentId: String,
    val isPresent: Boolean,
    val remarks: String? = null
)

@Serializable
data class AttendanceSummaryDto(
    val totalHeld: Long,
    val totalAttended: Long,
    val percentage: Double,
    val subjectSummaries: List<SubjectAttendanceSummaryDto>
)

@Serializable
data class SubjectAttendanceSummaryDto(
    val subjectId: String,
    val subjectName: String,
    val totalHeld: Long,
    val totalAttended: Long,
    val percentage: Double
)

@Serializable
data class AttendanceRecordDto(
    val id: String,
    val sessionId: String,
    val subjectId: String,
    val subjectName: String,
    val sessionDate: String,
    val startTime: String,
    val endTime: String,
    val teacherName: String,
    val roomName: String,
    val isPresent: Boolean,
    val remarks: String? = null,
    val recordedAt: String
)
