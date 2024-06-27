package com.bkplus.android.ultis

fun Int?.orZero(): Int = this ?: 0
fun Long?.orZero(): Long = this ?: 0L
fun Float?.orZero(): Float = this ?: 0.0f
fun Double?.orZero(): Double = this ?: 0.0
fun <T> List<T>.toArrayList(): ArrayList<T> { return ArrayList(this) }


