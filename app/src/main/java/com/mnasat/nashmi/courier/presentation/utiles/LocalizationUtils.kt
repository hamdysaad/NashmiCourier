package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import base.shgardi.basestructure.localization.LocaleHelper
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.presentation.MainActivity
import java.util.*

fun getAppLanguage(): String {
    return when (Locale.getDefault().language) {
        "en" -> "en-US"
        else -> "ar-SA"
    }
}

fun changeAppLang(context : Context){
    if (Locale.getDefault().language == "en") {
        LocaleUtils.setLocale(context, LocaleUtils.ARABIC_LANG_CODE)
        LocaleHelper.setLocale(context , LocaleUtils.ARABIC_LANG_CODE)
    } else {
        LocaleUtils.setLocale(context, LocaleUtils.ENGLISH_LANG_CODE)
        LocaleHelper.setLocale(context , LocaleUtils.ENGLISH_LANG_CODE)
    }


    //restart Main Activity
    MainActivity.start(context)

}

