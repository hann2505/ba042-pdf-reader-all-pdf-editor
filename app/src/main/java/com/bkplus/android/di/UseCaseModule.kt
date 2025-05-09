package com.bkplus.android.di

import com.bkplus.android.repository.TransactionRepository
import com.bkplus.android.repository.ExpendRepository
import com.bkplus.android.repository.IncomeRepository
import com.bkplus.android.repository.LoanRepository
import com.bkplus.android.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Singleton
    @Provides
    fun provideTransactionUseCases(repository: TransactionRepository): TransactionUseCases =
        TransactionUseCases(
            add = AddTransactionUseCase(repository),
            update = UpdateTransactionUseCase(repository),
            delete = DeleteTransactionUseCase(repository),
            getAll = GetAllTransactionsUseCase(repository),
            getById = GetTransactionByIdUseCase(repository)
        )

    @Singleton
    @Provides
    fun provideExpendUseCases(repository: ExpendRepository): ExpendUseCases =
        ExpendUseCases(
            add = AddExpendUseCase(repository),
            update = UpdateExpendUseCase(repository),
            delete = DeleteExpendUseCase(repository),
            getAll = GetAllExpendsUseCase(repository),
            getById = GetExpendByIdUseCase(repository)
        )

    @Singleton
    @Provides
    fun provideIncomeUseCases(repository: IncomeRepository): IncomeUseCases =
        IncomeUseCases(
            add = AddIncomeUseCase(repository),
            update = UpdateIncomeUseCase(repository),
            delete = DeleteIncomeUseCase(repository),
            getAll = GetAllIncomesUseCase(repository),
            getById = GetIncomeByIdUseCase(repository)
        )

    @Singleton
    @Provides
    fun provideLoanUseCases(repository: LoanRepository): LoanUseCases =
        LoanUseCases(
            add = AddLoanUseCase(repository),
            update = UpdateLoanUseCase(repository),
            delete = DeleteLoanUseCase(repository),
            getAll = GetAllLoansUseCase(repository),
            getById = GetLoanByIdUseCase(repository)
        )
} 