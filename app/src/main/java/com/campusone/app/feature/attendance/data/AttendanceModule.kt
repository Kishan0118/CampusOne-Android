package com.campusone.app.feature.attendance.data

import com.campusone.app.feature.attendance.domain.AttendanceRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AttendanceModule {

    @Provides
    @Singleton
    fun provideAttendanceApiService(retrofit: Retrofit): AttendanceApiService {
        return retrofit.create(AttendanceApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAttendanceRepository(api: AttendanceApiService): AttendanceRepository {
        return AttendanceRepositoryImpl(api)
    }
}
