package com.bkplus.android.ultis

import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import com.lowagie.text.Document
import com.lowagie.text.pdf.PdfCopy
import com.lowagie.text.pdf.PdfReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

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

fun shareFile(context: Context, fileUri: Uri) {
    Log.d("ShareFile", "File URI: $fileUri")
    if (isUriValid(context, fileUri).not()) return
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, fileUri)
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

fun openSavedFile(context: Context, fileUri: Uri) {
    try {
        Log.d("OpenFile", "File URI: $fileUri")
        if (isUriValid(context, fileUri).not()) return
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(fileUri, "application/pdf")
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


fun getUniqueFile(dir: File, baseName: String, extension: String): File {
    var file = File(dir, "$baseName.$extension")
    var counter = 1
    while (file.exists()) {
        file = File(dir, "${baseName}($counter).$extension")
        counter++
    }
    return file
}

fun isUriValid(context: Context, uri: Uri): Boolean {
    return when (uri.scheme) {
        "file" -> {
            val file = File(uri.path ?: return false)
            file.exists()
        }
        "content" -> {
            try {
                context.contentResolver.query(
                    uri,
                    arrayOf(MediaStore.MediaColumns._ID),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    cursor.moveToFirst()
                } ?: false
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
        else -> false
    }
}

fun getFileName(context: Context, uri: Uri): String? {
    return when (uri.scheme) {
        "content" -> {
            var name: String? = null
            val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val columnIndex = cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)
                    name = cursor.getString(columnIndex)
                }
            }
            name
        }
        "file" -> {
            File(uri.path ?: return null).name
        }
        else -> null
    }
}

fun getFilePathFromUri(context: Context, uri: Uri): String? {
    if (uri.scheme == "content") {
        val projection = arrayOf(MediaStore.Files.FileColumns.DATA)
        try {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
                    return cursor.getString(columnIndex)
                }
            }
        } catch (e: Exception) {
            return null
        }
    } else if (uri.scheme == "file") {
        return uri.path
    }
    return null
}

suspend fun convertPdfFromImages(
    context: Context,
    imageUris: List<Uri>?,
    outputFile: File
): Uri? = withContext(Dispatchers.IO) {
    val document = PdfDocument()

    return@withContext try {
        val pageWidth = 595
        val pageHeight = 842
        if (imageUris == null) return@withContext null
        for (uri in imageUris) {
            val inputStream = context.contentResolver.openInputStream(uri) ?: continue
            val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: continue
            inputStream.close()

            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = document.startPage(pageInfo)

            val canvas = page.canvas
            val paint = Paint().apply { color = Color.WHITE }
            canvas.drawPaint(paint)

            val scale = minOf(
                pageWidth.toFloat() / originalBitmap.width,
                pageHeight.toFloat() / originalBitmap.height
            )
            val scaledWidth = (originalBitmap.width * scale).toInt()
            val scaledHeight = (originalBitmap.height * scale).toInt()
            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, scaledWidth, scaledHeight, true)

            val x = (pageWidth - scaledWidth) / 2
            val y = (pageHeight - scaledHeight) / 2
            canvas.drawBitmap(scaledBitmap, x.toFloat(), y.toFloat(), null)

            document.finishPage(page)

            if (scaledBitmap != originalBitmap) scaledBitmap.recycle()
            originalBitmap.recycle()
        }
        FileOutputStream(outputFile).use { outputStream ->
            document.writeTo(outputStream)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            savePdfToDocuments(context, outputFile.nameWithoutExtension, outputFile.readBytes())
        } else {
            savePdfLegacy(context, outputFile.nameWithoutExtension, outputFile.readBytes())
        }

    } catch (e: Exception) {
        e.printStackTrace()
        null
    } finally {
        document.close()
    }
}

// Convert PdfDocument to ByteArray
private fun documentToBytes(document: PdfDocument): ByteArray {
    val outputStream = ByteArrayOutputStream()
    document.writeTo(outputStream)
    return outputStream.toByteArray()
}

//fun createPdfFromImages(
//    context: Context,
//    imageUris: List<Uri>,
//    outputFile: File
//) : Uri? {
//    return try {
//        val pdfDocument = PdfDocument()
//
//        imageUris.forEachIndexed { index, uri ->
//            val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
//            val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, index + 1).create()
//            val page = pdfDocument.startPage(pageInfo)
//
//            val canvas = page.canvas
//            canvas.drawBitmap(bitmap, 0f, 0f, null)
//
//            pdfDocument.finishPage(page)
//            bitmap.recycle()
//        }
//
//        FileOutputStream(outputFile).use { outputStream ->
//            pdfDocument.writeTo(outputStream)
//        }
//        pdfDocument.close()
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//            savePdfToDocuments(context, outputFile.nameWithoutExtension, outputFile.readBytes())
//        } else {
//            savePdfLegacy(context, outputFile.nameWithoutExtension, outputFile.readBytes())
//        }
//    } catch (e: Exception) {
//        e.printStackTrace()
//        null
//    }
//}

