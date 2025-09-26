package com.bkplus.android.common

import android.content.Intent
import android.os.Process
import com.ads.bkplus_ads.core.BkPlusAdmobApplication
import com.bkplus.android.MainActivity
import com.bkplus.android.ultis.timber.MyDebugTree
import com.bkplus.base.BuildConfig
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

    override fun onCreate() {
        super.onCreate()
        Fresco.initialize(this)
        BasePrefers.initPrefs(applicationContext)
        firebaseRemoteConfig.initRemoteConfig()
        setupTimber()
        if (BuildConfig.DEBUG.not()) handleException()
        setupMediation()
    }

    private fun setupMediation() {
        PremiumAdSDK.setDebug(BuildConfig.DEBUG)
        PubscaleAdmobAdapter.enableDebugLogs = BuildConfig.DEBUG
    }

    override fun getAppOpenWhiteList(): List<Class<*>> {
//        return listOf(MainActivity::class.java)
        return emptyList()
    }

    override fun getAdOpenAppUnitId(): String {
        return BuildConfig.appopen_resume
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
