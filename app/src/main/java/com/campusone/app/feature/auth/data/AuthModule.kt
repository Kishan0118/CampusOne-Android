package com.campusone.app.feature.auth.data

import com.campusone.app.feature.auth.domain.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    @Named("refresh")
    fun provideRefreshApiService(
        @Named("unauthenticated") retrofit: Retrofit
    ): AuthApiService = retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideAuthRepository(api: AuthApiService, tokenManager: com.campusone.app.core.security.TokenManager): AuthRepository {
        return AuthRepositoryImpl(api, tokenManager)
    }
}
