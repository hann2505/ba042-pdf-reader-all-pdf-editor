package com.bkplus.android.ultis

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

fun <T> MutableStateFlow<ArrayList<T>>.remove(item: T) {
    val newList = ArrayList(this.value)
    if (newList.remove(item)) {
        this.value = newList
    }
}


fun <T> MutableStateFlow<List<T>>.removeFromList(item: T) {
    val newList = ArrayList(this.value)
    if (newList.remove(item)) {
        this.value = newList
    }
}

fun <T1, T2, R> StateFlow<T1>.combineWith(
    other: StateFlow<T2>,
    scope: CoroutineScope,
    transform: suspend (T1, T2) -> R,
    initial: R
): StateFlow<R> =
    combine(this, other, transform)
        .stateIn(scope, SharingStarted.Lazily, initial)