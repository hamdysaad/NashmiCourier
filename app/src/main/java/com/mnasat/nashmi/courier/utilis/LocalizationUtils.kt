package com.mnasat.nashmi.courier.utilis

import android.content.Context
import com.appizona.yehiahd.fastsave.FastSave
import java.util.*

fun getAppLanguage(): String {
    return when (Locale.getDefault().language) {
        "en" -> "en-US"
        else -> "ar-EG"
    }
}

fun changeAppLang(context : Context){
    if (Locale.getDefault().language == "en") {
        LocaleUtils.setLocale(context, LocaleUtils.ARABIC_LANG_CODE)
        FastSave.getInstance().saveString(APP_LANGUAGE, getAppLanguage())
    } else {
        LocaleUtils.setLocale(context, LocaleUtils.ENGLISH_LANG_CODE)
        FastSave.getInstance().saveString(APP_LANGUAGE, getAppLanguage())
    }
}

