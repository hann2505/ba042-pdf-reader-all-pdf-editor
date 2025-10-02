package com.bkplus.android.ui.main.home

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.core.net.toUri
import androidx.databinding.ViewDataBinding
import androidx.viewpager2.widget.ViewPager2
import com.ads.bkplus_ads.core.AdReportManager
import com.ads.bkplus_ads.core.callback.BkPlusBannerCallback
import com.ads.bkplus_ads.core.callback.BkPlusBannerHighFloorCallback
import com.ads.bkplus_ads.core.callforward.BkPlusBannerAd
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.adapter.BaseViewPagerAdapter
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.core.mediaplayer.MediaPlayerHelper
import com.bkplus.android.ui.main.favorite.FavoriteNavFragment
import com.bkplus.android.ui.main.recent.RecentNavFragment
import com.bkplus.android.ui.setting.SettingFragment
import com.bkplus.android.ui.tools.ToolsNavFragment
import com.bkplus.android.ui.widget.ForceUpdateDialog
import com.bkplus.android.ui.widget.PermissionDialog
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.setupShowForceUpdate
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentHomeBinding
import com.qrcode.ai.app.ui.main.widget.OptionUpdateDialog
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : BaseFragmentNotRequireVM<FragmentHomeBinding>() {

    @Inject
    lateinit var mediaPlayerHelper: MediaPlayerHelper

    @Inject
    lateinit var adsContainer: AdsContainer

    @Inject
    lateinit var basePrefers: BasePrefers
    override val layoutId: Int
        get() = R.layout.fragment_home
    private var homeNavFragment: HomeNavFragment? = null
    private var recentNavFragment: RecentNavFragment? = null
    private var favoriteNavFragment: FavoriteNavFragment? = null
    private var toolsNavFragment: ToolsNavFragment? = null
    private var settingFragment: SettingFragment? = null

    private val permissionDialog by lazy { PermissionDialog() }
    private var action = {}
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
    private val storagePermissionResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (Environment.isExternalStorageManager()) {
                action.invoke()
            }
        } else {
            context?.let {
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
    private fun requestPermissionAndroid13() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                == PermissionChecker.PERMISSION_DENIED &&
                !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

     fun requestStoragePermission(actionAllow: () -> Unit) {
        action = actionAllow
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                actionAllow.invoke()
            } else {
                permissionDialog.setEvent(object : PermissionDialog.EventDialogConfirm {
                    override fun goToSet() {
                        try {
                            val intent =
                                Intent().setAction(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                    .setData(("package:" + BuildConfig.APPLICATION_ID).toUri())
                            storagePermissionResultLauncher.launch(intent)
                        } catch (ex: Exception) {
                            val intent =
                                Intent().setAction(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                            storagePermissionResultLauncher.launch(intent)
                        }
                    }
                })
                permissionDialog.show(childFragmentManager)
            }
        } else {
            activity?.let {
                if (ContextCompat.checkSelfPermission(it, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(
                        it,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                    == PackageManager.PERMISSION_GRANTED
                ) {
                    action.invoke()
                } else {

                    if (!shouldShowRequestPermissionRationale(Manifest.permission.READ_EXTERNAL_STORAGE)
                        && !BasePrefers.getPrefsInstance().isFirstRequestPermission
                        && ContextCompat.checkSelfPermission(
                            it,
                            Manifest.permission.READ_EXTERNAL_STORAGE
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        permissionDialog.setEvent(object : PermissionDialog.EventDialogConfirm {
                            override fun goToSet() {
                                try {
                                    val intent =
                                        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                            data = Uri.parse("package:${context?.packageName}")
                                        }
                                    context?.startActivity(intent)
                                } catch (ex: Exception) {
                                    val intent =
                                        Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                                    context?.startActivity(intent)
                                }
                            }
                        })
                        permissionDialog.show(childFragmentManager)
                        return@let
                    }
                    BasePrefers.getPrefsInstance().isFirstRequestPermission = false
                    ActivityCompat.requestPermissions(
                        it,
                        arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        ),
                        10
                    )
                }
            }
        }
    }

    companion object {
        fun newInstance(): HomeFragment {
            val args = Bundle()
            val fragment = HomeFragment()
            fragment.arguments = args
            return fragment
        }

        var isShowDialogForceUpdate: Boolean? = true
    }

    override fun setupUI() {
        super.setupUI()
        AdReportManager.init(BuildConfig::class.java)
        setupShowForceUpdate(
            onShowForceUpdate = {
                val dialog = ForceUpdateDialog()
                dialog.isCancelable = false
                dialog.show(childFragmentManager, null)
            },
            onShowOptionUpdate = {
                if (isShowDialogForceUpdate == true) {
                    OptionUpdateDialog().show(childFragmentManager, null)
                    isShowDialogForceUpdate = false
                }
            }
        )
        requestPermissionAndroid13()
        setupBottomNavView()
        setupViewPager()
        loadAndShowBanner()
    }

    private fun setupBottomNavView() {
        binding?.bottomNavigationView?.apply {
            itemIconTintList = null
            itemTextColor = null
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.homeNavFragment -> {
                        adsContainer.loadAndShowInter(
                            requireActivity(),
                            basePrefers.inter_inside,
                            BuildConfig.inter_inside,
                            BuildConfig.inter_inside_highfloor,
                        ) {
                            binding?.viewPagerHome?.currentItem = 0
                        }
                        true
                    }

                    R.id.recentNavFragment -> {
                        adsContainer.loadAndShowInter(
                            requireActivity(),
                            basePrefers.inter_inside,
                            BuildConfig.inter_inside,
                            BuildConfig.inter_inside_highfloor,
                        ) {
                            binding?.viewPagerHome?.currentItem = 1
                        }
                        true
                    }

                    R.id.favoriteNavFragment -> {
                        adsContainer.loadAndShowInter(
                            requireActivity(),
                            basePrefers.inter_inside,
                            BuildConfig.inter_inside,
                            BuildConfig.inter_inside_highfloor,
                        ) {
                            binding?.viewPagerHome?.currentItem = 2
                        }
                        true
                    }

                    R.id.toolsNavFragment -> {
                        adsContainer.loadAndShowInter(
                            requireActivity(),
                            basePrefers.inter_inside,
                            BuildConfig.inter_inside,
                            BuildConfig.inter_inside_highfloor,
                        ) {
                            binding?.viewPagerHome?.currentItem = 3
                        }
                        true
                    }
//
//                    R.id.settingFragment -> {
//                        binding?.viewPagerHome?.currentItem = 1
//                        true
//                    }

                    else -> {
                        true
                    }
                }
            }
            setOnItemReselectedListener { item ->
                when (item.itemId) {
                    R.id.homeNavFragment -> {
                    }

                    R.id.recentNavFragment -> {
                    }

                    R.id.favoriteNavFragment -> {

                    }

                    R.id.toolsNavFragment -> {
                    }

                    else -> {

                    }
                }
            }
        }
    }

    private fun setupViewPager() {
        binding?.viewPagerHome?.apply {
            val viewPagerAdapter = BaseViewPagerAdapter(childFragmentManager, lifecycle).apply {
                init(getFragmentList())
            }
            adapter = viewPagerAdapter
            isUserInputEnabled = false

        }
    }

    private fun getFragmentList(): ArrayList<BaseFragmentNotRequireVM<out ViewDataBinding>> {
        val listFragment = arrayListOf<BaseFragmentNotRequireVM<out ViewDataBinding>>()
        listFragment.add(initFragment(0))
        listFragment.add(initFragment(1))
        listFragment.add(initFragment(2))
        listFragment.add(initFragment(3))
        return listFragment
    }

    private fun initFragment(position: Int): BaseFragmentNotRequireVM<out ViewDataBinding> {
        return when (position) {
            0 -> homeNavFragment ?: HomeNavFragment()
            1 -> recentNavFragment ?: RecentNavFragment()
            2 -> favoriteNavFragment ?: FavoriteNavFragment()
            3 -> toolsNavFragment ?: ToolsNavFragment()
            else -> settingFragment ?: SettingFragment()
        }
    }

    override fun setupData() {
        super.setupData()
        homeNavFragment = HomeNavFragment()
        recentNavFragment = RecentNavFragment()
        favoriteNavFragment = FavoriteNavFragment()
        toolsNavFragment = ToolsNavFragment()
        settingFragment = SettingFragment()
    }


    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            btnSetting.setOnSingleClickListener {
                findNavControllerSafely()?.navigate(R.id.settingFragment)
            }
        }
    }
    private fun loadAndShowBanner() {
        Timber.tag("---Ads Log").e("Load banner home: ${basePrefers.banner_home}  banner inside: ${basePrefers.banner_inside}")
        if (basePrefers.banner_home && basePrefers.banner_inside) {
            binding?.apply {
                banner.visible()
                Timber.tag("---Ads Log").e("Load banner is collapsible: ${basePrefers.enable_collapsilbe}")
                if (!basePrefers.enable_collapsilbe){
                    BkPlusBannerAd.showAdBanner(
                        requireActivity(),
                        BuildConfig.banner_inside,
                        BuildConfig.banner_inside_highfloor,
                        banner,
                        object : BkPlusBannerCallback(){
                            override fun onAdFailedToLoad(
                                tag: String,
                                errorCode: String,
                                errorMessage: String
                            ) {
                                super.onAdFailedToLoad(tag, errorCode, errorMessage)
                                banner.gone()
                                Timber.tag("---Ads Log").e("Banner load failed: $errorMessage")
                            }
                        },
                        null
                    )
                } else {
                    BkPlusBannerAd.showAdCollapsibleBanner(
                        requireActivity(),
                        BuildConfig.banner_inside,
                        BuildConfig.banner_inside_highfloor,
                        banner,
                        object : BkPlusBannerCallback(){
                            override fun onAdFailedToLoad(
                                tag: String,
                                errorCode: String,
                                errorMessage: String
                            ) {
                                super.onAdFailedToLoad(tag, errorCode, errorMessage)
                                Timber.tag("---Ads Log").e("Banner load failed: $errorMessage")
                                banner.gone()
                            }
                        },
                        null
                    )
                }
            }
        } else {
            binding?.banner?.gone()
        }
    }
}
