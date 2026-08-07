package com.bkplus.android.ui.splash.onboard

import android.annotation.SuppressLint
import android.util.Log
import android.view.View
import com.admob.bkp.library.adnative.AdmobNativeLoader
import com.admob.bkp.library.adnative.BKNativeAdmob
import com.admob.bkp.library.adnative.NativeAdType
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ultis.Constants
import com.bumptech.glide.Glide
import com.core.hungnv.ad.adnative.NativeCallbacks
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentNativeFullScreenBinding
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
        showNativeOnboardFromContainerAds()
    }

    private fun showNativeOnboardFromContainerAds() {
        adsContainer.nativeOnboardFullScreen.observe(viewLifecycleOwner) {
            if (it != null) {
                populateNativeAd(it)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (isPause) {
            reloadNativeFullScreen()
        }
    }

    override fun onPause() {
        super.onPause()
        isPause = true
    }

    private fun reloadNativeFullScreen() {
        if (BasePrefers.getPrefsInstance().native_onboard_fullscreen) {
            AdmobNativeLoader.loadAd(
                AdUnit.NATIVE_ONBOARD_FULL_SCREEN,
                AdUnit.NATIVE_ONBOARD_FULL_SCREEN_2F,
                callback = NativeCallbacks(
                    onLoaded = { admobNative ->
                        activity?.runOnUiThread {
                            if (isAdded) {
                                populateNativeAd(admobNative)
                            }
                        }
                    },
                ),
                callback2F = NativeCallbacks(
                    onLoaded = { admobNative ->
                        activity?.runOnUiThread {
                            if (isAdded) {
                                populateNativeAd(admobNative)
                            }
                        }
                    },
                )
            )
        }

    }

    private fun populateNativeAd(native: BKNativeAdmob) {
        binding?.apply {
            shimmerContainerNative1.stopShimmer()
            shimmerContainerNative1.visibility = View.GONE
            flAdplaceholderActivity.visibility = View.VISIBLE
            frNativeAdsActivity.visibility = View.VISIBLE
            AdmobNativeLoader.populateNativeAd(

                native,
                flAdplaceholderActivity,
                NativeAdType.FULL_SCREEN
            )
        }

    }

}
