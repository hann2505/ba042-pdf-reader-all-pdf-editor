package com.bkplus.android

import android.Manifest
import android.app.ComponentCaller
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.core.net.toUri
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.ads.bkplus_ads.core.callback.BkPlusAdmobInterstitialCallback
import com.ads.bkplus_ads.core.callback.BkPlusAdmobInterstitialSplashCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdHighFloorCallback
import com.ads.bkplus_ads.core.callforward.BkPlusInterstitialAd
import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.ads.tracking
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.FirebaseRemoteConfig
import com.bkplus.android.common.activity.BaseActivityNotRequireVM
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.widget.NoInternetDialogFragment
import com.bkplus.android.ui.widget.PermissionDialog
import com.bkplus.android.ui.widget.bottomdialog.BottomEnterPassword
import com.bkplus.android.ultis.AppManager
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.NetworkState
import com.bkplus.android.ultis.isPdfPasswordValid
import com.bkplus.android.ultis.observeOnce
import com.bkplus.android.ultis.toFileInfo
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.bkplus.base.BuildConfig
import com.bkplus.base.MainNavGraphDirections
import com.bkplus.base.R
import com.bkplus.base.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import javax.inject.Inject
import kotlin.system.exitProcess

@AndroidEntryPoint
class MainActivity : BaseActivityNotRequireVM<ActivityMainBinding>() {

    @Inject
    lateinit var appManager: AppManager

    @Inject
    lateinit var dbDao: DbDao

    @Inject
    lateinit var remoteConfig: FirebaseRemoteConfig

    @Inject
    lateinit var adsContainer: AdsContainer

    @Inject
    lateinit var networkState: NetworkState

    @Inject
    lateinit var basePrefers: BasePrefers

