package com.bkplus.android.ui.setting

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.core.net.toUri
import androidx.navigation.fragment.findNavController
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.tracking
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.bkplus.base.BuildConfig
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSettingBinding

class SettingFragment : BaseFragmentNotRequireVM<FragmentSettingBinding>() {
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
        tracking(EventTracking.settings_view)
        binding?.apply {
            versionName = BuildConfig.VERSION_NAME
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            btnLanguage.setOnSingleClickListener {
                findNavController().navigate(R.id.languageFragment)
            }
//            btnRate.setOnSingleClickListener {
//                BkPlusAppOpenAdManager.disableAdResume()
//                activity.showInAppReview()
//            }
            btnPolicy.setOnClickListener {
                openWebView(Constants.PRIVACY_POLICY_LINK)
            }
            btnTerm.setOnClickListener {
                openWebView(Constants.PRIVACY_POLICY_LINK)
            }

            btnAdReport.setOnSingleClickListener {

            }
            btnMediation.setOnSingleClickListener {
                textviewDebugAd.visible()
            }
            btnBack.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }

        }
    }


    private fun openWebView(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            activity?.let {
                startActivity(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}