package com.bkplus.android.ui.splash.onboard

import android.os.Bundle
import android.view.View
import com.admob.bkp.library.adnative.AdmobNativeLoader
import com.admob.bkp.library.adnative.BKNativeAdmob
import com.admob.bkp.library.adnative.NativeAdType
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.common.BasePrefers
import com.core.hungnv.ad.adnative.NativeCallbacks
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

    private fun addNativeAds(native: BKNativeAdmob?) {
        binding?.apply {
            shimmerContainerNative1.stopShimmer()
            shimmerContainerNative1.visibility = View.GONE
            flAdplaceholderActivity.visibility = View.VISIBLE
            native?.let {
                AdmobNativeLoader.populateNativeAd(
                    native,
                    flAdplaceholderActivity,
                    NativeAdType.MEDIUM_3
                )
            }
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
            AdmobNativeLoader.loadAd(
                adPlacement = AdUnit.NATIVE_ONBOARD,
                adPlacement2F = AdUnit.NATIVE_ONBOARD_2F,
                callback = NativeCallbacks(
                    onLoaded = { nativeAd ->
                        activity?.runOnUiThread {
                            if (isAdded) {
                                addNativeAds(nativeAd)
                            }
                        }
                    },
                    onFailedToLoad = {
                        activity?.runOnUiThread {
                            if (isAdded) {
                                removeNativeAds()
                            }
                        }
                    }
                ),
                callback2F = NativeCallbacks(
                    onLoaded = { nativeAd ->
                        activity?.runOnUiThread {
                            if (isAdded) {
                                addNativeAds(nativeAd)
                            }
                        }
                    }
                )
            )
        }
    }
}
