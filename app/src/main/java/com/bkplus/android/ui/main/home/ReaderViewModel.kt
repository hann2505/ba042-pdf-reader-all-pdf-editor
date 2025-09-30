package com.bkplus.android.ui.main.home

import android.content.Context
import android.database.ContentObserver
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.data.local.favorite_database.FILES
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.data.local.favorite_database.FileLog
import com.bkplus.android.ui.main.recent.FileListItem
import com.bkplus.android.ultis.GetDataFile
import com.bkplus.android.ultis.getSamplePdfFile
import com.bkplus.android.ultis.removeFromList
import com.bkplus.android.ultis.toSampleFileInfo
import com.bkplus.base.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val getDataFiles: GetDataFile,
    private val dbDao: DbDao,
    @ApplicationContext private val context: Context
) : BaseViewModel() {
    private val _filesFlow = MutableStateFlow<List<FileInfo>>(emptyList())
    val filesFlow: StateFlow<List<FileInfo>> = _filesFlow

    private val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            super.onChange(selfChange)
            refreshFiles()
        }
    }

    init {
        context.contentResolver.registerContentObserver(
            MediaStore.Files.getContentUri("external"),
            true,
            contentObserver
        )
        refreshFiles()
    }

    fun refreshFiles() {
        viewModelScope.launch {
            getDataFiles.getAllFiles(FILES.PDF).collect { list ->
                _filesFlow.value = list
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        context.contentResolver.unregisterContentObserver(contentObserver)
    }

    private val _pdfRendererFLow = MutableSharedFlow<ArrayList<Bitmap>?>()
    val pdfRenderFLow: SharedFlow<ArrayList<Bitmap>?> = _pdfRendererFLow

    private val _pdfProgress = MutableStateFlow<Int>(0)
    val pdfProgress: StateFlow<Int> = _pdfProgress

    private val _listFileInfo = MutableStateFlow<List<FileInfo>>(emptyList())
    val listFileInfo: StateFlow<List<FileInfo>> get() = _listFileInfo
    fun fetchPDFFiles(context: Context?, isSampleFavourite: Boolean = false) {
        viewModelScope.launch {
            getDataFiles.getAllFiles(FILES.PDF).handleLoading().collect {
                _listFileInfo.value = it.ifEmpty {
                    listOf(
                        getSamplePdfFile(context).toSampleFileInfo(context, isSampleFavourite)
                    )
                }
            }
        }
    }

    fun addFavourite(fileInfo: FileInfo) {
        viewModelScope.launch {
            dbDao.insertFavourite(fileInfo.toEntity())
        }
    }

    fun removeFavourite(fileInfo: FileInfo) {
        viewModelScope.launch {
            dbDao.deleteFavourite(fileInfo.toEntity().id)
        }
    }
    suspend fun updateIsEncrypted(id: Long, isEncrypted: Boolean) {
        dbDao.updateIsEncrypted(id, isEncrypted)
    }

    fun insertLog(fileInfo: FileInfo , time: Long) {
        viewModelScope.launch {
            try {
                val log = dbDao.getLastOpened(fileInfo.id)
                val currentTime = time / 1000L
                if (log == null) {
                    dbDao.insertLog(FileLog(fileInfo.id, currentTime))
                } else {
                    if (log < time) {
                        dbDao.insertLog(FileLog(fileInfo.id, currentTime))
                    }
                }
            } catch (e: Exception) {
                Log.e("ReaderViewModel", "Error inserting log: ${e.message}")
            }
        }
    }
    fun removeLog(fileInfo: FileInfo) {
        viewModelScope.launch {
            try {
                dbDao.deleteLog(fileInfo.id)
                _listFileInfo.removeFromList(fileInfo)
            } catch (e: Exception) {
                Log.e("ReaderViewModel", "Error deleting log: ${e.message}")
            }
        }
    }
//    fun groupFilesByDate(context: Context, files: List<FileInfo>): List<FileListItem> {
//        val today = Calendar.getInstance()
//        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
//
//        val validFiles = files.filter { it.lastOpen != 0L }
//
//        val grouped = validFiles.groupBy { file ->
//            val cal = Calendar.getInstance().apply {
//                val timeMillis = if (file.lastOpen < 10_000_000_000L) {
//                    file.lastOpen * 1000L
//                } else {
//                    file.lastOpen
//                }
//                timeInMillis = timeMillis
//                set(Calendar.HOUR_OF_DAY, 0)
//                set(Calendar.MINUTE, 0)
//                set(Calendar.SECOND, 0)
//                set(Calendar.MILLISECOND, 0)
//            }
//            cal.timeInMillis
//        }
//
//        val sortedKeys = grouped.keys.sortedDescending()
//
//        val result = mutableListOf<FileListItem>()
//        for (keyMillis in sortedKeys) {
//            val cal = Calendar.getInstance().apply { timeInMillis = keyMillis }
//
//            val headerTitle = if (
//                cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
//                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
//            ) {
//                context.getString(R.string.today)
//            } else {
//                dateFormat.format(cal.time)
//            }
//
//            result.add(FileListItem.Header(headerTitle))
//            result.addAll(grouped[keyMillis]!!.map { FileListItem.FileItem(it) })
//        }
//        return result
//    }

    fun groupFilesByDate(context: Context, files: List<FileInfo>): List<FileListItem> {
        val today = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val grouped = files.groupBy { file ->
            val cal = Calendar.getInstance().apply {
                val timeMillis = if (file.lastOpen < 10_000_000_000L) {
                    file.lastOpen * 1000L
                } else {
                    file.lastOpen
                }
                timeInMillis = timeMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            cal.timeInMillis
        }

        val sortedKeys = grouped.keys.sortedDescending()

        val result = mutableListOf<FileListItem>()
        for (keyMillis in sortedKeys) {
            val cal = Calendar.getInstance().apply { timeInMillis = keyMillis }

            val headerTitle = if (
                cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
            ) {
                context.getString(R.string.today)
            } else {
                dateFormat.format(cal.time)
            }

            result.add(FileListItem.Header(headerTitle))
            result.addAll(grouped[keyMillis]!!.map { FileListItem.FileItem(it) })
        }
        return result
    }

}
