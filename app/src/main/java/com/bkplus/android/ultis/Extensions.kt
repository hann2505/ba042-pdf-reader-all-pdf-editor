package com.bkplus.android.ultis

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.text.format.Formatter
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.pdf.reader.all.editor.BuildConfig
import com.shockwave.pdfium.PdfPasswordException
import com.shockwave.pdfium.PdfiumCore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.openpdf.text.pdf.PdfReader
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Uri.toFileInfo(context: Context, dbDao: DbDao): FileInfo? {
    var id: Long = this.hashCode().toLong()
    var name: String = this.lastPathSegment ?: "document.pdf"
    var sizeBytes: Long = 0L
    var lastModified: Long = System.currentTimeMillis() / 1000
    var timeCreated: Long = lastModified
    var mimeType: String = context.contentResolver.getType(this) ?: "application/pdf"

    try {
        context.contentResolver.query(this, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID)
                if (idIdx != -1 && !cursor.isNull(idIdx)) {
                    id = cursor.getLong(idIdx)
                }

                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIdx != -1) {
                    val displayName = cursor.getString(nameIdx)
                    if (!displayName.isNullOrEmpty()) {
                        name = displayName
                    }
                }

                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIdx != -1 && !cursor.isNull(sizeIdx)) {
                    sizeBytes = cursor.getLong(sizeIdx)
                }

                val modIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATE_MODIFIED)
                if (modIdx != -1 && !cursor.isNull(modIdx)) {
                    lastModified = cursor.getLong(modIdx)
                }

                val addIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATE_ADDED)
                if (addIdx != -1 && !cursor.isNull(addIdx)) {
                    timeCreated = cursor.getLong(addIdx)
                }

                val mimeIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)
                if (mimeIdx != -1) {
                    val mime = cursor.getString(mimeIdx)
                    if (!mime.isNullOrEmpty()) {
                        mimeType = mime
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    val realPath = getRealPathFromUri(context, this)
    val fileFromUri = getFileFromUri(context, this)
    val storagePath = realPath ?: (fileFromUri?.absolutePath ?: this.toString())

    if (sizeBytes == 0L && fileFromUri != null && fileFromUri.exists()) {
        sizeBytes = fileFromUri.length()
    }

    val isFavorite = dbDao.getAllFavouriteList().any { it.id == id }
    val lastOpen = dbDao.getLastOpened(id) ?: 0L
    return FileInfo(
        id = id,
        storagePath = storagePath,
        name = name,
        size = Formatter.formatFileSize(context, sizeBytes),
        lastModified = lastModified,
        fileSize = sizeBytes,
        timeCreated = timeCreated,
        isFavorite = isFavorite,
        isEncrypted = if (mimeType == "application/pdf") checkEncryptedPdf(storagePath, context) else false,
        lastOpen = lastOpen
    )
}


fun getRealPathFromUri(context: Context, uri: Uri): String? {
    var filePath: String? = null
    if (uri.scheme == "content") {
        try {
            val projection = arrayOf(MediaStore.Files.FileColumns.DATA)
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val columnIndex = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)
                    if (columnIndex != -1) {
                        filePath = cursor.getString(columnIndex)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    } else if (uri.scheme == "file") {
        filePath = uri.path
    }
    return filePath
}
fun getFileFromUri(context: Context, uri: Uri): File? {
    return try {
        val fileName = queryName(context, uri) ?: "temp_${System.currentTimeMillis()}.pdf"
        val tempFile = File(context.cacheDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        tempFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun queryName(context: Context, uri: Uri): String? {
    try {
        val returnCursor = context.contentResolver.query(uri, null, null, null, null)
        returnCursor?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1 && cursor.moveToFirst()) {
                return cursor.getString(nameIndex)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return null
}

fun toastDebug(msg: Any, context: Context?) {
    if (BuildConfig.DEBUG && context != null) {
        Toast.makeText(context, msg.toString(), Toast.LENGTH_SHORT).show()
    }
}

fun Fragment.toastDebug(msg: Any) {
    toastDebug(msg, context)
}

fun Activity.toastDebug(msg: Any) {
    toastDebug(msg, this)
}

fun Int?.orZero(): Int = this ?: 0
fun Long?.orZero(): Long = this ?: 0L
fun Float?.orZero(): Float = this ?: 0.0f
fun Double?.orZero(): Double = this ?: 0.0
fun <T> List<T>.toArrayList(): ArrayList<T> { return ArrayList(this) }


fun checkEncryptedPdf(filePath: String, context: Context): Boolean {
    return try {
        val pfd: ParcelFileDescriptor? = if (filePath.startsWith("content://")) {
            // Trường hợp content:// uri
            context.contentResolver.openFileDescriptor(Uri.parse(filePath), "r")
        } else {
            val file = File(filePath)
            if (!file.exists()) return false
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        }

        pfd?.use {
            PdfRenderer(it).close() // mở thành công => không bị pass
        }
        false
    } catch (e: SecurityException) {
        // Trường hợp thật sự bị bảo vệ (password)
        true
    } catch (e: Exception) {
        // Các lỗi khác (file không phải PDF, hỏng, path sai...) coi như không phải encrypted
        false
    }
}

fun checkPermission(context: Context): Boolean {
    return  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }
}
fun Long.getDateTime(): String {
    return SimpleDateFormat(
        "dd-MM-yyyy",
        Locale.getDefault()
    ).format(Date(this * 1000))
}
fun isPdfPasswordCorrect(path: String, password: String): Boolean {
    return try {
        val reader = PdfReader(path, password.toByteArray())
        reader.close()
        true
    } catch (e: Exception) {
        false
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}
fun isPdfPasswordValid(context: Context, file: File, password: String): Boolean {
    var pfd: ParcelFileDescriptor? = null
    return try {
        pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfium = PdfiumCore(context)
        val doc = pdfium.newDocument(pfd, password)
        pdfium.closeDocument(doc)
        true
    } catch (_: PdfPasswordException) {
        false
    } finally {
        try { pfd?.close() } catch (_: Throwable) {}
    }
}

suspend fun getBitmapFromUri(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder,_,_ ->

            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun Fragment.hideKeyboard() {
    view?.hideKeyboard()
}
fun View.hideKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
    imm?.hideSoftInputFromWindow(windowToken, 0)
}