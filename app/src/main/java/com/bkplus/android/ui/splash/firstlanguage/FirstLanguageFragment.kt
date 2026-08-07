package com.bkplus.android.ui.splash.firstlanguage

import android.annotation.SuppressLint
import android.util.Log
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.admob.bkp.library.adnative.AdmobNativeLoader
import com.admob.bkp.library.adnative.BKNativeAdmob
import com.admob.bkp.library.adnative.NativeAdType
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.tracking
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.setting.GroupLanguageItem
import com.bkplus.android.ui.setting.language.LanguageItem
import com.bkplus.android.ui.setting.language.LanguageViewModel
import com.bkplus.android.ultis.ContextUtils
import com.bkplus.android.ultis.GroupLanguage
import com.bkplus.android.ultis.Language
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.visible
import com.core.hungnv.ad.adnative.NativeCallbacks
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentFirstLanguageBinding
import com.xwray.groupie.GroupAdapter
import com.xwray.groupie.GroupieViewHolder
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject
import kotlin.code
import kotlin.collections.addAll
import kotlin.text.clear

@AndroidEntryPoint
class FirstLanguageFragment : BaseFragment<FragmentFirstLanguageBinding, LanguageViewModel>(),
    LanguageItem.OnLanguageListener, GroupLanguageItem.OnLanguageListener {


    @Inject
    lateinit var basePrefers: BasePrefers

    override val layoutId: Int
        get() = R.layout.fragment_first_language

    @Inject
    lateinit var adsContainer: AdsContainer

    private lateinit var groupLanguage: GroupAdapter<GroupieViewHolder>
    private lateinit var groupLocales: ArrayList<GroupLanguage>
    private lateinit var locales: ArrayList<Language>

    override val viewModel: LanguageViewModel by viewModels()
    private var canReloadAd = false

    override fun setupData() {
        super.setupData()
        groupLanguage = GroupAdapter()
        groupLanguage.clear()
        viewModel.groupLocales.clear()
        initLanguage()
        showNativeAdIfReady()
    }

    override fun onStart() {
        super.onStart()
        if (BasePrefers.getPrefsInstance().native_language && canReloadAd) {
            reloadNativeAd()
        }
        canReloadAd = true
    }

    override fun setupUI() {
        super.setupUI()
        tracking(EventTracking.LFO_view)
        binding?.apply {
            languageSettingRcv.apply {
                setHasFixedSize(false)
                layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                adapter = groupLanguage
            }
            btnApply.gone()
            handClick1.gone()
        }
    }

    private fun initLanguage() {
        groupLocales = ContextUtils.getGroupLocalList(resources)
        viewModel.groupLocales.addAll(groupLocales.map {
            GroupLanguageItem(it, this, -1)
        })

        locales = ContextUtils.getLocalesListFirst(resources)
        viewModel.locales.addAll(locales.map {
            LanguageItem(it, this, "abcdef")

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

    @SuppressLint("NotifyDataSetChanged")
    override fun onChooseLanguage(language: Language, position: Int) {
        viewModel.chosenLanguage = language
        groupLanguage.notifyDataSetChanged()
        val navOptions = NavOptions.Builder()
            .setEnterAnim(0)
            .setExitAnim(0)
            .setPopEnterAnim(0)
            .setPopExitAnim(0)
            .setPopUpTo(R.id.firstLanguageFragment, true)
            .build()

        val layoutManager = binding?.languageSettingRcv?.layoutManager as LinearLayoutManager
        val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

        val offsetView = binding?.languageSettingRcv?.getChildAt(0)
        val scrollOffsetY = if (offsetView != null) offsetView.top else 0

        val selectedGroup = viewModel.groupLocales.filter { groupLanguage ->
            groupLanguage.isSelectedState
        }.map { groupLanguageItem ->
            groupLanguageItem.groupLanguage.code
        }.toTypedArray()
        Log.d("FirstLanguageFragment", "onChooseLanguage: ${selectedGroup}")

        findNavController().navigate(
            FirstLanguageFragmentDirections.actionFirstLanguageFragmentToFirstLanguage2Fragment(
                selectedGroup,
                language.id,
                language.code,
                firstVisibleItemPosition,
                scrollOffsetY
            ), navOptions
        )
    }

    private fun reloadNativeAd() {
        if (BasePrefers.getPrefsInstance().native_language) {
            Timber.d("reload native ad")
            binding?.flAdplaceholderActivity?.removeAllViews()
            binding?.shimmerContainerNative1?.startShimmer()
            binding?.shimmerContainerNative1?.visibility = View.VISIBLE
            AdmobNativeLoader.loadAd(
                adPlacement = AdUnit.NATIVE_LANGUAGE,
                adPlacement2F = AdUnit.NATIVE_LANGUAGE_2F,
                callback = NativeCallbacks(
                    onLoaded = { nativeAd ->
                        adsContainer.nativeFirstLanguage.postValue(Pair(true, nativeAd))
                    },
                    onFailedToLoad = { error ->
                        Timber.e("Load native language failed: ${error.message}")

                        adsContainer.nativeFirstLanguage.postValue(Pair(false, null))
                    }
                ),
                callback2F = NativeCallbacks(
                    onLoaded = {nativeAd ->
                        adsContainer.nativeFirstLanguage.postValue(Pair(true, nativeAd))
                    }
                )
            )
        }
    }

    private fun showNativeAdIfReady() {
        if (BasePrefers.getPrefsInstance().native_language) {
            adsContainer.nativeFirstLanguage.observe(viewLifecycleOwner) {
                if (it.first) {
                    populateNativeAd(it.second)
                } else {
                    removeNativeAd()
                }
            }
        } else {
            removeNativeAd()
        }
    }

    private fun populateNativeAd(nativeAd: BKNativeAdmob?) {
        binding?.apply {
            shimmerContainerNative1.gone()
            shimmerContainerNative1.stopShimmer()
            flAdplaceholderActivity.visible()
            nativeAd?.let {
                AdmobNativeLoader.populateNativeAd(
                    nativeAd,
                    flAdplaceholderActivity,
                    NativeAdType.LARGE_2
                )
            }
        }
    }

    private fun removeNativeAd() {
        binding?.apply {
            shimmerContainerNative1.stopShimmer()
            shimmerContainerNative1.gone()
            frNativeAds.gone()
        }
    }
    override fun onResume() {
        super.onResume()
    }

}