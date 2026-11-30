package com.campusone.app.feature.notices.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.notices.data.NoticeCreateRequestDto
import com.campusone.app.feature.notices.data.NoticeDto
import com.campusone.app.feature.notices.data.PageNoticeDto

interface NoticeRepository {
    suspend fun getMyNotices(
        category: String? = null,
        important: Boolean? = null,
        search: String? = null,
        page: Int = 0
    ): Resource<PageNoticeDto>

    suspend fun getNotice(noticeId: String): Resource<NoticeDto>

    suspend fun getMyCreatedNotices(page: Int = 0): Resource<PageNoticeDto>
    
    suspend fun createNotice(request: NoticeCreateRequestDto): Resource<NoticeDto>
    
    suspend fun updateNotice(noticeId: String, request: NoticeCreateRequestDto): Resource<NoticeDto>

    suspend fun getAllNotices(
        status: String? = null,
        category: String? = null,
        important: Boolean? = null,
        search: String? = null,
        page: Int = 0
    ): Resource<PageNoticeDto>

    suspend fun publishNotice(noticeId: String): Resource<Unit>
}
