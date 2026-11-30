package com.campusone.app.feature.notices.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface NoticeApiService {

    @GET("api/v1/notices")
    suspend fun getMyNotices(
        @Query("category") category: String? = null,
        @Query("important") important: Boolean? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageNoticeDto

    @GET("api/v1/notices/{noticeId}")
    suspend fun getNotice(@Path("noticeId") noticeId: String): NoticeDto
}
