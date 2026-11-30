package com.campusone.app.feature.attendance.data

import retrofit2.http.*

interface AttendanceApiService {

    @GET("api/v1/attendance/session/{sessionId}")
    suspend fun getRoster(@Path("sessionId") sessionId: String): AttendanceRosterDto

    @POST("api/v1/attendance/session/{sessionId}/mark-list")
    suspend fun markAttendanceList(
        @Path("sessionId") sessionId: String,
        @Body requests: List<MarkAttendanceRequestDto>
    )

    @POST("api/v1/attendance/session/{sessionId}/bulk-present")
    suspend fun bulkMarkPresent(@Path("sessionId") sessionId: String)

    @GET("api/v1/attendance/my-summary")
    suspend fun getMySummary(): AttendanceSummaryDto

    @GET("api/v1/attendance/my-details")
    suspend fun getMyDetails(): List<AttendanceRecordDto>
}
