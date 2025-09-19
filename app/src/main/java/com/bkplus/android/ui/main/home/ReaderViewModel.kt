package com.bkplus.android.ui.main.home

import android.graphics.Bitmap
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.bkplus.android.api.ApiService
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.data.local.dao.DbDao
import com.bkplus.android.data.local.favorite_database.FILES
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ultis.GetDataFile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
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
    fun fetchPDFFiles() = getDataFiles.getAllFiles(FILES.PDF).handleLoading().asLiveData()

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
}
