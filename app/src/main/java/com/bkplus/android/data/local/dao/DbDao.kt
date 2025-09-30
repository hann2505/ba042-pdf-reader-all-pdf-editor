package com.bkplus.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bkplus.android.data.local.favorite_database.FavoriteFile
import com.bkplus.android.data.local.favorite_database.FileLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DbDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavourite(entity: FavoriteFile)

    @Query("Select * From FavoriteFile")
    fun getAllFavourite(): Flow<List<FavoriteFile>>

    @Query("Select * From FavoriteFile")
    fun getAllFavouriteList(): List<FavoriteFile>

    @Query("DELETE FROM FavoriteFile WHERE id = :id")
    suspend fun deleteFavourite(id: Long)

    @Query("SELECT * FROM FavoriteFile WHERE id = :id")
    fun getFavourite(id: Long): FavoriteFile?

    @Query("Delete From FavoriteFile WHERE storagePath IN (:paths)")
    suspend fun deleteByPath(paths: List<String>)

    @Query("UPDATE FavoriteFile SET isEncrypted = :isEncrypted WHERE id = :id")
    suspend fun updateIsEncrypted(id: Long, isEncrypted: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(fileLog: FileLog)

    @Query("SELECT lastOpened FROM FileLog WHERE id = :id LIMIT 1")
    fun getLastOpened(id: Long): Long?

    @Query("DELETE FROM FileLog WHERE id =:id")
    fun deleteLog(id: Long)

}

