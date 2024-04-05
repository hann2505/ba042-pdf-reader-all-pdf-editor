package com.bkplus.android.ultis

import android.view.View
import androidx.databinding.BindingAdapter
import java.util.concurrent.atomic.AtomicBoolean

class OnSingleClickListener(
    private var millisecond: Long = 1000,
    private val clickListener: View.OnClickListener
) : View.OnClickListener {
    constructor(time: Long?, clickListener: View.OnClickListener) : this(
        time ?: 1000,
        clickListener
    ) {
        if (time != null) {
            millisecond = time
        }
    }

    private var isCanClick = AtomicBoolean(true)

    override fun onClick(view: View?) {
        if (isCanClick.getAndSet(false)) {
            view?.run {
                postDelayed({ isCanClick.set(true) }, millisecond)
                clickListener.onClick(view)
            }
        }
    }
}

@BindingAdapter("timeSingleClick", "onSingleClick", requireAll = false)
fun View.setOnSingleClickListener(millisecond: Long = 1000L, clickListener: View.OnClickListener?) {
    clickListener?.also {
        setOnClickListener(OnSingleClickListener(millisecond, it))
    } ?: setOnClickListener(null)
}
