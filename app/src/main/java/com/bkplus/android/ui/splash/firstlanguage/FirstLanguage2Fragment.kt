package com.bkplus.android.ui.splash.firstlanguage

import android.annotation.SuppressLint
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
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
import com.bkplus.android.ultis.LocaleManager
import com.bkplus.android.ultis.MyContextWrapper
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.safeNavigate
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.google.android.gms.ads.LoadAdError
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
class FirstLanguage2Fragment : BaseFragment<FragmentFirstLanguageBinding, LanguageViewModel>(),
    LanguageItem.OnLanguageListener, GroupLanguageItem.OnLanguageListener {

    @Inject
    lateinit var basePrefers: BasePrefers

    override val layoutId: Int
        get() = R.layout.fragment_first_language

    @Inject
    lateinit var adsContainer: AdsContainer

    private val args: FirstLanguage2FragmentArgs by navArgs()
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
        if (basePrefers.native_language_2 && canReloadAd) {
            reloadNativeAd()
        }
        canReloadAd = true
    }

    override fun setupUI() {
        super.setupUI()
        tracking(EventTracking.LFO_view)
        binding?.apply {
            btnApply.isVisible = true
            languageSettingRcv.apply {
                setHasFixedSize(false)
                requireContext {
                    layoutManager = LinearLayoutManager(it, RecyclerView.VERTICAL, false)
                }
                adapter = groupLanguage
                val layoutManager2 = this.layoutManager as LinearLayoutManager
                layoutManager2.scrollToPositionWithOffset(args.positionRcv, args.offset)
            }
            handClick2.gone()
            handClick1.visible()
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding?.btnApply?.setOnSingleClickListener {
            tracking(EventTracking.language_choose_language_v_click)
            val newLocale = viewModel.chosenLanguage?.code ?: args.language
            viewModel.applyLanguage()
            requireContext { context ->
                val wrapper = LocaleManager(context).setNewLocale(context, newLocale)
                resources.updateConfiguration(
                    wrapper.resources.configuration, wrapper.resources.displayMetrics
                )
            }
            gotoOnboard()
        }
    }

    private fun gotoOnboard() {
        basePrefers.newUser = false
        if (basePrefers.enable_onboard_flow)
            findNavController().navigate(R.id.onboardFragment)
        else findNavController().navigate(R.id.homeFragment)
    }

    private fun initLanguage() {
        groupLocales = ContextUtils.getGroupLocalList(resources)
        viewModel.groupLocales.addAll(groupLocales.map {
            GroupLanguageItem(
                it,
                this,
                args.indexInGroup,
                args.language
            ).apply {
                isSelectedState = args.selectedGroups.contains(it.code)
            }
        })

        locales = ContextUtils.getLocalesListFirst(resources)
        viewModel.locales.addAll(locales.map {
            LanguageItem(it, this, args.language)

        })

        viewModel.chosenLanguage = locales.firstOrNull { language ->
            language.code == args.language
        }

        if (viewModel.chosenLanguage == null) {
            viewModel.chosenLanguage = groupLocales.firstOrNull { groupLanguage ->
                groupLanguage.code == args.language
            }?.childLanguage?.firstOrNull { language ->
                language.code == args.language
            }
        }

        groupLanguage.addAll(viewModel.groupLocales)
        groupLanguage.addAll(viewModel.locales)
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onChooseLanguage(language: Language, position: Int) {
        viewModel.chosenLanguage = language
        viewModel.locales.forEach {
            it.selectedLanguageCode = language.code
        }
        viewModel.groupLocales.forEach {
            it.selectedLanguageIndex = language.id
            it.selectedLanguageCode = language.code
        }
        groupLanguage.notifyDataSetChanged()
    }

    private fun reloadNativeAd() {
        if (basePrefers.native_language_2) {
            Timber.d("reload native ad")
            binding?.flAdplaceholderActivity?.removeAllViews()
            binding?.shimmerContainerNative1?.startShimmer()
            binding?.shimmerContainerNative1?.visibility = View.VISIBLE
            BkPlusNativeAd.loadNativeAd(
                activity,
                BuildConfig.native_language_2,
                BuildConfig.native_language_2_highfloor,
                R.layout.native_large_2,
                object : BkPlusNativeAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        adsContainer.nativeFirstLanguage2.postValue(Pair(true, nativeAd))
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        super.onAdFailedToLoad(error)
                        adsContainer.nativeFirstLanguage2.postValue(Pair(false, null))
                    }

                    override fun onAdClicked() {
                        super.onAdClicked()
                        tracking(EventTracking.click_ads_native_language)
                    }
                },
                object : BkPlusNativeAdHighFloorCallback() {
                    override fun onNativeAdHighFloorLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdHighFloorLoaded(nativeAd)
                        adsContainer.nativeFirstLanguage2.postValue(Pair(true, nativeAd))
                    }

                    override fun onAdHighFloorClicked() {
                        super.onAdHighFloorClicked()
                        tracking(EventTracking.click_ads_native_language)
                    }
                }
            )
        }
    }

    private fun showNativeAdIfReady() {
        if (basePrefers.native_language_2) {
            adsContainer.nativeFirstLanguage2.observe(viewLifecycleOwner) {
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

    private fun populateNativeAd(nativeAd: BkNativeAd?) {
        binding?.apply {
            shimmerContainerNative1.gone()
            shimmerContainerNative1.stopShimmer()
            flAdplaceholderActivity.visible()
            BkPlusNativeAd.populateNativeAd(
                this@FirstLanguage2Fragment,
                nativeAd,
                flAdplaceholderActivity
            )
        }
    }

    private fun removeNativeAd() {
        binding?.apply {
            shimmerContainerNative1.stopShimmer()
            shimmerContainerNative1.gone()
            frNativeAds.gone()
        }
    }
}