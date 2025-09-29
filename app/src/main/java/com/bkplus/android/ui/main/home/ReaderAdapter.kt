package com.bkplus.android.ui.main.home

import android.view.View
import androidx.recyclerview.widget.DiffUtil
import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.widget.dialog.FavoriteDialog
import com.bkplus.android.ultis.getDateTime
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemPdfBinding

class ReaderAdapter : BaseListAdapterSingleType<FileInfo, ItemPdfBinding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.storagePath == new.storagePath },
        areContentsTheSame = { old, new -> old.isFavorite == new.isFavorite }
    )
) {
    override val layoutResId: Int
        get() = R.layout.item_pdf
    private var eventClickReaderPDF: EventClickReader? = null
    fun setonClickListener(eventClickReaderPDF: EventClickReader) {
        this.eventClickReaderPDF = eventClickReaderPDF
    }
    fun updateFavorite(fileInfo: FileInfo, isFavorite: Boolean) {
        val index = currentList.indexOfFirst { it.id == fileInfo.id }
        if (index != -1) {
            val updatedItem = fileInfo.copy(isFavorite = isFavorite)
            val newList = currentList.toMutableList()
            newList[index] = updatedItem
            submitList(newList)
        }
    }

    fun updateName(fileInfo: FileInfo, newName: String) {
        val index = currentList.indexOfFirst { it.id == fileInfo.id }
        if (index != -1) {
            val updatedItem = fileInfo.copy(name = "$newName.pdf")
            val newList = currentList.toMutableList()
            newList[index] = updatedItem
            submitList(newList)
        }
    }

    fun deleteItem(id: Long) {
        val index = currentList.indexOfFirst { it.id == id }
        if (index != -1) {
            val newList = currentList.toMutableList()
            newList.removeAt(index)
            submitList(newList)
        }
    }

    override fun onBind(binding: ItemPdfBinding, item: FileInfo, position: Int) {
        binding.apply {
            tvFileName.text = item.name
            tvTimeAndSize.text = "${item.timeCreated.getDateTime()}  ${item.size}"
            root.setOnClickListener {
                eventClickReaderPDF?.onClickItem(item)
            }
            imgMore.setOnClickListener {
                eventClickReaderPDF?.onClickMore(imgMore, item)
            }
            imgHeart.visibility = if (item.isFavorite) View.VISIBLE else View.GONE
            imgHeart.setOnClickListener {
                val newFavoriteStatus = !item.isFavorite
                eventClickReaderPDF?.onClickFavorite(item, newFavoriteStatus)
//                updateFavorite(item, newFavoriteStatus)
            }
        }
    }

    interface EventClickReader {
        fun onClickItem(fileInfo: FileInfo)
        fun onClickMore(view: View, item: FileInfo)
        fun onClickFavorite(fileInfo: FileInfo, isFavorite: Boolean)
    }
}