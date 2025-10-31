package com.bkplus.android.common

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ads.bkplus_ads.core.callforward.BkPlusAppOpenAdManager
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.ultis.Constants
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import com.pdf.reader.all.editor.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseRemoteConfig @Inject constructor() {
    @Inject
    lateinit var adsContainer: AdsContainer
    private val _initAdsComplete = MutableLiveData(false)
    val initAdsComplete: LiveData<Boolean> = _initAdsComplete

    fun initRemoteConfig() {
        val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {}
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)

        remoteConfig.fetchAndActivate()
        fetchRemoteConfig()
    }

    private fun fetchRemoteConfig() {
        val config = FirebaseRemoteConfig.getInstance()
        val configSettings =
            FirebaseRemoteConfigSettings.Builder().setMinimumFetchIntervalInSeconds(0).build()
        config.setConfigSettingsAsync(configSettings)
        config.setDefaultsAsync(R.xml.remote_config_defaults)

        config.fetchAndActivate().addOnCompleteListener {
            if (it.isSuccessful) {

                initIsShowAdPrefs(config)

                val app_version_force_update = config.getString(Constants.app_version_force_update)
                val app_version_latest = config.getString(Constants.app_version_latest)

                BasePrefers.getPrefsInstance().app_version_force_update = app_version_force_update
                BasePrefers.getPrefsInstance().app_version_latest = app_version_latest
                if (BasePrefers.getPrefsInstance().ad_resume) {
                    BkPlusAppOpenAdManager.enableAdResume()
                } else {
                    BkPlusAppOpenAdManager.disableAdResume()
                }
            }
            _initAdsComplete.postValue(true)
        }
    }

    private fun initIsShowAdPrefs(config: FirebaseRemoteConfig) {
        val time_cool_down = config.getLong(Constants.cool_down_inter)
        adsContainer.setInterCoolDownTime(time_cool_down)
        val off_ads_by_version = config.getBoolean(Constants.off_ads_by_version).not()
        val enable_onboard_flow = config.getBoolean(Constants.enable_onboard_flow)
        val enable_collapsilbe = config.getBoolean(Constants.enable_collapsilbe)

        val ad_resume = config.getBoolean(Constants.ad_resume) && off_ads_by_version
        val inter_splash = config.getBoolean(Constants.inter_splash) && off_ads_by_version
        val native_language = config.getBoolean(Constants.native_language) && off_ads_by_version
        val native_onboard = config.getBoolean(Constants.native_onboard) && off_ads_by_version
        val native_language_2 = config.getBoolean(Constants.native_language_2) && off_ads_by_version
        val native_onboard_fullscreen =
            config.getBoolean(Constants.native_onboard_full_screen) && off_ads_by_version
        val banner_home = config.getBoolean(Constants.banner_home) && off_ads_by_version
        val reward_save_file = config.getBoolean(Constants.reward_save_file) && off_ads_by_version
        val native_successfully =
            config.getBoolean(Constants.native_successfully) && off_ads_by_version
        val native_merge_pdf = config.getBoolean(Constants.native_merge_pdf) && off_ads_by_version
        val native_split_pdf = config.getBoolean(Constants.native_split_pdf) && off_ads_by_version
        val native_image_to_pdf =
            config.getBoolean(Constants.native_image_to_pdf) && off_ads_by_version
        val inter_inside = config.getBoolean(Constants.inter_inside) && off_ads_by_version
        val native_inside = config.getBoolean(Constants.native_inside) && off_ads_by_version
        val reward_inside = config.getBoolean(Constants.reward_inside) && off_ads_by_version
        val banner_inside = config.getBoolean(Constants.banner_inside) && off_ads_by_version

        BasePrefers.getPrefsInstance().off_ads_by_version = off_ads_by_version.not()
        BasePrefers.getPrefsInstance().ad_resume = ad_resume
        BasePrefers.getPrefsInstance().inter_splash = inter_splash
        BasePrefers.getPrefsInstance().native_splash = native_language
        BasePrefers.getPrefsInstance().native_language = native_language
        BasePrefers.getPrefsInstance().native_language_2 = native_language_2
        BasePrefers.getPrefsInstance().native_onboard = native_onboard
        BasePrefers.getPrefsInstance().native_onboard_fullscreen = native_onboard_fullscreen
        BasePrefers.getPrefsInstance().banner_home = banner_home
        BasePrefers.getPrefsInstance().reward_save_file = reward_save_file
        BasePrefers.getPrefsInstance().native_successfully = native_successfully
        BasePrefers.getPrefsInstance().native_merge_pdf = native_merge_pdf
        BasePrefers.getPrefsInstance().native_split_pdf = native_split_pdf
        BasePrefers.getPrefsInstance().native_image_to_pdf = native_image_to_pdf
        BasePrefers.getPrefsInstance().inter_inside = inter_inside
        BasePrefers.getPrefsInstance().native_inside = native_inside
        BasePrefers.getPrefsInstance().reward_inside = reward_inside
        BasePrefers.getPrefsInstance().banner_inside = banner_inside
        BasePrefers.getPrefsInstance().enable_onboard_flow = enable_onboard_flow
        BasePrefers.getPrefsInstance().enable_collapsilbe = enable_collapsilbe

    }
}
