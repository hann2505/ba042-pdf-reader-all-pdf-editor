package com.bkplus.android.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.bkplus.android.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    @TypeConverters(TransactionTypeConverter::class)
    val type: TransactionType, // Expend, Income, Loan
    val category: String,
    val note: String?,
    val date: Long,
    val time: String?,
    val budget: String? = null
) 