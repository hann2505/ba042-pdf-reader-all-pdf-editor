package com.bkplus.android.common.activity

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.annotation.LayoutRes
import androidx.core.content.getSystemService
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.ads.bkplus_ads.core.BkPlusActivity
import com.ads.bkplus_ads.core.callback.BkPlusAdConsentCallback
import com.ads.bkplus_ads.core.callforward.BkPlusAdConsent
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.dialog.LoadingDialog
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.ContextUtils
import com.google.android.ump.FormError
import timber.log.Timber
import java.util.Locale

abstract class BaseActivityNotRequireVM<DB : ViewDataBinding> : BkPlusActivity() {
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
        BkPlusAdConsent.setupConsent(object : BkPlusAdConsentCallback {
            override fun activity(): Activity {
                return this@BaseActivityNotRequireVM
            }

            override fun isDebug(): Boolean {
                return false
            }

            override fun isUnderAgeAd(): Boolean {
                return false
            }

            override fun onNotUsingAdConsent() {
                Timber.tag("BkPlusConsent").d("onNotUsingAdConsent")
                onComplete.invoke()
            }

            override fun onFormComplete() {
                Timber.tag("BkPlusConsent")
                    .d("onFormComplete: ${BkPlusAdConsent.isCMPConsented(this.activity())}")
                onComplete.invoke()
            }

            override fun onFormError(formError: FormError) {
                Timber.tag("BkPlusConsent").e(formError.message)
                onComplete.invoke()
            }
        })
    }

    fun showLoading() {
        LoadingDialog.getInstance(this)?.show()
    }

    fun hiddenLoading() {
        LoadingDialog.getInstance(this)?.hidden()
    }

}
