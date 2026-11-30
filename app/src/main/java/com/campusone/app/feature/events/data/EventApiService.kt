package com.campusone.app.feature.events.data

import retrofit2.http.*

interface EventApiService {

    @GET("api/v1/events")
    suspend fun getMyEvents(
        @Query("search") search: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageEventDto

    @GET("api/v1/events/{eventId}")
    suspend fun getEvent(@Path("eventId") eventId: String): EventDto

    @POST("api/v1/events/{eventId}/registrations")
    suspend fun register(@Path("eventId") eventId: String): RegistrationResponseDto

    @DELETE("api/v1/events/{eventId}/registrations")
    suspend fun cancelRegistration(@Path("eventId") eventId: String)
}