@RequiresApi(Build.VERSION_CODES.Q)
private fun savePdfToDocuments(context: Context, fileName: String, pdfBytes: ByteArray): Uri? {
    return try {
        val resolver = context.contentResolver
        val cleanName = if (fileName.endsWith(".pdf", ignoreCase = true)) {
            fileName
        } else {
            "$fileName.pdf"
        }
        val contentValues = ContentValues().apply {
            put(MediaStore.Files.FileColumns.DISPLAY_NAME, cleanName)
            put(MediaStore.Files.FileColumns.MIME_TYPE, "application/pdf")
            put(MediaStore.Files.FileColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS)
            put(MediaStore.Files.FileColumns.IS_PENDING, 1)

        }

        val itemUri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)

        itemUri?.let { uri ->
            resolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(pdfBytes)
            }
            contentValues.clear()
            contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }
        itemUri
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Suppress("DEPRECATION")
fun mergePdfsToBytes(pdfPaths: List<String>): ByteArray {
    val outputStream = ByteArrayOutputStream()
    val document = Document()
    val copy = PdfCopy(document, outputStream)

    document.open()
    pdfPaths.forEach { path ->
        val reader = PdfReader(path)
        for (page in 1..reader.numberOfPages) {
            copy.addPage(copy.getImportedPage(reader, page))
        }
        reader.close()
    }
    document.close()
    return outputStream.toByteArray()
}

fun saveMergedPdf(context: Context, fileName: String, pdfBytes: ByteArray): Uri? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        savePdfToDocuments(context, fileName, pdfBytes)
    } else {
        savePdfLegacy(context, fileName, pdfBytes)
    }
}

@Suppress("DEPRECATION")
private fun savePdfLegacy(context: Context, fileName: String, pdfBytes: ByteArray): Uri? {
    return try {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        if (!downloadsDir.exists()) downloadsDir.mkdirs()

        val cleanName = if (fileName.endsWith(".pdf", ignoreCase = true)) {
            fileName
        } else {
            "$fileName.pdf"
        }

        val file = File(downloadsDir, cleanName)
        FileOutputStream(file).use { it.write(pdfBytes) }
        MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("application/pdf"), null)

        Uri.fromFile(file)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

suspend fun convertPdfToBitmaps(pdfFile: File): List<Bitmap> = withContext(Dispatchers.IO) {

    val bitmaps = mutableListOf<Bitmap>()
    try {
        val fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(fileDescriptor)
        try {
            for (i in 0 until pdfRenderer.pageCount) {
                val page = pdfRenderer.openPage(i)
                val width = page.width * 2
                val height = page.height * 2
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmaps.add(bitmap)
                page.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext emptyList()
        } finally {
            pdfRenderer.close()
            fileDescriptor.close()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        return@withContext emptyList()
    }
    return@withContext bitmaps
}
suspend fun saveBitmapsAsPdf(
    context: Context,
    bitmaps: List<Bitmap>,
    fileName: String
): Uri? = withContext(Dispatchers.IO) {
    val document = PdfDocument()
    val cleanName = if (fileName.endsWith(".pdf", ignoreCase = true)) {
        fileName
    } else {
        "$fileName.pdf"
    }

    return@withContext try {
        val pageWidth = 595
        val pageHeight = 842

        for ((index, bitmap) in bitmaps.withIndex()) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
            val page = document.startPage(pageInfo)

            val canvas = page.canvas
            val paint = Paint().apply { color = Color.WHITE }
            canvas.drawPaint(paint)

            val scale = minOf(
                pageWidth.toFloat() / bitmap.width,
                pageHeight.toFloat() / bitmap.height
            )
            val scaledWidth = (bitmap.width * scale).toInt()
            val scaledHeight = (bitmap.height * scale).toInt()
            val scaledBitmap = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)

            val x = (pageWidth - scaledWidth) / 2
            val y = (pageHeight - scaledHeight) / 2
            canvas.drawBitmap(scaledBitmap, x.toFloat(), y.toFloat(), null)

            document.finishPage(page)
            if (scaledBitmap != bitmap) scaledBitmap.recycle()
        }

        val outputFile = File(context.cacheDir, cleanName)
        FileOutputStream(outputFile).use { document.writeTo(it) }

        val finalUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            savePdfToDocuments(context, outputFile.nameWithoutExtension, outputFile.readBytes())
        } else {
            savePdfLegacy(context, outputFile.nameWithoutExtension, outputFile.readBytes())
        }

        outputFile.delete()
        finalUri
    } catch (e: Exception) {
        e.printStackTrace()
        null
    } finally {
        document.close()
    }
}

