package com.bkplus.android.ui.tools.splitPdf.adapter

import android.net.Uri
import android.util.Log
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ultis.getFilePathFromUri
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemPdf2Binding

class SuccessSpitAdapter : BaseRecyclerViewAdapter<SuccessSplitFile, ItemPdf2Binding>() {
    override fun getLayoutId(viewType: Int) = R.layout.item_pdf_2

    private var _onItemClickListener: ((SuccessSplitFile) -> Unit)? = null

    fun setOnItemClickListener(listener: (SuccessSplitFile) -> Unit) {
        _onItemClickListener = listener
    }

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemPdf2Binding, SuccessSplitFile>,
        position: Int
    ) {
        val currentItem = items[position]
        holder.binding.apply {
            imgDragHandle.gone()
            imgCheck.isSelected = currentItem.isSelected
            tvFileName.text = currentItem.name
            tvTimeAndSize.text = getFilePathFromUri(root.context, currentItem.uri)
        }

        holder.binding.root.setOnSingleClickListener {
            Log.d("---SuccessSplitAdapter", "Click on Adapter")
            _onItemClickListener?.invoke(currentItem)
        }
    }
}

data class SuccessSplitFile(
    val name: String,
    val uri: Uri,
    val isSelected: Boolean
)