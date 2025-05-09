package com.bkplus.android.usecase

import com.bkplus.android.model.LoanEntity
import com.bkplus.android.repository.LoanRepository
import javax.inject.Inject

class AddLoanUseCase @Inject constructor(private val repository: LoanRepository) {
    suspend operator fun invoke(loan: LoanEntity) = repository.insert(loan)
}

class UpdateLoanUseCase @Inject constructor(private val repository: LoanRepository) {
    suspend operator fun invoke(loan: LoanEntity) = repository.update(loan)
}

class DeleteLoanUseCase @Inject constructor(private val repository: LoanRepository) {
    suspend operator fun invoke(loan: LoanEntity) = repository.delete(loan)
}

class GetAllLoansUseCase @Inject constructor(private val repository: LoanRepository) {
    operator fun invoke() = repository.getAllLoans()
}

class GetLoanByIdUseCase @Inject constructor(private val repository: LoanRepository) {
    suspend operator fun invoke(id: Int) = repository.getLoanById(id)
}

class LoanUseCases @Inject constructor(
    val add: AddLoanUseCase,
    val update: UpdateLoanUseCase,
    val delete: DeleteLoanUseCase,
    val getAll: GetAllLoansUseCase,
    val getById: GetLoanByIdUseCase
) 