package com.bkplus.android.data.local.favorite_database

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FileInfo(
    val name: String,
    val storagePath: String,
    val lastModified: Long,
    val fileSize: Long,
    val size: String,
    val timeCreated: Long,
    val fileUri: Uri? = null,
    var isEncrypted: Boolean = false,
    var isFavorite: Boolean = false
): Parcelable {

    fun toEntity() = FavoriteFile(
        filePath = storagePath,
        fileName = name,
        fileSize = fileSize,
        size = size,
        lastModified = lastModified,
        timeCreated = timeCreated,
        isEncrypted = isEncrypted
    )
}