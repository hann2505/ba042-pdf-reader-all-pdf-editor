package com.bkplus.android.common.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import com.bkplus.android.ads.tracking
import com.bkplus.android.common.activity.BaseActivityNotRequireVM
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import timber.log.Timber

/**
 * ⚠️ BaseFragmentNotRequireVM is deprecated, use BaseFragment instead.
 *
 * This class will be removed in future versions.
 */
abstract class BaseFragmentNotRequireVM<T : ViewDataBinding> : Fragment() {
    @get:LayoutRes
    protected abstract val layoutId: Int
    protected var binding: T? = null
    private var hasTracked = false

    protected open fun setupUI() {}
    protected open fun setupData() {}
    protected open fun setupListener() {}

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, layoutId, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Timber.tag("----onCreated:").d(this.javaClass.simpleName)
        setupData()
        setupUI()
        setupListener()
        Firebase.analytics.logEvent(getNameScreen(), null)
    }

    override fun onResume() {
        super.onResume()
        if (!hasTracked) {
            tracking("open_screen_${this.javaClass.simpleName.replace("Fragment", "", true)}")
            hasTracked = true
        }
    }

    fun requireContext(action: (nonNullContext: Context) -> Unit) {
        context?.let(action)
    }

    fun toast(message: String, isLong: Boolean? = false) {
        context?.let {
            Toast.makeText(
                it,
                message,
                if (isLong == false) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
            )
                .show()
        }
    }

    fun showHideLoading(isShow: Boolean) {
        if (activity != null && activity is BaseActivityNotRequireVM<*>) {
            if (isShow) {
                (activity as BaseActivityNotRequireVM<*>?)!!.showLoading()
            } else {
                (activity as BaseActivityNotRequireVM<*>?)!!.hiddenLoading()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        binding?.unbind()
        binding = null
        Timber.tag("----onDestroy:").d(this.javaClass.simpleName)
    }

    private fun getNameScreen(): String {
        val input = this.javaClass.simpleName.replace("Fragment", "Screen", ignoreCase = true)
        val result = StringBuilder()
        for (char in input) {
            if (char.isUpperCase()) {
                result.append('_').append(char.lowercaseChar())
            } else {
                result.append(char)
            }
        }
        return if (result.isNotEmpty() && result[0] == '_') result.substring(1) else input
    }
}
