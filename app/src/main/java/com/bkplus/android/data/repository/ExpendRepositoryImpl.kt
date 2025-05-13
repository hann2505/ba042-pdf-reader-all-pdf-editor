package com.bkplus.android.data.repository

import com.bkplus.android.data.local.dao.ExpendDao
import com.bkplus.android.data.local.entity.ExpendEntity
import com.bkplus.android.domain.repository.ExpendRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ExpendRepositoryImpl @Inject constructor(
    private val dao: ExpendDao
) : ExpendRepository {
    override suspend fun insert(expend: ExpendEntity) = dao.insert(expend)
    override suspend fun update(expend: ExpendEntity) = dao.update(expend)
    override suspend fun delete(expend: ExpendEntity) = dao.delete(expend)
    override fun getAllExpends(): Flow<List<ExpendEntity>> = dao.getAllExpends()
    override suspend fun getExpendById(id: Int): ExpendEntity? = dao.getExpendById(id)
    override fun getExpendsByBudgetId(budgetId: Int): Flow<List<ExpendEntity>> = dao.getExpendsByBudgetId(budgetId)
}