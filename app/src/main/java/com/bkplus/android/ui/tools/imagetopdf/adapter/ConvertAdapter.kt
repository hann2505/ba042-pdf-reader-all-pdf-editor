package com.bkplus.android.ui.tools.imagetopdf.adapter

import android.graphics.Bitmap
import android.net.Uri
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ultis.loadImage
import com.bkplus.android.ultis.setOnSingleClickListener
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
            imgPhoto.loadImage(item)
            tvPosition.text = (position + 1).toString()
            imgClose.setOnSingleClickListener {
                clickItemConvertListener?.closeItem(position)
            }
        }
    }

    interface ClickItemConvertListener {
        fun closeItem(position: Int)
    }

    override fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition !in items.indices || toPosition !in items.indices) return false

        if (draggedFrom == -1) draggedFrom = fromPosition
        draggedTo = toPosition

        Collections.swap(items, fromPosition, toPosition)
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    fun onDragFinished() {
        if (draggedFrom != -1 && draggedTo != -1) {
            notifyDataSetChanged()
        }
        draggedFrom = -1
        draggedTo = -1
    }
}
interface ItemTouchHelperAdapter {
    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean
}