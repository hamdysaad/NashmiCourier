package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import base.shgardi.basestructure.localization.LocaleHelper
import com.appizona.yehiahd.fastsave.FastSave
import java.util.*

fun getAppLanguage(): String {
    return when (Locale.getDefault().language) {
        "en" -> "en-US"
        else -> "ar-SA"
    }
}

fun changeAppLang(context : Context){
    if (Locale.getDefault().language == "en") {
        FastSave.getInstance().saveString(APP_LANGUAGE, getAppLanguage())
        LocaleUtils.setLocale(context, LocaleUtils.ARABIC_LANG_CODE)
        LocaleHelper.setLocale(context , LocaleUtils.ARABIC_LANG_CODE)
    } else {
        FastSave.getInstance().saveString(APP_LANGUAGE, getAppLanguage())
        LocaleUtils.setLocale(context, LocaleUtils.ENGLISH_LANG_CODE)
        LocaleHelper.setLocale(context , LocaleUtils.ENGLISH_LANG_CODE)
    }

}

