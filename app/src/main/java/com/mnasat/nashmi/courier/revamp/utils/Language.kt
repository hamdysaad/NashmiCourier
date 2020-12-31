package com.mnasat.nashmi.courier.revamp.utils

import android.content.Context
import base.shgardi.basestructure.localization.LocaleHelper

object Language {

    @JvmStatic
    fun getLang(context: Context?): LanguageEnum {
        return when( LocaleHelper.getLanguage(context)){
            LanguageEnum.ENGLISH.lang -> LanguageEnum.ENGLISH
            LanguageEnum.ARABIC.lang -> LanguageEnum.ARABIC

            else -> LanguageEnum.ENGLISH
        }
    }

    @JvmStatic
    fun getLang(): LanguageEnum? {
        return when( LocaleHelper.getLanguage()){
            LanguageEnum.ENGLISH.lang -> LanguageEnum.ENGLISH
            LanguageEnum.ARABIC.lang -> LanguageEnum.ARABIC
            else -> LanguageEnum.ENGLISH
        }
    }

    @JvmStatic
    fun changeLang(context: Context? , lang : String) {
        LocaleHelper.setLocale(context , lang)
    }

    fun refreshLang(context: Context?) {
        LocaleHelper.setLocale(context , getLang(context).lang)
    }
}


enum class LanguageEnum(val lang : String ,val  display : String){

    ENGLISH("en" , "English"),
    ARABIC("ar" , "العربية"),
}