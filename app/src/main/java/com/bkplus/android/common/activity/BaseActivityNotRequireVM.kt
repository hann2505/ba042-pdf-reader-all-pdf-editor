package com.bkplus.android.common.activity

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.admob.bkp.library.ump.ConsentManager
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.dialog.LoadingDialog
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.ContextUtils
import com.pdf.reader.all.editor.BuildConfig
import timber.log.Timber
import java.util.Locale

abstract class BaseActivityNotRequireVM<DB : ViewDataBinding> : AppCompatActivity() {
    private var _binding: DB? = null
    protected val binding: DB get() = _binding!!

    @get:LayoutRes
    protected abstract val layoutId: Int
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

    override fun attachBaseContext(newBase: Context?) {
        newBase?.let { ctx ->
            val preferences = BasePrefers.initPrefs(ctx)
            val locale = preferences.locale ?: Constants.en
            locale.let {
                val locale1 = Locale.forLanguageTag(it)
                val localeUpdatedContext = ContextUtils.updateLocale(ctx, locale1)
                super.attachBaseContext(localeUpdatedContext)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }

    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        WindowInsetsControllerCompat(window, binding.root).let { windowInsetsController ->
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding?.unbind()
        _binding = null
        LoadingDialog.getInstance(this)?.destroyLoadingDialog()
    }

    fun loadAndShowCMP(onComplete: () -> Unit) {
        ConsentManager.getInstance(this).initAndRequestConsent(this, BuildConfig.DEBUG){
            Timber.tag("BkPlusConsent").d("onFormComplete / ready: $it")
            onComplete.invoke()
        }
    }

    fun showLoading() {
        LoadingDialog.getInstance(this)?.show()
    }

    fun hiddenLoading() {
        LoadingDialog.getInstance(this)?.hidden()
    }

}
