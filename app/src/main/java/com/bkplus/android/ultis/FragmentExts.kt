package com.bkplus.android.ultis

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.navigation.NavController
import androidx.navigation.NavDirections
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch

fun <T> Fragment.getNavigationResult(key: String = this.javaClass.simpleName) =
    findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<T>(key)

fun <T> Fragment.setNavigationResult(key: String = this.javaClass.simpleName, result: T? = null) {
    findNavController().previousBackStackEntry?.savedStateHandle?.set(key, result)
}
fun <T> Fragment.removeNavigationResult(key: String = this.javaClass.simpleName) {
    findNavController().currentBackStackEntry?.savedStateHandle?.remove<T>(key)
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

fun Fragment.safeNavigate(direction: NavDirections, bundle: Bundle? = null) {
    with(findNavControllerSafely()) {
        this?.currentDestination?.getAction(direction.actionId)?.run {
            lifecycleScope.launch {
                withResumed {
                    if (bundle == null) {
                        navigate(direction)
                    } else {
                        navigate(direction.actionId, bundle)
                    }
                }
            }
        }
    }
}