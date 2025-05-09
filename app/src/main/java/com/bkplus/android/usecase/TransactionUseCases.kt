package com.bkplus.android.usecase

import com.bkplus.android.model.TransactionEntity
import com.bkplus.android.repository.TransactionRepository
import javax.inject.Inject

class AddTransactionUseCase @Inject constructor(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: TransactionEntity) = repository.insert(transaction)
}

class UpdateTransactionUseCase @Inject constructor(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: TransactionEntity) = repository.update(transaction)
}

class DeleteTransactionUseCase @Inject constructor(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: TransactionEntity) = repository.delete(transaction)
}

class GetAllTransactionsUseCase @Inject constructor(private val repository: TransactionRepository) {
    operator fun invoke() = repository.getAllTransactions()
}

class GetTransactionByIdUseCase @Inject constructor(private val repository: TransactionRepository) {
    suspend operator fun invoke(id: Int) = repository.getTransactionById(id)
}

// Wrapper cho DI
class TransactionUseCases @Inject constructor(
    val add: AddTransactionUseCase,
    val update: UpdateTransactionUseCase,
    val delete: DeleteTransactionUseCase,
    val getAll: GetAllTransactionsUseCase,
    val getById: GetTransactionByIdUseCase
) 