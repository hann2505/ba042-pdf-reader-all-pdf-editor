package com.bkplus.android.ultis

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Collections

fun <T> LiveData<T>.observeOnce(lifecycleOwner: LifecycleOwner, observer: Observer<T>) {
    observe(lifecycleOwner, object : Observer<T> {
        override fun onChanged(value: T) {
            observer.onChanged(value)
            removeObserver(this)
        }
    })
}

fun LiveData<Boolean>.observeTrue(owner: LifecycleOwner, observer: () -> Unit) {
    this.observe(owner) { value ->
        if (value == true) {
            observer()
        }
    }
}

fun <T> MutableLiveData<ArrayList<T>>.remove(item: T) {
    val currentList = this.value ?: return
    if (item in currentList) {
        currentList.remove(item)
        this.postValue(ArrayList(currentList))
    }
}

fun <T> MutableLiveData<ArrayList<T>>.reOrderItems(fromPosition: Int, toPosition: Int) {
    val currentList = this.value?: return
    if (fromPosition !in currentList.indices || toPosition !in currentList.indices) return

    val item = currentList.removeAt(fromPosition)
    val newIndex = if (fromPosition < toPosition) toPosition else toPosition + 1
    currentList.add(newIndex, item)

    this.postValue(currentList)
}


