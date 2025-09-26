package com.bkplus.android.ultis

import android.net.Uri
import android.os.Environment
import androidx.fragment.app.FragmentManager
import com.bkplus.android.ui.tools.SuccessFragment
import com.bkplus.android.ui.tools.splitPdf.adapter.SuccessSplitFile
import com.bkplus.android.ui.widget.dialog.FileNameBottomSheetDialog
import java.io.File

fun showFileNameDialog(
    title: String,
    currentName: String,
    fragmentManager: FragmentManager,
    listener: FileNameBottomSheetDialog.FileNameListener
) {
    FileNameBottomSheetDialog.newInstance(title, currentName).apply {
        setFileNameListener(listener)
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
    cacheUri: Uri
) {
    SuccessFragment().apply {
        this.fileUri = fileUri
        this.cacheUri = cacheUri
    }.show(fragmentManager, SuccessFragment::class.java.simpleName)
}

fun showSplitSuccessDialog(
    fragmentManager: FragmentManager,
    listFileUri: ArrayList<SuccessSplitFile>
) {
    SuccessFragment().apply {
        this.listFile = listFileUri
    }.show(fragmentManager, SuccessFragment::class.java.simpleName)
}