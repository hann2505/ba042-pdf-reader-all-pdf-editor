package com.bkplus.android.common.activity

import android.os.Bundle
import androidx.annotation.LayoutRes
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.ads.bkplus_ads.core.BkPlusActivity
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.dialog.LoadingDialog
import com.bkplus.android.ultis.Constants
import java.util.Locale

abstract class BaseActivityNotRequireVM<DB : ViewDataBinding> : BkPlusActivity() {
    private var _binding: DB? = null
    protected val binding: DB get() = _binding!!

    @get:LayoutRes
    protected abstract val layoutId: Int
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupLanguage()
        initBinding()
        setupData()
        setupUI()
        setupListener()
    }
    protected open fun initBinding() {
        _binding = createBinding()
    }

    protected open fun setupUI() {}
    protected open fun setupData() {}
    protected open fun setupListener() {}

    private fun createBinding(): DB {
        return DataBindingUtil.setContentView(this, layoutId)
    }

    private fun setupLanguage() {
        val preferences = BasePrefers.initPrefs(this)
        val locale = Locale.forLanguageTag(preferences.locale ?: Constants.en)
        val config = resources.configuration
        Locale.setDefault(locale)
        config.setLocale(locale)
        createConfigurationContext(config)
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }

    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        WindowInsetsControllerCompat(window, binding.root).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding?.unbind()
        _binding = null
        LoadingDialog.getInstance(this)?.destroyLoadingDialog()
    }

    fun showLoading() {
        LoadingDialog.getInstance(this)?.show()
    }

    fun hiddenLoading() {
        LoadingDialog.getInstance(this)?.hidden()
    }
}
