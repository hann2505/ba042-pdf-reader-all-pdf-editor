package com.bkplus.android.ultis

import android.util.Log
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
    Log.d("---ReOrder", "begin")
    val currentList = this.value?: return
    if (fromPosition !in currentList.indices || toPosition !in currentList.indices) return
    Log.d("---ReOrder", "start")
    currentList.forEachIndexed { index, item ->
        Log.d("---ReOrder", "before: $index, $item")
    }
    val item = currentList.removeAt(fromPosition)
    currentList.add(toPosition, item)

    currentList.forEachIndexed { index, item ->
        Log.d("---ReOrder", "after: $index, $item")
    }
    this.postValue(currentList)
}


