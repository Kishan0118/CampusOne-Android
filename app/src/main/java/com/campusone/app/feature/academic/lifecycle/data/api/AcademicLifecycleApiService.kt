package com.campusone.app.feature.academic.lifecycle.data.api

import com.campusone.app.feature.academic.lifecycle.data.dto.*
import retrofit2.http.*

interface AcademicLifecycleApiService {

    @GET("api/v1/admin/students")
    suspend fun searchStudents(
        @Query("query") query: String? = null,
        @Query("sectionId") sectionId: String? = null,
        @Query("semesterId") semesterId: String? = null,
        @Query("programId") programId: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageAdminStudentSummary

    @GET("api/v1/admin/students/{studentId}/academic-state")
    suspend fun getStudentState(@Path("studentId") studentId: String): AcademicStateResponse

    @GET("api/v1/admin/students/{studentId}/academic-history")
    suspend fun getStudentHistory(@Path("studentId") studentId: String): List<AcademicHistoryResponse>

    @POST("api/v1/admin/students/{studentId}/promotions")
    suspend fun promote(@Path("studentId") studentId: String, @Body request: PromotionRequest): PromotionOperationResponse

    @POST("api/v1/admin/promotions")
    suspend fun bulkPromote(@Body request: BulkPromotionRequest): PromotionOperationResponse

    @GET("api/v1/admin/promotions/{operationId}")
    suspend fun getOperation(@Path("operationId") operationId: String): PromotionOperationResponse

    @POST("api/v1/admin/students/{studentId}/corrections")
    suspend fun correction(@Path("studentId") studentId: String, @Body request: CorrectionRequest): PromotionOperationResponse

    @POST("api/v1/admin/students/{studentId}/section-changes")
    suspend fun sectionChange(@Path("studentId") studentId: String, @Body request: SectionChangeRequest): PromotionOperationResponse
}
