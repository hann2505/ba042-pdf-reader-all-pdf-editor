package com.bkplus.android.ads

import ads_mobile_sdk.ac
import ads_mobile_sdk.on
import android.util.Log
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.MutableLiveData
import com.admob.bkp.library.adnative.AdmobNativeLoader
import com.admob.bkp.library.adnative.BKNativeAdmob
import com.admob.bkp.library.adnative.NativeAdType
import com.admob.bkp.library.adresume.AdmobAdResumeManager
import com.admob.bkp.library.banner.AdmobBannerLoader
import com.admob.bkp.library.inter.AdmobInterLoader
import com.admob.bkp.library.inter.BKInterAdmob
import com.admob.bkp.library.reward.AdmobRewardLoader
import com.bkplus.android.MainActivity
import com.bkplus.android.common.BasePrefers

import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.visible
import com.core.hungnv.ad.adnative.NativeCallbacks
import com.core.hungnv.ad.aoa.ResumeMode
import com.core.hungnv.ad.banner.BannerCallbacks
import com.core.hungnv.ad.commontype.BannerSizeSpec
import com.core.hungnv.ad.inter.LoadCallbacks
import com.core.hungnv.ad.inter.ShowCallbacks
import com.core.hungnv.ad.reward.RewardShowCallbacks
import com.pdf.reader.all.editor.R
import com.facebook.shimmer.ShimmerFrameLayout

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
    var interSplash = MutableLiveData<BKInterAdmob?>()
    val nativeSplash = MutableLiveData<BKNativeAdmob?>()
    val nativeFirstLanguage = MutableLiveData<Pair<Boolean, BKNativeAdmob?>>()
    val nativeFirstLanguage2 = MutableLiveData<Pair<Boolean, BKNativeAdmob?>>()
    val nativeOnboard = MutableLiveData<Stack<Pair<Boolean, BKNativeAdmob?>>>()
    val nativeOnboardFullScreen = MutableLiveData<BKNativeAdmob?>()
    val isShowShimmerAndTextAdsSplash = MutableLiveData<Boolean>()
    private var adResumeIdsConfigured = false


    private val stack = Stack<Pair<Boolean, BKNativeAdmob?>>()
    fun pushStack(pair: Pair<Boolean, BKNativeAdmob?>) {
        if (pair.second?.isHighFloor == true) {
            stack.push(pair)
        } else {
            stack.add(0, pair)
        }
        if (stack.size == PRELOAD_NATIVE_ONBOARD) {
            stack.sortWith { p1, p2 ->
                val p1IsHigh = p1.second?.isHighFloor == true
                val p2IsHigh = p2.second?.isHighFloor == true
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

    fun showBanner(
        activity: FragmentActivity?,
        preference: Boolean,
        banner: FrameLayout,
        widthDp: Int,
    ) {
        activity ?: return
        if (preference) {
            AdmobBannerLoader.showBanner(
                context = activity,
                adPlacement = AdUnit.BANNER_INSIDE,
                adPlacement2F = AdUnit.BANNER_INSIDE_2F,
                container = banner,
                callback = BannerCallbacks(),
                callback2F = BannerCallbacks(),
                sizeSpec = BannerSizeSpec.Fixed(widthDp, 50),
                collapsable = BasePrefers.getPrefsInstance().enable_collapsilbe,
                hideWhenFail = true
            )
        } else {
            banner.gone()
            Log.d("---${this@AdsContainer.javaClass.simpleName}", "remote false")
        }
    }
    fun setupAdResumeIfEnabled() {
        val prefs = BasePrefers.getPrefsInstance()
        if (!prefs.ad_resume) {
            Log.d("AdManager", "Ad resume disabled by remote config")
            AdmobAdResumeManager.getInstance().enabled = false
            return
        }

        if (adResumeIdsConfigured) {
            AdmobAdResumeManager.getInstance().enabled = true
            return
        }

        adResumeIdsConfigured = true
        AdmobAdResumeManager.getInstance().setupIdADs(
            mode = ResumeMode.AOA,
            adPlacement = AdUnit.AD_RESUME,
            adPlacement2F = AdUnit.AD_RESUME_2F,
            list = listOf(MainActivity::class.java)
        )
        AdmobAdResumeManager.getInstance().apply {
            enabled = true
            preloadOnStartApp = true
            preloadAfterShow = true
        }
    }
    fun showInterstitialIfReady(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: AdUnit,
        idInterHighFloor: AdUnit,
    ) {
        if (isShowInter && checkShowInterAd()) {
            AdmobInterLoader.loadAndShow(
                fragmentActivity,
                adPlacement = idInterNormal,
                adPlacement2F = idInterHighFloor,
                loadCallback = LoadCallbacks(),
                load2FCallback = LoadCallbacks(),
                showCallback = ShowCallbacks()
            )
        } else {

        }
    }




    fun loadAndShowInterWithIntent(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: AdUnit,
        idInterHighFloor: AdUnit,
        action: () -> Unit
    ) {
        if (isShowInter && checkShowInterAd()) {
            AdmobInterLoader.loadAndShow(
                fragmentActivity,
                adPlacement = idInterNormal,
                adPlacement2F = idInterHighFloor,
                loadCallback = LoadCallbacks(
                    onFailedToLoad = { errorMessage ->
                        action.invoke()
                    }
                ),
                load2FCallback = LoadCallbacks(),
                showCallback = ShowCallbacks(
                   onDismissed = {
                        action.invoke()
                   }
                )
            )
        } else {
            action.invoke()
        }
    }

    fun loadAndShowInter(
        fragmentActivity: FragmentActivity?,
        isShowInter: Boolean,
        idInterNormal: AdUnit,
        idInterHighFloor: AdUnit,
        action: () -> Unit
    ) {
        Timber.tag("---Ads Log").e("Load inter: ${checkShowInterAd()}")
        if (isShowInter && checkShowInterAd()) {
            AdmobInterLoader.loadAndShow(
                fragmentActivity,
                adPlacement = idInterNormal,
                adPlacement2F = idInterHighFloor,
                loadCallback = LoadCallbacks(
                    onFailedToLoad = {
                        action.invoke()
                        Timber.tag("---Ads Log").e("Load inter  failed: $it")
                    }
                ),
                load2FCallback = LoadCallbacks(),
                nextAction = {
                    action.invoke()
                },
            )
        } else {
            action.invoke()
        }
    }


    fun loadAndShowReward(
        fragmentActivity: FragmentActivity?,
        isShowReward: Boolean,
        idReward: AdUnit,
        idRewardHighFloor: AdUnit,
        action: () -> Unit
    ) {
        if (isShowReward) {
            AdmobAdResumeManager.getInstance().disableForNextResume()
            AdmobRewardLoader.loadAndShow(
                fragmentActivity,
                adPlacement = idReward,
                adPlacement2F = idRewardHighFloor,
                loadCallback = LoadCallbacks(
                    onFailedToLoad = {
                        action.invoke()
                    }
                ),
                loadCallback2F = LoadCallbacks(),
                showCallback = RewardShowCallbacks(
                    onUserEarnedReward = {
                        action.invoke()
                    }
                )
            )
        } else {
            action.invoke()
        }
    }

    fun loadAndShowNative(
        fragment: Fragment,
        isShowNative: Boolean,
        idNormal: AdUnit,
        idHighFloor: AdUnit,
        linearLayout: LinearLayout,
        shimmer: ShimmerFrameLayout,
        frameLayout: FrameLayout,
        layoutId: Int,
        typeNative : NativeAdType,
        onFailed: () -> Unit = {}
    ) {
        if (isShowNative) {

            AdmobNativeLoader.loadAd(
                idNormal,
                adPlacement2F = idHighFloor,
                callback = NativeCallbacks(
                    onLoaded = { nativeAd ->
                        fragment.activity?.runOnUiThread {
                            if (fragment.isAdded) {
                                shimmer.stopShimmer()
                                shimmer.gone()
                                linearLayout.visible()
                                frameLayout.visible()
                                AdmobNativeLoader.populateNativeAd(
                                    nativeAd,
                                    frameLayout,
                                    typeNative
                                )
                                Timber.tag("---Ads Log").e("Loaded native")
                            }
                        }
                    },
                    onFailedToLoad = { error ->
                        fragment.activity?.runOnUiThread {
                            if (fragment.isAdded) {
                                shimmer.stopShimmer()
                                shimmer.gone()
                                linearLayout.gone()
                                frameLayout.gone()
                                onFailed()
                                Timber.tag("---Ads Log").e("Load native  failed: ${error.message}")
                            }
                        }
                    }
                ),
                callback2F = NativeCallbacks(
                    onLoaded = { nativeAd ->
                        fragment.activity?.runOnUiThread {
                            if (fragment.isAdded) {
                                shimmer.stopShimmer()
                                shimmer.gone()
                                linearLayout.visible()
                                frameLayout.visible()
                                AdmobNativeLoader.populateNativeAd(
                                    nativeAd,
                                    frameLayout,
                                    typeNative
                                )
                                Timber.tag("---Ads Log").e("Loaded native")
                            }
                        }
                    }
                )
            )
        } else {
            shimmer.stopShimmer()
            shimmer.gone()
            linearLayout.gone()
            frameLayout.gone()
        }
    }
}
