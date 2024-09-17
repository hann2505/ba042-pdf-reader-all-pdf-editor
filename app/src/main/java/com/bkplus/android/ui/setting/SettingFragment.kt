package com.bkplus.android.ui.setting

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.navigation.fragment.findNavController
import com.ads.bkplus_ads.core.callforward.BkPlusAppOpenAdManager
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.TrackingManager
import com.bkplus.android.common.BaseFragment
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.openAppInPlayStore
import com.bkplus.android.ultis.openShare
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.showInAppReview
import com.harrison.myapplication.BuildConfig
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentSettingBinding

class SettingFragment : BaseFragment<FragmentSettingBinding>() {
    override val layoutId: Int
        get() = R.layout.fragment_setting

    companion object {
        fun newInstance(): SettingFragment {
            val args = Bundle()
            val fragment = SettingFragment()
            fragment.arguments = args
            return fragment
        }
    }

    @SuppressLint("SetTextI18n")
    override fun setupUI() {
        super.setupUI()
        TrackingManager.tracking(EventTracking.fb011_settings_view)
        activity?.let {
            val applicationInfo = it.packageManager.getApplicationInfo(
                it.packageName,
                PackageManager.GET_META_DATA
            )
            val admobAppId =
                applicationInfo.metaData.getString("com.google.android.gms.ads.APPLICATION_ID")
                    ?: ""
            binding.tvVersion.text = BuildConfig.VERSION_NAME+ "-" + admobAppId.takeLast(4)
        } ?: run {
            binding.tvVersion.text = BuildConfig.VERSION_NAME
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            btnLanguage.setOnSingleClickListener {
                findNavController().navigate(R.id.languageFragment)
            }
            btnRate.setOnSingleClickListener {
                BkPlusAppOpenAdManager.disableAdResume()
                activity.showInAppReview()
            }

            btnShare.setOnSingleClickListener {
                activity.openShare()
            }
            btnPolicy.setOnSingleClickListener {
                BkPlusAppOpenAdManager.disableAdResume()
                openWebView(Constants.PRIVACY_POLICY_LINK)
            }
            btnTerm.setOnSingleClickListener {
                BkPlusAppOpenAdManager.disableAdResume()
                openWebView(Constants.TERMS_OF_USE_LINK)
            }
        }
    }


    private fun openWebView(url: String) {
        try {
            var webpage = Uri.parse(url)
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                webpage = Uri.parse("http://$url")
            }
            val intent = Intent(Intent.ACTION_VIEW, webpage)
            activity?.let {
                if (intent.resolveActivity(it.packageManager) != null) {
                    startActivity(intent)
                }
            }
        } catch (e: Exception) {
            //User does not have browser
            e.printStackTrace()
        }
    }
}