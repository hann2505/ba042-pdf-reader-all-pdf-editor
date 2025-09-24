package com.bkplus.android

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ultis.remove
import com.bkplus.android.ultis.reOrderItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SharedViewModel @Inject constructor() : ViewModel() {

    private val _listUriSelected = MutableLiveData<ArrayList<Uri>>()
    val listUriSelectedLiveData : LiveData<ArrayList<Uri>> get() = _listUriSelected

//    private val _listFileInfo = MutableStateFlow<ArrayList<FileInfo>>(arrayListOf())
//    val listFileInfo: StateFlow<ArrayList<FileInfo>> get() =  _listFileInfo

    var listFileSelected = ArrayList<FileInfo>()

    fun setListUriSelected(listUriSelected: ArrayList<Uri>) {
        _listUriSelected.value = listUriSelected
    }

    fun clearListUriSelected() {
        _listUriSelected.value = arrayListOf()
    }

    fun removeUri(item: Uri) {
        _listUriSelected.remove(item)
    }

    fun reorderItems(fromPosition: Int, toPosition: Int) {
        _listUriSelected.reOrderItems(fromPosition, toPosition)
    }

//    fun setListFileSelected(listFileInfo: ArrayList<FileInfo>) {
//        _listFileInfo.value = listFileInfo
//    }
//
//    fun clearListFileSelected() {
//        _listFileInfo.value = arrayListOf()
//    }
//
//    fun removeFile(item: FileInfo) {
//        _listFileInfo.remove(item)
//    }

}