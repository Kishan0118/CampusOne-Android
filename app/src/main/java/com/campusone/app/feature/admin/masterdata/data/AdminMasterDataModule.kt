package com.campusone.app.feature.admin.masterdata.data

import com.campusone.app.feature.admin.masterdata.domain.AdminMasterDataRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AdminMasterDataModule {
    @Provides @Singleton
    fun provideApi(retrofit: Retrofit): AdminMasterDataApiService = retrofit.create(AdminMasterDataApiService::class.java)
    @Provides @Singleton
    fun provideRepository(api: AdminMasterDataApiService): AdminMasterDataRepository = AdminMasterDataRepositoryImpl(api)
}
