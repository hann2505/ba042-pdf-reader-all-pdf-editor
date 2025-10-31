package com.bkplus.android.ui.splash.onboard

import android.os.Bundle
import android.view.View
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdHighFloorCallback
import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.common.BasePrefers
import com.google.android.gms.ads.LoadAdError
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentOnboardChildBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OnboardChildFragment : BaseFragmentNotRequireVM<FragmentOnboardChildBinding>() {

    @Inject
    lateinit var adsContainer: AdsContainer
    private var isReloadAds = false
    private var position: Int? = null

    companion object {
        var isShowAdsResume = false
        private const val POSITION = "POSITION"
        private const val IMAGE_ONBOARD = "IMAGE_ONBOARD"
        private const val TITLE_ONBOARD = "TITLE_ONBOARD"
        private const val CONTENT_ONBOARD = "CONTENT_ONBOARD"
        fun newInstance(position: Int, image: Int, title: Int, content: Int): OnboardChildFragment {
            val args = Bundle()
            args.putInt(POSITION, position)
            args.putInt(IMAGE_ONBOARD, image)
            args.putInt(TITLE_ONBOARD, title)
            args.putInt(CONTENT_ONBOARD, content)
            val fragment = OnboardChildFragment()
            fragment.arguments = args
            return fragment
        }
    }

    override val layoutId: Int
        get() = R.layout.fragment_onboard_child

    override fun setupUI() {
        super.setupUI()
        setupNativeOnboard()
        binding?.apply {
            imageOnboard.setImageResource(arguments?.getInt(IMAGE_ONBOARD) ?: R.drawable.ob1)
            textTitle.text = getString(arguments?.getInt(TITLE_ONBOARD) ?: R.string.ob1_title)
            textContent.text =
                getString(arguments?.getInt(CONTENT_ONBOARD) ?: R.string.ob1_title)
        }
    }

    private fun setupNativeOnboard() {
        if (BasePrefers.getPrefsInstance().native_onboard) {
            showNativeOnboardFromContainerAds()
        } else {
            removeNativeAds()
        }
    }

    override fun onPause() {
        super.onPause()
        isReloadAds = position == arguments?.get(POSITION)
    }

    override fun onResume() {
        super.onResume()
        position = arguments?.get(POSITION) as Int
        if (isReloadAds && !isShowAdsResume) {
            reloadNativeAds()
        }
        isShowAdsResume = false
    }

    private fun showNativeOnboardFromContainerAds() {
        adsContainer.nativeOnboard.observe(viewLifecycleOwner) {
            if (it.isNotEmpty()) {
                val pair = it.pop()
                if (pair.first) {
                    addNativeAds(pair.second)
                } else {
                    removeNativeAds()
                }
            }
        }
    }

    private fun addNativeAds(native: BkNativeAd?) {
        binding?.apply {
            shimmerContainerNative1.stopShimmer()
            shimmerContainerNative1.visibility = View.GONE
            flAdplaceholderActivity.visibility = View.VISIBLE
            BkPlusNativeAd.populateNativeAd(
                this@OnboardChildFragment,
                native,
                flAdplaceholderActivity
            )
        }
    }

    private fun removeNativeAds() {
        binding?.apply {
            shimmerContainerNative1.stopShimmer()
            shimmerContainerNative1.visibility = View.INVISIBLE
            flAdplaceholderActivity.visibility = View.GONE
            frNativeAdsActivity.visibility = View.INVISIBLE
        }
    }

    private fun reloadUI() {
        binding?.apply {
            shimmerContainerNative1.startShimmer()
            shimmerContainerNative1.visibility = View.VISIBLE
            flAdplaceholderActivity.visibility = View.GONE
            frNativeAdsActivity.visibility = View.VISIBLE
        }
    }

    private fun reloadNativeAds() {
        if (BasePrefers.getPrefsInstance().native_onboard) {
            reloadUI()
            BkPlusNativeAd.loadNativeAd(
                this,
                BuildConfig.native_onboard,
                BuildConfig.native_onboard_highfloor,
                R.layout.native_large_2,
                object : BkPlusNativeAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        addNativeAds(nativeAd)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        super.onAdFailedToLoad(error)
                        removeNativeAds()
                    }
                },
                object : BkPlusNativeAdHighFloorCallback() {
                    override fun onNativeAdHighFloorLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdHighFloorLoaded(nativeAd)
                        addNativeAds(nativeAd)
                    }
                }
            )
        }
    }
}
