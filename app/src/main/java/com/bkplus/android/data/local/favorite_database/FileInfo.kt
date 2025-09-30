package com.bkplus.android.data.local.favorite_database

import android.net.Uri
import android.os.Parcelable
import com.bkplus.android.common.adapter.HasStableId
import kotlinx.parcelize.Parcelize
import kotlin.hashCode

@Parcelize
data class FileInfo(
    val id: Long = 0,
    val name: String,
    var storagePath: String,
    val lastModified: Long,
    val fileSize: Long,
    val size: String,
    val timeCreated: Long,
    val fileUri: Uri? = null,
    var isEncrypted: Boolean = false,
    var isFavorite: Boolean = false,
    var lastOpen: Long = 0L
): Parcelable, HasStableId {

    fun toEntity() = FavoriteFile(
        id = id,
        storagePath = storagePath,
        name = name,
        fileSize = fileSize,
        size = size,
        lastModified = lastModified,
        timeCreated = timeCreated,
        isEncrypted = isEncrypted,
        isFavorite = true,
    )
    override val stableId: Long
        get() = name.hashCode().toLong()
}