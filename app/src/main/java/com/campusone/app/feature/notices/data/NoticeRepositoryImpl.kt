package com.campusone.app.feature.notices.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.notices.domain.NoticeRepository
import javax.inject.Inject

class NoticeRepositoryImpl @Inject constructor(
    private val api: NoticeApiService,
    private val adminApi: AdminNoticeApiService
) : NoticeRepository {

    override suspend fun getMyNotices(
        category: String?,
        important: Boolean?,
        search: String?,
        page: Int
    ): Resource<PageNoticeDto> {
        return try {
            val response = api.getMyNotices(category, important, search, page)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load notices")
        }
    }

    override suspend fun getNotice(noticeId: String): Resource<NoticeDto> {
        return try {
            val response = api.getNotice(noticeId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load notice details")
        }
    }

    override suspend fun getMyCreatedNotices(page: Int): Resource<PageNoticeDto> {
        return try {
            val response = adminApi.getMyCreatedNotices(page)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load your notices")
        }
    }

    override suspend fun createNotice(request: NoticeCreateRequestDto): Resource<NoticeDto> {
        return try {
            val response = adminApi.createNotice(request)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create notice")
        }
    }

    override suspend fun updateNotice(noticeId: String, request: NoticeCreateRequestDto): Resource<NoticeDto> {
        return try {
            val response = adminApi.updateNotice(noticeId, request)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update notice")
        }
    }

    override suspend fun getAllNotices(
        status: String?,
        category: String?,
        important: Boolean?,
        search: String?,
        page: Int
    ): Resource<PageNoticeDto> {
        return try {
            val response = adminApi.getAllNotices(status, category, important, search, page)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load notices")
        }
    }

    override suspend fun publishNotice(noticeId: String): Resource<Unit> {
        return try {
            val response = adminApi.publishNotice(noticeId)
            if (response.isSuccessful) Resource.Success(Unit)
            else Resource.Error("Failed to publish notice")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An error occurred")
        }
    }
}
