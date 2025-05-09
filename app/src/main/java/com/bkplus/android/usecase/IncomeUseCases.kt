package com.bkplus.android.usecase

import com.bkplus.android.model.IncomeEntity
import com.bkplus.android.repository.IncomeRepository
import javax.inject.Inject

class AddIncomeUseCase @Inject constructor(private val repository: IncomeRepository) {
    suspend operator fun invoke(income: IncomeEntity) = repository.insert(income)
}

class UpdateIncomeUseCase @Inject constructor(private val repository: IncomeRepository) {
    suspend operator fun invoke(income: IncomeEntity) = repository.update(income)
}

class DeleteIncomeUseCase @Inject constructor(private val repository: IncomeRepository) {
    suspend operator fun invoke(income: IncomeEntity) = repository.delete(income)
}

class GetAllIncomesUseCase @Inject constructor(private val repository: IncomeRepository) {
    operator fun invoke() = repository.getAllIncomes()
}

class GetIncomeByIdUseCase @Inject constructor(private val repository: IncomeRepository) {
    suspend operator fun invoke(id: Int) = repository.getIncomeById(id)
}

class IncomeUseCases @Inject constructor(
    val add: AddIncomeUseCase,
    val update: UpdateIncomeUseCase,
    val delete: DeleteIncomeUseCase,
    val getAll: GetAllIncomesUseCase,
    val getById: GetIncomeByIdUseCase
) 