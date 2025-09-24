package com.bkplus.android.ui.tools.imagetopdf.adapter

import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ads.bkplus_ads.common.BaseRecyclerViewAdapter
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.loadImage
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemConvertImageToPdfBinding
import java.util.Collections
class ConvertAdapter(
    private val items: MutableList<Uri> = mutableListOf()
) : RecyclerView.Adapter<ConvertAdapter.ConvertViewHolder>(), ItemTouchHelperAdapter {

    var clickItemConvertListener: ClickItemConvertListener? = null

    private var draggedFrom = -1
    private var draggedTo = -1

    companion object {
        private const val TYPE_IMAGE = 0
        private const val TYPE_ADD_NEW = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == items.lastIndex) TYPE_ADD_NEW else TYPE_IMAGE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConvertViewHolder {
        val binding = ItemConvertImageToPdfBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ConvertViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ConvertViewHolder, position: Int) {
        val item = items.getOrNull(position)
        holder.bind(item, getItemViewType(position), position)
    }

    override fun getItemCount(): Int = items.size

    inner class ConvertViewHolder(
        val binding: ItemConvertImageToPdfBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Uri?, type: Int, position: Int) = with(binding) {
            when (type) {
                TYPE_IMAGE -> {
                    layoutAddNew.gone()
                    imgPhoto.visible()
                    imgClose.visible()
                    tvPosition.visible()

                    imgPhoto.loadImage(item)
                    tvPosition.text = (position + 1).toString()

                    imgClose.setOnSingleClickListener {
                        item?.let { clickItemConvertListener?.closeItem(it) }
                    }
                    Log.d("---ConvertAdapter", "onItemAdapt: $type - $position - $item")

                }
                TYPE_ADD_NEW -> {
                    layoutAddNew.visible()
                    imgPhoto.gone()
                    tvPosition.gone()
                    imgClose.gone()

                    layoutAddNew.setOnSingleClickListener {
                        clickItemConvertListener?.addNewItem()
                    }
                    Log.d("---ConvertAdapter", "onItemAdapt: $type - $position - $item")

                }
            }
        }
    }

    interface ClickItemConvertListener {
        fun closeItem(item: Uri)
        fun addNewItem()
        fun moveItem(fromPosition: Int, toPosition: Int)
    }

    override fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition !in items.indices ||
            toPosition !in items.indices ||
            fromPosition == items.lastIndex ||
            toPosition == items.lastIndex
        ) return false

        if (draggedFrom == -1) draggedFrom = fromPosition
        draggedTo = toPosition

        Log.e("---ConvertAdapter", "onItemMove: $fromPosition -> $toPosition")

        val item = items.removeAt(fromPosition)
        items.add(toPosition, item)
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    fun onDragFinished() {
        if (draggedFrom != 1 && draggedTo != -1) {
            clickItemConvertListener?.moveItem(draggedFrom, draggedTo)
            notifyDataSetChanged()
        }
        draggedFrom = -1
        draggedTo = -1
    }

    fun submitList(list: List<Uri>) {
        items.clear()
        items.addAll(list)
    }
}

interface ItemTouchHelperAdapter {
    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean
}