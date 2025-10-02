package com.bkplus.android.ui.widget.bottomdialog

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.core.net.toUri
import com.bkplus.android.common.dialog.BaseBottomSheetDialog
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ultis.getDateTime
import com.bkplus.android.ultis.getDisplayPath
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.DialogFileInfoBinding


class FileInfoDialog : BaseBottomSheetDialog<DialogFileInfoBinding>() {

    override val layoutId: Int
        get() = R.layout.dialog_file_info

    private var fileInfo: FileInfo? = null

    fun setFileInfo(fileInfo: FileInfo?) {
        this.fileInfo = fileInfo
    }

    override fun setupData() {
        super.setupData()
        binding.apply {
            tvFileName.text = fileInfo?.name
            tvStoragePath.text = fileInfo?.storagePath
            tvLastModified.text = fileInfo?.lastModified?.getDateTime()
            tvFileSize.text = fileInfo?.size
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding.apply {
            btnOK.setOnClickListener {
                dismiss()
            }
        }
    }


}