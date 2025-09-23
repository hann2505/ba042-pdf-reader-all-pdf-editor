package com.bkplus.android.ui.tools.imagetopdf.adapter

import android.net.Uri
import android.util.Log
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.loadImage
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemConvertImageToPdfBinding
import java.util.Collections

class ConvertAdapter :
    BaseRecyclerViewAdapter<Uri, ItemConvertImageToPdfBinding>(),
    ItemTouchHelperAdapter {

    var clickItemConvertListener: ClickItemConvertListener? = null

    private var draggedFrom = -1
    private var draggedTo = -1

    override fun getLayoutId(viewType: Int): Int {
        return R.layout.item_convert_image_to_pdf
    }


    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemConvertImageToPdfBinding, Uri>,
        position: Int
    ) {
        val item = items.getOrNull(position)
        holder.binding.apply {
            if (position < items.count() - 1) {
                layoutAddNew.gone()
                imgPhoto.loadImage(item)
                tvPosition.text = (position + 1).toString()

            } else {
                layoutAddNew.visible()
                imgPhoto.gone()
                tvPosition.gone()
                imgClose.gone()
            }
            layoutAddNew.setOnSingleClickListener {
                clickItemConvertListener?.addNewItem()
            }
            Log.e("---ConvertAdapter", "onBindViewHolder: $position - $item")
            imgClose.setOnSingleClickListener {
                item?.let {
                    clickItemConvertListener?.closeItem(it)
                }
            }
        }
    }

    interface ClickItemConvertListener {
        fun closeItem(item: Uri)
        fun addNewItem()

        fun moveItem(fromPosition: Int, toPosition: Int)

    }

    override fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition !in items.indices
            || toPosition !in items.indices
            || fromPosition == items.lastIndex
            || toPosition == items.lastIndex
            ) return false

        if (draggedFrom == -1) draggedFrom = fromPosition
        draggedTo = toPosition

        Log.e("---ConvertAdapter", "onItemMove: $fromPosition - $toPosition")

//        Collections.swap(items, fromPosition, toPosition
        val item = items.removeAt(fromPosition)
        items.add(toPosition, item)
        clickItemConvertListener?.moveItem(fromPosition, toPosition)
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    fun onDragFinished() {
        if (draggedFrom != -1 && draggedTo != -1) {
//            notifyDataSetChanged()
        }
        draggedFrom = -1
        draggedTo = -1
    }

    fun submitList(list: List<Uri>) {
        items.clear()
        items = ArrayList(list)
        notifyDataSetChanged()
    }
}
interface ItemTouchHelperAdapter {
    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean
}