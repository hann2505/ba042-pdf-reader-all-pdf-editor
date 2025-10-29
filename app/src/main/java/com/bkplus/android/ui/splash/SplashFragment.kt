package com.bkplus.android.ui.splash

import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ui.widget.ProgressBarAnimation
import com.bkplus.android.ultis.getAppVerInfo
import com.bkplus.android.ultis.playAnimation
import com.bkplus.android.ultis.randomAnimIn
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : BaseFragmentNotRequireVM<FragmentSplashBinding>() {
    @Inject
    lateinit var adsContainer: AdsContainer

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
            tvVersion.text = getAppVerInfo(context)
            imgLogo.playAnimation(randomAnimIn(), duration = 3000L, loop = true)
        }
    }
}
