package com.bkplus.android.ui.tools.reader

import android.net.Uri
import com.bkplus.android.common.adapter.HasStableId

data class Folder(
    val id: String,
    val name: String,
    var count: Long = 0,
    var uri: Uri? = null,
    var photos : ArrayList<Uri> ?= ArrayList()
) : HasStableId {
    override val stableId: Long
        get() = id.hashCode().toLong()
}