package com.bkplus.android.repository

import com.bkplus.android.database.TransactionDao
import com.bkplus.android.model.TransactionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface TransactionRepository {
    suspend fun insert(transaction: TransactionEntity)
    suspend fun update(transaction: TransactionEntity)
    suspend fun delete(transaction: TransactionEntity)
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    suspend fun getTransactionById(id: Int): TransactionEntity?
}

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : TransactionRepository {
    override suspend fun insert(transaction: TransactionEntity) = dao.insert(transaction)
    override suspend fun update(transaction: TransactionEntity) = dao.update(transaction)
    override suspend fun delete(transaction: TransactionEntity) = dao.delete(transaction)
    override fun getAllTransactions(): Flow<List<TransactionEntity>> = dao.getAllTransactions()
    override suspend fun getTransactionById(id: Int): TransactionEntity? =
        dao.getTransactionById(id)
} 