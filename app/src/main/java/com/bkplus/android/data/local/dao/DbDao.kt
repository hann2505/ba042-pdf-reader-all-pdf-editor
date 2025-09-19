package com.bkplus.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bkplus.android.data.local.favorite_database.FavoriteFile
import kotlinx.coroutines.flow.Flow

@Dao
interface DbDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavourite(entity: FavoriteFile)

    @Query("Select * From FavoriteFile")
    fun getAllFavourite(): Flow<List<FavoriteFile>>

    @Query("Select * From FavoriteFile")
    fun getAllFavouriteList(): List<FavoriteFile>

    @Query("Delete From FavoriteFile where filePath = :path")
    fun deleteFavourite(path: String)

    @Query("Select * From FavoriteFile where filePath = :path")
    fun getFavourite(path: String): FavoriteFile?

    @Query("Delete From FavoriteFile WHERE filePath IN (:paths)")
    suspend fun deleteByPath(paths: List<String>)

    @Query("UPDATE FavoriteFile SET isEncrypted = :isEncrypted WHERE filePath = :path")
    suspend fun updateIsEncrypted(path: String, isEncrypted: Boolean)

}
