package com.bkplus.android.ui.tools.imageToPdf.adapter

import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ui.tools.reader.Folder
import com.bkplus.android.ultis.invisible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemFolderBinding

class FolderAdapter : BaseRecyclerViewAdapter<Folder, ItemFolderBinding>() {

    var clickFolderNameListener: ClickFolderNameListener? = null

    override fun getLayoutId(viewType: Int): Int {
        return R.layout.item_folder
    }

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemFolderBinding, Folder>,
        position: Int
    ) {
        val item = items.getOrNull(position)
        holder.binding.apply {
            tvFolderName.text = item?.name ?: "default"

            if (position == items.lastIndex) {
                divider.invisible()
            }
        }
        holder.itemView.setOnClickListener {
            item?.let { it1 -> clickFolderNameListener?.onClickFolderName(it1) }
        }

    }

    interface ClickFolderNameListener{
        fun onClickFolderName(item: Folder)
    }
}