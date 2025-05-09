package com.bkplus.android.model

import androidx.room.TypeConverter

class TransactionTypeConverter {
    @TypeConverter
    fun fromType(type: TransactionType): String = type.name

    @TypeConverter
    fun toType(type: String): TransactionType = TransactionType.valueOf(type)
} 