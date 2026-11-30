package com.campusone.app.feature.admin.users.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminUserProvisioningApiService {
    @GET("api/v1/admin/users")
    suspend fun listUsers(
        @Query("search") search: String? = null,
        @Query("role") role: String? = null,
        @Query("active") active: Boolean? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): ManagedUserPageDto

    @GET("api/v1/admin/users/{userId}")
    suspend fun getUser(@Path("userId") userId: String): ManagedUserDto

    @PATCH("api/v1/admin/users/{userId}/status")
    suspend fun updateStatus(
        @Path("userId") userId: String,
        @Body request: UpdateUserStatusRequestDto
    ): ManagedUserDto

    @GET("api/v1/admin/users/options")
    suspend fun getOptions(): AdminUserProvisioningOptionsDto

    @POST("api/v1/admin/users/teachers")
    suspend fun createTeacher(@Body request: CreateTeacherRequestDto): ProvisionedUserResponseDto

    @POST("api/v1/admin/users/students")
    suspend fun createStudent(@Body request: CreateStudentRequestDto): ProvisionedUserResponseDto
}
