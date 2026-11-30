package com.campusone.app.feature.profile.data

import com.campusone.app.core.common.Resource
import com.campusone.app.feature.profile.domain.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val api: ProfileApiService
) : ProfileRepository {

    override suspend fun getProfile(): Resource<UserProfileResponseDto> {
        return try {
            val response = api.getProfile()
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load profile")
        }
    }
}
