package com.bkplus.android.di

import com.bkplus.android.domain.repository.BudgetRepository
import com.bkplus.android.domain.repository.ExpendRepository
import com.bkplus.android.domain.usecase.AddBudgetUseCase
import com.bkplus.android.domain.usecase.AddExpendUseCase
import com.bkplus.android.domain.usecase.BudgetUseCases
import com.bkplus.android.domain.usecase.DeleteBudgetUseCase
import com.bkplus.android.domain.usecase.DeleteExpendUseCase
import com.bkplus.android.domain.usecase.ExpendUseCases
import com.bkplus.android.domain.usecase.GetAllBudgetsUseCase
import com.bkplus.android.domain.usecase.GetAllExpendsUseCase
import com.bkplus.android.domain.usecase.GetBudgetByIdUseCase
import com.bkplus.android.domain.usecase.GetExpendByIdUseCase
import com.bkplus.android.domain.usecase.GetExpendsByBudgetIdUseCase
import com.bkplus.android.domain.usecase.UpdateBudgetUseCase
import com.bkplus.android.domain.usecase.UpdateExpendUseCase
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
    fun provideExpendUseCases(repository: ExpendRepository): ExpendUseCases =
        ExpendUseCases(
            add = AddExpendUseCase(repository),
            update = UpdateExpendUseCase(repository),
            delete = DeleteExpendUseCase(repository),
            getAll = GetAllExpendsUseCase(repository),
            getById = GetExpendByIdUseCase(repository),
            getByBudgetId = GetExpendsByBudgetIdUseCase(repository)
        )

    @Singleton
    @Provides
    fun provideBudgetUseCase(repository: BudgetRepository): BudgetUseCases =
        BudgetUseCases(
            add = AddBudgetUseCase(repository),
            update = UpdateBudgetUseCase(repository),
            delete = DeleteBudgetUseCase(repository),
            getAll = GetAllBudgetsUseCase(repository),
            getById = GetBudgetByIdUseCase(repository)
        )
} 