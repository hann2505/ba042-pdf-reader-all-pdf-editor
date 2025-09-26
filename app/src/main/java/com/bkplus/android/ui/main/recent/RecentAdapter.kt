package com.bkplus.android.ui.main.recent

import android.view.View
import androidx.databinding.ViewDataBinding
import com.bkplus.android.common.adapter.BaseListAdapterMultiType
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.main.home.ReaderAdapter.EventClickReader
import com.bkplus.android.ultis.getDateTime
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemPdfBinding
import com.bkplus.base.databinding.ItemRecentHeaderBinding


class RecentAdapter : BaseListAdapterMultiType<FileListItem>(FileListItemDiff) {


    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }

    private var eventClickItemFile: EventClickFileItem? = null
    fun setOnClickListener(eventItemClick: EventClickFileItem) {
        this.eventClickItemFile = eventItemClick
    }

    override fun getItemViewTypeForItem(item: FileListItem, position: Int): Int {
        return when (item) {
            is FileListItem.Header -> TYPE_HEADER
            is FileListItem.FileItem -> TYPE_ITEM
        }
    }

    override fun getLayoutResIdForViewType(viewType: Int): Int {
        return when (viewType) {
            TYPE_HEADER -> R.layout.item_recent_header
            TYPE_ITEM -> R.layout.item_pdf
            else -> error("Unknown viewType $viewType")
        }
    }

    override fun onBind(
        binding: ViewDataBinding,
        item: FileListItem,
        position: Int,
        viewType: Int
    ) {
        when (viewType) {
            TYPE_HEADER -> {
                val binding = binding as ItemRecentHeaderBinding
                val header = item as FileListItem.Header
                binding.tvHeaderDate.text = header.date
            }

            TYPE_ITEM -> {
                val binding = binding as ItemPdfBinding
                val fileItem = item as FileListItem.FileItem
                binding.apply {
                    tvFileName.text = fileItem.fileInfo.name
                    tvTimeAndSize.text =
                        "${item.fileInfo.timeCreated.getDateTime()} ${item.fileInfo.size}"
                    root.setOnClickListener {
                        eventClickItemFile?.onClickItem(fileItem.fileInfo)
                    }
                    imgMore.setOnClickListener {
                        eventClickItemFile?.onClickMore(it, fileItem.fileInfo)
                    }
                    imgHeart.visibility =
                        if (fileItem.fileInfo.isFavorite) View.VISIBLE else View.GONE
                    imgHeart.setOnClickListener {
                        val newFavoriteStatus = !item.fileInfo.isFavorite
                        eventClickItemFile?.onClickFavorite(item.fileInfo, newFavoriteStatus)
                        updateFavorite(item.fileInfo, newFavoriteStatus)
                    }
                }
            }
        }
    }

    fun updateFavorite(fileInfo: FileInfo, isFavorite: Boolean) {
        val index = currentList.indexOfFirst {
            it is FileListItem.FileItem && it.fileInfo.storagePath == fileInfo.storagePath
        }
        if (index != -1) {
            val oldItem = currentList[index] as FileListItem.FileItem
            val updatedItem = FileListItem.FileItem(oldItem.fileInfo.copy(isFavorite = isFavorite))
            val newList = currentList.toMutableList()
            newList[index] = updatedItem
            submitList(newList)
        }
    }

    fun updateName(fileInfo: FileInfo, newName: String) {
        val index = currentList.indexOfFirst {
            it is FileListItem.FileItem && it.fileInfo.storagePath == fileInfo.storagePath
        }
        if (index != -1) {
            val oldItem = currentList[index] as FileListItem.FileItem
            val updatedItem = FileListItem.FileItem(
                oldItem.fileInfo.copy(name = "$newName.pdf")
            )

            val newList = currentList.toMutableList()
            newList[index] = updatedItem
            submitList(newList)
        }
    }

    fun deleteItem(path: String) {
        val newList = currentList.toMutableList()
        val index = newList.indexOfFirst {
            it is FileListItem.FileItem && it.fileInfo.storagePath == path
        }

        if (index != -1) {
            newList.removeAt(index)
            val headerIndex = (index - 1).takeIf { it >= 0 }?.let { i ->
                if (newList[i] is FileListItem.Header) i else null
            }
            headerIndex?.let { hi ->
                val nextHeaderIndex = newList.subList(hi + 1, newList.size)
                    .indexOfFirst { it is FileListItem.Header }
                    .let { if (it != -1) hi + 1 + it else -1 }
                val range = if (nextHeaderIndex != -1) {
                    newList.subList(hi + 1, nextHeaderIndex)
                } else {
                    newList.subList(hi + 1, newList.size)
                }

                val hasMoreFile = range.any { it is FileListItem.FileItem }
                if (!hasMoreFile) newList.removeAt(hi)
            }

            submitList(newList)
        }
    }


    interface EventClickFileItem {
        fun onClickItem(fileInfo: FileInfo)
        fun onClickMore(view: View, item: FileInfo)
        fun onClickFavorite(fileInfo: FileInfo, isFavorite: Boolean)
    }

}

