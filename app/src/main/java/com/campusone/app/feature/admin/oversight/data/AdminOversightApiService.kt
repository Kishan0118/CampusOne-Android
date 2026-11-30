package com.campusone.app.feature.admin.oversight.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminOversightApiService {
    @GET("api/v1/admin/oversight/classes")
    suspend fun getClasses(
        @Query("from") fromDate: String,
        @Query("to") toDate: String,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): AdminClassSessionPageDto

    @GET("api/v1/admin/oversight/classes/{sessionId}/attendance")
    suspend fun getAttendance(@Path("sessionId") sessionId: String): AdminAttendanceSessionDetailsDto
}
