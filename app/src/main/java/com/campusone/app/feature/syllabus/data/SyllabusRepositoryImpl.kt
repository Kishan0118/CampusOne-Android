package com.campusone.app.feature.syllabus.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.syllabus.domain.SyllabusRepository
import javax.inject.Inject

class SyllabusRepositoryImpl @Inject constructor(
    private val api: SyllabusApiService
) : SyllabusRepository {

    override suspend fun getMySyllabus(): Resource<SyllabusResponseDto> {
        return try {
            val response = api.getMySyllabus()
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load syllabus")
        }
    }

    override suspend fun getSubjectDetails(subjectId: String): Resource<SubjectDetailDto> {
        return try {
            val response = api.getSubjectDetails(subjectId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load subject details")
        }
    }

    override suspend fun markTopicComplete(topicId: String): Resource<Unit> {
        return try {
            val response = api.markTopicComplete(topicId)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error("Failed to mark topic as complete")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An error occurred")
        }
    }

    override suspend fun markTopicIncomplete(topicId: String): Resource<Unit> {
        return try {
            val response = api.markTopicIncomplete(topicId)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error("Failed to mark topic as incomplete")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An error occurred")
        }
    }
}
