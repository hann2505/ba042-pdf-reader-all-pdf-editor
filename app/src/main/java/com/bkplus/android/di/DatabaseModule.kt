package com.bkplus.android.di

import android.content.Context
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.database.RoomDB
import com.bkplus.android.database.DbDao
import com.bkplus.android.database.TransactionDao
import com.bkplus.android.database.ExpendDao
import com.bkplus.android.database.IncomeDao
import com.bkplus.android.database.LoanDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class DatabaseModule {
    @Singleton
    @Provides
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): RoomDB {
        return RoomDB.getInstance(context)
    }

    @Singleton
    @Provides
    fun provideBasePrefers(@ApplicationContext context: Context): BasePrefers {
        return BasePrefers.initPrefs(context)
    }

    @Singleton
    @Provides
    fun provideWallpaperDao(roomDB: RoomDB): DbDao {
        return roomDB.itemDB()
    }

    @Singleton
    @Provides
    fun provideTransactionDao(roomDB: RoomDB): TransactionDao {
        return roomDB.transactionDao()
    }

    @Singleton
    @Provides
    fun provideExpendDao(roomDB: RoomDB): ExpendDao = roomDB.expendDao()

    @Singleton
    @Provides
    fun provideIncomeDao(roomDB: RoomDB): IncomeDao = roomDB.incomeDao()

    @Singleton
    @Provides
    fun provideLoanDao(roomDB: RoomDB): LoanDao = roomDB.loanDao()
}
