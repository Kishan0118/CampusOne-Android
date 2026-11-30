package com.campusone.app.feature.syllabus.admin.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminSyllabusApiService {

    @GET("api/v1/admin/syllabus/versions")
    suspend fun listVersions(
        @Query("subjectId") subjectId: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageAdminSyllabusVersionSummary

    @GET("api/v1/admin/syllabus/versions/{versionId}")
    suspend fun getVersionDetails(@Path("versionId") versionId: String): AdminSyllabusVersionDetailDto

    @POST("api/v1/admin/syllabus/versions/{versionId}/publish")
    suspend fun publishVersion(
        @Path("versionId") versionId: String,
        @Query("reason") reason: String? = null
    ): Response<Unit>

    @PUT("api/v1/admin/syllabus/units/{unitId}")
    suspend fun updateUnit(
        @Path("unitId") unitId: String,
        @Query("title") title: String
    ): Response<Unit>

    @PUT("api/v1/admin/syllabus/topics/{topicId}")
    suspend fun updateTopic(
        @Path("topicId") topicId: String,
        @Query("title") title: String,
        @Query("description") description: String? = null
    ): Response<Unit>
}
