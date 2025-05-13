package com.bkplus.android.ui.splash.welcome

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.bkplus.android.common.adapter.HasStableId

data class Category(
    val name: String? = null,
    @RawRes @DrawableRes val icon: Int? = null,
    var isSelected: Boolean = false
) : HasStableId {
    override val stableId: Long
        get() = name.hashCode().toLong()
}
