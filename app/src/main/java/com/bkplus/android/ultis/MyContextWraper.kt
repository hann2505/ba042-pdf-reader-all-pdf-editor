package com.bkplus.android.ultis

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import java.util.*

class MyContextWrapper(base: Context?) : ContextWrapper(base) {
    companion object {
        fun wrap(context: Context, language: String): ContextWrapper {
            var context: Context = context
            val config: Configuration = context.resources.configuration
            val sysLocale: Locale?
            sysLocale = getSystemLocale(config)
            if (language != "" && sysLocale.language != language) {
                val locale: Locale
                if (language.contains("-")){
                    val parts = language.split("-")
                    val lang = parts[0]
                    val country = parts[1]
                    locale = Locale(lang,country)
                } else {
                    locale = Locale(language)
                }
                Locale.setDefault(locale)
                setSystemLocale(config, locale)
            }
            context = context.createConfigurationContext(config)
            return MyContextWrapper(context)
        }

        private fun getSystemLocale(config: Configuration): Locale {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                config.locales.get(0)
            } else {
                config.locale
            }
        }

        private fun setSystemLocale(config: Configuration, locale: Locale?) {
            config.setLocale(locale)
        }
    }
}
