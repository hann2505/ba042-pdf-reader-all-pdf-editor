package com.bkplus.android.ui.tools.splitPdf.viewmodel

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.data.local.favorite_database.FILES
import com.bkplus.android.data.local.favorite_database.FileInfo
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
class SelectPdfViewModel @Inject constructor(
    private val getDataFiles: GetDataFile,
    ) : BaseViewModel() {
    private val _listFileState: MutableStateFlow<FileInfoState> =
        MutableStateFlow(FileInfoState.Success(emptyList()))
    val listFileState: StateFlow<FileInfoState> = _listFileState

    fun fetchAllPdfFiles(context: Context?) {
        viewModelScope.launch {
            getDataFiles.getAllFiles(FILES.PDF).catch {
                _listFileState.value = FileInfoState.Error(it.message.toString())
            }.collect { currentState ->
                    _listFileState.value = FileInfoState.Success(currentState.filter {
                        it.isEncrypted.not()
                    }.ifEmpty {
                        listOf(
                            getSamplePdfFile(context).toSampleFileInfo(context)
                        )
                    })
            }
//                .handleLoading()
//                .catch {
//                    _listFileState.value = FileInfoState.Error(it.message.toString())
//                }
//                .collect { currentState ->
//                    _listFileState.value = FileInfoState.Success(currentState.filter {
//                        it.isEncrypted.not()
//                    }.ifEmpty {
//                        listOf(
//                            getSamplePdfFile(context).toSampleFileInfo(context)
//                        )
//                    })
//                }
        }
    }

}

sealed class FileInfoState {
    data class Success(val fileInfo: List<FileInfo>) : FileInfoState()
    data class Error(val message: String) : FileInfoState()
}