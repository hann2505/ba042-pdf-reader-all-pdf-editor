package com.bkplus.android.ui.permission

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdHighFloorCallback
import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.bkplus.android.common.BaseFragment
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.ultis.setOnSingleClickListener
import com.google.android.gms.ads.LoadAdError
import com.harison.core.app.ui.main.ui.permission.Permission
import com.harison.core.app.ui.main.ui.permission.PermissionAdapter
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentPermissionsBinding

class PermissionFragment : BaseFragment<FragmentPermissionsBinding>() {
    override val layoutId: Int
        get() = R.layout.fragment_permissions

    private val listPermissions = arrayListOf<Permission>()
    private lateinit var adapter: PermissionAdapter
//    private val args: PermissionFragmentArgs by navArgs()

    companion object {
        var flowSplash = true
    }
    private fun populateNativeAd(nativeAd: BkNativeAd) {
        binding.shimmerContainerNative1.visibility = View.GONE
        binding.shimmerContainerNative1.stopShimmer()
        binding.flAdplaceholderActivity.visibility = View.VISIBLE
        BkPlusNativeAd.populateNativeAd(this, nativeAd, binding.flAdplaceholderActivity)
    }

    private fun removeNativeAd() {
        binding.shimmerContainerNative1.stopShimmer()
        binding.shimmerContainerNative1.visibility = View.GONE
        binding.frNativeAdsActivity.visibility = View.GONE
    }
}