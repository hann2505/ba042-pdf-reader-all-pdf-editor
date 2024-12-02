package com.bkplus.android.ui.splash.firstlanguage

import android.annotation.SuppressLint
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ads.bkplus_ads.core.callback.BkPlusNativeAdCallback
import com.ads.bkplus_ads.core.callforward.BkPlusNativeAd
import com.ads.bkplus_ads.core.model.BkNativeAd
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.tracking
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.setting.language.LanguageItem
import com.bkplus.android.ui.setting.language.LanguageViewModel
import com.bkplus.android.ultis.ContextUtils
import com.bkplus.android.ultis.Language
import com.bkplus.android.ultis.LocaleManager
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.safeNavigate
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.visible
import com.google.android.gms.ads.LoadAdError
import com.harrison.myapplication.BuildConfig
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentFirstLanguageBinding
import com.xwray.groupie.GroupAdapter
import com.xwray.groupie.GroupieViewHolder
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject
import timber.log.Timber

@AndroidEntryPoint
class FirstLanguageFragment : BaseFragment<FragmentFirstLanguageBinding,LanguageViewModel>(),
    LanguageItem.OnLanguageListener {
    override val layoutId: Int
        get() = R.layout.fragment_first_language

    @Inject
    lateinit var adsContainer: AdsContainer

    private lateinit var groupLanguage: GroupAdapter<GroupieViewHolder>
    private lateinit var locales: ArrayList<Language>

    override val viewModel: LanguageViewModel by viewModels()
    private var newLocale: String? = null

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
                requireContext {
                    layoutManager = LinearLayoutManager(it, RecyclerView.VERTICAL, false)
                }
                adapter = groupLanguage
            }
        }
    }

    override fun setupListener() {
        super.setupListener()

        binding?.confirmLanguage.setOnSingleClickListener {
            tracking(EventTracking.language_choose_language_v_click)
            newLocale =
                viewModel.chosenLanguage?.code ?: Locale.getDefault().displayLanguage
            if (newLocale != null) {
                BasePrefers.getPrefsInstance().locale =
                    newLocale ?: Locale.getDefault().displayLanguage
                requireContext { context ->
                    val wrapper = LocaleManager(context).setNewLocale(context, newLocale!!)
                    resources.updateConfiguration(
                        wrapper.resources.configuration, wrapper.resources.displayMetrics
                    )
                }
            }
            goToOnboarding()
        }
    }

    private fun initLanguage() {
        locales = ContextUtils.getLocalesListFirt(resources)
        locales.forEach {
            viewModel.groupLocales.add(LanguageItem(it, this))
        }
        groupLanguage.addAll(viewModel.groupLocales)
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onChooseLanguage(language: Language, position: Int) {
        viewModel.chosenLanguage = language
        groupLanguage.notifyDataSetChanged()
    }

    private fun goToOnboarding() {
        BasePrefers.getPrefsInstance().newUser = false
        safeNavigate(FirstLanguageFragmentDirections.actionFirstLanguageFragmentToOnboardFragment())
    }

    private fun reloadNativeAd() {
        if (BasePrefers.getPrefsInstance().native_language) {
            Timber.d("reload native ad")
            binding?.flAdplaceholderActivity?.removeAllViews()
            binding?.shimmerContainerNative1?.startShimmer()
            binding?.shimmerContainerNative1?.visibility = View.VISIBLE
            BkPlusNativeAd.loadNativeAd(
                activity,
                BuildConfig.native_language,
                R.layout.native_large_1,
                object : BkPlusNativeAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: BkNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        adsContainer.nativeFirstLanguage.postValue(Pair(true, nativeAd))
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        super.onAdFailedToLoad(error)
                        adsContainer.nativeFirstLanguage.postValue(Pair(false, null))
                    }

                    override fun onAdClicked() {
                        super.onAdClicked()
                        tracking(EventTracking.click_ads_native_language)
                    }
                })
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

    private fun populateNativeAd(nativeAd: BkNativeAd?) {
        binding?.apply {
            shimmerContainerNative1.gone()
            shimmerContainerNative1.stopShimmer()
            flAdplaceholderActivity.visible()
            BkPlusNativeAd.populateNativeAd(this@FirstLanguageFragment, nativeAd, flAdplaceholderActivity)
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
