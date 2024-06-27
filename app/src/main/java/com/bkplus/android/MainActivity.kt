package com.bkplus.android

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.adjust.sdk.Adjust
import com.ads.bkplus_ads.core.callback.BkPlusAdConsentCallback
import com.ads.bkplus_ads.core.callback.BkPlusAdmobInterstitialSplashCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdCallback
import com.ads.bkplus_ads.core.callforward.BkPlusAdConsent
import com.ads.bkplus_ads.core.callforward.BkPlusAdmob
import com.ads.bkplus_ads.core.callforward.BkPlusInterstitialAd
import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BaseActivity
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.FirebaseRemoteConfig
import com.bkplus.android.ui.widget.NoInternetDialogFragment
import com.bkplus.android.ultis.AppManager
import com.bkplus.android.ultis.NetworkState
import com.google.android.gms.ads.LoadAdError
import com.google.android.ump.FormError
import com.harrison.myapplication.BuildConfig
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject
import kotlin.system.exitProcess

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {

    @Inject
    lateinit var appManager: AppManager

    @Inject
    lateinit var remoteConfig: FirebaseRemoteConfig

    @Inject
    lateinit var adsContainer: AdsContainer

    @Inject
    lateinit var networkState: NetworkState

    companion object {
        var isShowPopupRate = true
        var isShowOptionUpdate = true
    }

    private var navController: NavController? = null
    override val layoutId: Int
        get() = R.layout.activity_main

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        when (it) {
            true -> {
                Timber.tag("----").d("Permission has been granted by user")
            }

            false -> {
                Timber.tag("----").e("Permission notification has been denied")
            }
        }
    }

    override fun setupUI() {
        super.setupUI()
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
        checkNetworkState()
        requestPermissionAndroid13()
        remoteConfig.initAdsComplete.observe(this) {
            if (it) {
                //remove logic check CMP
//                if (BasePrefers.getPrefsInstance().cmpEnable) {
                loadAndShowCMP()
//                } else {
//                    checkInterSplash()
            }
        }
    }

    private fun requestPermissionAndroid13() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PermissionChecker.PERMISSION_DENIED &&
                !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }


    private fun checkNetworkState() {
        val dialog = NoInternetDialogFragment.newInstance()
        dialog.isCancelable = false
        networkState.observe(this) {
            if (it.not()) {
                dialog.show(supportFragmentManager)
            } else {
                if (dialog.isAdded) dialog.dismissNow()
            }
        }
    }

    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        Adjust.getGoogleAdId(this) {
            Log.d("Adjust", "Google Ad Id: $it")
        }
        when (navController?.currentDestination?.id) {
            R.id.splashFragment,
            R.id.homeFragment,
            R.id.firstLanguageFragment,
            R.id.onboardFragment,
            R.id.welcomeFragment
            -> {
                if (appManager.isBackPressFinish) {
                    finishAffinity()
                    exitProcess(0)
                } else {
                    Toast.makeText(this, R.string.back_pressed_finish, Toast.LENGTH_SHORT).show()
                }
            }

            else -> navController?.popBackStack()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }

    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        WindowInsetsControllerCompat(window, binding.root).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }


    private fun navigateNextScreen() {
        val newUser = BasePrefers.getPrefsInstance().newUser
        if (newUser) {
            navController?.navigate(R.id.firstLanguageFragment)
        } else {
            if (!BasePrefers.getPrefsInstance().doneOnboard) {
                navController?.navigate(R.id.onboardFragment)
            } else {
                if (!BasePrefers.getPrefsInstance().doneWelcome) {
                    navController?.navigate(R.id.welcomeFragment)
                } else {
                    navController?.navigate(R.id.homeFragment)
                }
            }
        }
    }

    private fun loadAndShowCMP() {
        BkPlusAdConsent.setupConsent(object : BkPlusAdConsentCallback {
            override fun activity(): Activity {
                return this@MainActivity
            }

            override fun isDebug(): Boolean {
                return false
            }

            override fun isUnderAgeAd(): Boolean {
                return false
            }

            override fun onNotUsingAdConsent() {
                Timber.tag("BkPlusConsent").d("onNotUsingAdConsent")
                checkInterSplash()
            }

            override fun onFormComplete() {
                Timber.tag("BkPlusConsent")
                    .d("onFormComplete: ${BkPlusAdConsent.isCMPConsented(this.activity())}")
                checkInterSplash()
            }

            override fun onFormError(formError: FormError) {
                Timber.tag("BkPlusConsent").e(formError.message)
                checkInterSplash()
            }
        })
    }

    private fun checkInterSplash() {
        preloadNativeAds()
        if (BasePrefers.getPrefsInstance().inter_splash) {
            BkPlusInterstitialAd.showAdInterstitialSplash(
                this,
                BuildConfig.inter_splash,
                object : BkPlusAdmobInterstitialSplashCallback() {
                    override fun onNextAction(tag: String, message: String) {
                        super.onNextAction(tag, message)
                        navigateNextScreen()
                    }

                    override fun onInterstitialSplashLoaded(tag: String, message: String) {
                        super.onInterstitialSplashLoaded(tag, message)
                        navigateNextScreen()
                    }

                    override fun onInterstitialSplashShowed(tag: String, message: String) {
                        super.onInterstitialSplashShowed(tag, message)
                        navigateNextScreen()
                    }
                })
        } else {
            navigateNextScreen()
        }

    }

    private fun preloadNativeAds() {
        if (BasePrefers.getPrefsInstance().native_language && BasePrefers.getPrefsInstance().newUser) {
            preloadNativeLanguage()
        }
        if (!BasePrefers.getPrefsInstance().doneOnboard && BasePrefers.getPrefsInstance().native_onbroading) {
            preloadNativeOnboarding()
        }
    }

    private fun preloadNativeLanguage() {
        BkPlusNativeAd.loadNativeAd(
            this,
            BuildConfig.native_language,
            R.layout.native_large_1,
            object : BkPlusNativeAdCallback() {
                override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
                    super.onNativeAdLoaded(nativeAd)
                    adsContainer.nativeFirstLanguage.postValue(Pair(true, nativeAd))
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    super.onAdFailedToLoad(error)
                    adsContainer.nativeFirstLanguage.postValue(Pair(false, null))
                }

                override fun onAdClicked() {
                    super.onAdClicked()
//                    TrackingManager.tracking(EventTracking.fb005_click_ads_native_language)
                }
            })
    }

    private fun preloadNativeOnboarding() {
        val stack = adsContainer.stack
        for (i in 0 until 4) {
            BkPlusNativeAd.loadNativeAd(
                this,
                BuildConfig.native_onbroading,
                R.layout.native_large_2,
                object : BkPlusNativeAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        val pair = Pair(true, nativeAd)
                        stack.push(pair)
                        if (stack.size == 4) {
                            adsContainer.nativeOnboard.postValue(stack)
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        super.onAdFailedToLoad(error)
                        val pair = Pair(false, null)
                        stack.push(pair)
                        if (stack.size == 4) {
                            adsContainer.nativeOnboard.postValue(stack)
                        }
                    }

                    override fun onAdClicked() {
                        super.onAdClicked()
//                        TrackingManager.tracking(EventTracking.fb005_click_ads_onboarding)
                    }
                })
        }
    }

}
