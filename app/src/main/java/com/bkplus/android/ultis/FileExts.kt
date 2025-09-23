package com.bkplus.android.ultis

import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import com.ads.bkplus_ads.toast
import timber.log.Timber
import java.io.File
typealias oldFilePath = String
fun String.deleteFileIfExist() {
    try {
        val file = File(this)
        if (file.exists()) file.delete()
    } catch (e: Exception) {
        Timber.tag("FileException").e(e)
    }
}
fun getDownloadDir(childDir: String? = null): File {
    val downloadDir =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    return if (childDir != null) File(downloadDir, childDir) else downloadDir
}
fun getOfficeFileUriFromDocuments(context: Context, fileName: String): Uri? {
    val collection = MediaStore.Files.getContentUri("external")
    val projection = arrayOf(
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.DISPLAY_NAME,
        MediaStore.Files.FileColumns.MIME_TYPE
    )
    val selection = "${MediaStore.Files.FileColumns.DISPLAY_NAME} = ?"
    val selectionArgs = arrayOf(fileName)

    context.contentResolver.query(
        collection,
        projection,
        selection,
        selectionArgs,
        null
    )?.use { cursor ->
        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
        if (cursor.moveToFirst()) {
            val id = cursor.getLong(idColumn)
            return ContentUris.withAppendedId(collection, id)
        }
    }
    return null
}

fun deleteFileFromExternalStorage(context: Context, uri: Uri) {
    try {
        val rowsDeleted = context.contentResolver.delete(uri, null, null)
        if (rowsDeleted > 0) {
            Log.d("DeleteFile", "File deleted successfully.")
        } else {
            Log.d("DeleteFile", "File not found or couldn't be deleted.")
        }
    } catch (e: SecurityException) {
        Log.e("DeleteFile", "Permission denied: ${e.message}")
    }
}

fun shareFile(context: Context, file: File) {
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

fun deleteMlKitCacheFile(cacheUri: Uri) {
    try {
        val file = File(cacheUri.path ?: return)
        if (file.exists()) {
            val deleted = file.delete()
            Log.d("---MLKit", "Cache deleted: $deleted")
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun openSavedFile(context: Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open with"))

    } catch (e: ActivityNotFoundException) {
        e.printStackTrace()
        Log.e("OpenFile", "No activity found to open the file.")
    }
}

fun oldFilePath.renameFile(newName: String): String? {
    val newFilePath = this.substringBeforeLast('/') + "/" + newName + "." + this.substringAfterLast('.')
    val oldFile = File(this)
    val newFile = File(newFilePath)

    return if (oldFile.exists() && oldFile.renameTo(newFile)) {
        newFilePath
    } else {
        null
    }
}
