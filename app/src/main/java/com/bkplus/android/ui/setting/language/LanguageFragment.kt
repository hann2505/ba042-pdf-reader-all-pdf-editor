package com.bkplus.android.ui.setting.language

import android.annotation.SuppressLint
import android.content.Intent
import android.util.Log
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.setting.GroupLanguageItem
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentLanguageBinding
import com.bkplus.android.ultis.ContextUtils
import com.bkplus.android.ultis.GroupLanguage
import com.bkplus.android.ultis.Language
import com.xwray.groupie.GroupAdapter
import com.xwray.groupie.GroupieViewHolder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LanguageFragment : BaseFragment<FragmentLanguageBinding, LanguageViewModel>(), LanguageItem.OnLanguageListener, GroupLanguageItem.OnLanguageListener {

    private lateinit var groupLanguage: GroupAdapter<GroupieViewHolder>
    private lateinit var groupLocales: ArrayList<GroupLanguage>
    private lateinit var locales: ArrayList<Language>


    override val viewModel: LanguageViewModel by viewModels()
    override fun setupData() {
        groupLanguage = GroupAdapter()
        groupLanguage.clear()
        initLanguage()
    }

    override val layoutId: Int = R.layout.fragment_language

    override fun setupUI() {
        binding?.apply {
            languageSettingRcv.apply {
                setHasFixedSize(false)
                layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                adapter = groupLanguage
            }
        }
    }

    override fun setupListener() {
        binding?.btnApply.setOnSingleClickListener {
            val newLocale = viewModel.chosenLanguage?.code
            val newLocaleId = viewModel.chosenLanguage?.id
            val locale = BasePrefers.getPrefsInstance().locale
            val childLocalIndex = BasePrefers.getPrefsInstance().childLocaleIndex
            if (locale != newLocale || childLocalIndex != newLocaleId) {
                Log.d("LanguageViewModel", "applyLanguage: ${newLocale} ${locale}")
                viewModel.applyLanguage()
            }
            refreshLayout()
        }

        binding?.btnBack.setOnSingleClickListener {
            findNavController().popBackStack()
        }
    }

    private fun initLanguage() {
        groupLocales = ContextUtils.getGroupLocalList(resources)
        viewModel.groupLocales.addAll(groupLocales.map {
            GroupLanguageItem(it, this, BasePrefers.getPrefsInstance().childLocaleIndex, BasePrefers.getPrefsInstance().locale)
        })

        locales = ContextUtils.getLocalesListFirst(resources)
        viewModel.locales.addAll(locales.map {
            LanguageItem(it, this, BasePrefers.getPrefsInstance().locale)

        })
        viewModel.chosenLanguage = locales.firstOrNull { language ->
            language.code == BasePrefers.getPrefsInstance().locale
        }

        if (viewModel.chosenLanguage == null) {
            viewModel.chosenLanguage = groupLocales.firstOrNull { groupLanguage ->
                groupLanguage.code == BasePrefers.getPrefsInstance().locale
            }?.childLanguage?.firstOrNull { language ->
                language.code == BasePrefers.getPrefsInstance().locale
            }
        }
//        languageViewModel.chosenLanguageName = BasePrefers.getPrefsInstance().localeName
        groupLanguage.addAll(viewModel.groupLocales)
        groupLanguage.addAll(viewModel.locales)
    }

    @SuppressLint("viewModel")
    override fun onChooseLanguage(language: Language, position: Int) {
        Log.d("GroupLanguageItem", "bind: ${language.name}")
        viewModel.chosenLanguage = language
        viewModel.groupLocales.forEach {
            it.selectedLanguageIndex = language.id
            it.selectedLanguageCode = language.code
        }
        viewModel.locales.forEach {
            it.selectedLanguageCode = language.code
        }
        groupLanguage.notifyDataSetChanged()
    }

    private fun refreshLayout() {
        val intent = activity?.intent
        intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        intent?.let { startActivity(it) }
    }
}