package com.bkplus.android.ui.tools.splitPdf.adapter

import android.net.Uri
import android.util.Log
import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.HasStableId
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.ultis.getFilePathFromUri
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemPdf2Binding

class SuccessSpitAdapter : BaseListAdapterSingleType<SuccessSplitFile, ItemPdf2Binding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.stableId == new.stableId },
        areContentsTheSame = { old, new -> old == new }
    )
) {
    override val layoutResId: Int
        get() = R.layout.item_pdf_2

    private var _onItemClickListener: ((SuccessSplitFile) -> Unit)? = null

    fun setOnItemClickListener(listener: (SuccessSplitFile) -> Unit) {
        _onItemClickListener = listener
    }

    fun updateItems(newItems: List<SuccessSplitFile>?) {
        submitList(newItems)
    }

    override fun onBind(binding: ItemPdf2Binding, item: SuccessSplitFile, position: Int) {
        binding.apply {
            imgDragHandle.gone()
            imgCheck.isSelected = item.isSelected
            tvFileName.text = item.name
            tvTimeAndSize.text = getFilePathFromUri(root.context, item.uri)

            root.setOnSingleClickListener {
                Log.d("---SuccessSplitAdapter", "Click on Adapter")
                _onItemClickListener?.invoke(item)
            }
        }
    }
}

data class SuccessSplitFile(
    val name: String,
    val uri: Uri,
    val isSelected: Boolean
) : HasStableId {
    override val stableId: Long
        get() = uri.hashCode().toLong()
}