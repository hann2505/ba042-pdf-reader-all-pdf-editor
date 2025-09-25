package com.bkplus.android.di

import android.content.Context
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.ui.tools.reader.QueryData
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Singleton
    @Provides
    fun provideQueryData(
        @ApplicationContext context: Context
    ) = QueryData(context)

} 