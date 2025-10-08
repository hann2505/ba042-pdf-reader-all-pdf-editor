package com.bkplus.android.ultis

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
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
import android.text.format.Formatter.formatFileSize
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.reader.Folder
import com.lowagie.text.Document
import com.lowagie.text.pdf.PdfCopy
import com.lowagie.text.pdf.PdfReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

typealias oldFilePath = String

fun String.deleteFileIfExist() {
    try {
        val file = File(this)
        if (file.exists()) file.delete()
    } catch (e: Exception) {
        Timber.tag("FileException").e(e)
    }
}

fun getSamplePdfFile(context: Context?): File {
    val outputFile = File(context?.filesDir, "sample PDF.pdf")

    if (!outputFile.exists()) {
        context?.assets?.open("sample PDF.pdf").use { input ->
            FileOutputStream(outputFile).use { output ->
                input?.copyTo(output)
            }
        }
        Log.d("---FilePath", "${outputFile.path}")
    }

    return outputFile
}

fun getSampleImageUri(context: Context?): Uri? {
    return try {
        val outFile = File(context?.cacheDir, "All Photos/sample_image.webp")
        context?.assets?.open("All Photos/sample_image.webp").use { input ->
            FileOutputStream(outFile).use { output ->
                input?.copyTo(output)
            }
        }
        context?.let {
            FileProvider.getUriForFile(
                it,
                "${context.packageName}.fileprovider",
                outFile
            )
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun getAllPhotosFolder(context: Context?): Folder {
    val folderName = "All Photos"
    val files = context?.assets?.list(folderName)
    val uris = ArrayList<Uri>()
    files?.forEach { fileName ->
        val fullPath = "$folderName/$fileName"
        parseAssetFileToUri(context, fullPath)?.let { uris.add(it) }
    }

    return Folder(
        id = folderName.hashCode().toString(),
        name = folderName,
        count = files?.size?.toLong() ?: 1,
        uri = parseAssetFileToUri(context, "$folderName/sample_image.webp"),
        photos = uris
    )
}

fun parseAssetFileToUri(context: Context?, assetPath: String): Uri? {
    return try {
        val outFile = File(context?.cacheDir, assetPath.substringAfterLast("/"))
        context?.assets?.open(assetPath).use { input ->
            FileOutputStream(outFile).use { output ->
                input?.copyTo(output)
            }
        }
        Uri.fromFile(outFile)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun File.toSampleFileInfo(context: Context?, isFavourite: Boolean = false): FileInfo {
    Log.d("---Filepath","$isFavourite")
    return FileInfo(
        id = Constants.SAMPLE_PDF_ID,
        name = this.name,
        storagePath = this.absolutePath,
        lastModified = this.lastModified() / 1000,
        fileSize = this.length(),
        size = formatFileSize(context, this.length()),
        timeCreated = this.lastModified() / 1000,
        fileUri = Uri.fromFile(this),
        isEncrypted = false,
        isFavorite = isFavourite
    )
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
    } catch (e: Exception) {
        Log.e("OpenFile", "Unexpected error opening file: ${e.message}")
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

fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun getDisplayPath(context: Context?, uri: Uri): String? {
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

suspend fun convertBitmapsToCacheFiles(context: Context, bitmaps: List<Bitmap?>): List<String> {
    return withContext(Dispatchers.IO) {
        val cacheDir = File(context.cacheDir, "pdf_images_cache")
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        val imagePaths = mutableListOf<String>()

        try {
            for (index in bitmaps.indices) {
                val bitmap = bitmaps[index]
                val tempFile = File(cacheDir, "image_$index.png")
                try {
                    val fileOutputStream = FileOutputStream(tempFile)
                    bitmap?.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream)
                    fileOutputStream.flush()
                    fileOutputStream.close()
                    imagePaths.add(tempFile.absolutePath)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        withContext(Dispatchers.Main) {
            imagePaths
        }
    }
}

suspend fun createPdfFromImages(
    context: Context,
    imagePaths: List<String>,
    fileName: String
): Uri? = withContext(Dispatchers.IO) {
    val document = PdfDocument()
    var uriFile: Uri? = null

    try {
        val pageWidth = 595
        val pageHeight = 842

        for (imagePath in imagePaths) {
            val bitmap = BitmapFactory.decodeFile(imagePath) ?: continue

            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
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
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOCUMENTS + "/MyAppPDFs"
                )
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }

            val uri = context.contentResolver.insert(
                MediaStore.Files.getContentUri("external"),
                contentValues
            ) ?: return@withContext null

            context.contentResolver.openOutputStream(uri)?.let { out ->
                document.writeTo(out)
                out.flush()
                out.close()

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                context.contentResolver.update(uri, contentValues, null, null)
                uriFile = uri
            }
        } else {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "MyAppPDFs"
            )
            if (!dir.exists()) dir.mkdirs()

            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            uriFile = Uri.fromFile(file)
        }

    } catch (e: Exception) {
        e.printStackTrace()
        uriFile = null
    } finally {
        document.close()
    }

    return@withContext uriFile
}

// Convert PdfDocument to ByteArray
private fun documentToBytes(document: PdfDocument): ByteArray {
    val outputStream = ByteArrayOutputStream()
    document.writeTo(outputStream)
    return outputStream.toByteArray()
}

fun deleteCacheFiles(imagePaths: List<String>) {
    try {
        for (path in imagePaths) {
            val file = File(path)
            if (file.exists()) {
                val deleted = file.delete()
                if (deleted) {
                    println("File deleted: $path")
                } else {
                    println("Failed to delete file: $path")
                }
            }
        }
    } catch (exception: Exception) {

    }

}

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


@SuppressLint("Recycle")
suspend fun mergePdfFiles(context: Context, inputPaths: List<String>, fileName: String): Uri? =
    withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        var outputUri: Uri? = null
        var outputStream: OutputStream? = null
        var document: Document? = null
        var copy: PdfCopy? = null

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+
                val contentValues = ContentValues().apply {
                    put(MediaStore.Files.FileColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.Files.FileColumns.MIME_TYPE, "application/pdf")
                    put(
                        MediaStore.Files.FileColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOCUMENTS + "/MyAppPdfs"
                    )
                }

                outputUri =
                    resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
                if (outputUri != null) {
                    outputStream = resolver.openOutputStream(outputUri)
                }
            } else {
                // Android < 10
                val directory = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                    "MyAppPdfs"
                )
                if (!directory.exists()) directory.mkdirs()
                val file = File(directory, fileName)
                outputStream = FileOutputStream(file)
                outputUri = Uri.fromFile(file)
            }

            if (outputStream == null) return@withContext null

            document = Document()
            copy = PdfCopy(document, outputStream)
            document.open()

            for (inputPath in inputPaths) {
                val file = File(inputPath)
                if (file.exists()) {
                    PdfReader(inputPath).use { reader ->
                        for (i in 1..reader.numberOfPages) {
                            val page = copy.getImportedPage(reader, i)
                            copy.addPage(page)
                        }
                    }
                } else {
                    println("File not found: $inputPath")
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        } finally {
            try {
                document?.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            try {
                outputStream?.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return@withContext outputUri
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

fun convertPdfToBitmaps(pdfFile: File): Flow<List<Bitmap>> = flow {
    val fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
    val pdfRenderer = PdfRenderer(fileDescriptor)

    val bitmaps = mutableListOf<Bitmap>()

    try {
        for (i in 0 until pdfRenderer.pageCount) {
            val page = pdfRenderer.openPage(i)

            val width = page.width * 2
            val height = page.height * 2
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmaps.add(bitmap)

            emit(bitmaps.toList())
            page.close()
        }
    } finally {
        pdfRenderer.close()
        fileDescriptor.close()
    }
}.flowOn(Dispatchers.IO)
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

