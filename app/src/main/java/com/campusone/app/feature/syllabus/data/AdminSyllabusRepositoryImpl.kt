package com.campusone.app.feature.syllabus.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class AdminSyllabusRepositoryImpl @Inject constructor(
    private val api: AdminSyllabusApiService
) : AdminSyllabusRepository {

    override suspend fun listSubjects(): Resource<List<AdminSyllabusSubjectDto>> {
        return try {
            Resource.Success(api.listSubjects())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load subjects")
        }
    }

    override suspend fun uploadSyllabus(
        subjectId: String,
        fileBytes: ByteArray,
        fileName: String
    ): Resource<AdminSyllabusVersionSummaryDto> {
        return try {
            val fileRequestBody = fileBytes.toRequestBody("application/pdf".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", fileName, fileRequestBody)
            val subjectIdBody = subjectId.toRequestBody("text/plain".toMediaTypeOrNull())
            val response = api.uploadSyllabus(filePart, subjectIdBody)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to upload syllabus")
        }
    }

    override suspend fun listVersions(
        subjectId: String?,
        status: String?,
        page: Int
    ): Resource<PageAdminSyllabusVersionSummaryDto> {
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
                Resource.Error(response.errorBody()?.string() ?: "Failed to publish version")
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
                Resource.Error(response.errorBody()?.string() ?: "Failed to update unit")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update unit")
        }
    }

    override suspend fun updateTopic(topicId: String, title: String, description: String?): Resource<Unit> {
        return try {
            val response = api.updateTopic(topicId, title, description)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error(response.errorBody()?.string() ?: "Failed to update topic")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update topic")
        }
    }
}
