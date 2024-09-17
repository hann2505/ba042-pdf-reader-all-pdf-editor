package com.bkplus.android.ui.setting.language

import android.view.View
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.TrackingManager
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.ultis.Language
import com.bkplus.android.ultis.setOnSingleClickListener
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.LanguageItemBinding
import com.xwray.groupie.viewbinding.BindableItem

class LanguageItem(
    private val language: Language,
    private val onLanguageListener: OnLanguageListener,
) : BindableItem<LanguageItemBinding>() {
    interface OnLanguageListener {
        fun onChooseLanguage(language: Language, position: Int)
    }

    override fun getLayout(): Int = R.layout.language_item

    override fun initializeViewBinding(view: View): LanguageItemBinding =
        LanguageItemBinding.bind(view)

    override fun bind(viewBinding: LanguageItemBinding, position: Int) {
        viewBinding.languageNameTxt.text = language.name
        viewBinding.flagImg.setImageResource(language.image)
        val selectedLocate = BasePrefers.getPrefsInstance().locale
        if (selectedLocate == language.code) {
            viewBinding.checkbox.setImageResource(R.drawable.ic_seleted)
        } else {
            viewBinding.checkbox.setImageResource(R.drawable.ic_unchecked)
        }

        viewBinding.root.setOnSingleClickListener {
            onLanguageListener.onChooseLanguage(language, position)
            viewBinding.checkbox.setImageResource(R.drawable.ic_check)
            TrackingManager.tracking(EventTracking.language_choose_language_click)
        }
    }
}
