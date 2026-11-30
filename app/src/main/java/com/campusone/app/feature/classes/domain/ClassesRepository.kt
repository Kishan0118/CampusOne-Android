package com.campusone.app.feature.classes.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.classes.data.ClassSessionDto
import com.campusone.app.feature.classes.data.RescheduleRequestDto
import com.campusone.app.feature.classes.data.TeacherChangeRequestDto

interface ClassesRepository {
    suspend fun getSessions(date: String? = null): Resource<List<ClassSessionDto>>
    suspend fun getSession(sessionId: String): Resource<ClassSessionDto>
    suspend fun requestCancellation(sessionId: String, reason: String): Resource<Unit>
    suspend fun reschedule(sessionId: String, request: RescheduleRequestDto): Resource<Unit>
    suspend fun changeRoom(sessionId: String, newRoomId: String, reason: String): Resource<Unit>
    suspend fun changeTeacher(sessionId: String, request: TeacherChangeRequestDto): Resource<Unit>
}
