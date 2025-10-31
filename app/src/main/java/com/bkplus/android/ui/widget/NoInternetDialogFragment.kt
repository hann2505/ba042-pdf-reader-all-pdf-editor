package com.bkplus.android.ui.widget

import android.os.Bundle
import com.bkplus.android.ultis.openPickWifiSetting
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.common.dialog.BaseFullScreenDialogFragment
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentNoInternetBinding

class NoInternetDialogFragment : BaseFullScreenDialogFragment<FragmentNoInternetBinding>() {
    companion object {
        fun newInstance(): NoInternetDialogFragment {
            val args = Bundle()
            val fragment = NoInternetDialogFragment()
            fragment.arguments = args
            return fragment
        }
    }

    override val layoutId: Int
        get() = R.layout.fragment_no_internet

    override fun setupListener() {
        super.setupListener()
        binding.btnConnect.setOnSingleClickListener {
            activity.openPickWifiSetting()
        }
    }
}
