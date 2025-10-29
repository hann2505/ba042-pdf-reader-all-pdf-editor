package com.bkplus.android.ads

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdsContainer @Inject constructor() {
    companion object {
        const val PRELOAD_NATIVE_ONBOARD = 4
    }
    private var lastTimeShownInterAd = 0L
    private var interCoolDownInMillis = 15000L
}
