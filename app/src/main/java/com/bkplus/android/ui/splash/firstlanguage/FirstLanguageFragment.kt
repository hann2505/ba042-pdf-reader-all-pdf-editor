package com.bkplus.android.ui.splash.firstlanguage

import android.annotation.SuppressLint
import android.util.Log
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdCallback
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdHighFloorCallback
import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.model.BkNativeAd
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
import com.google.android.gms.ads.LoadAdError
import com.bkplus.base.BuildConfig
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentFirstLanguageBinding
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
//        showNativeAdIfReady()
    }

    override fun onStart() {
        super.onStart()
//        if (BasePrefers.getPrefsInstance().native_language && canReloadAd) {
//            reloadNativeAd()
//        }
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

//    private fun reloadNativeAd() {
//        if (BasePrefers.getPrefsInstance().native_language) {
//            Timber.d("reload native ad")
//            binding?.flAdplaceholderActivity?.removeAllViews()
//            binding?.shimmerContainerNative1?.startShimmer()
//            binding?.shimmerContainerNative1?.visibility = View.VISIBLE
//            BkPlusNativeAd.loadNativeAd(
//                activity,
//                BuildConfig.native_language,
//                BuildConfig.native_language_highfloor,
//                R.layout.native_large_1,
//                object : BkPlusNativeAdCallback() {
//                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
//                        super.onNativeAdLoaded(nativeAd)
//                        adsContainer.nativeFirstLanguage.postValue(Pair(true, nativeAd))
//                    }
//
//                    override fun onAdFailedToLoad(error: LoadAdError) {
//                        super.onAdFailedToLoad(error)
//                        adsContainer.nativeFirstLanguage.postValue(Pair(false, null))
//                    }
//
//                    override fun onAdClicked() {
//                        super.onAdClicked()
//                        tracking(EventTracking.click_ads_native_language)
//                    }
//                },
//                object : BkPlusNativeAdHighFloorCallback() {
//                    override fun onNativeAdHighFloorLoaded(nativeAd: BkNativeAd) {
//                        super.onNativeAdHighFloorLoaded(nativeAd)
//                        adsContainer.nativeFirstLanguage.postValue(Pair(true, nativeAd))
//                    }
//
//                    override fun onAdHighFloorClicked() {
//                        super.onAdHighFloorClicked()
//                        tracking(EventTracking.click_ads_native_language)
//                    }
//                }
//            )
//        }
//    }
//
//    private fun showNativeAdIfReady() {
//        if (BasePrefers.getPrefsInstance().native_language) {
//            adsContainer.nativeFirstLanguage.observe(viewLifecycleOwner) {
//                if (it.first) {
//                    populateNativeAd(it.second)
//                } else {
//                    removeNativeAd()
//                }
//            }
//        } else {
//            removeNativeAd()
//        }
//    }
//
//    private fun populateNativeAd(nativeAd: BkNativeAd?) {
//        binding?.apply {
//            shimmerContainerNative1.gone()
//            shimmerContainerNative1.stopShimmer()
//            flAdplaceholderActivity.visible()
//            BkPlusNativeAd.populateNativeAd(this@FirstLanguageFragment, nativeAd, flAdplaceholderActivity)
//        }
//    }
//
//    private fun removeNativeAd() {
//        binding?.apply {
//            shimmerContainerNative1.stopShimmer()
//            shimmerContainerNative1.gone()
//            frNativeAdsActivity.gone()
//        }
//    }
    override fun onResume() {
        super.onResume()
    }

}