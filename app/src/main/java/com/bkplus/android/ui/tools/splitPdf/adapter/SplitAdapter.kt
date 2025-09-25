package com.bkplus.android.ui.tools.splitPdf.adapter

import android.util.Log
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.imageToPdf.adapter.ConvertAdapter.ClickItemConvertListener
import com.bkplus.android.ui.tools.imageToPdf.adapter.ItemTouchHelperAdapter
import com.bkplus.base.databinding.ItemPdf2Binding

class SplitAdapter : BaseRecyclerViewAdapter<FileInfo, ItemPdf2Binding>(), ItemTouchHelperAdapter {
    private var draggedFrom = -1
    private var draggedTo = -1

    var clickItemConvertListener: ClickItemConvertListener? = null

    override fun getLayoutId(viewType: Int): Int {
         TODO("Not yet implemented")
    }

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemPdf2Binding, FileInfo>,
        position: Int
    ) {
        TODO("Not yet implemented")
    }

    override fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition !in items.indices ||
            toPosition !in items.indices ||
            fromPosition == items.lastIndex ||
            toPosition == items.lastIndex
        ) return false

        if (draggedFrom == -1) draggedFrom = fromPosition
        draggedTo = toPosition

        Log.e("---ConvertAdapter", "onItemMove: $fromPosition -> $toPosition")

        val item = items.removeAt(fromPosition)
        items.add(toPosition, item)
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    fun onDragFinished() {
        if (draggedFrom != 1 && draggedTo != -1) {
            clickItemConvertListener?.moveItem(draggedFrom, draggedTo)
            notifyDataSetChanged()
        }
        draggedFrom = -1
        draggedTo = -1
    }

}