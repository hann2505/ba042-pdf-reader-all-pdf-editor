package com.bkplus.android.ui.setting.language

import android.util.Log
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.ui.setting.GroupLanguageItem
import com.bkplus.android.ultis.Language
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val basePrefers: BasePrefers
): BaseViewModel() {
    var chosenLanguage: Language? = null // chỉ là tạm thời
    var groupLocales = ArrayList<GroupLanguageItem>()
    var locales = ArrayList<LanguageItem>()

    fun applyLanguage() {
        basePrefers.locale = chosenLanguage?.code ?: "en"
        basePrefers.childLocaleIndex = chosenLanguage?.id ?: 0
        Log.d("LanguageViewModel", "applyLanguage: ${basePrefers.locale} ${basePrefers.childLocaleIndex}")

    }
}
