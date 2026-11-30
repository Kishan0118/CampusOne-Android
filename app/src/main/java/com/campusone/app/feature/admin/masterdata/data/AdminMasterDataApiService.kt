package com.campusone.app.feature.admin.masterdata.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminMasterDataApiService {
    @GET("api/v1/admin/master-data/departments")
    suspend fun departments(@Query("active") active: Boolean? = null): List<DepartmentDto>
    @POST("api/v1/admin/master-data/departments")
    suspend fun createDepartment(@Body request: DepartmentRequest): DepartmentDto
    @PATCH("api/v1/admin/master-data/departments/{id}/active")
    suspend fun setDepartmentActive(@Path("id") id: String, @Body request: ActiveStatusRequest): DepartmentDto

    @GET("api/v1/admin/master-data/programs")
    suspend fun programs(@Query("active") active: Boolean? = null): List<ProgramDto>
    @POST("api/v1/admin/master-data/programs")
    suspend fun createProgram(@Body request: ProgramRequest): ProgramDto
    @PATCH("api/v1/admin/master-data/programs/{id}/active")
    suspend fun setProgramActive(@Path("id") id: String, @Body request: ActiveStatusRequest): ProgramDto

    @GET("api/v1/admin/master-data/academic-years")
    suspend fun academicYears(): List<AcademicYearDto>
    @POST("api/v1/admin/master-data/academic-years")
    suspend fun createAcademicYear(@Body request: AcademicYearRequest): AcademicYearDto

    @GET("api/v1/admin/master-data/semesters")
    suspend fun semesters(@Query("active") active: Boolean? = null): List<SemesterDto>
    @POST("api/v1/admin/master-data/semesters")
    suspend fun createSemester(@Body request: SemesterRequest): SemesterDto
    @PATCH("api/v1/admin/master-data/semesters/{id}/active")
    suspend fun setSemesterActive(@Path("id") id: String, @Body request: ActiveStatusRequest): SemesterDto

    @GET("api/v1/admin/master-data/cohorts")
    suspend fun cohorts(): List<CohortDto>
    @POST("api/v1/admin/master-data/cohorts")
    suspend fun createCohort(@Body request: CohortRequest): CohortDto

    @GET("api/v1/admin/master-data/sections")
    suspend fun sections(@Query("active") active: Boolean? = null): List<SectionDto>
    @POST("api/v1/admin/master-data/sections")
    suspend fun createSection(@Body request: SectionRequest): SectionDto
    @PATCH("api/v1/admin/master-data/sections/{id}/active")
    suspend fun setSectionActive(@Path("id") id: String, @Body request: ActiveStatusRequest): SectionDto
}
