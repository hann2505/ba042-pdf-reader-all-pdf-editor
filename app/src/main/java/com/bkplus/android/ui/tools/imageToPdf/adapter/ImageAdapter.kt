package com.bkplus.android.ui.tools.imageToPdf.adapter

import android.net.Uri
import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.HasStableId
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.loadImage
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemImageBinding

data class ImageItem(val uri: Uri) : HasStableId {
    override val stableId: Long
        get() = uri.hashCode().toLong()
}

class ImageAdapter : BaseListAdapterSingleType<ImageItem, ItemImageBinding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.stableId == new.stableId },
        areContentsTheSame = { old, new -> old == new }
    )
) {
    override val layoutResId: Int
        get() = R.layout.item_image

    var listItemSelected = ArrayList<Uri>()
    var clickImageListener: ClickImageListener? = null

    fun updateItems(uris: List<Uri>?) {
        submitList(uris?.map { ImageItem(it) } ?: emptyList())
    }

    override fun onBind(binding: ItemImageBinding, item: ImageItem, position: Int) {
        binding.apply {
            val checkContain = listItemSelected.contains(item.uri)
            if (checkContain) {
                tvCountSelect.text = (listItemSelected.indexOf(item.uri) + 1).toString()
                tvCountSelect.visible()
                ctlContainer.visible()
                imgUncheck.gone()
            } else {
                tvCountSelect.gone()
                ctlContainer.gone()
                imgUncheck.visible()
            }
            imgPhoto.loadImage(item.uri)

            root.setOnSingleClickListener {
                listItemSelected.run {
                    if (contains(item.uri)) remove(item.uri) else add(item.uri)
                }
                clickImageListener?.onClickImage(listItemSelected)
                notifyDataSetChanged()
            }
        }
    }

    fun clearAllSelectedItem() {
        this.listItemSelected.clear()
        notifyDataSetChanged()
    }

    interface ClickImageListener {
        fun onClickImage(listImageSelected: ArrayList<Uri>)
        fun onClickPreview(uri: Uri, selected: Boolean, index: Int)
    }
}