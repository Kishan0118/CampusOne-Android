package com.campusone.app.feature.syllabus.admin.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.admin.domain.AdminSyllabusRepository
import javax.inject.Inject

class AdminSyllabusRepositoryImpl @Inject constructor(
    private val api: AdminSyllabusApiService
) : AdminSyllabusRepository {

    override suspend fun listVersions(
        subjectId: String?,
        status: String?,
        page: Int
    ): Resource<PageAdminSyllabusVersionSummary> {
        return try {
            val response = api.listVersions(subjectId, status, page)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load syllabus versions")
        }
    }

    override suspend fun getVersionDetails(versionId: String): Resource<AdminSyllabusVersionDetailDto> {
        return try {
            val response = api.getVersionDetails(versionId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load version details")
        }
    }

    override suspend fun publishVersion(versionId: String, reason: String?): Resource<Unit> {
        return try {
            val response = api.publishVersion(versionId, reason)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error("Publish failed: HTTP ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to publish version")
        }
    }

    override suspend fun updateUnit(unitId: String, title: String): Resource<Unit> {
        return try {
            val response = api.updateUnit(unitId, title)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error("Update failed: HTTP ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update unit")
        }
    }

    override suspend fun updateTopic(
        topicId: String,
        title: String,
        description: String?
    ): Resource<Unit> {
        return try {
            val response = api.updateTopic(topicId, title, description)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error("Update failed: HTTP ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update topic")
        }
    }
}
