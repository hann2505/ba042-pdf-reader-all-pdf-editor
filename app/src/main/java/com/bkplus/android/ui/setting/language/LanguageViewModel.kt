package com.bkplus.android.ui.setting.language

import androidx.lifecycle.ViewModel
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.BaseViewModel
import com.bkplus.android.ultis.Language
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val basePrefers: BasePrefers
): BaseViewModel() {
    var chosenLanguage: Language? = null
        set(value) {
            field = value
            basePrefers.locale = value?.code ?: "en"
        }
    var groupLocales = ArrayList<LanguageItem>()
}