package com.bkplus.android.domain.usecase

import com.bkplus.android.data.local.entity.BudgetEntity
import com.bkplus.android.domain.repository.BudgetRepository
import javax.inject.Inject

class AddBudgetUseCase @Inject constructor(private val repository: BudgetRepository) {
    suspend operator fun invoke(budget: BudgetEntity) = repository.insert(budget)
}

class UpdateBudgetUseCase @Inject constructor(private val repository: BudgetRepository) {
    suspend operator fun invoke(budget: BudgetEntity) = repository.update(budget)
}

class DeleteBudgetUseCase @Inject constructor(private val repository: BudgetRepository) {
    suspend operator fun invoke(budget: BudgetEntity) = repository.delete(budget)
}

class GetAllBudgetsUseCase @Inject constructor(private val repository: BudgetRepository) {
    operator fun invoke() = repository.getAllBudgets()
}

class GetBudgetByIdUseCase @Inject constructor(private val repository: BudgetRepository) {
    suspend operator fun invoke(id: Int) = repository.getBudgetById(id)
}

class BudgetUseCases @Inject constructor(
    val add: AddBudgetUseCase,
    val update: UpdateBudgetUseCase,
    val delete: DeleteBudgetUseCase,
    val getAll: GetAllBudgetsUseCase,
    val getById: GetBudgetByIdUseCase
) 