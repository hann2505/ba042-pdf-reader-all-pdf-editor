package com.bkplus.android.ui.main.home

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.bkplus.android.api.ApiService
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.data.local.favorite_database.FILES
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.main.recent.FileListItem
import com.bkplus.android.ultis.GetDataFile
import com.bkplus.android.ultis.getSamplePdfFile
import com.bkplus.android.ultis.toFileInfo
import com.bkplus.base.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val getDataFiles: GetDataFile,
    private val dbDao: DbDao,
) : BaseViewModel() {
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
                        getSamplePdfFile(context).toFileInfo(context, isSampleFavourite)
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
            dbDao.deleteFavourite(fileInfo.toEntity().filePath)
        }
    }
    suspend fun updateIsEncrypted(path: String, isEncrypted: Boolean) {
        dbDao.updateIsEncrypted(path, isEncrypted)
    }
    fun groupFilesByDate(context: Context, files: List<FileInfo>): List<FileListItem> {
        val today = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val grouped = files.groupBy { file ->
            val cal = Calendar.getInstance().apply {
                val timeMillis = if (file.timeCreated < 10_000_000_000L) {
                    file.timeCreated * 1000L
                } else {
                    file.timeCreated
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
