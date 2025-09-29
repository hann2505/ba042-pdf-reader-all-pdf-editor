package com.bkplus.android.ultis

import android.Manifest
import android.app.Activity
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
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.bkplus.base.BuildConfig
import com.lowagie.text.pdf.PdfReader
import com.shockwave.pdfium.PdfPasswordException
import com.shockwave.pdfium.PdfiumCore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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


fun checkEncryptedPdf(filePath: String): Boolean {
    return try {
        PdfRenderer(ParcelFileDescriptor.open(File(filePath), ParcelFileDescriptor.MODE_READ_ONLY))
        false
    } catch (e: Exception) {
        true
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