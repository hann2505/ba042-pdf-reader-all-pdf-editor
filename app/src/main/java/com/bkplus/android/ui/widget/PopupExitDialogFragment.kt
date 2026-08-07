package com.bkplus.android.ui.widget

import com.admob.bkp.library.adnative.AdmobNativeLoader
import com.admob.bkp.library.adnative.BKNativeAdmob
import com.admob.bkp.library.adnative.NativeAdType
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.bkplus.android.common.dialog.BaseDialogFragment
import com.core.hungnv.ad.adnative.NativeCallbacks
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.LayoutDialogExitBinding

class PopupExitDialogFragment : BaseDialogFragment<LayoutDialogExitBinding>() {

    override val layoutId: Int
        get() = R.layout.layout_dialog_exit

    var actionYes = {}
    override fun setupUI() {
        super.setupUI()
        isCancelable = false
    }

    override fun onStart() {
        super.onStart()
        loadNativeAd()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            btnExitYes.setOnSingleClickListener {
                dismiss()
                actionYes.invoke()
            }

            btnExitNo.setOnSingleClickListener {
                dismiss()
            }
        }
    }

    private fun loadNativeAd() {
        if (BasePrefers.getPrefsInstance().native_inside) {
            AdmobNativeLoader.loadAd(
                adPlacement = AdUnit.NATIVE_INSIDE,
                adPlacement2F = AdUnit.NATIVE_INSIDE_2F,
                callback = NativeCallbacks(
                    onLoaded = { nativeAd ->
                        activity?.runOnUiThread {
                            if (isAdded) {
                                populateNativeAd(nativeAd)
                            }
                        }
                    },
                    onFailedToLoad = {
                        activity?.runOnUiThread {
                            if (isAdded) {
                                removeNativeAd()
                            }
                        }
                    }
                ),
                callback2F = NativeCallbacks(
                    onLoaded = {
                        activity?.runOnUiThread {
                            if (isAdded) {
                                populateNativeAd(it)
                            }
                        }
                    }
                )
            )
        } else {
            removeNativeAd()
        }

    }

    private fun populateNativeAd(nativeAd: BKNativeAdmob) {
        binding.shimmerContainerNativeExit.gone()
        binding.shimmerContainerNativeExit.stopShimmer()
        binding.flAdplaceholderExit.visible()
        AdmobNativeLoader.populateNativeAd(
            nativeAd,
            binding.flAdplaceholderExit,
            NativeAdType.LARGE_4
        )
    }

    private fun removeNativeAd() {
        binding.shimmerContainerNativeExit.stopShimmer()
        binding.shimmerContainerNativeExit.gone()
        binding.frNativeAdsExit.gone()
    }
}