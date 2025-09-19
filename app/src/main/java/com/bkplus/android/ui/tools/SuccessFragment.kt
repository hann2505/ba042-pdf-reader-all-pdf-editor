package com.bkplus.android.ui.tools

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.navigation.fragment.findNavController
import com.bkplus.android.common.dialog.BaseFullScreenDialogFragment
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSuccessBinding
import java.io.File

class SuccessFragment : BaseFullScreenDialogFragment<FragmentSuccessBinding>() {
    override val layoutId = R.layout.fragment_success

    lateinit var file: File

    override fun setupUI() {
        super.setupUI()
        binding.apply {
            itemPdf.imgMore.gone()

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
                if (::file.isInitialized) {
                    context?.let { ctx ->
                        shareFile(ctx, file)
                    }
                }
            }
        }

    }

    private fun shareFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(shareIntent, "Share PDF with")
        )
    }
}