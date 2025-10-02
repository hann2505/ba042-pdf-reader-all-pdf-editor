package com.bkplus.android.common

import android.content.Intent
import android.os.Process
import com.ads.bkplus_ads.core.BkPlusAdmobApplication
import com.ads.bkplus_ads.core.callback_all_app.InterstitialCallBack
import com.ads.bkplus_ads.core.callback_all_app.RewardCallBack
import com.ads.bkplus_ads.core.callforward.BkPlusAdmob
import com.ads.bkplus_ads.core.callforward.BkPlusAppOpenAdManager
import com.bkplus.android.MainActivity
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.ultis.timber.MyDebugTree
import com.pdf.reader.all.editor.BuildConfig
import com.facebook.drawee.backends.pipeline.Fresco
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.pubscale.admob_adapter.PubscaleAdmobAdapter
import dagger.hilt.android.HiltAndroidApp
import net.premiumads.sdk.PremiumAdSDK
import timber.log.Timber
import javax.inject.Inject
import kotlin.system.exitProcess

@HiltAndroidApp
class BaseApplication : BkPlusAdmobApplication() {

    @Inject
    lateinit var firebaseRemoteConfig: FirebaseRemoteConfig
    @Inject
    lateinit var adsContainer: AdsContainer
    override fun onCreate() {
        super.onCreate()
        Fresco.initialize(this)
        BasePrefers.initPrefs(applicationContext)
        firebaseRemoteConfig.initRemoteConfig()
        setupTimber()
        setLastTimeShowInterAd()
        setUpRewardAdCallBackAllApp()
        setupMediation()
        BkPlusAppOpenAdManager.appOpenAdType = BkPlusAppOpenAdManager.TYPE_RESUME
        if (BuildConfig.DEBUG.not()) handleException()
    }

    private fun setupMediation() {
        PremiumAdSDK.setDebug(BuildConfig.DEBUG)
        PubscaleAdmobAdapter.enableDebugLogs = BuildConfig.DEBUG
    }

    override fun getAppOpenWhiteList(): List<Class<*>> {
        return listOf(MainActivity::class.java)
    }

    override fun getAdOpenAppUnitId(): String {
        return BuildConfig.ad_resume
    }

    override fun getAdOpenAppUnitIdHighFloor(): String {
        return BuildConfig.ad_resume_highfloor
    }
    private fun setLastTimeShowInterAd() {
        BkPlusAdmob.setCallBackAllAppInter(object : InterstitialCallBack() {
            override fun onDisplayAds() {
                super.onDisplayAds()

            }
            override fun onDisplayedAds() {
                super.onDisplayedAds()

            }

            override fun onAdDismissed(isSplash: Boolean) {
                adsContainer.setLastTimeShownInterAd()
            }
        })
    }
    private fun setUpRewardAdCallBackAllApp() {
        BkPlusAdmob.setCallBackAllAppReward(object : RewardCallBack() {
            override fun onDisplayAds() {
                super.onDisplayAds()
            }

            override fun onDisplayedAds() {
                super.onDisplayedAds()

            }
        })
    }

    /** Setup Timber Log*/
    private fun setupTimber() {
        if (BuildConfig.DEBUG) {
            val logDebugTree = MyDebugTree(this, false)
            logDebugTree.deleteFileLogFolder(this)
            Timber.plant(logDebugTree)
        }
    }

    private fun handleException() {
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            FirebaseCrashlytics.getInstance().log("handleException : ${throwable.message}")
            FirebaseCrashlytics.getInstance().recordException(throwable)
            Timber.tag("MyApp").e(throwable, "Uncaught exception: %s", throwable.message)
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            Process.killProcess(Process.myPid())
            exitProcess(0)
        }
    }
}
