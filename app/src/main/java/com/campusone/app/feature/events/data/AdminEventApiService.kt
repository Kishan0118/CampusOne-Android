package com.campusone.app.feature.events.data

import retrofit2.Response
import retrofit2.http.*

interface AdminEventApiService {

    @GET("api/v1/admin/events")
    suspend fun getAllEvents(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageEventDto

    @GET("api/v1/admin/events/my")
    suspend fun getMyCreatedEvents(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageEventDto

    @POST("api/v1/admin/events")
    suspend fun createEvent(@Body request: EventCreateRequestDto): EventDto

    @PUT("api/v1/admin/events/{eventId}")
    suspend fun updateEvent(
        @Path("eventId") eventId: String,
        @Body request: EventCreateRequestDto
    ): EventDto

    @POST("api/v1/admin/events/{eventId}/publish")
    suspend fun publishEvent(@Path("eventId") eventId: String): Response<Unit>

    @DELETE("api/v1/admin/events/{eventId}")
    suspend fun cancelEvent(@Path("eventId") eventId: String): Response<Unit>
}
