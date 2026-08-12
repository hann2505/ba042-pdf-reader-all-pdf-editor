package com.bkplus.android.ultis

import android.app.Activity
import android.net.Uri
import android.os.Environment
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.content.getSystemService
import androidx.fragment.app.FragmentManager
import com.bkplus.android.ui.tools.SuccessFragment
import com.bkplus.android.ui.tools.splitPdf.adapter.SuccessSplitFile
import com.bkplus.android.ui.widget.PermissionDialog
import com.bkplus.android.ui.widget.dialog.FileNameBottomSheetDialog
import java.io.File

fun showFileNameDialog(
    title: String,
    currentName: String,
    fragmentManager: FragmentManager,
    isCancelable: Boolean = true,
    isRename: Boolean = false,
    listener: FileNameBottomSheetDialog.FileNameListener
) {
    FileNameBottomSheetDialog.newInstance(title, currentName, isRename).apply {
        setFileNameListener(listener)
        this.isCancelable = isCancelable
    }.show(fragmentManager, FileNameBottomSheetDialog::class.java.simpleName)
}


//fun showSuccessDialog(
//    fragmentManager: FragmentManager,
//    fileName: String,
//    cacheUri: Uri
//) {
//    SuccessFragment().apply {
//        file = File(
//            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
//            fileName
//        )
//        this.cacheUri = cacheUri
//    }.show(fragmentManager, SuccessFragment::class.java.simpleName)
//}

fun showSuccessDialog(
    fragmentManager: FragmentManager,
    fileUri: Uri,
    cacheUri: Uri,
    listener: SuccessFragment.EventClickListener? = null
) {
    SuccessFragment().apply {
        this.fileUri = fileUri
        this.cacheUri = cacheUri
        setEventClickListener(listener)
    }.show(fragmentManager, SuccessFragment::class.java.simpleName)
}


fun showSplitSuccessDialog(
    fragmentManager: FragmentManager,
    listFileUri: ArrayList<SuccessSplitFile>,
    listener: SuccessFragment.EventClickListener? = null
) {
    if (fragmentManager.isStateSaved) return
    try {
        SuccessFragment().apply {
            this.listFile = listFileUri
            setEventClickListener(listener)
        }.show(fragmentManager, SuccessFragment::class.java.simpleName)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun showPermissionDialog(
    fragmentManager: FragmentManager,
    listener: PermissionDialog.EventDialogConfirm
) {
    PermissionDialog().apply {
        setEvent(listener)
    }.show(fragmentManager, PermissionDialog::class.java.simpleName)
}

