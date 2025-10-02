package com.bkplus.android.ui.splash

import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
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
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.core.graphics.toColorInt

@AndroidEntryPoint
class SplashFragment : BaseFragmentNotRequireVM<FragmentSplashBinding>() {
    @Inject
    lateinit var adsContainer: AdsContainer
    @Inject
    lateinit var sharePrefers: BasePrefers

    override val layoutId: Int
        get() = R.layout.fragment_splash

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            adsContainer.isShowShimmerAndTextAdsSplash.observe(this@SplashFragment) {
                if (it && sharePrefers.native_splash){
                    frNativeAds.visible()
                    tvContainAds.visible()
                }
            }
            showNativeSplash()
        }
        spanText()
    }
    private fun spanText(){
        val text = "PDF Reader"
        val spannableString = SpannableString(text)
        spannableString.setSpan(
            ForegroundColorSpan("#16213E".toColorInt()),
            0,
            3,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        spannableString.setSpan(
            ForegroundColorSpan("#FF5545".toColorInt()),
            4,
            text.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        binding?.appName?.text = spannableString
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
