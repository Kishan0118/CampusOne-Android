package com.campusone.app.feature.events.data

import com.campusone.app.feature.events.domain.EventRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EventModule {

    @Provides
    @Singleton
    fun provideEventApiService(retrofit: Retrofit): EventApiService {
        return retrofit.create(EventApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAdminEventApiService(retrofit: Retrofit): AdminEventApiService {
        return retrofit.create(AdminEventApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideEventRepository(
        api: EventApiService,
        adminApi: AdminEventApiService
    ): EventRepository {
        return EventRepositoryImpl(api, adminApi)
    }
}
