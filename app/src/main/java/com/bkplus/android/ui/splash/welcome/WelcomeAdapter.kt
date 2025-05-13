package com.bkplus.android.ui.splash.welcome

import android.util.Log
import androidx.core.view.isVisible
import com.bkplus.android.common.adapter.BaseListAdapterSingleType
import com.bkplus.android.common.adapter.createDiffCallback
import com.bkplus.android.ultis.loadImage
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.ItemRecyclerWelcomeBinding

class WelcomeAdapter : BaseListAdapterSingleType<Category, ItemRecyclerWelcomeBinding>(
    createDiffCallback(
        areContentsTheSame = { old, new -> old.isSelected == new.isSelected }
    )
) {

    override val layoutResId: Int
        get() = R.layout.item_recycler_welcome


    override fun onBind(
        binding: ItemRecyclerWelcomeBinding,
        item: Category,
        position: Int
    ) {
        Log.d("-----onBind:", " $position")
        binding.apply {
            image.loadImage(item.icon)
            name.text = item.name
            selectedView.isVisible = item.isSelected
            checkbox.setImageResource(if (item.isSelected) R.drawable.ic_welcome_checkbox_checked else R.drawable.ic_welcome_checkbox_unchecked)
            container.clipToOutline = true
        }
    }
}
