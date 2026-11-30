package com.campusone.app.feature.classes.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.classes.domain.ClassesRepository
import javax.inject.Inject

class ClassesRepositoryImpl @Inject constructor(
    private val api: ClassesApiService
) : ClassesRepository {

    override suspend fun getSessions(date: String?): Resource<List<ClassSessionDto>> {
        return try {
            val response = api.getSessions(date)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load classes")
        }
    }

    override suspend fun getSession(sessionId: String): Resource<ClassSessionDto> {
        return try {
            val response = api.getSession(sessionId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load class details")
        }
    }

    override suspend fun requestCancellation(sessionId: String, reason: String): Resource<Unit> {
        return try {
            api.requestCancellation(sessionId, CancelRequestDto(reason))
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to request cancellation")
        }
    }

    override suspend fun reschedule(sessionId: String, request: RescheduleRequestDto): Resource<Unit> {
        return try {
            api.reschedule(sessionId, request)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to reschedule class")
        }
    }

    override suspend fun changeRoom(sessionId: String, newRoomId: String, reason: String): Resource<Unit> {
        return try {
            api.changeRoom(sessionId, RoomChangeRequestDto(newRoomId, reason))
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to change room")
        }
    }

    override suspend fun changeTeacher(sessionId: String, request: TeacherChangeRequestDto): Resource<Unit> {
        return try {
            api.changeTeacher(sessionId, request)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to change teacher")
        }
    }
}
