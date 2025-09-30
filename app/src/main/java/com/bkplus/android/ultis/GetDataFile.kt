package com.bkplus.android.ultis

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import android.text.format.Formatter
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.data.local.favorite_database.FILES
import com.bkplus.android.data.local.favorite_database.FileInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetDataFile @Inject constructor(
    @ApplicationContext val context: Context,
    private val dbDao: DbDao
) {
    private val extraPdfMimeTypes = arrayListOf("application/pdf")
    fun getAllFiles(fileType: FILES) = flow {
        val pdfList = ArrayList<FileInfo>()
        val uri = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.DATE_ADDED,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns._ID
        )

        queryCursor(context, uri, projection) { cursor ->
            try {
                val mimeType =
                    cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE))
                        ?.lowercase(Locale.getDefault()) ?: return@queryCursor

                val filePath =
                    cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA))
                val fileName = File(filePath).name

                if (fileName.startsWith(".")) return@queryCursor // Skip hidden files

                val fileSize =
                    cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE))
                if (fileSize < 1024L) return@queryCursor // Skip empty files
                val id =
                    cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID))
                val lastModified =
                    cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED))

                val timeCreated =
                    cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED))
                val mimeTypes = when (fileType) {
                    FILES.PDF -> extraPdfMimeTypes
                }

                if (mimeTypes.contains(mimeType)) {
                    pdfList.add(
                        FileInfo(
                            id = id,
                            storagePath = filePath,
                            name = fileName,
                            size = Formatter.formatFileSize(context, fileSize),
                            lastModified = lastModified,
                            fileSize = fileSize,
                            timeCreated = timeCreated,
                            isFavorite = dbDao.getAllFavouriteList()
                                .any { it.id == id },
                            isEncrypted = if (mimeTypes == extraPdfMimeTypes) checkEncryptedPdf(
                                filePath, context
                            ) else false,
                            lastOpen = dbDao.getLastOpened(id) ?: 0L
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        emit(pdfList)
    }.flowOn(Dispatchers.IO).catch {
        it.printStackTrace()
    }

    private fun queryCursor(
        context: Context,
        uri: Uri,
        projection: Array<String>,
        callback: (Cursor) -> Unit
    ) {
        val sortOrder = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
        context.contentResolver.query(uri, projection, null, null, sortOrder)?.use { cursor ->
            if (cursor.moveToFirst()) {
                do {
                    callback(cursor)
                } while (cursor.moveToNext())
            }
        }
    }
}