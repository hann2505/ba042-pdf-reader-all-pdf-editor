package com.bkplus.android.ui.tools.imageToPdf.adapter

import android.net.Uri
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.loadImage
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemImageBinding

class ImageAdapter : BaseRecyclerViewAdapter<Uri, ItemImageBinding>() {

    var listItemSelected = ArrayList<Uri>()
    var clickImageListener: ClickImageListener? = null

    override fun getLayoutId(viewType: Int): Int {
        return R.layout.item_image
    }

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemImageBinding, Uri>,
        position: Int
    ) {
        val item = items.getOrNull(position)
        holder.binding.apply {
            val  checkContain = listItemSelected.contains(item)
            if (checkContain) {
                tvCountSelect.text = (listItemSelected.indexOf(item) + 1).toString()
                tvCountSelect.visible()
                ctlContainer.visible()
                imgUncheck.gone()

            } else {
                tvCountSelect.gone()
                ctlContainer.gone()
                imgUncheck.visible()
            }
            imgPhoto.loadImage(item)
        }
        holder.itemView.setOnSingleClickListener {
            item?.let {
                listItemSelected.run {
                    if (contains(it)) remove(it) else add(it)
                }
                notifyDataSetChanged()
                clickImageListener?.onClickImage(listItemSelected)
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