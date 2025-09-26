package com.bkplus.android.ui.main.recent

import com.bkplus.android.common.adapter.HasStableId
import com.bkplus.android.data.local.favorite_database.FileInfo

sealed class FileListItem : HasStableId {
    data class Header(val date: String) : FileListItem() {
        override val stableId: Long = date.hashCode().toLong()
    }

    data class FileItem(val fileInfo: FileInfo) : FileListItem() {
        override val stableId: Long = fileInfo.stableId.hashCode().toLong()
    }
}