package com.bkplus.android.ads

import android.util.Log
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.MutableLiveData
import com.ads.bkplus_ads.core.callback.BkPlusAdmobInterstitialCallback
import com.ads.bkplus_ads.core.callback.BkPlusAdmobRewardedCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdHighFloorCallback
import com.ads.bkplus_ads.core.callforward.BkPlusInterstitialAd
import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.callforward.BkPlusRewardAd
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.R
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.rewarded.RewardItem
import timber.log.Timber
import java.util.Stack
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdsContainer @Inject constructor() {
    companion object {
        const val PRELOAD_NATIVE_ONBOARD = 3
    }
    private var lastTimeShownInterAd = 0L
    private var interCoolDownInMillis = 15000L
    var interSplash = MutableLiveData<InterstitialAd?>()
    val nativeSplash = MutableLiveData<BkNativeAd?>()
    val nativeFirstLanguage = MutableLiveData<Pair<Boolean, BkNativeAd?>>()
    val nativeFirstLanguage2 = MutableLiveData<Pair<Boolean, BkNativeAd?>>()
    val nativeOnboard = MutableLiveData<Stack<Pair<Boolean, BkNativeAd?>>>()
    val nativeOnboardFullScreen = MutableLiveData<BkNativeAd?>()
    val isShowShimmerAndTextAdsSplash = MutableLiveData<Boolean>()


    private val stack = Stack<Pair<Boolean, BkNativeAd?>>()
    fun pushStack(pair: Pair<Boolean, BkNativeAd?>) {
        if (pair.second?.floor == BkNativeAd.NativeFloor.HIGH_FLOOR) {
            stack.push(pair)
        } else {
            stack.add(0, pair)
        }
        if (stack.size == PRELOAD_NATIVE_ONBOARD) {
            stack.sortWith { p1, p2 ->
                val p1IsHigh = p1.second?.floor == BkNativeAd.NativeFloor.HIGH_FLOOR
                val p2IsHigh = p2.second?.floor == BkNativeAd.NativeFloor.HIGH_FLOOR
                when {
                    p1IsHigh && !p2IsHigh -> -1
                    !p1IsHigh && p2IsHigh -> 1
                    else -> 0
                }
            }
            nativeOnboard.postValue(stack)
        }
    }
    fun setInterCoolDownTime(interCoolDownTimeInSecond: Long) {
        this.interCoolDownInMillis = interCoolDownTimeInSecond * 1000
    }
    fun setLastTimeShownInterAd() {
        this.lastTimeShownInterAd = System.currentTimeMillis()
    }
    fun checkShowInterAd(): Boolean {
        return System.currentTimeMillis() - lastTimeShownInterAd > interCoolDownInMillis
    }
    fun showInterstitialIfReady(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: String,
    ) {
        if (isShowInter && checkShowInterAd()) {
            BkPlusInterstitialAd.showAdInterstitial(
                fragmentActivity,
                idInterNormal,
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onNextAction(tag: String, message: String) {
                        super.onNextAction(tag, message)
                    }

                    override fun onAdFailed(tag: String, errorMessage: String) {
                        super.onAdFailed(tag, errorMessage)
                        Timber.tag("---Ads Log").e("Load inter  failed: $errorMessage")
                    }
                }
            )
        }
    }
    fun showInterstitialIfReady(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: String,
        idInterHighFloor: String,
    ) {
        if (isShowInter && checkShowInterAd()) {
            BkPlusInterstitialAd.showAdInterstitial(
                fragmentActivity,
                idInterNormal,
                idInterHighFloor,
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onAdFailed(tag: String, errorMessage: String) {
                        super.onAdFailed(tag, errorMessage)
                        Timber.tag("---Ads Log").e("Load inter  failed: $errorMessage")
                    }
                },
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onNextAction(tag: String, message: String) {
                        super.onNextAction(tag, message)

                    }
                }
            )
        } else {

        }
    }




    fun loadAndShowInter(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: String,
        action: () -> Unit
    ) {
        if (isShowInter && checkShowInterAd()) {
            BkPlusInterstitialAd.showAdInterstitial(
                fragmentActivity,
                idInterNormal,
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onNextAction(tag: String, message: String) {
                        super.onNextAction(tag, message)
                        action.invoke()
                    }

                    override fun onAdFailed(tag: String, errorMessage: String) {
                        super.onAdFailed(tag, errorMessage)
                        action.invoke()
                        Timber.tag("---Ads Log").e("Load inter  failed: $errorMessage")
                    }
                }
            )
        } else {
            action.invoke()
        }
    }

    fun loadAndShowInterWithIntent(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: String,
        action: () -> Unit
    ) {
        if (isShowInter && checkShowInterAd()) {
            BkPlusInterstitialAd.showAdInterstitial(
                fragmentActivity,
                idInterNormal,
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onAdDismissed(tag: String, message: String) {
                        super.onAdDismissed(tag, message)
                        action.invoke()
                    }

                    override fun onAdFailed(tag: String, errorMessage: String) {
                        super.onAdFailed(tag, errorMessage)
                        action.invoke()
                    }
                }
            )
        } else {
            action.invoke()
        }
    }
    fun loadAndShowInterWithIntent(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: String,
        idInterHighFloor: String,
        action: () -> Unit
    ) {
        if (isShowInter && checkShowInterAd()) {
            BkPlusInterstitialAd.showAdInterstitial(
                fragmentActivity,
                idInterNormal,
                idInterHighFloor,
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onAdDismissed(tag: String, message: String) {
                        super.onAdDismissed(tag, message)
                        action.invoke()
                    }

                    override fun onAdFailed(tag: String, errorMessage: String) {
                        super.onAdFailed(tag, errorMessage)
                        action.invoke()
                    }
                },
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onAdDismissed(tag: String, message: String) {
                        super.onAdDismissed(tag, message)
                        action.invoke()
                    }
                }
            )
        } else {
            action.invoke()
        }
    }

    fun loadAndShowInter(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: String,
        idInterHighFloor: String,
        action: () -> Unit
    ) {
        Timber.tag("---Ads Log").e("Load inter: ${checkShowInterAd()}")
        if (isShowInter && checkShowInterAd()) {
            BkPlusInterstitialAd.showAdInterstitial(
                fragmentActivity,
                idInterNormal,
                idInterHighFloor,
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onAdFailed(tag: String, errorMessage: String) {
                        super.onAdFailed(tag, errorMessage)
                        action.invoke()
                        Timber.tag("---Ads Log").e("Load inter  failed: $errorMessage")
                    }
                },
                object : BkPlusAdmobInterstitialCallback() {
                    override fun onNextAction(tag: String, message: String) {
                        super.onNextAction(tag, message)
                        action.invoke()

                    }
                }
            )
        } else {
            action.invoke()
        }
    }

    fun loadAndShowReward(
        fragmentActivity: FragmentActivity?,
        isShowReward: Boolean,
        idReward: String,
        action: () -> Unit
    ) {
        if (isShowReward) {
            BkPlusRewardAd.showAdRewarded(
                fragmentActivity,
                idReward,
                object : BkPlusAdmobRewardedCallback() {
                    override fun onUserEarnedReward(tag: String, rewardItem: RewardItem) {
                        super.onUserEarnedReward(tag, rewardItem)
                        action.invoke()
                    }

                    override fun onAdFailed(tag: String, errorMessage: String) {
                        super.onAdFailed(tag, errorMessage)
                        action.invoke()
                    }
                }
            )
        } else {
            action.invoke()
        }
    }

    fun loadReward(
        fragmentActivity: FragmentActivity?,
        isShowReward: Boolean,
        idReward: String,
    ) {
        if (isShowReward) {
            BkPlusRewardAd.loadAdRewarded(
                fragmentActivity,
                idReward,
                object : BkPlusAdmobRewardedCallback() {

                }
            )
        }
    }

    fun loadAndShowReward(
        fragmentActivity: FragmentActivity?,
        isShowReward: Boolean,
        idReward: String,
        idRewardHighFloor: String,
        action: () -> Unit
    ) {
        if (isShowReward) {
            BkPlusRewardAd.showAdRewarded(
                fragmentActivity,
                idReward,
                idRewardHighFloor,
                object : BkPlusAdmobRewardedCallback() {
                    override fun onUserEarnedReward(tag: String, rewardItem: RewardItem) {
                        super.onUserEarnedReward(tag, rewardItem)
                        action.invoke()
                    }

                    override fun onAdFailed(tag: String, errorMessage: String) {
                        super.onAdFailed(tag, errorMessage)
                        action.invoke()
                    }
                },
                object : BkPlusAdmobRewardedCallback() {
                    override fun onUserEarnedReward(tag: String, rewardItem: RewardItem) {
                        super.onUserEarnedReward(tag, rewardItem)
                        action.invoke()
                    }
                }
            )
        } else {
            action.invoke()
        }
    }

    fun loadAndShowNative(
        fragment: Fragment,
        isShowNative: Boolean,
        idNormal: String,
        linearLayout: LinearLayout,
        shimmer: ShimmerFrameLayout,
        frameLayout: FrameLayout,
        layoutId: Int,
        onFailed: () -> Unit = {}
    ) {
        if (isShowNative) {
            BkPlusNativeAd.loadNativeAd(
                fragment,
                idNormal,
                layoutId,
                object : BkPlusNativeAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        shimmer.stopShimmer()
                        shimmer.gone()
                        linearLayout.visible()
                        frameLayout.visible()
                        BkPlusNativeAd.populateNativeAd(
                            fragment,
                            nativeAd,
                            frameLayout
                        )
                        Timber.tag("---Ads Log").e("Loaded native")

                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        super.onAdFailedToLoad(error)
                        shimmer.stopShimmer()
                        shimmer.gone()
                        linearLayout.gone()
                        frameLayout.gone()
                        onFailed.invoke()
                        Timber.tag("---Ads Log").e("Load native  failed: ${error.message}")

                    }
                }
            )
        } else {
            shimmer.stopShimmer()
            shimmer.gone()
            linearLayout.gone()
            frameLayout.gone()
        }
    }

    fun loadAndShowNative(
        fragment: Fragment,
        isShowNative: Boolean,
        idNormal: String,
        idHighFloor: String,
        linearLayout: LinearLayout,
        shimmer: ShimmerFrameLayout,
        frameLayout: FrameLayout,
        layoutId: Int,
        onFailed: () -> Unit = {}
    ) {
        if (isShowNative) {
            BkPlusNativeAd.loadNativeAd(
                fragment,
                idNormal,
                idHighFloor,
                layoutId,
                object : BkPlusNativeAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        shimmer.stopShimmer()
                        shimmer.gone()
                        linearLayout.visible()
                        frameLayout.visible()
                        BkPlusNativeAd.populateNativeAd(
                            fragment,
                            nativeAd,
                            frameLayout
                        )
                        Timber.tag("---Ads Log").e("Loaded native")

                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        super.onAdFailedToLoad(error)
                        shimmer.stopShimmer()
                        shimmer.gone()
                        linearLayout.gone()
                        frameLayout.gone()
                        onFailed()
                        Timber.tag("---Ads Log").e("Load native  failed: ${error.message}")

                    }
                },
                object : BkPlusNativeAdHighFloorCallback() {
                    override fun onNativeAdHighFloorLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdHighFloorLoaded(nativeAd)
                        shimmer.stopShimmer()
                        shimmer.gone()
                        linearLayout.visible()
                        frameLayout.visible()
                        BkPlusNativeAd.populateNativeAd(
                            fragment,
                            nativeAd,
                            frameLayout
                        )
                        Timber.tag("---Ads Log").e("Loaded native")

                    }
                }
            )
        } else {
            shimmer.stopShimmer()
            shimmer.gone()
            linearLayout.gone()
            frameLayout.gone()
        }
    }
}
