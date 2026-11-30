package com.campusone.app.feature.classes.data

import com.campusone.app.feature.classes.domain.ClassesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ClassesModule {

    @Provides
    @Singleton
    fun provideClassesApiService(retrofit: Retrofit): ClassesApiService {
        return retrofit.create(ClassesApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideClassesRepository(api: ClassesApiService): ClassesRepository {
        return ClassesRepositoryImpl(api)
    }
}
