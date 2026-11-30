package com.campusone.app.feature.syllabus.data

import com.campusone.app.feature.syllabus.domain.AdminSyllabusRepository
import com.campusone.app.feature.syllabus.domain.SyllabusRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SyllabusModule {

    @Provides
    @Singleton
    fun provideSyllabusApiService(retrofit: Retrofit): SyllabusApiService {
        return retrofit.create(SyllabusApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSyllabusRepository(api: SyllabusApiService): SyllabusRepository {
        return SyllabusRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideAdminSyllabusApiService(retrofit: Retrofit): AdminSyllabusApiService {
        return retrofit.create(AdminSyllabusApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAdminSyllabusRepository(api: AdminSyllabusApiService): AdminSyllabusRepository {
        return AdminSyllabusRepositoryImpl(api)
    }
}
