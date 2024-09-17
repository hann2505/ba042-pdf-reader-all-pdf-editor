package com.bkplus.android.ultis

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.NavDirections
import androidx.navigation.fragment.findNavController

fun <T> Fragment.getNavigationResult(key: String = "result") =
    findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<T>(key)

fun <T> Fragment.setNavigationResult(key: String = "result", result: T? = null) {
    findNavController().currentBackStackEntry?.savedStateHandle?.set(key, result)
}
fun NavController.safeNavigateWithArgs(direction: NavDirections, bundle: Bundle? = Bundle()) {
    currentDestination?.getAction(direction.actionId)?.run {
        navigate(direction.actionId, bundle)
    }
}

fun Fragment.findNavControllerSafely(): NavController? {
    return if (isAdded) {
        try {
            findNavController()
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }
}

fun NavController?.safeNavigate(direction: NavDirections) {
    this?.currentDestination?.getAction(direction.actionId)?.run {
        navigate(direction)
    }
}