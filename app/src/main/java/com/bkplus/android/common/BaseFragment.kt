package com.bkplus.android.common

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import timber.log.Timber

abstract class BaseFragment<T : ViewBinding> : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DataBindingUtil.inflate(inflater, layoutId, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Timber.tag("----onCreate:").d(this.javaClass.simpleName)
        setupData()
        setupUI()
        setupListener()
    }

    @get:LayoutRes
    protected abstract val layoutId: Int
    private var _binding: T? = null
    protected val binding get() = _binding!!

    override fun onResume() {
        Timber.tag("----onResume:").d(this.javaClass.simpleName)
        super.onResume()
    }

    protected open fun setupUI() {}
    protected open fun setupData() {}
    protected open fun setupListener() {}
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

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
        Timber.tag("----onDestroy:").d(this.javaClass.simpleName)
    }
}
