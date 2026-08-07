package com.bkplus.android.ui.tools.mergePdf.adapter

import android.util.Log
import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.imageToPdf.adapter.ItemTouchHelperAdapter
import com.bkplus.android.ultis.getDateTime
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemPdf2Binding

class MergePdfAdapter : BaseListAdapterSingleType<FileInfo, ItemPdf2Binding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.stableId == new.stableId },
        areContentsTheSame = { old, new -> old == new }
    )
), ItemTouchHelperAdapter {
    override val layoutResId: Int
        get() = R.layout.item_pdf_2

    private var draggedFrom = -1
    private var draggedTo = -1
    private var itemClickListener: ItemClickListener? = null

    fun updateItems(newItems: List<FileInfo>?) {
        submitList(newItems?.let { ArrayList(it) })
    }

    override fun onBind(binding: ItemPdf2Binding, item: FileInfo, position: Int) {
        binding.apply {
            imgDragHandle.visible()
            imgCheck.gone()
            imgClose.visible()
            tvFileName.text = item.name
            tvTimeAndSize.text = "${item.timeCreated.getDateTime()} ${item.size}"

            imgClose.setOnSingleClickListener {
                Log.d("---MergePdfAdapter", "onBind: $position")
                itemClickListener?.onRemove(item)
            }

            imgDragHandle.setOnSingleClickListener {
                itemClickListener?.onMove(ArrayList(currentList))
            }
        }
    }

    fun setItemClickLister(itemClickListener: ItemClickListener) {
        this.itemClickListener = itemClickListener
    }

    override fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        val list = currentList.toMutableList()
        if (fromPosition !in list.indices || toPosition !in list.indices) return false

        if (draggedFrom == -1) draggedFrom = fromPosition
        draggedTo = toPosition

        val item = list.removeAt(fromPosition)
        list.add(toPosition, item)
        submitList(list)
        return true
    }

    fun onDragFinished() {
        if (draggedFrom != -1 && draggedTo != -1) {
            itemClickListener?.onMove(ArrayList(currentList))
        }
        draggedFrom = -1
        draggedTo = -1
    }

    interface ItemClickListener {
        fun onRemove(item: FileInfo)
        fun onMove(items: ArrayList<FileInfo>)
    }
}