package com.campusone.app.feature.classes.data

import retrofit2.http.*

interface ClassesApiService {

    @GET("api/v1/classes")
    suspend fun getSessions(@Query("date") date: String? = null): List<ClassSessionDto>

    @GET("api/v1/classes/{sessionId}")
    suspend fun getSession(@Path("sessionId") sessionId: String): ClassSessionDto

    @POST("api/v1/classes/{sessionId}/cancel-request")
    suspend fun requestCancellation(
        @Path("sessionId") sessionId: String,
        @Body request: CancelRequestDto
    )

    @POST("api/v1/classes/{sessionId}/reschedule")
    suspend fun reschedule(
        @Path("sessionId") sessionId: String,
        @Body request: RescheduleRequestDto
    )

    @POST("api/v1/classes/{sessionId}/change-room")
    suspend fun changeRoom(
        @Path("sessionId") sessionId: String,
        @Body request: RoomChangeRequestDto
    )

    @POST("api/v1/classes/{sessionId}/change-teacher")
    suspend fun changeTeacher(
        @Path("sessionId") sessionId: String,
        @Body request: TeacherChangeRequestDto
    )
}
