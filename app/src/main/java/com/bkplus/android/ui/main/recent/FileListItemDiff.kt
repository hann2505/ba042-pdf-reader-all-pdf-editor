package com.bkplus.android.ui.main.recent

import androidx.recyclerview.widget.DiffUtil

object FileListItemDiff : DiffUtil.ItemCallback<FileListItem>() {
    override fun areItemsTheSame(oldItem: FileListItem, newItem: FileListItem): Boolean {
        return oldItem.stableId == newItem.stableId
    }

    override fun areContentsTheSame(oldItem: FileListItem, newItem: FileListItem): Boolean {
        return oldItem == newItem
    }
}
