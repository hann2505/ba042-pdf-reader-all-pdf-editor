package com.bkplus.android.ui.tools.imageToPdf.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.ui.tools.reader.Folder
import com.bkplus.android.ui.tools.reader.QueryData
import com.bkplus.android.ultis.getAllPhotosFolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImageToPdfViewModel@Inject constructor(
    private val queryData: QueryData
) : BaseViewModel() {

    private val _listFolder : MutableStateFlow<LatestNewsFolderState> = MutableStateFlow(LatestNewsFolderState.Success(emptyList()))
    val listFolder : StateFlow<LatestNewsFolderState> = _listFolder

    private val _currentFolder = MutableLiveData<Folder>()
    val currentFolder: LiveData<Folder> = _currentFolder


    fun getAlbumHaveAllFile(): Folder? {
        return _listFolder.value.let {
            if (it is LatestNewsFolderState.Success) {
                it.news.find { it.id == "all" }
            } else {
                null
            }
        }
    }

    private var listFileSelected = ArrayList<Uri>()

    fun getListFileSelected(): ArrayList<Uri> {
        return listFileSelected
    }
    fun setListFileSelected(listFileSelected: ArrayList<Uri>) {
        this.listFileSelected = listFileSelected
    }

    fun setCurrentAlbum(folder: Folder){
        _currentFolder.value = folder
    }
    fun fetchAllFolder(context: Context?){
        viewModelScope.launch {
            queryData.getImageFolders()
                .handleLoading()
                .catch { ex->
                    Log.d("---ImageToPdf", "folders: $ex")
                    _listFolder.value = LatestNewsFolderState.Error(ex)
                }
                .collect{
                    Log.d("---ImageToPdf", "folders: $it")
                    if (it.isEmpty()) {
                        _listFolder.value = LatestNewsFolderState.Success(
                            listOf(
                                getAllPhotosFolder(context)
                            )
                        )
                    }
                    else {
                        _listFolder.value = LatestNewsFolderState.Success(it)
                    }
                    if (_currentFolder.value == null) {
                        _currentFolder.value = it.firstOrNull { first ->
                            first.id == "all"
                        } ?: getAllPhotosFolder(context)
                    }
            }
        }
    }
}
sealed class LatestNewsFolderState {
    data class Success(val news: List<Folder>): LatestNewsFolderState()
    data class Error(val exception: Throwable): LatestNewsFolderState()
}

