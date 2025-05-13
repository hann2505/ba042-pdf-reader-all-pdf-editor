package com.bkplus.android.di

import com.bkplus.android.data.local.dao.ExpendDao
import com.bkplus.android.data.repository.ExpendRepositoryImpl
import com.bkplus.android.domain.repository.ExpendRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Singleton
    @Provides
    fun provideExpendRepository(dao: ExpendDao): ExpendRepository = ExpendRepositoryImpl(dao)

} 