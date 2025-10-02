package com.bkplus.android.ui.setting.language

import android.view.View
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.tracking
import com.bkplus.android.ultis.Language
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.LanguageItemBinding
import com.xwray.groupie.viewbinding.BindableItem
import timber.log.Timber


class LanguageItem(
    private val language: Language,
    private val onLanguageListener: OnLanguageListener,
    var selectedLanguageCode: String? = null // thay cho defaultLocale
) : BindableItem<LanguageItemBinding>() {

    interface OnLanguageListener {
        fun onChooseLanguage(language: Language, position: Int)
    }

    override fun getLayout(): Int = R.layout.language_item

    override fun initializeViewBinding(view: View): LanguageItemBinding =
        LanguageItemBinding.bind(view)

    override fun bind(viewBinding: LanguageItemBinding, position: Int) {
        Timber.tag("AdaptLanguageItem = ").d(language.name)
        viewBinding.languageNameTxt.text = language.name
        viewBinding.flagImg.setImageResource(language.image)

        if (selectedLanguageCode == language.code) {
            viewBinding.checkbox.setImageResource(R.drawable.ic_checked)
            viewBinding.containerMain.setBackgroundResource(R.drawable.bg_selected_language)
        } else {
            viewBinding.checkbox.setImageResource(R.drawable.ic_unchecked)
            viewBinding.containerMain.setBackgroundResource(R.drawable.bg_unselected_language)
        }

        viewBinding.root.setOnSingleClickListener {
            onLanguageListener.onChooseLanguage(language, position)
            tracking(EventTracking.language_choose_language_click)
        }
    }
}
