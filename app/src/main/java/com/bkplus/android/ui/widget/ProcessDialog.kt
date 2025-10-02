package com.bkplus.android.ui.widget

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import com.bkplus.android.common.dialog.BaseDialogFragment
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.LayoutLoadingBinding

class ProcessDialog : BaseDialogFragment<LayoutLoadingBinding>() {
    override val layoutId = R.layout.layout_loading

    private var animator: ObjectAnimator? = null

    override fun setupUI() {
        super.setupUI()
//        startProcessInSeconds(40000L)
        binding.process.isIndeterminate = true
    }

    private fun startProcessInSeconds(milliSeconds: Long) {
        val totalDuration = milliSeconds.coerceAtLeast(500L)
        animator?.cancel()
        animator = ObjectAnimator.ofInt(binding.process, "progress",0, 100).apply {
            duration = totalDuration
            interpolator = LinearInterpolator()
            repeatMode = ValueAnimator.RESTART
            repeatCount = ValueAnimator.INFINITE
            start()
        }
    }
}