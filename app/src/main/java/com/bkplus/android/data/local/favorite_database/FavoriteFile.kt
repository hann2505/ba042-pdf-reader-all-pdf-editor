package com.bkplus.android.data.local.favorite_database

import android.net.Uri
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
class FavoriteFile(
    @PrimaryKey val id: Long = 0,
    @ColumnInfo val name: String,
    @ColumnInfo var storagePath: String,
    @ColumnInfo  val lastModified: Long,
    @ColumnInfo val fileSize: Long,
    @ColumnInfo  val size: String,
    @ColumnInfo  val timeCreated: Long,
    @ColumnInfo  var isEncrypted: Boolean = false,
    @ColumnInfo  var isFavorite: Boolean = false,
    @ColumnInfo  var lastOpen: Long = 0L
) {

    fun toModel(): FileInfo {
        return FileInfo(
            id = id,
            storagePath = storagePath,
            name = if (name.endsWith(".pdf")) name else "$name.pdf",
            fileSize = fileSize,
            size = size,
            lastModified = lastModified,
            timeCreated = timeCreated,
            isFavorite = true,
            isEncrypted = isEncrypted,
            lastOpen = lastOpen,
        )
    }
}
@Entity
data class FileLog(
    @PrimaryKey val id: Long,
    val lastOpened: Long
)

enum class FILES{
    PDF,
}