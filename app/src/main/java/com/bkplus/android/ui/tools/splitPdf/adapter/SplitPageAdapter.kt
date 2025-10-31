package com.bkplus.android.ui.tools.splitPdf.adapter

import android.graphics.Bitmap
import androidx.core.view.isVisible
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.HasStableId
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.loadImage
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemConvertImageToPdfBinding
import com.pdf.reader.all.editor.databinding.ItemImageBinding
import kotlinx.parcelize.Parcelize

class SplitPageAdapter : BaseListAdapterSingleType<SelectPageItem, ItemConvertImageToPdfBinding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.index == new.index },
    )
) {
//    override fun getLayoutId(viewType: Int) = R.layout.item_convert_image_to_pdf

    private var onItemClickListener: ((SelectPageItem) -> Unit)? = null
    fun setItemClickListener (listener: (SelectPageItem) -> Unit) {
        onItemClickListener = listener
    }

//    override fun onBindViewHolder(
//        holder: BaseViewHolder<ItemConvertImageToPdfBinding, SelectPageItem>,
//        position: Int
//    ) {
//        val currentItem = items[position]
//        holder.binding.apply {
//            imgPhoto.loadImage(currentItem.bitmap)
//            tvPosition.text = (position + 1).toString()
//            imgClose.gone()
//            imgCheck.visible()
//
//            imgCheck.isSelected = currentItem.isSelected
//            selectedContainer.isVisible = currentItem.isSelected
//
//            root.setOnSingleClickListener {
//                onItemClickListener?.invoke(currentItem)
//            }
//        }
//    }

    override val layoutResId: Int
        get() = R.layout.item_convert_image_to_pdf

    override fun onBind(
        binding: ItemConvertImageToPdfBinding,
        item: SelectPageItem,
        position: Int
    ) {
//        val currentItem = items[position]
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
): HasStableId {
    override val stableId: Long
        get() = index.hashCode().toLong()
}