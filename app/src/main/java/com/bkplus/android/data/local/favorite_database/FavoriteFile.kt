package com.bkplus.android.data.local.favorite_database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
class FavoriteFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo val filePath: String,
    @ColumnInfo val fileName: String,
    @ColumnInfo val fileSize: Long,
    @ColumnInfo val size: String,
    @ColumnInfo val lastModified: Long,
    @ColumnInfo val timeCreated: Long,
    var isEncrypted: Boolean,
    var isSelect: Boolean = false
) {

    fun toModel(): FileInfo {
        return FileInfo(
            storagePath = filePath,
            name = fileName,
            fileSize = fileSize,
            size = size,
            lastModified = lastModified,
            timeCreated = timeCreated,
            isFavorite = true
        )
    }
}

enum class FILES{
    PDF,
}