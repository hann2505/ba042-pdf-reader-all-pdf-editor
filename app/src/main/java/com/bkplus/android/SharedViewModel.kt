package com.bkplus.android

import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.bkplus.android.common.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SharedViewModel @Inject constructor() : ViewModel() {

    private val _listUriSelected = MutableLiveData<ArrayList<Uri>>()
    val listUriSelectedLiveData : MutableLiveData<ArrayList<Uri>> = _listUriSelected

    fun setListUriSelected(listUriSelected: ArrayList<Uri>) {
        _listUriSelected.postValue(listUriSelected)
    }

    fun clearListUriSelected() {
        _listUriSelected.postValue(arrayListOf())
    }

    fun removeUriAtPosition(position: Int) {
        _listUriSelected.postValue(
            _listUriSelected.value?.apply {
                removeAt(position)
            }
        )
    }

}