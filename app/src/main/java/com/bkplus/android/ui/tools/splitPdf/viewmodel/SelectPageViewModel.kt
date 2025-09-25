package com.bkplus.android.ui.tools.splitPdf.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.ultis.convertPdfToBitmaps
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SelectPageViewModel @Inject constructor() : BaseViewModel() {
    private val _listBitMap : MutableStateFlow<List<Bitmap>> = MutableStateFlow(emptyList())
    val listBitMap : StateFlow<List<Bitmap>> = _listBitMap

    fun fetchListBitMapFromFile(file : File){
        viewModelScope.launch {
            val list = convertPdfToBitmaps(file)
            _listBitMap.value = list
        }
    }

}