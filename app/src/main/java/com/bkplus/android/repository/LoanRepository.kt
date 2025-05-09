package com.bkplus.android.repository

import com.bkplus.android.model.LoanEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface LoanRepository {
    suspend fun insert(loan: LoanEntity)
    suspend fun update(loan: LoanEntity)
    suspend fun delete(loan: LoanEntity)
    fun getAllLoans(): Flow<List<LoanEntity>>
    suspend fun getLoanById(id: Int): LoanEntity?
}

class LoanRepositoryImpl @Inject constructor(
    private val dao: com.bkplus.android.database.LoanDao
) : LoanRepository {
    override suspend fun insert(loan: LoanEntity) = dao.insert(loan)
    override suspend fun update(loan: LoanEntity) = dao.update(loan)
    override suspend fun delete(loan: LoanEntity) = dao.delete(loan)
    override fun getAllLoans(): Flow<List<LoanEntity>> = dao.getAllLoans()
    override suspend fun getLoanById(id: Int): LoanEntity? = dao.getLoanById(id)
} 