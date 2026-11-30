package com.campusone.app.feature.notices.data

import com.campusone.app.feature.notices.domain.NoticeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NoticeModule {

    @Provides
    @Singleton
    fun provideNoticeApiService(retrofit: Retrofit): NoticeApiService {
        return retrofit.create(NoticeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAdminNoticeApiService(retrofit: Retrofit): AdminNoticeApiService {
        return retrofit.create(AdminNoticeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideNoticeRepository(
        api: NoticeApiService,
        adminApi: AdminNoticeApiService
    ): NoticeRepository {
        return NoticeRepositoryImpl(api, adminApi)
    }
}
