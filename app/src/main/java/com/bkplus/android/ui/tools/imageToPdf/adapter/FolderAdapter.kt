package com.bkplus.android.ui.tools.imageToPdf.adapter

import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.ui.tools.reader.Folder
import com.bkplus.android.ultis.invisible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemFolderBinding

class FolderAdapter : BaseListAdapterSingleType<Folder, ItemFolderBinding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.stableId == new.stableId },
        areContentsTheSame = { old, new -> old == new }
    )
) {
    override val layoutResId: Int
        get() = R.layout.item_folder

    var clickFolderNameListener: ClickFolderNameListener? = null

    fun updateItems(newItems: List<Folder>?) {
        submitList(newItems)
    }

    override fun onBind(binding: ItemFolderBinding, item: Folder, position: Int) {
        binding.apply {
            tvFolderName.text = item.name

            if (position == itemCount - 1) {
                divider.invisible()
            }

            root.setOnClickListener {
                clickFolderNameListener?.onClickFolderName(item)
            }
        }
    }

    interface ClickFolderNameListener {
        fun onClickFolderName(item: Folder)
    }
}