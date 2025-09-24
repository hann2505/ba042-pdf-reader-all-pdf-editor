package com.bkplus.android.ui.tools.mergeToPdf.adapter

import androidx.core.view.isVisible
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ultis.getDateTime
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemPdf2Binding

class MergeToPdfAdapter : BaseRecyclerViewAdapter<FileMergeInfo, ItemPdf2Binding>() {
    override fun getLayoutId(viewType: Int) = R.layout.item_pdf_2

    private var _onItemClickListener: ((FileMergeInfo) -> Unit)? = null

    fun setOnItemClickListener(listener: (FileMergeInfo) -> Unit) {
        _onItemClickListener = listener
    }

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemPdf2Binding, FileMergeInfo>,
        position: Int
    ) {
        val currentItem = items[position]
        holder.binding.apply {
            imgDragHandle.gone()
            imgCheck.isSelected = currentItem.isSelected
            tvFileName.text = currentItem.fileInfo.name
            tvTimeAndSize.text = "${currentItem.fileInfo.timeCreated.getDateTime()} ${currentItem.fileInfo.size}"
        }

        holder.binding.root.setOnSingleClickListener {
            _onItemClickListener?.invoke(currentItem)
        }
    }
}

data class FileMergeInfo(
    val fileInfo: FileInfo,
    val isSelected: Boolean
)