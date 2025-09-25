package com.bkplus.android.ui.tools.splitPdf.adapter

import android.graphics.Bitmap
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemConvertImageToPdfBinding
import com.bkplus.base.databinding.ItemImageBinding

class SplitPageAdapter : BaseRecyclerViewAdapter<Bitmap, ItemConvertImageToPdfBinding>() {
    override fun getLayoutId(viewType: Int) = R.layout.item_convert_image_to_pdf

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemConvertImageToPdfBinding, Bitmap>,
        position: Int
    ) {
        val currentItem = items[position]
        holder.binding.apply {
            imgPhoto.setImageBitmap(currentItem)
            tvPosition.text = (position + 1).toString()
            imgClose.gone()
            imgCheck.visible()
        }
    }
}