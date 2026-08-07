package com.bkplus.android.domain.model

import com.admob.bkp.library.adnative.BKNativeAdmob


data class ItemHome(
    val name: String = "",
    var listItem: List<Item> = listOf(),
    var ads: BKNativeAdmob? = null,
    var type: Int = 0
)
