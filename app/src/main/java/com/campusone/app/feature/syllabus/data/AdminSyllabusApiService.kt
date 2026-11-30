package com.campusone.app.feature.syllabus.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface AdminSyllabusApiService {

    @GET("api/v1/admin/syllabus/subjects")
    suspend fun listSubjects(): List<AdminSyllabusSubjectDto>

    @Multipart
    @POST("api/v1/admin/syllabus/uploads")
    suspend fun uploadSyllabus(
        @Part file: MultipartBody.Part,
        @Part("subjectId") subjectId: RequestBody
    ): AdminSyllabusVersionSummaryDto

    @GET("api/v1/admin/syllabus/versions")
    suspend fun listVersions(
        @Query("subjectId") subjectId: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageAdminSyllabusVersionSummaryDto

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
