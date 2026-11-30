package com.campusone.app.feature.admin.oversight.data

import com.campusone.app.feature.admin.oversight.domain.AdminOversightRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AdminOversightModule {

    @Provides
    @Singleton
    fun provideApi(retrofit: Retrofit): AdminOversightApiService =
        retrofit.create(AdminOversightApiService::class.java)

    @Provides
    @Singleton
    fun provideRepository(api: AdminOversightApiService): AdminOversightRepository =
        AdminOversightRepositoryImpl(api)
}
