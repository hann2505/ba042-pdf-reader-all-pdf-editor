package com.bkplus.android.ui.splash

import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.api.entity.ItemEntity
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ui.widget.ProgressBarAnimation
import com.bkplus.android.ultis.getAppVerInfo
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.playAnimation
import com.bkplus.android.ultis.randomAnimIn
import com.bkplus.android.ultis.visible
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentSplashBinding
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
        showNativeSplash()
    }

    private fun showNativeSplash() {
        if (BasePrefers.getPrefsInstance().native_splash) {
            adsContainer.nativeSplash.observe(this) { native ->
                if (native != null) {
                    populateNativeAd(native)
                } else {
                    removeNativeAd()
                }
            }
        }
    }

    private fun populateNativeAd(nativeAd: BkNativeAd?) {
        binding?.apply {
            shimmerContainerNative1.gone()
            shimmerContainerNative1.stopShimmer()
            flAdplaceholderActivity.visible()
            BkPlusNativeAd.populateNativeAd(this@SplashFragment, nativeAd, flAdplaceholderActivity)
        }
    }

    private fun removeNativeAd() {
        binding?.apply {
            shimmerContainerNative1.stopShimmer()
            shimmerContainerNative1.gone()
            frNativeAds.gone()
        }
    }
}
