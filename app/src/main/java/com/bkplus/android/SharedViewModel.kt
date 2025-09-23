package com.bkplus.android

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.bkplus.android.ultis.remove
import com.bkplus.android.ultis.reOrderItems
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SharedViewModel @Inject constructor() : ViewModel() {

    private val _listUriSelected = MutableLiveData<ArrayList<Uri>>()
    val listUriSelectedLiveData : LiveData<ArrayList<Uri>> = _listUriSelected

    fun setListUriSelected(listUriSelected: ArrayList<Uri>) {
        _listUriSelected.postValue(listUriSelected)
    }

    fun clearListUriSelected() {
        _listUriSelected.postValue(arrayListOf())
    }

    fun removeUri(item: Uri) {
        _listUriSelected.remove(item)
    }

    fun reorderItems(fromPosition: Int, toPosition: Int) {
        _listUriSelected.reOrderItems(fromPosition, toPosition)
    }

}