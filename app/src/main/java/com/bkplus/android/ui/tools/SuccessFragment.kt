package com.bkplus.android.ui.tools

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.navigation.fragment.findNavController
import com.ads.bkplus_ads.toast
import com.bkplus.android.common.dialog.BaseFullScreenDialogFragment
import com.bkplus.android.ultis.deleteMlKitCacheFile
import com.bkplus.android.ultis.getFileName
import com.bkplus.android.ultis.getFilePathFromUri
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.openSavedFile
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.shareFile
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSuccessBinding
import java.io.File

class SuccessFragment : BaseFullScreenDialogFragment<FragmentSuccessBinding>() {
    override val layoutId = R.layout.fragment_success

    lateinit var fileUri: Uri
    lateinit var cacheUri: Uri

    override fun setupData() {
        super.setupData()
        deleteMlKitCacheFile(cacheUri)
    }

    override fun setupUI() {
        super.setupUI()
        binding.apply {
            itemPdf.imgMore.gone()
            context?.let { ctx ->
                itemPdf.tvFileName.text = getFileName(ctx, fileUri)
                itemPdf.tvTimeAndSize.text = getFilePathFromUri(ctx, fileUri)
            }

        }
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            btnBack.setOnSingleClickListener {
                dismiss()
            }
            btnHome.setOnSingleClickListener {
                findNavController().navigate(R.id.homeFragment)
                dismiss()
            }
            btnShare.setOnSingleClickListener {
                if (::fileUri.isInitialized) {
                    context?.let { ctx ->
                        shareFile(ctx, fileUri)
                    }
                }
            }
            btnOpenFile.setOnSingleClickListener {
                if (::fileUri.isInitialized) {
                    context?.let { ctx ->
                        openSavedFile(ctx, fileUri)
                    }
                }
            }

        }

    }


}