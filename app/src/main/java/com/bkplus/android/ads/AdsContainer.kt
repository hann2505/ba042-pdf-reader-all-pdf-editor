package com.bkplus.android.ads

import androidx.lifecycle.MutableLiveData
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.google.android.gms.ads.interstitial.InterstitialAd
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
}
