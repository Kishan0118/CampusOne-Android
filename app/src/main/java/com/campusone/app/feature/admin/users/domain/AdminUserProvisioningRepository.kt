package com.campusone.app.feature.admin.users.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.users.data.AdminUserProvisioningOptionsDto
import com.campusone.app.feature.admin.users.data.CreateStudentRequestDto
import com.campusone.app.feature.admin.users.data.CreateTeacherRequestDto
import com.campusone.app.feature.admin.users.data.ManagedUserDto
import com.campusone.app.feature.admin.users.data.ManagedUserPageDto
import com.campusone.app.feature.admin.users.data.ProvisionedUserResponseDto
import com.campusone.app.feature.admin.users.data.UpdateUserStatusRequestDto

interface AdminUserProvisioningRepository {
    suspend fun listUsers(search: String?, role: String?, active: Boolean?, page: Int = 0, size: Int = 20): Resource<ManagedUserPageDto>
    suspend fun getUser(userId: String): Resource<ManagedUserDto>
    suspend fun updateUserStatus(userId: String, request: UpdateUserStatusRequestDto): Resource<ManagedUserDto>
    suspend fun getOptions(): Resource<AdminUserProvisioningOptionsDto>
    suspend fun createTeacher(request: CreateTeacherRequestDto): Resource<ProvisionedUserResponseDto>
    suspend fun createStudent(request: CreateStudentRequestDto): Resource<ProvisionedUserResponseDto>
}
