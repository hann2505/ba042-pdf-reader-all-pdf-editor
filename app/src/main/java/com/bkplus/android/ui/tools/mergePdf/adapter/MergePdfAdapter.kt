package com.bkplus.android.ui.tools.mergePdf.adapter

import android.util.Log
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.imageToPdf.adapter.ItemTouchHelperAdapter
import com.bkplus.android.ultis.getDateTime
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemPdf2Binding

class MergePdfAdapter : BaseRecyclerViewAdapter<FileInfo, ItemPdf2Binding>(), ItemTouchHelperAdapter  {
    override fun getLayoutId(viewType: Int) = R.layout.item_pdf_2
    private var draggedFrom = -1
    private var draggedTo = -1
    private var itemClickListener: ItemClickListener? = null

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemPdf2Binding, FileInfo>,
        position: Int
    ) {
        holder.binding.apply {
            val currentItem = items[position]
            imgDragHandle.visible()
            imgCheck.gone()
            imgClose.visible()
            tvFileName.text = currentItem.name
            tvTimeAndSize.text = "${currentItem.timeCreated.getDateTime()} ${currentItem.size}"

            imgClose.setOnSingleClickListener {
                Log.d("---MergePdfAdapter", "onBindViewHolder: $position")
                itemClickListener?.onRemove(currentItem)
            }

            imgDragHandle.setOnSingleClickListener {
                itemClickListener?.onMove(items)
            }
        }
    }

    fun setItemClickLister(itemClickListener: ItemClickListener) {
        this.itemClickListener = itemClickListener
    }

    override fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition !in items.indices ||
            toPosition !in items.indices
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
            itemClickListener?.onMove(items)
            notifyDataSetChanged()
        }
        draggedFrom = -1
        draggedTo = -1
    }

    interface ItemClickListener {
        fun onRemove(item: FileInfo)
        fun onMove(items: ArrayList<FileInfo>)
    }
}