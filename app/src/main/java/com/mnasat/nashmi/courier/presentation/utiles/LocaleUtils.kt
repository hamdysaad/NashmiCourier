package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import base.shgardi.basestructure.localization.LocaleHelper.setLocale

/**
 * This class is used to change your application locale and persist this change for the next time
 * that your app is going to be used.
 *
 *
 * You can also change the locale of your application on the fly by using the setLocale method.
 *
 *
 * Created by gunhansancar on 07/10/15.
 */
object LocaleUtils {
    var ARABIC_LANG_CODE = "ar"
    var ENGLISH_LANG_CODE = "en"
    fun setLocale(context: Context?, language: String?): Context? {
        return setLocale(context, language!!, AppCompatDelegate.getDefaultNightMode())
    }
}