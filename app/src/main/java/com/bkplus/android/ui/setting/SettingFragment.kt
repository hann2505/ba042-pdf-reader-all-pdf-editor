package com.bkplus.android.ui.setting

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.navigation.fragment.findNavController
import com.ads.bkplus_ads.core.AdReportManager
import com.ads.bkplus_ads.core.callforward.BkPlusAppOpenAdManager
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.tracking
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.getAppVerInfo
import com.bkplus.android.ultis.openShare
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.showInAppReview
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.BuildConfig
import com.google.android.gms.ads.MobileAds
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentSettingBinding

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
            btnPolicy.setOnSingleClickListener {
                BkPlusAppOpenAdManager.disableAdResume()
                openWebView(Constants.PRIVACY_POLICY_LINK)
            }
            btnTerm.setOnSingleClickListener {
                BkPlusAppOpenAdManager.disableAdResume()
                openWebView(Constants.PRIVACY_POLICY_LINK)
            }
            var count = 0
            textSetting.setOnSingleClickListener {
                count++
                if (count >= 5) {
                    context?.let { ctx ->
                        val adapterStatusMap = MobileAds.getInitializationStatus()?.adapterStatusMap
                        var stringText = ""
                        MobileAds.openAdInspector(ctx) {
                            toast(it?.message.toString())
                        }
                        if (adapterStatusMap != null) {
                            for ((adapterName, status) in adapterStatusMap) {
                                stringText += "Adapter: $adapterName, Description: ${status.description}, Latency: ${status.latency} \n -------------- \n"
                            }
                        }
                        textviewDebugAd.text = stringText
                        btnMediation.visible()
                        btnAdReport.visible()
                    }
                }
            }
            btnAdReport.setOnSingleClickListener {
                AdReportManager.shareAdReport(context)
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