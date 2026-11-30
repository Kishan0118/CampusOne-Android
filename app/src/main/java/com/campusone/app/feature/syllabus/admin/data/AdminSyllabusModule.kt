package com.campusone.app.feature.syllabus.admin.data

import com.campusone.app.feature.syllabus.admin.domain.AdminSyllabusRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AdminSyllabusModule {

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
