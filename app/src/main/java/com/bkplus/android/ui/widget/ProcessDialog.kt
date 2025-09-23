package com.bkplus.android.ui.widget

import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import com.bkplus.android.common.dialog.BaseDialogFragment
import com.bkplus.base.R
import com.bkplus.base.databinding.LayoutLoadingBinding

class ProcessDialog : BaseDialogFragment<LayoutLoadingBinding>() {
    override val layoutId = R.layout.layout_loading

    private var animator: ValueAnimator? = null

    var action = {}


    override fun setupUI() {
        super.setupUI()
        startProcessInSeconds(4000L)
    }

    private fun startProcessInSeconds(milliSeconds: Long) {
        val totalDuration = milliSeconds.coerceAtLeast(500L) // convert sec → ms
        animator?.cancel()

        animator = ValueAnimator.ofInt(0, 100).apply {
            duration = totalDuration
            interpolator = LinearInterpolator()
            addUpdateListener {
                val progress = it.animatedValue as Int
                binding.process.progress = progress
            }
            doOnEnd {
                action.invoke()
                dismiss()
            }
            start()
        }
    }
}