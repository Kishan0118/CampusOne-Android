package com.campusone.app.feature.profile.domain

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.profile.data.UserProfileResponseDto

interface ProfileRepository {
    suspend fun getProfile(): Resource<UserProfileResponseDto>
}
