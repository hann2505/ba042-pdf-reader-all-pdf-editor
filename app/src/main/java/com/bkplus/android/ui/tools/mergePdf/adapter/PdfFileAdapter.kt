package com.bkplus.android.ui.tools.mergePdf.adapter

import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.HasStableId
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ultis.getDateTime
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemPdf2Binding

class MergeToPdfAdapter : BaseListAdapterSingleType<FileMergeInfo, ItemPdf2Binding>(
    createDiffCallback(
        areItemsTheSame = { old, new -> old.stableId == new.stableId },
        areContentsTheSame = { old, new -> old == new }
    )
) {
    override val layoutResId: Int
        get() = R.layout.item_pdf_2

    private var _onItemClickListener: ((FileMergeInfo) -> Unit)? = null

    fun setOnItemClickListener(listener: (FileMergeInfo) -> Unit) {
        _onItemClickListener = listener
    }

    fun updateItems(newItems: List<FileMergeInfo>?) {
        submitList(newItems)
    }

    override fun onBind(binding: ItemPdf2Binding, item: FileMergeInfo, position: Int) {
        binding.apply {
            imgDragHandle.gone()
            imgCheck.isSelected = item.isSelected
            tvFileName.text = item.fileInfo.name
            tvTimeAndSize.text = "${item.fileInfo.timeCreated.getDateTime()} ${item.fileInfo.size}"

            root.setOnSingleClickListener {
                _onItemClickListener?.invoke(item)
            }
        }
    }
}

data class FileMergeInfo(
    val fileInfo: FileInfo,
    val isSelected: Boolean
) : HasStableId {
    override val stableId: Long
        get() = fileInfo.stableId
}