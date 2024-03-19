package com.bkplus.android.ui.splash

import com.bkplus.android.common.BaseFragment
import com.bkplus.android.ui.widget.ProgressBarAnimation
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SplashFragment : BaseFragment<FragmentSplashBinding>() {
    override val layoutId: Int
        get() = R.layout.fragment_splash

    override fun setupUI() {
        super.setupUI()
        val anim = ProgressBarAnimation(
            binding.progressBar,
            1f,
            100f
        )
        anim.duration = 4000L
        binding.progressBar.startAnimation(anim)
    }
}
