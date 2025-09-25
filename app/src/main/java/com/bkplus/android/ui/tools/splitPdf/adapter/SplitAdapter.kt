package com.bkplus.android.ui.tools.splitPdf.adapter

import android.util.Log
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.imageToPdf.adapter.ConvertAdapter.ClickItemConvertListener
import com.bkplus.android.ui.tools.imageToPdf.adapter.ItemTouchHelperAdapter
import com.bkplus.android.ultis.getDateTime
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemPdf2Binding

class SplitAdapter : BaseRecyclerViewAdapter<FileInfo, ItemPdf2Binding>() {
    private var onItemClickListener: (String) -> Unit = {}
    fun setItemClickListener(listener: (String) -> Unit) {
        onItemClickListener = listener
    }

    override fun getLayoutId(viewType: Int) = R.layout.item_pdf_2

    override fun onBindViewHolder(
        holder: BaseViewHolder<ItemPdf2Binding, FileInfo>,
        position: Int
    ) {
        val currentItem = items[position]
        holder.binding.apply {
            imgCheck.gone()
            imgClose.gone()
            imgArrow.visible()
            imgDragHandle.gone()
            tvFileName.text = currentItem.name
            tvTimeAndSize.text = "${currentItem.timeCreated.getDateTime()} ${currentItem.size}"


            root.setOnSingleClickListener {
                onItemClickListener.invoke(currentItem.storagePath)
            }
        }
    }


}