package com.bkplus.android.ui.splash.onboard

import android.annotation.SuppressLint
import android.util.Log
import android.view.View
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdHighFloorCallback
import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ultis.Constants
import com.bumptech.glide.Glide
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentNativeFullScreenBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NativeFullScreenFragment : BaseFragmentNotRequireVM<FragmentNativeFullScreenBinding>() {

    override val layoutId: Int
        get() = R.layout.fragment_native_full_screen

    @Inject
    lateinit var adsContainer: AdsContainer
    private var isPause = false

    @SuppressLint("ClickableViewAccessibility")
    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            Glide.with(gif.context).load(R.drawable.ic_swipe).into(gif)
        }
//        showNativeOnboardFromContainerAds()
    }

//    private fun showNativeOnboardFromContainerAds() {
//        adsContainer.nativeOnboardFullScreen.observe(viewLifecycleOwner) {
//            if (it != null) {
//                populateNativeAd(it)
//            }
//        }
//    }

    override fun onResume() {
        super.onResume()
//        if (isPause) {
//            reloadNativeFullScreen()
//        }
    }

    override fun onPause() {
        super.onPause()
        isPause = true
    }

//    private fun reloadNativeFullScreen() {
//        if (BasePrefers.getPrefsInstance().native_onboarding_fullscreen) {
//            BkPlusNativeAd.loadNativeFullScreen(this,
//                BuildConfig.native_onboarding_fullscreen,
//                R.layout.native_full_screen,
//                object : BkPlusNativeAdCallback() {
//                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
//                        super.onNativeAdLoaded(nativeAd)
//                        populateNativeAd(nativeAd)
//                    }
//
//                })
//        }
//
//    }
//
//    private fun populateNativeAd(native: BkNativeAd) {
//        binding?.apply {
//            shimmerContainerNative1.stopShimmer()
//            shimmerContainerNative1.visibility = View.GONE
//            flAdplaceholderActivity.visibility = View.VISIBLE
//            frNativeAdsActivity.visibility = View.VISIBLE
//            BkPlusNativeAd.populateNativeAd(
//                this@NativeFullScreenFragment,
//                native,
//                flAdplaceholderActivity
//            )
//        }
//
//    }

}
