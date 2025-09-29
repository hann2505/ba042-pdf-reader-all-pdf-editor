package com.bkplus.android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.data.local.entity.BudgetEntity
import com.bkplus.android.data.local.entity.ExpendEntity
import com.bkplus.android.data.local.favorite_database.FavoriteFile
import com.bkplus.android.data.local.favorite_database.FileLog

@Database(
    entities = [FavoriteFile::class, FileLog::class],
    exportSchema = false,
    version = 1
)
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
                "PDFManagerDB"
            ).fallbackToDestructiveMigration().allowMainThreadQueries().build()
        }
    }
    abstract fun itemDB(): DbDao
}
