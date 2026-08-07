package com.bkplus.android.common

import android.app.Application
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Process
import com.admob.bkp.library.adnative.NativeAdStyle
import com.admob.bkp.library.adnative.NativeAdStyleConfig
import com.admob.bkp.library.adnative.NativeAdTextStyle
import com.admob.bkp.library.adresume.AdmobAdResumeManager

import com.bkplus.android.MainActivity
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.ultis.timber.MyDebugTree
import com.core.hungnv.ad.adloading.loading.XmlLayoutLoadingProvider
import com.core.hungnv.ad.tracking.GlobalTrackingInterAd
import com.core.hungnv.ad.tracking.GlobalTrackingRewardAd
import com.core.hungnv.ad.utils.BKPlusConfig
import com.pdf.reader.all.editor.BuildConfig
import com.facebook.drawee.backends.pipeline.Fresco
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.pdf.reader.all.editor.R
import com.pubscale.admob_adapter.PubscaleAdmobAdapter
import dagger.hilt.android.HiltAndroidApp
import net.premiumads.sdk.PremiumAdSDK
import timber.log.Timber
import javax.inject.Inject
import kotlin.system.exitProcess

@HiltAndroidApp
class BaseApplication : Application() {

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

        BKPlusConfig.setLoadingProvider(XmlLayoutLoadingProvider(R.layout.layout_loading_ad))
        initBkPlusAd()
        setupGlobalTrackingCallbacks()
        setupMediation()
        if (BuildConfig.DEBUG.not()) handleException()
    }

    private fun initBkPlusAd() {
        BKPlusConfig.config(
            isDebug = BuildConfig.DEBUG,
            modeNoAds = false,
            isShowLog = BuildConfig.DEBUG
        )

        AdmobAdResumeManager.init(this)

        NativeAdStyle.init(
            NativeAdStyleConfig(
                backgroundColor = Color.WHITE,
                backgroundCornerRadiusDp = 12f,
                strokeColor = Color.parseColor("#E0E0E0"),
                strokeWidthDp = 1f,
                headlineStyle = NativeAdTextStyle(
                    color = Color.BLACK,
                    sizeSp = 16f,
                    typefaceStyle = Typeface.BOLD
                ),
                bodyStyle = NativeAdTextStyle(
                    color = Color.DKGRAY,
                    sizeSp = 14f
                ),
                advertiserStyle = NativeAdTextStyle(
                    color = Color.GRAY,
                    sizeSp = 12f
                ),
                priceStyle = NativeAdTextStyle(color = Color.GRAY, sizeSp = 12f),
                storeStyle = NativeAdTextStyle(color = Color.GRAY, sizeSp = 12f),
                ctaBackgroundColor = Color.parseColor("#2196F3"),
                ctaCornerRadiusDp = 8f,
                ctaTextStyle = NativeAdTextStyle(color = Color.WHITE, sizeSp = 14f)
            )
        )
    }

    private fun setupMediation() {
        PremiumAdSDK.setDebug(BuildConfig.DEBUG)
        PubscaleAdmobAdapter.enableDebugLogs = BuildConfig.DEBUG
    }

    private fun setupGlobalTrackingCallbacks() {
        GlobalTrackingInterAd.apply {
            onShowed = { AdmobAdResumeManager.getInstance().enabled = false }
            onDismissed = {
                adsContainer.setLastTimeShownInterAd()
                AdmobAdResumeManager.getInstance().enabled = true
            }
        }
        GlobalTrackingRewardAd.apply {
            onShowed = { AdmobAdResumeManager.getInstance().enabled = false }
            onDismissed = { AdmobAdResumeManager.getInstance().enabled = true }
        }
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