    private var navController: NavController? = null
    override val layoutId: Int
        get() = R.layout.activity_main
    private val permissionDialog by lazy { PermissionDialog() }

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
    var action = {}
    val storagePermissionResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (Environment.isExternalStorageManager()) {
                action.invoke()
            }
        } else {
            this.let {
                if (ContextCompat.checkSelfPermission(it, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(
                        it,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                    == PackageManager.PERMISSION_GRANTED
                ) {
                    action.invoke()
                }
            }
        }
    }

/*    override fun setupUI() {
        super.setupUI()
        if (intent.data.toString() == "open_from_uninstall") {
            tracking("open_from_uninstall")
        }
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
        navController = navHostFragment?.navController
        Log.d(
            "----openFileDirectly",
            "Current graph=${navController?.graph?.id}, dest=${navController?.currentDestination?.label}"
        )

//        checkNetworkState()
        requestPermissionAndroid13()
        //fixme: Ver1 No Ads
//        remoteConfig.initAdsComplete.observeTrue(this) {
//            loadAndShowCMP {
//                loadNativeSplash()
//                loadInterSplash()
//                preloadNativeAds()
//            }
//        }
//        navigateNextScreen()
//        navController?.navigate(R.id.homeFragment)

        registerBackPress()
    }*/
override fun setupUI() {
    super.setupUI()
    if (intent?.data?.toString() == "open_from_uninstall") {
        tracking("open_from_uninstall")
    }

    val navHostFragment =
        supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
    navController = navHostFragment?.navController

    if (intent?.action == Intent.ACTION_VIEW && intent?.type == "application/pdf") {
        handleIncomingFile(intent, isFirstLaunch = true)
    } else {
        // flow mặc định
        requestPermissionAndroid13()
        registerBackPress()
    }
}

    override fun setupData() {
        super.setupData()
    }
    override fun onNewIntent(intent: Intent, caller: ComponentCaller) {
        super.onNewIntent(intent, caller)
        lifecycleScope.launchWhenResumed {
            handleIncomingFile(intent, isFirstLaunch = false)
        }
    }


    private fun handleIncomingFile(intent: Intent?, isFirstLaunch: Boolean = false) {
        if (intent == null) return

        if (Intent.ACTION_VIEW == intent.action && intent.type == "application/pdf") {
            val uri: Uri? = intent.data
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (!Environment.isExternalStorageManager()) {
                    navController?.navigate(
                        R.id.homeFragment,
                        null,
                        NavOptions.Builder()
                            .setPopUpTo(R.id.homeFragment, inclusive = true)
                            .setLaunchSingleTop(true)
                            .build()
                    )
                    return
                }
            } else {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    navController?.navigate(
                        R.id.homeFragment,
                        null,
                        NavOptions.Builder()
                            .setPopUpTo(R.id.homeFragment, inclusive = true)
                            .setLaunchSingleTop(true)
                            .build()
                    )
                    return
                }
            }
            val fileInfo = uri?.toFileInfo(this, dbDao)
            if (fileInfo != null) {
                if (fileInfo.fileSize < 1024L) {
                    Toast.makeText(this, getString(R.string.file_broken), Toast.LENGTH_SHORT).show()
                    return
                }
                if (!fileInfo.isEncrypted) {
                    val action = MainNavGraphDirections.actionGlobalViewPdfFragment(fileInfo, "")
                    val options = NavOptions.Builder()
                        .setPopUpTo(R.id.homeFragment, inclusive = false)
                        .setLaunchSingleTop(true)
                        .build()
                    navController?.navigate(action, options)
                } else {
                    Timber.tag("----openFileDirectly")
                        .d("File is encrypted, showing password dialog for file=${fileInfo.storagePath}")
                    showBottomSheetPassword(fileInfo)
                }
            } else {
                Toast.makeText(this, getString(R.string.cannot_open_file), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openFileDirectly(file: FileInfo, password: String = "") {
        lifecycleScope.launchWhenResumed {
            Log.d("----openFileDirectly", "Navigating to ReaderViewPdf with file=${file.name}")
            try {
                val action = MainNavGraphDirections.actionGlobalViewPdfFragment(file, password)
                navController?.navigate(action)
            } catch (e: Exception) {
                Log.e("----openFileDirectly", "Navigate failed: ${e.message}", e)
            }
        }
    }
    fun showBottomSheetPassword(file: FileInfo) {
        val popupBottomSheet = BottomEnterPassword()
        Log.d("---lockPdf", "${file.storagePath}")
        popupBottomSheet.clickBottomListener = object : BottomEnterPassword.ClickBottomListener {
            override fun onClickOk(password: String) {
                popupBottomSheet.dismiss()
                val isCheckPassword = isPdfPasswordValid(
                    this@MainActivity,
                    File(file.storagePath), password
                )
                if (isCheckPassword) {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.password_is_correct),
                        Toast.LENGTH_SHORT
                    ).show()
                    openFileDirectly(file, password)
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.password_incorrect),
                        Toast.LENGTH_SHORT
                    ).show()
//                    hideKeyboard()
//                    popupBottomSheet.dismiss()
                }
            }
        }
        popupBottomSheet.show(supportFragmentManager)
    }

    private fun registerBackPress() {
        onBackPressedDispatcher.addCallback(this) {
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
                        Toast.makeText(
                            this@MainActivity,
                            R.string.back_pressed_finish,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                R.id.readerViewPdfFragment ->{
                    navController?.navigate(R.id.homeFragment)
                }

                else -> navController?.popBackStack()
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
                if (dialog.isAdded) {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    finish()
                    startActivity(intent)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        networkState.postNetworkCallback()
    }

    private fun navigateNextScreen() {
        val navOption = NavOptions.Builder().setPopUpTo(
            destinationId = R.id.splashFragment,
            inclusive = true,
            saveState = false
        ).build()
        val newUser = basePrefers.newUser
        if (newUser) {
            navController?.navigate(R.id.firstLanguageFragment, null, navOption)
        } else {
            if (!basePrefers.doneOnboard) {
                navController?.navigate(R.id.onboardFragment, null, navOption)
            } else {
                if (!basePrefers.doneWelcome) {
                    navController?.navigate(R.id.welcomeFragment, null, navOption)
                } else {
                    navController?.navigate(R.id.homeFragment, null, navOption)
//                    navController?.navigate(R.id.toolsFragment, null, navOption)
                }
            }
        }
    }
//
//    private fun loadNativeSplash() {
//        if (basePrefers.native_splash) {
//            BkPlusNativeAd.loadNativeAd(
//                this,
//                BuildConfig.native_splash,
//                R.layout.native_medium,
//                object : BkPlusNativeAdCallback() {
//                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
//                        super.onNativeAdLoaded(nativeAd)
//                        adsContainer.nativeSplash.postValue(nativeAd)
//                        lifecycleScope.launch {
//                            delay(3000)
//                            showInterSplash()
//                        }
//                    }
//
//                    override fun onAdFailedToLoad(error: LoadAdError) {
//                        super.onAdFailedToLoad(error)
//                        adsContainer.nativeSplash.postValue(null)
//                        showInterSplash()
//                    }
//                })
//        }
//    }
//
//    private fun loadInterSplash() {
//        if (basePrefers.inter_splash) {
//            BkPlusInterstitialAd.loadAdInterstitial(
//                this,
//                BuildConfig.inter_splash,
//                object : BkPlusAdmobInterstitialCallback() {
//                    override fun onAdLoaded(interstitialAd: InterstitialAd) {
//                        super.onAdLoaded(interstitialAd)
//                        adsContainer.interSplash.postValue(interstitialAd)
//                    }
//
//                    override fun onAdFailed(tag: String, errorMessage: String) {
//                        super.onAdFailed(tag, errorMessage)
//                        adsContainer.interSplash.postValue(null)
//                    }
//                }
//            )
//        }
//    }
//
//    private fun showInterSplash() {
//        if (basePrefers.inter_splash) {
//            adsContainer.interSplash.observeOnce(this) { interSplash ->
//                BkPlusInterstitialAd.showAdInterstitialSplash(
//                    this,
//                    interSplash,
//                    object : BkPlusAdmobInterstitialSplashCallback() {
//                        override fun onNextAction(tag: String, message: String) {
//                            super.onNextAction(tag, message)
//                            navigateNextScreen()
//                        }
//
//                        override fun onInterstitialSplashLoaded(tag: String, message: String) {
//                            super.onInterstitialSplashLoaded(tag, message)
//                            navigateNextScreen()
//                        }
//
//                        override fun onInterstitialSplashShowed(tag: String, message: String) {
//                            super.onInterstitialSplashShowed(tag, message)
//                            navigateNextScreen()
//                        }
//                    })
//            }
//        } else {
//            navigateNextScreen()
//        }
//    }

//    private fun preloadNativeAds() {
//        if (basePrefers.native_language && basePrefers.newUser) {
//            preloadNativeLanguage()
//            preloadNativeLanguage2()
//        }
//        if (!basePrefers.doneOnboard && basePrefers.native_onboarding) {
//            preloadNativeOnboarding()
//        }
//
//        if (!basePrefers.doneOnboard && basePrefers.native_onboarding_fullscreen) {
//            preloadNativeOnboardFullScreen()
//        }
//    }

//    private fun preloadNativeLanguage() {
//        BkPlusNativeAd.loadNativeAd(
//            this,
//            BuildConfig.native_language,
//            R.layout.native_large_1,
//            object : BkPlusNativeAdCallback() {
//                override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
//                    super.onNativeAdLoaded(nativeAd)
//                    adsContainer.nativeFirstLanguage.postValue(Pair(true, nativeAd))
//                }
//
//                override fun onAdFailedToLoad(error: LoadAdError) {
//                    super.onAdFailedToLoad(error)
//                    adsContainer.nativeFirstLanguage.postValue(Pair(false, null))
//                }
//            })
//    }

//    private fun preloadNativeLanguage2() {
//        BkPlusNativeAd.loadNativeAd(
//            this,
//            BuildConfig.native_language_2,
//            R.layout.native_large_1,
//            object : BkPlusNativeAdCallback() {
//                override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
//                    super.onNativeAdLoaded(nativeAd)
//                    adsContainer.nativeFirstLanguage2.postValue(Pair(true, nativeAd))
//                }
//
//                override fun onAdFailedToLoad(error: LoadAdError) {
//                    super.onAdFailedToLoad(error)
//                    adsContainer.nativeFirstLanguage2.postValue(Pair(false, null))
//                }
//            })
//    }
//
//    private fun preloadNativeOnboarding() {
//        for (i in 0 until AdsContainer.PRELOAD_NATIVE_ONBOARD) {
//            BkPlusNativeAd.loadNativeAd(
//                this,
//                BuildConfig.native_onboarding,
//                R.layout.native_large_2,
//                object : BkPlusNativeAdCallback() {
//                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
//                        super.onNativeAdLoaded(nativeAd)
//                        val pair = Pair(true, nativeAd)
//                        adsContainer.pushStack(pair)
//                    }
//
//                    override fun onAdFailedToLoad(error: LoadAdError) {
//                        super.onAdFailedToLoad(error)
//                        val pair = Pair(false, null)
//                        adsContainer.pushStack(pair)
//                    }
//                })
//        }
//    }
//
//    private fun preloadNativeOnboardFullScreen() {
//        BkPlusNativeAd.loadNativeAd(
//            this,
//            BuildConfig.native_onboarding,
//            BuildConfig.native_onboarding_fullscreen,
//            R.layout.native_full_screen,
//            object : BkPlusNativeAdCallback() {
//                override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
//                    super.onNativeAdLoaded(nativeAd)
//                    adsContainer.nativeOnboardFullScreen.postValue(nativeAd)
//                }
//
//                override fun onAdFailedToLoad(error: LoadAdError) {
//                    super.onAdFailedToLoad(error)
//                    adsContainer.nativeOnboardFullScreen.postValue(null)
//
//                }
//            }, object : BkPlusNativeAdHighFloorCallback() {
//                override fun onNativeAdHighFloorLoaded(nativeAd: BkNativeAd) {
//                    super.onNativeAdHighFloorLoaded(nativeAd)
//                    adsContainer.nativeOnboardFullScreen.postValue(nativeAd)
//
//                }
//            })
//    }
}
