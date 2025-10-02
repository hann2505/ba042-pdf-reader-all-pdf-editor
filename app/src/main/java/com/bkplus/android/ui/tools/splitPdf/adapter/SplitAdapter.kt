package com.bkplus.android.ui.tools.splitPdf.adapter

import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemPdf2Binding

class SplitAdapter : BaseRecyclerViewAdapter<SplitFile, ItemPdf2Binding>() {
    override fun getLayoutId(viewType: Int) = R.layout.item_pdf_2

    private var onItemRemoveListener: (SplitFile) -> Unit = {}
    fun setItemRemoveListener(listener: (SplitFile) -> Unit) {
        onItemRemoveListener = listener
    }

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemPdf2Binding, SplitFile>,
        position: Int
    ) {
        val currentItem = items[position]
        holder.binding.apply {
            tvFileName.text = currentItem.name
            imgCheck.gone()
            imgClose.visible()
            imgDragHandle.gone()
            imgArrow.gone()
            val listIndex = currentItem.listSplitPage.map { (it.index + 1).toString() }
            val pages = "Page: ${listIndex.joinToString(", ")}"
            tvTimeAndSize.text = pages

            imgClose.setOnSingleClickListener {
                onItemRemoveListener.invoke(currentItem)
            }
        }
    }
}

data class SplitFile(
    val name: String,
    val listSplitPage: List<SelectPageItem>
)