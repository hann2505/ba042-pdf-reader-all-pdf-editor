package com.bkplus.android.ui.tools.splitPdf.adapter

import android.graphics.Bitmap
import androidx.core.view.isVisible
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.loadImage
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemConvertImageToPdfBinding
import com.bkplus.base.databinding.ItemImageBinding

class SplitPageAdapter : BaseRecyclerViewAdapter<SelectPageItem, ItemConvertImageToPdfBinding>() {
    override fun getLayoutId(viewType: Int) = R.layout.item_convert_image_to_pdf

    private var onItemClickListener: ((SelectPageItem) -> Unit)? = null
    fun setItemClickListener (listener: (SelectPageItem) -> Unit) {
        onItemClickListener = listener
    }

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemConvertImageToPdfBinding, SelectPageItem>,
        position: Int
    ) {
        val currentItem = items[position]
        holder.binding.apply {
            imgPhoto.loadImage(currentItem.bitmap)
            tvPosition.text = (position + 1).toString()
            imgClose.gone()
            imgCheck.visible()

            imgCheck.isSelected = currentItem.isSelected
            selectedContainer.isVisible = currentItem.isSelected

            root.setOnSingleClickListener {
                onItemClickListener?.invoke(currentItem)
            }
        }
    }
}

data class SelectPageItem(
    val index: Int,
    val bitmap: Bitmap,
    val isSelected: Boolean
)