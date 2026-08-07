package com.bkplus.android.ui.tools.splitPdf.adapter

import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.HasStableId
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemPdf2Binding

class SplitAdapter : BaseListAdapterSingleType<SplitFile, ItemPdf2Binding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.stableId == new.stableId },
        areContentsTheSame = { old, new -> old == new }
    )
) {
    override val layoutResId: Int
        get() = R.layout.item_pdf_2

    private var onItemRemoveListener: (SplitFile) -> Unit = {}
    fun setItemRemoveListener(listener: (SplitFile) -> Unit) {
        onItemRemoveListener = listener
    }

    fun updateItems(newItems: List<SplitFile>?) {
        submitList(newItems)
    }

    override fun onBind(binding: ItemPdf2Binding, item: SplitFile, position: Int) {
        binding.apply {
            tvFileName.text = item.name
            imgCheck.gone()
            imgClose.visible()
            imgDragHandle.gone()
            imgArrow.gone()
            val listIndex = item.listSplitPage.map { (it.index + 1).toString() }
            val pages = "Page: ${listIndex.joinToString(", ")}"
            tvTimeAndSize.text = pages

            imgClose.setOnSingleClickListener {
                onItemRemoveListener.invoke(item)
            }
        }
    }
}

data class SplitFile(
    val name: String,
    val listSplitPage: List<SelectPageItem>
) : HasStableId {
    override val stableId: Long
        get() = name.hashCode().toLong()
}