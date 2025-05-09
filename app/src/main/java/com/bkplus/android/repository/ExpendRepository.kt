package com.bkplus.android.repository

import com.bkplus.android.model.ExpendEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface ExpendRepository {
    suspend fun insert(expend: ExpendEntity)
    suspend fun update(expend: ExpendEntity)
    suspend fun delete(expend: ExpendEntity)
    fun getAllExpends(): Flow<List<ExpendEntity>>
    suspend fun getExpendById(id: Int): ExpendEntity?
}

class ExpendRepositoryImpl @Inject constructor(
    private val dao: com.bkplus.android.database.ExpendDao
) : ExpendRepository {
    override suspend fun insert(expend: ExpendEntity) = dao.insert(expend)
    override suspend fun update(expend: ExpendEntity) = dao.update(expend)
    override suspend fun delete(expend: ExpendEntity) = dao.delete(expend)
    override fun getAllExpends(): Flow<List<ExpendEntity>> = dao.getAllExpends()
    override suspend fun getExpendById(id: Int): ExpendEntity? = dao.getExpendById(id)
} 