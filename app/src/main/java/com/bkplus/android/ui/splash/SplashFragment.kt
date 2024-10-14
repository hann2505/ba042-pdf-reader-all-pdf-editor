package com.bkplus.android.ui.splash

import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ui.widget.ProgressBarAnimation
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SplashFragment : BaseFragmentNotRequireVM<FragmentSplashBinding>() {
    override val layoutId: Int
        get() = R.layout.fragment_splash

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            val anim = ProgressBarAnimation(
                progressBar,
                1f,
                100f
            )
            anim.duration = 4000L
            progressBar.startAnimation(anim)
        }
    }
}
