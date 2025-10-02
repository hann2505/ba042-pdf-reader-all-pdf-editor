package com.bkplus.android.ui.tools.splitPdf.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.ui.tools.splitPdf.adapter.SelectPageItem
import com.bkplus.android.ultis.convertPdfToBitmaps
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SelectPageViewModel @Inject constructor() : BaseViewModel() {
    private val _listBitMapState : MutableStateFlow<BitMapState> = MutableStateFlow(
        BitMapState.Success(emptyList())
    )
    val listBitMapState : StateFlow<BitMapState> = _listBitMapState

    fun fetchListBitMapFromFile(file : File, listItemSelected: List<SelectPageItem>){
        viewModelScope.launch {
            convertPdfToBitmaps(file)
                .handleLoading()
                .catch {
                    _listBitMapState.value = BitMapState.Error(it.message.toString())
                }.collectLatest { listBitMap ->
                    _listBitMapState.value = BitMapState.Success(
                        listBitMap.map { bitmap ->
                            val index = listBitMap.indexOf(bitmap)
                            SelectPageItem(
                                index,
                                bitmap,
                                listItemSelected.any { item ->
                                    item.index == index
                                }
                            )
                        }
                    )
                }
        }
    }

    fun toggleSelection(item: SelectPageItem) {
        viewModelScope.launch {
            val currentState = _listBitMapState.value
            if (currentState is BitMapState.Success) {
                val listSelectPageItems =
                    currentState.selectPageItem.mapIndexed { index, selectPageItem ->
                        if (index == item.index) {
                            selectPageItem.copy(isSelected = !selectPageItem.isSelected)
                        } else {
                            selectPageItem
                        }
                    }
                val selectedItem = listSelectPageItems.filter {
                    it.isSelected
                }
                Log.d("---FetchSelectedItem", "$selectedItem")
                Log.d("---FetchSelectedItem", "$listSelectPageItems")
                _listBitMapState.value = BitMapState.Success(listSelectPageItems)
            }
        }
    }

    fun deselectAll() {

        viewModelScope.launch {
            val currentState = _listBitMapState.value
            if (currentState is BitMapState.Success) {
                val listSelectPageItems = currentState.selectPageItem.map {
                    it.copy(isSelected = false)
                }
                _listBitMapState.value = BitMapState.Success(listSelectPageItems)
            }
        }

    }
}

sealed class BitMapState() {
    data class Success(val selectPageItem: List<SelectPageItem>) : BitMapState()
    data class Error(val message: String) : BitMapState()
}