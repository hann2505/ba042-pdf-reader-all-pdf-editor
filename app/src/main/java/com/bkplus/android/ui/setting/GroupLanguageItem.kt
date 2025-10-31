package com.bkplus.android.ui.setting

import android.util.Log
import android.view.View
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.ItemGroupLanguageBinding
import com.bkplus.android.ultis.GroupLanguage
import com.bkplus.android.ultis.Language
import com.xwray.groupie.viewbinding.BindableItem

class GroupLanguageItem(
    val groupLanguage: GroupLanguage,
    private val onLanguageListener: OnLanguageListener,
    var selectedLanguageIndex: Int? = null,
    var selectedLanguageCode: String? = null // thay cho defaultLocale
) : BindableItem<ItemGroupLanguageBinding>() {

    var isSelectedState = false
    interface OnLanguageListener {
        fun onChooseLanguage(language: Language, position: Int)
    }

    override fun getLayout(): Int = R.layout.item_group_language

    override fun initializeViewBinding(view: View): ItemGroupLanguageBinding =
        ItemGroupLanguageBinding.bind(view)

    override fun bind(viewBinding: ItemGroupLanguageBinding, position: Int) {
        viewBinding.groupLanguageNameTxt.text = groupLanguage.name
        viewBinding.languageNameTxt.text = groupLanguage.name
        viewBinding.flagImg.setImageResource(groupLanguage.image)
        if (selectedLanguageCode == groupLanguage.code) {
            viewBinding.layoutGroup.setBackgroundResource(R.drawable.bg_selected_language)
            when (selectedLanguageIndex) {
                0 -> { selectLanguage1(viewBinding) }
                1 -> { selectLanguage2(viewBinding) }
                2 -> { selectLanguage3(viewBinding) }
                else -> {
                    Log.d("GroupLanguageItem", "bind: ${selectedLanguageIndex}")
                    unSelectLanguage(viewBinding)
                }
            }
        }else {
            viewBinding.layoutGroup.setBackgroundResource(R.drawable.bg_unselected_language)
            unSelectLanguage(viewBinding)
        }

        if (isSelectedState) {
            showChildren(viewBinding)
        } else {
            hideChildren(viewBinding)
        }

        viewBinding.flagImg1.setImageResource(groupLanguage.childLanguage[0].image)
        viewBinding.flagImg2.setImageResource(groupLanguage.childLanguage[1].image)
        viewBinding.flagImg3.setImageResource(groupLanguage.childLanguage[2].image)

        viewBinding.languageNameTxt1.text = groupLanguage.childLanguage[0].name
        viewBinding.languageNameTxt2.text = groupLanguage.childLanguage[1].name
        viewBinding.languageNameTxt3.text = groupLanguage.childLanguage[2].name

        viewBinding.groupFlag1.setImageResource(groupLanguage.childLanguage[0].image)
        viewBinding.groupFlag2.setImageResource(groupLanguage.childLanguage[1].image)
        viewBinding.groupFlag3.setImageResource(groupLanguage.childLanguage[2].image)
        viewBinding.groupFlag2.bringToFront()
        viewBinding.groupFlag1.bringToFront()

        viewBinding.layoutGroup.setOnSingleClickListener {
            isSelectedState = !isSelectedState
            notifyChanged()
        }
        viewBinding.layoutLanguage1.setOnSingleClickListener {
            Log.d("GroupLanguageItem", "bind: ${groupLanguage.childLanguage[0]}")
            onLanguageListener.onChooseLanguage(groupLanguage.childLanguage[0], position)
        }
        viewBinding.layoutLanguage2.setOnSingleClickListener {
            Log.d("GroupLanguageItem", "bind: ${groupLanguage.childLanguage[1]}")
            onLanguageListener.onChooseLanguage(groupLanguage.childLanguage[1], position)
        }
        viewBinding.layoutLanguage3.setOnSingleClickListener {
            Log.d("GroupLanguageItem", "bind: ${groupLanguage.childLanguage[2]}")
            onLanguageListener.onChooseLanguage(groupLanguage.childLanguage[2], position)
        }
    }

    private fun selectLanguage1(viewBinding: ItemGroupLanguageBinding) {
        viewBinding.imgCheck1.setImageResource(R.drawable.ic_checked)
        viewBinding.imgCheck2.setImageResource(R.drawable.ic_unchecked)
        viewBinding.imgCheck3.setImageResource(R.drawable.ic_unchecked)

        viewBinding.layoutLanguage1.setBackgroundResource(R.drawable.bg_selected_language)
        viewBinding.layoutLanguage2.setBackgroundResource(R.drawable.bg_unselected_language)
        viewBinding.layoutLanguage3.setBackgroundResource(R.drawable.bg_unselected_language)
    }

    private fun selectLanguage2(viewBinding: ItemGroupLanguageBinding) {
        viewBinding.imgCheck1.setImageResource(R.drawable.ic_unchecked)
        viewBinding.imgCheck2.setImageResource(R.drawable.ic_checked)
        viewBinding.imgCheck3.setImageResource(R.drawable.ic_unchecked)

        viewBinding.layoutLanguage3.setBackgroundResource(R.drawable.bg_unselected_language)
        viewBinding.layoutLanguage2.setBackgroundResource(R.drawable.bg_selected_language)
        viewBinding.layoutLanguage1.setBackgroundResource(R.drawable.bg_unselected_language)
    }

    private fun selectLanguage3(viewBinding: ItemGroupLanguageBinding) {
        viewBinding.imgCheck1.setImageResource(R.drawable.ic_unchecked)
        viewBinding.imgCheck2.setImageResource(R.drawable.ic_unchecked)
        viewBinding.imgCheck3.setImageResource(R.drawable.ic_checked)

        viewBinding.layoutLanguage3.setBackgroundResource(R.drawable.bg_selected_language)
        viewBinding.layoutLanguage2.setBackgroundResource(R.drawable.bg_unselected_language)
        viewBinding.layoutLanguage1.setBackgroundResource(R.drawable.bg_unselected_language)
    }

    private fun unSelectLanguage(viewBinding: ItemGroupLanguageBinding) {
        viewBinding.imgCheck1.setImageResource(R.drawable.ic_unchecked)
        viewBinding.imgCheck2.setImageResource(R.drawable.ic_unchecked)
        viewBinding.imgCheck3.setImageResource(R.drawable.ic_unchecked)

        viewBinding.layoutLanguage1.setBackgroundResource(R.drawable.bg_unselected_language)
        viewBinding.layoutLanguage2.setBackgroundResource(R.drawable.bg_unselected_language)
        viewBinding.layoutLanguage3.setBackgroundResource(R.drawable.bg_unselected_language)
    }

    private fun showChildren(viewBinding: ItemGroupLanguageBinding) {
        viewBinding.imgArrow.setImageResource(R.drawable.ic_arrow_up)
        viewBinding.imgBranch.visibility = View.VISIBLE
        viewBinding.layoutLanguage1.visibility = View.VISIBLE
        viewBinding.layoutLanguage2.visibility = View.VISIBLE
        viewBinding.layoutLanguage3.visibility = View.VISIBLE
    }

    private fun hideChildren(viewBinding: ItemGroupLanguageBinding) {
        viewBinding.imgArrow.setImageResource(R.drawable.ic_arrow_down)
        viewBinding.imgBranch.visibility = View.GONE
        viewBinding.layoutLanguage1.visibility = View.GONE
        viewBinding.layoutLanguage2.visibility = View.GONE
        viewBinding.layoutLanguage3.visibility = View.GONE
    }
}
