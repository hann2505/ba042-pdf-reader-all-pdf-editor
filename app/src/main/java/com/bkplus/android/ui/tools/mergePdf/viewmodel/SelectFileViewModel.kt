package com.bkplus.android.ui.tools.mergePdf.viewmodel

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.data.local.favorite_database.FILES
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.mergePdf.adapter.FileMergeInfo
import com.bkplus.android.ultis.GetDataFile
import com.bkplus.android.ultis.getSamplePdfFile
import com.bkplus.android.ultis.toSampleFileInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectFileViewModel @Inject constructor(
    private val getDataFiles: GetDataFile,
) : BaseViewModel() {

    private val _listFileState: MutableStateFlow<LatestNewsFileState> =
        MutableStateFlow(LatestNewsFileState.Success(emptyList()))
    val listFileState: StateFlow<LatestNewsFileState> = _listFileState

    private var isLock = false

    fun fetchAllPdfFiles(context: Context?, listFileSelected: ArrayList<FileInfo>) {
        viewModelScope.launch {
            getDataFiles.getAllFiles(FILES.PDF)
                .handleLoading()
                .catch {
                    _listFileState.value = LatestNewsFileState.Error(it.message.toString())
                }
                .collect { currentState ->
                    val unlockedFiles = currentState.filter {
                        !it.isEncrypted
                    }.map {
                        FileMergeInfo(it, listFileSelected.contains(it))
                    }.toMutableList()

                    if (unlockedFiles.isEmpty()) {
                        val sampleFile = getSamplePdfFile(context).toSampleFileInfo(context)
                        unlockedFiles.add(
                            FileMergeInfo(
                                sampleFile,
                                listFileSelected.contains(sampleFile)
                            )
                        )
                    }
                    _listFileState.value = LatestNewsFileState.Success(
                        unlockedFiles
                    )
                }
        }
    }

    fun toggleFileSelection(context: Context?, fileInfo: FileInfo, isSelected: Boolean) {
        viewModelScope.launch {
            val currentState = _listFileState.value
            if (currentState is LatestNewsFileState.Success) {
                val updatedList = currentState.fileMergeInfo.map {
                    if (it.fileInfo.storagePath == fileInfo.storagePath) {
                        it.copy(isSelected = !isSelected)
                    } else {
                        it
                    }
                }.toMutableList()
                if (updatedList.isEmpty()) {
                    val sampleFile = getSamplePdfFile(context).toSampleFileInfo(context)
                    updatedList.add(
                        FileMergeInfo(
                            sampleFile,
                            !isSelected
                        )
                    )
                }
                _listFileState.value = LatestNewsFileState.Success(updatedList)
            }
        }
    }

    fun deselectAllFiles() {
        viewModelScope.launch {
            val currentState = _listFileState.value
            if (currentState is LatestNewsFileState.Success) {
                val updatedList = currentState.fileMergeInfo.map {
                    it.copy(isSelected = false)
                }
                _listFileState.value = LatestNewsFileState.Success(updatedList)
            }
        }
    }

    fun deselectFile(item: FileInfo) {
        viewModelScope.launch {
            val currentState = _listFileState.value
            if (currentState is LatestNewsFileState.Success) {
                val updatedList = currentState.fileMergeInfo.map {
                    if (it.fileInfo.storagePath == item.storagePath) {
                        it.copy(isSelected = false)
                    } else {
                        it
                    }
                }
                _listFileState.value = LatestNewsFileState.Success(updatedList)
            }
        }
    }

}

sealed class LatestNewsFileState {
    data class Success(val fileMergeInfo: List<FileMergeInfo>) : LatestNewsFileState()
    data class Error(val message: String) : LatestNewsFileState()
}