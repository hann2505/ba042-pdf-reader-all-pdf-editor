package com.bkplus.android.ui.tools.splitPdf.adapter

import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ultis.getDateTime
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.invisible
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemPdf2Binding

class SelectPdfAdapter : BaseListAdapterSingleType<FileInfo, ItemPdf2Binding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.stableId == new.stableId },
        areContentsTheSame = { old, new -> old == new }
    )
) {
    override val layoutResId: Int
        get() = R.layout.item_pdf_2

    private var onItemClickListener: (String) -> Unit = {}

    fun setItemClickListener(listener: (String) -> Unit) {
        onItemClickListener = listener
    }

    fun updateItems(newItems: List<FileInfo>?) {
        submitList(newItems)
    }

    override fun onBind(binding: ItemPdf2Binding, item: FileInfo, position: Int) {
        binding.apply {
            imgCheck.gone()
            imgClose.invisible()
            imgArrow.visible()
            imgDragHandle.gone()
            tvFileName.text = item.name
            tvTimeAndSize.text = "${item.timeCreated.getDateTime()} ${item.size}"

            root.setOnSingleClickListener {
                onItemClickListener.invoke(item.storagePath)
            }
        }
    }
}