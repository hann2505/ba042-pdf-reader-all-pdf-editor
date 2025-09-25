package com.bkplus.android.ui.tools.splitPdf.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.ui.tools.splitPdf.adapter.SelectPageItem
import com.bkplus.android.ultis.convertPdfToBitmaps
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SelectPageViewModel @Inject constructor() : BaseViewModel() {
    private val _listBitMap : MutableStateFlow<List<SelectPageItem>> = MutableStateFlow(emptyList())
    val listBitMap : StateFlow<List<SelectPageItem>> = _listBitMap

    fun fetchListBitMapFromFile(file : File, listItemSelected: List<SelectPageItem>){
        viewModelScope.launch {
            val list = convertPdfToBitmaps(file)
            _listBitMap.value = list.map { bitmap ->
                val index = list.indexOf(bitmap)
                SelectPageItem(
                    index,
                    bitmap,
                    listItemSelected.any { item ->
                        item.index == index
                    }
                )
            }
        }
    }

    fun toggleSelection(item: SelectPageItem) {
        _listBitMap.value = _listBitMap.value.mapIndexed { index, selectPageItem ->
            if (index == item.index) {
                selectPageItem.copy(isSelected = !selectPageItem.isSelected)
            } else {
                selectPageItem
            }
        }
    }

    fun deselectAll() {
        _listBitMap.value = _listBitMap.value.map {
            it.copy(isSelected = false)
        }

    }

}