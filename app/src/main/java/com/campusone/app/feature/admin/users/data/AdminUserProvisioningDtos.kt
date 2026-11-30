package com.campusone.app.feature.admin.users.data

import kotlinx.serialization.Serializable

@Serializable
data class AdminUserProvisioningOptionsDto(
    val departments: List<DepartmentOptionDto>,
    val sections: List<SectionOptionDto>
)

@Serializable
data class DepartmentOptionDto(
    val id: String,
    val name: String
)

@Serializable
data class SectionOptionDto(
    val id: String,
    val name: String,
    val programName: String,
    val cohortStartYear: Int,
    val semesterNumber: Int
) {
    val label: String
        get() = "$programName · $cohortStartYear · Semester $semesterNumber · $name"
}

@Serializable
data class CreateTeacherRequestDto(
    val fullName: String,
    val email: String,
    val employeeId: String,
    val departmentId: String
)

@Serializable
data class CreateStudentRequestDto(
    val fullName: String,
    val email: String,
    val enrollmentNumber: String,
    val sectionId: String
)

@Serializable
data class ProvisionedUserResponseDto(
    val userId: String,
    val profileId: String,
    val fullName: String,
    val email: String,
    val role: String
)

@Serializable
data class ManagedUserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val roles: List<String>,
    val active: Boolean,
    val createdAt: String
)

@Serializable
data class ManagedUserPageDto(
    val users: List<ManagedUserDto>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)

@Serializable
data class UpdateUserStatusRequestDto(
    val active: Boolean
)
