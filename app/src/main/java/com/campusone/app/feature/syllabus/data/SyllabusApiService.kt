package com.campusone.app.feature.syllabus.data

import retrofit2.Response
import retrofit2.http.*

interface SyllabusApiService {

    @GET("api/v1/syllabus")
    suspend fun getMySyllabus(): SyllabusResponseDto

    @GET("api/v1/syllabus/subjects/{subjectId}")
    suspend fun getSubjectDetails(@Path("subjectId") subjectId: String): SubjectDetailDto

    @PUT("api/v1/syllabus/topics/{topicId}/progress")
    suspend fun markTopicComplete(@Path("topicId") topicId: String): Response<Unit>

    @DELETE("api/v1/syllabus/topics/{topicId}/progress")
    suspend fun markTopicIncomplete(@Path("topicId") topicId: String): Response<Unit>
}
