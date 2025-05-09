package com.bkplus.android.repository

import com.bkplus.android.model.IncomeEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface IncomeRepository {
    suspend fun insert(income: IncomeEntity)
    suspend fun update(income: IncomeEntity)
    suspend fun delete(income: IncomeEntity)
    fun getAllIncomes(): Flow<List<IncomeEntity>>
    suspend fun getIncomeById(id: Int): IncomeEntity?
}

class IncomeRepositoryImpl @Inject constructor(
    private val dao: com.bkplus.android.database.IncomeDao
) : IncomeRepository {
    override suspend fun insert(income: IncomeEntity) = dao.insert(income)
    override suspend fun update(income: IncomeEntity) = dao.update(income)
    override suspend fun delete(income: IncomeEntity) = dao.delete(income)
    override fun getAllIncomes(): Flow<List<IncomeEntity>> = dao.getAllIncomes()
    override suspend fun getIncomeById(id: Int): IncomeEntity? = dao.getIncomeById(id)
} 