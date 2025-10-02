package com.bkplus.android.common

import android.content.Context
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.bkplus.android.domain.model.Item
import com.bkplus.android.ultis.Constants
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pdf.reader.all.editor.BuildConfig
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BasePrefers @Inject constructor(private val context: Context) {

    companion object {
        @Volatile
        private var INSTANCE: BasePrefers? = null


        const val PREFS_CHILD_LOCALE_INDEX = "prefsLocaleIndex"
        const val PREFS_LOCALE = "prefsLocale"

        fun initPrefs(context: Context): BasePrefers {
            return INSTANCE ?: synchronized(this) {
                val instance = BasePrefers(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }

        fun getPrefsInstance(): BasePrefers {
            return INSTANCE ?: error("BasePrefers not initialized! Call initPrefs() first.")
        }
    }
    private val prefersIsFirstRequest = "prefersIsFirstRequest"

    private val mPrefs = PreferenceManager.getDefaultSharedPreferences(context)
    private val gson = Gson()

    // Version preferences
    var app_version_force_update: String
        get() = mPrefs.getString(getPrefName(Constants.app_version_force_update), BuildConfig.VERSION_NAME) ?: BuildConfig.VERSION_NAME
        set(value) = mPrefs.edit { putString(getPrefName(Constants.app_version_force_update), value) }

    var app_version_latest: String
        get() = mPrefs.getString(getPrefName(Constants.app_version_latest), BuildConfig.VERSION_NAME) ?: BuildConfig.VERSION_NAME
        set(value) = mPrefs.edit { putString(getPrefName(Constants.app_version_latest), value) }

    // User state preferences
    var newUser: Boolean
        get() = mPrefs.getBoolean("prefsNewUser${BuildConfig.VERSION_NAME}", true)
        set(value) = mPrefs.edit { putBoolean("prefsNewUser${BuildConfig.VERSION_NAME}", value) }

    var doneOnboard: Boolean
        get() = mPrefs.getBoolean("prefsOnBoard${BuildConfig.VERSION_NAME}", false)
        set(value) = mPrefs.edit { putBoolean("prefsOnBoard${BuildConfig.VERSION_NAME}", value) }

    var doneWelcome: Boolean
        get() = mPrefs.getBoolean("prefsWelcome${BuildConfig.VERSION_NAME}", false)
        set(value) = mPrefs.edit { putBoolean("prefsWelcome${BuildConfig.VERSION_NAME}", value) }

    // Locale preference
    var locale: String
        get() = mPrefs.getString(PREFS_LOCALE, "en") ?: "en"
        set(value) = mPrefs.edit { putString(PREFS_LOCALE, value) }

    var childLocaleIndex: Int
        get() = mPrefs.getInt(PREFS_CHILD_LOCALE_INDEX, 0) ?: 0
        set(value) = mPrefs.edit { putInt(PREFS_CHILD_LOCALE_INDEX, value) }


    // Notification preference
    var is_notification_scheduled: Boolean
        get() = mPrefs.getBoolean("is_notification_scheduled", true)
        set(value) = mPrefs.edit { putBoolean("is_notification_scheduled", value) }

    // Ad configuration preferences
    var enable_onboard_flow: Boolean
        get() = mPrefs.getBoolean(Constants.enable_onboard_flow, true)
        set(value) = mPrefs.edit { putBoolean(Constants.enable_onboard_flow, value) }

    var enable_collapsilbe: Boolean
        get() = mPrefs.getBoolean(Constants.enable_collapsilbe, true)
        set(value) = mPrefs.edit { putBoolean(Constants.enable_collapsilbe, value) }

    var native_splash: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_splash), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_splash), value) }

    var inter_splash: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.inter_splash), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.inter_splash), value) }

    var native_language: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_language), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_language), value) }

    var native_language_2: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_language_2), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_language_2), value) }

    var native_onboard: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_onboard), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_onboard), value) }

    var native_onboard_fullscreen: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_onboard_full_screen), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_onboard_full_screen), value) }

    var banner_home: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.banner_home), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.banner_home), value) }
    var reward_save_file: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.reward_save_file), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.reward_save_file), value) }
    var native_successfully: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_successfully), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_successfully), value) }
    var native_merge_pdf: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_merge_pdf), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_merge_pdf), value) }
    var native_split_pdf: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_split_pdf), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_split_pdf), value) }
    var native_image_to_pdf: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_image_to_pdf), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_image_to_pdf), value) }
    var inter_inside: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.inter_inside), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.inter_inside), value) }
    var native_inside: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.native_inside), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.native_inside), value) }
    var reward_inside: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.reward_inside), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.reward_inside), value) }
    var banner_inside: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.banner_inside), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.banner_inside), value) }

    var restart_onboarding: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.restart_onboarding), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.restart_onboarding), value) }
    var ad_resume: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.ad_resume), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.ad_resume), value) }
    var off_ads_by_version: Boolean
        get() = mPrefs.getBoolean(getPrefName(Constants.off_ads_by_version), true)
        set(value) = mPrefs.edit { putBoolean(getPrefName(Constants.off_ads_by_version), value) }
    var isFirstRequestPermission
        get() = mPrefs.getBoolean(prefersIsFirstRequest, true)
        set(value) = mPrefs.edit { putBoolean(prefersIsFirstRequest, value) }

    // Complex data storage
    var listItemsFree: ArrayList<Item>
        get() = try {
            gson.fromJson(
                mPrefs.getString("prefsListThemeFreeHome", gson.toJson(arrayListOf<Item>())),
                object : TypeToken<ArrayList<Item>>() {}.type
            )
        } catch (e: Exception) {
            Timber.e(e, "Error getting theme list")
            arrayListOf()
        }
        set(value) = mPrefs.edit { putString("prefsListThemeFreeHome", gson.toJson(value)) }

    private fun getPrefName(name: String): String = "pref$name"

    // Clear all preferences
    fun clearPreferences() {
        mPrefs.edit { clear() }
    }
}
