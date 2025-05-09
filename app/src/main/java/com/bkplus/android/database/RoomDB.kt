package com.bkplus.android.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.bkplus.android.model.TransactionTypeConverter
import com.bkplus.android.model.ExpendEntity
import com.bkplus.android.model.IncomeEntity
import com.bkplus.android.model.LoanEntity

@Database(
    entities = [DatabaseEntity::class, com.bkplus.android.model.TransactionEntity::class, ExpendEntity::class, IncomeEntity::class, LoanEntity::class],
    version = 1
)
@TypeConverters(TransactionTypeConverter::class)
abstract class RoomDB : RoomDatabase() {
    companion object {
        @Volatile
        private var instance: RoomDB? = null
        fun getInstance(context: Context): RoomDB {
            return instance ?: buildDatabase(context).also { instance = it }
        }

        private fun buildDatabase(context: Context): RoomDB {
            return Room.databaseBuilder(
                context,
                RoomDB::class.java,
                "WallpaperDB"
            ).fallbackToDestructiveMigration().allowMainThreadQueries().build()
        }
    }

    abstract fun itemDB(): DbDao
    abstract fun transactionDao(): TransactionDao
    abstract fun expendDao(): ExpendDao
    abstract fun incomeDao(): IncomeDao
    abstract fun loanDao(): LoanDao
}
