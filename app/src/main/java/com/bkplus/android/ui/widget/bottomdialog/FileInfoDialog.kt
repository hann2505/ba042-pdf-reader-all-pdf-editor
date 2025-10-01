package com.bkplus.android.ui.widget.bottomdialog

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.core.net.toUri
import com.bkplus.android.common.dialog.BaseBottomSheetDialog
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ultis.getDateTime
import com.bkplus.base.R
import com.bkplus.base.databinding.DialogFileInfoBinding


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
            tvStoragePath.text = getStoragePath()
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

    private fun getDisplayPath(context: Context?, uri: Uri): String? {
        val projection = arrayOf(
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.RELATIVE_PATH
        )
        context?.contentResolver?.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val pathIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.RELATIVE_PATH)

                val name = cursor.getString(nameIndex)
                val relPath = cursor.getString(pathIndex) ?: ""
                return "/storage/emulated/0/$relPath$name"
            }
        }
        return null
    }

    private fun getStoragePath(): String? {
        return if (fileInfo?.storagePath?.contains("content") == true
            || fileInfo?.storagePath?.contains("file") == true
            ) {
            getDisplayPath(context, fileInfo?.storagePath?.toUri() ?: Uri.EMPTY)

        } else {
            fileInfo?.storagePath
        }
    }

}