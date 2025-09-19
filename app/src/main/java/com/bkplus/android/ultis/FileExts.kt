package com.bkplus.android.ultis

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import timber.log.Timber
import java.io.File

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