package com.campusone.app.feature.notices.data

import retrofit2.Response
import retrofit2.http.*

interface AdminNoticeApiService {

    @GET("api/v1/admin/notices")
    suspend fun getAllNotices(
        @Query("status") status: String? = null,
        @Query("category") category: String? = null,
        @Query("important") important: Boolean? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageNoticeDto

    @GET("api/v1/admin/notices/my")
    suspend fun getMyCreatedNotices(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageNoticeDto

    @POST("api/v1/admin/notices")
    suspend fun createNotice(@Body request: NoticeCreateRequestDto): NoticeDto

    @PUT("api/v1/admin/notices/{noticeId}")
    suspend fun updateNotice(
        @Path("noticeId") noticeId: String,
        @Body request: NoticeCreateRequestDto
    ): NoticeDto

    @POST("api/v1/admin/notices/{noticeId}/publish")
    suspend fun publishNotice(@Path("noticeId") noticeId: String): Response<Unit>
}
