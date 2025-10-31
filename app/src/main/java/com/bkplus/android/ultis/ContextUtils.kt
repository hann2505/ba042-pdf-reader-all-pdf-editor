package com.bkplus.android.ultis

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import android.util.Log
import com.pdf.reader.all.editor.R
import java.util.Locale

class ContextUtils(base: Context) : ContextWrapper(base) {

    companion object {

        private fun getEnglishGroupLocalesList(resources: Resources): ArrayList<Language> {
            val codesEnglish = arrayOf("en", "en", "en")

            val names = resources.getStringArray(R.array.group_locales_name_english)
            val imageEnglish = arrayListOf<Int>()
            imageEnglish.add(R.mipmap.ic_us)
            imageEnglish.add(R.mipmap.ic_uk)
            imageEnglish.add(R.mipmap.ic_hindi)

            val localeList = arrayListOf<Language>()

            codesEnglish.forEachIndexed { index, _ ->
                localeList.add(Language(index, names[index], codesEnglish[index], imageEnglish[index]))
            }

            return localeList

        }

        private fun getSpanishGroupLocalesList(resources: Resources): ArrayList<Language> {
            val codeSpanish = arrayOf("es", "es", "es")

            val names = resources.getStringArray(R.array.group_locales_name_spain)

            val imageSpanish = arrayListOf<Int>()
            imageSpanish.add(R.mipmap.ic_spain)
            imageSpanish.add(R.mipmap.ic_mexico)
            imageSpanish.add(R.mipmap.ic_spain)

            val localeList = arrayListOf<Language>()

            codeSpanish.forEachIndexed { index, _ ->
                localeList.add(Language(index, names[index], codeSpanish[index], imageSpanish[index]))
            }

            return localeList

        }

        private fun getPortugueseGroupLocalesList(resources: Resources): ArrayList<Language> {
            val codePortuguese = arrayOf("pt", "pt", "pt")

            val names = resources.getStringArray(R.array.group_locales_name_portuguese)

            val imagePortuguese = arrayListOf<Int>()
            imagePortuguese.add(R.mipmap.ic_brazil)
            imagePortuguese.add(R.mipmap.ic_euro)
            imagePortuguese.add(R.mipmap.ic_portugal)

            val localeList = arrayListOf<Language>()

            codePortuguese.forEachIndexed { index, _ ->
                localeList.add(Language(index, names[index], codePortuguese[index], imagePortuguese[index]))
            }

            return localeList

        }

        fun getGroupLocalList(resources: Resources): ArrayList<GroupLanguage> {
            val codes = arrayOf("en", "es", "pt")
            val names = resources.getStringArray(R.array.supported_group_locales_names_first)
            val image = arrayListOf<Int>()

            image.add(R.mipmap.ic_uk)
            image.add(R.mipmap.ic_spain)
            image.add(R.mipmap.ic_portu)

            val localeList = arrayListOf<GroupLanguage>()

            val groupLocalesGetters = mapOf(
                0 to { getEnglishGroupLocalesList(resources) },
                1 to { getSpanishGroupLocalesList(resources) },
                2 to { getPortugueseGroupLocalesList(resources) }
            )

            codes.forEachIndexed { index, _ ->
                groupLocalesGetters[index]?.let { getLocales ->
                    localeList.add(GroupLanguage(index, names[index], codes[index], image[index], getLocales())
                    )
                }
            }

            Log.d("localeList", "${localeList}")

            return localeList

        }

        fun getLocalesListFirst(resources: Resources): ArrayList<Language> {
            val codes = resources.getStringArray(R.array.supported_locales_first)
            val names = resources.getStringArray(R.array.supported_locales_names_first)
            val image = arrayListOf<Int>()

            image.add(R.mipmap.ic_vn)
            image.add(R.mipmap.ic_it)
            image.add(R.mipmap.ic_hindi)
            image.add(R.mipmap.ic_china)
            image.add(R.mipmap.ic_german)
            image.add(R.mipmap.ic_france)
            image.add(R.mipmap.ic_indonesia)
            image.add(R.mipmap.ic_thailand)
            image.add(R.mipmap.ic_korean)
            image.add(R.mipmap.ic_japanese)
            image.add(R.mipmap.ic_malaysia)
            image.add(R.mipmap.ic_russian)
            image.add(R.mipmap.ic_arabic)
            image.add(R.mipmap.ic_taiwan)
            image.add(R.mipmap.ic_myanmar)
            image.add(R.mipmap.ic_turkrish)
            image.add(R.mipmap.ic_pakistan)



            val localeList = arrayListOf<Language>()

            codes.forEachIndexed { index, _ ->
                localeList.add(Language(index, names[index], codes[index], image[index]))
            }

            return localeList
        }

        fun getLocalesList(resources: Resources): ArrayList<Language> {
            val codes = resources.getStringArray(R.array.supported_locales_first)
            val names = resources.getStringArray(R.array.supported_locales_names_first)
            val image = arrayListOf<Int>()

//            image.add(R.mipmap.ic_uk)
//            image.add(R.mipmap.ic_german)
//            image.add(R.mipmap.ic_portu)
//            image.add(R.mipmap.ic_spain)
//            image.add(R.mipmap.ic_french)
//            image.add(R.mipmap.ic_china)
//            image.add(R.mipmap.ic_hindi)
//            image.add(R.mipmap.ic_russian)
//            image.add(R.mipmap.ic_bengal)
//            image.add(R.mipmap.ic_japan)
//            image.add(R.mipmap.ic_marathi)
//            image.add(R.mipmap.ic_telugu)
//            image.add(R.mipmap.ic_turkish)
//            image.add(R.mipmap.ic_tamil)
//            image.add(R.mipmap.ic_korea)
//            image.add(R.mipmap.ic_it)
//            image.add(R.mipmap.ic_thailand)
            image.add(R.mipmap.ic_uk)
            image.add(R.mipmap.ic_german)
            image.add(R.mipmap.ic_portu)
            image.add(R.mipmap.ic_spain)
            image.add(R.mipmap.ic_hindi)
            image.add(R.mipmap.ic_it)

            val localeList = arrayListOf<Language>()

            codes.forEachIndexed { index, _ ->
                localeList.add(Language(index, names[index], codes[index], image[index]))
            }

            return localeList
        }

        fun updateLocale(ctx: Context, localeToSwitchTo: Locale): ContextWrapper {
            var context = ctx
            val resources = context.resources
            val configuration = resources.configuration
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val localeList = LocaleList(localeToSwitchTo)
                LocaleList.setDefault(localeList)
                configuration.setLocales(localeList)
                context = context.createConfigurationContext(configuration)
            } else {
                configuration.locale = localeToSwitchTo
                resources.updateConfiguration(configuration, resources.displayMetrics)
            }
            return ContextUtils(context)
        }
    }
}

data class Language(
    val id: Int, val name: String, val code: String, val image: Int
)

data class GroupLanguage(
    val id: Int, val name: String, val code: String, val image: Int, val childLanguage: ArrayList<Language>
)

