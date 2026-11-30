package com.campusone.app.feature.admin.users.data

import com.campusone.app.feature.admin.users.domain.AdminUserProvisioningRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AdminUserProvisioningModule {

    @Provides
    @Singleton
    fun provideApi(retrofit: Retrofit): AdminUserProvisioningApiService =
        retrofit.create(AdminUserProvisioningApiService::class.java)

    @Provides
    @Singleton
    fun provideRepository(api: AdminUserProvisioningApiService): AdminUserProvisioningRepository =
        AdminUserProvisioningRepositoryImpl(api)
}
