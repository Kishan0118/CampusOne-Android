package com.campusone.app.feature.dashboard.data

import kotlinx.serialization.Serializable

@Serializable
data class DashboardResponseDto(
    val userRole: String,
    val todayClasses: List<ClassSessionDto>,
    val attendanceSummary: AttendanceSummaryDto? = null,
    val syllabusProgress: SyllabusProgressDto? = null,
    val notices: List<NoticeDto>,
    val upcomingEvents: List<EventDto>,
    val teacherData: TeacherDashboardDetailsDto? = null,
    val adminData: AdminDashboardDetailsDto? = null
)

@Serializable
data class ClassSessionDto(
    val id: String,
    val subjectName: String,
    val startTime: String,
    val endTime: String,
    val roomName: String,
    val teacherName: String,
    val status: String
)

@Serializable
data class AttendanceSummaryDto(
    val totalHeld: Long,
    val totalAttended: Long,
    val percentage: Double
)

@Serializable
data class SyllabusProgressDto(
    val totalTopics: Long,
    val completedTopics: Long,
    val percentage: Double
)

@Serializable
data class NoticeDto(
    val id: String,
    val title: String,
    val content: String,
    val publishedAt: String
)

@Serializable
data class EventDto(
    val id: String,
    val title: String,
    val startTime: String,
    val venueName: String
)

@Serializable
data class TeacherDashboardDetailsDto(
    val pendingAttendanceCount: Long
)

@Serializable
data class AdminDashboardDetailsDto(
    val activeStudents: Long,
    val activeTeachers: Long,
    val classesToday: Long,
    val unpublishedNotices: Long,
    val unpublishedEvents: Long
)
