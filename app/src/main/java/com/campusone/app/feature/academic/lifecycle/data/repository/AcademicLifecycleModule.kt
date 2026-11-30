package com.campusone.app.feature.academic.lifecycle.data.repository

import com.campusone.app.feature.academic.lifecycle.data.api.AcademicLifecycleApiService
import com.campusone.app.feature.academic.lifecycle.domain.repository.AcademicLifecycleRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AcademicLifecycleModule {

    @Provides
    @Singleton
    fun provideAcademicLifecycleApiService(retrofit: Retrofit): AcademicLifecycleApiService {
        return retrofit.create(AcademicLifecycleApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAcademicLifecycleRepository(api: AcademicLifecycleApiService): AcademicLifecycleRepository {
        return AcademicLifecycleRepositoryImpl(api)
    }
}
