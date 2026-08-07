package com.bkplus.android.ui.tools.splitPdf.adapter

import android.graphics.Bitmap
import androidx.core.view.isVisible
import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.HasStableId
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.loadImage
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemConvertImageToPdfBinding

class SplitPageAdapter : BaseListAdapterSingleType<SelectPageItem, ItemConvertImageToPdfBinding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.index == new.index },
        areContentsTheSame = { old, new -> old == new }
    )
) {
    override val layoutResId: Int
        get() = R.layout.item_convert_image_to_pdf

    private var onItemClickListener: ((SelectPageItem) -> Unit)? = null

    fun setItemClickListener(listener: (SelectPageItem) -> Unit) {
        onItemClickListener = listener
    }

    fun updateItems(newItems: List<SelectPageItem>?) {
        submitList(newItems)
    }

    override fun onBind(
        binding: ItemConvertImageToPdfBinding,
        item: SelectPageItem,
        position: Int
    ) {
        binding.apply {
            imgPhoto.loadImage(item.bitmap)
            tvPosition.text = (position + 1).toString()
            imgClose.gone()
            imgCheck.visible()

            imgCheck.isSelected = item.isSelected
            selectedContainer.isVisible = item.isSelected

            root.setOnSingleClickListener {
                onItemClickListener?.invoke(item)
            }
        }
    }
}

data class SelectPageItem(
    val index: Int,
    val bitmap: Bitmap,
    val isSelected: Boolean
) : HasStableId {
    override val stableId: Long
        get() = index.hashCode().toLong()
}