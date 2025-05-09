package com.bkplus.android.di

import com.bkplus.android.database.TransactionDao
import com.bkplus.android.database.ExpendDao
import com.bkplus.android.database.IncomeDao
import com.bkplus.android.database.LoanDao
import com.bkplus.android.repository.TransactionRepository
import com.bkplus.android.repository.TransactionRepositoryImpl
import com.bkplus.android.repository.ExpendRepository
import com.bkplus.android.repository.ExpendRepositoryImpl
import com.bkplus.android.repository.IncomeRepository
import com.bkplus.android.repository.IncomeRepositoryImpl
import com.bkplus.android.repository.LoanRepository
import com.bkplus.android.repository.LoanRepositoryImpl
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
    fun provideTransactionRepository(dao: TransactionDao): TransactionRepository =
        TransactionRepositoryImpl(dao)

    @Singleton
    @Provides
    fun provideExpendRepository(dao: ExpendDao): ExpendRepository = ExpendRepositoryImpl(dao)

    @Singleton
    @Provides
    fun provideIncomeRepository(dao: IncomeDao): IncomeRepository = IncomeRepositoryImpl(dao)

    @Singleton
    @Provides
    fun provideLoanRepository(dao: LoanDao): LoanRepository = LoanRepositoryImpl(dao)
} 