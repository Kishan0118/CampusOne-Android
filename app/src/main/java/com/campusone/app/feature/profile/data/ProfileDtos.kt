package com.campusone.app.feature.profile.data

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileResponseDto(
    val userId: String,
    val email: String,
    val fullName: String,
    val collegeId: String,
    val roles: Set<String>,
    val studentProfile: StudentDetailDto? = null,
    val teacherProfile: TeacherDetailDto? = null
)

@Serializable
data class StudentDetailDto(
    val profileId: String,
    val enrollmentNumber: String,
    val sectionName: String,
    val programName: String
)

@Serializable
data class TeacherDetailDto(
    val profileId: String,
    val employeeId: String,
    val departmentName: String
)
