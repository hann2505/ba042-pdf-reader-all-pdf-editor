package com.bkplus.android.ads

import com.core.hungnv.ad.AdPlacement
import com.pdf.reader.all.editor.BuildConfig

enum class AdUnit(
    override val adName: String,
    override val adUnitId: String
) : AdPlacement{
    INTER_SPLASH("inter_splash", BuildConfig.inter_splash),
    INTER_SPLASH_2F("inter_splash_2f", BuildConfig.inter_inside_highfloor),
    NATIVE_SPLASH("native_splash", BuildConfig.native_splash),
    NATIVE_SPLASH_2F("native_splash_2f", BuildConfig.native_splash_highfloor),
    NATIVE_LANGUAGE("native_language", BuildConfig.native_language),
    NATIVE_LANGUAGE_2F("native_language_2f", BuildConfig.native_language_highfloor),
    NATIVE_LANGUAGE_2("native_language_2", BuildConfig.native_language_2),
    NATIVE_LANGUAGE_2_2F("native_language_2_2f", BuildConfig.native_language_2_highfloor),
    NATIVE_ONBOARD("native_onboard", BuildConfig.native_onboard),
    NATIVE_ONBOARD_2F("native_onboard_2f", BuildConfig.native_onboard_highfloor),
    NATIVE_ONBOARD_FULL_SCREEN("native_onboard_full_screen", BuildConfig.native_onboard_full_screen),
    NATIVE_ONBOARD_FULL_SCREEN_2F("native_onboard_full_screen_2f", BuildConfig.native_onboard_full_screen_highfloor),
    AD_RESUME("ad_resume", BuildConfig.ad_resume),
    AD_RESUME_2F("ad_resume_2f", BuildConfig.ad_resume_highfloor),

    INTER_INSIDE("inter_inside", BuildConfig.inter_inside),
    INTER_INSIDE_2F("inter_inside_2f", BuildConfig.inter_inside_highfloor),
    NATIVE_INSIDE("native_inside", BuildConfig.native_inside),
    NATIVE_INSIDE_2F("native_inside_2f", BuildConfig.native_inside_highfloor),
    REWARD_INSIDE("reward_inside", BuildConfig.reward_inside),
    REWARD_INSIDE_2F("reward_inside_2f", BuildConfig.reward_inside_highfloor),
    BANNER_INSIDE("banner_inside", BuildConfig.banner_inside),
    BANNER_INSIDE_2F("banner_inside_2f", BuildConfig.banner_inside_highfloor),
}