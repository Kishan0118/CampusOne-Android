package com.campusone.app.feature.admin.users.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.admin.users.domain.AdminUserProvisioningRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class AdminUserProvisioningRepositoryImpl @Inject constructor(
    private val api: AdminUserProvisioningApiService
) : AdminUserProvisioningRepository {

    override suspend fun listUsers(
        search: String?,
        role: String?,
        active: Boolean?,
        page: Int,
        size: Int
    ): Resource<ManagedUserPageDto> = try {
        Resource.Success(api.listUsers(search, role, active, page, size))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load users")
    }

    override suspend fun getUser(userId: String): Resource<ManagedUserDto> = try {
        Resource.Success(api.getUser(userId))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load user details")
    }

    override suspend fun updateUserStatus(
        userId: String,
        request: UpdateUserStatusRequestDto
    ): Resource<ManagedUserDto> = try {
        Resource.Success(api.updateStatus(userId, request))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to update user status")
    }

    override suspend fun getOptions(): Resource<AdminUserProvisioningOptionsDto> = try {
        Resource.Success(api.getOptions())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load departments and sections")
    }

    override suspend fun createTeacher(
        request: CreateTeacherRequestDto
    ): Resource<ProvisionedUserResponseDto> = try {
        Resource.Success(api.createTeacher(request))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to create teacher")
    }

    override suspend fun createStudent(
        request: CreateStudentRequestDto
    ): Resource<ProvisionedUserResponseDto> = try {
        Resource.Success(api.createStudent(request))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to create student")
    }
}
