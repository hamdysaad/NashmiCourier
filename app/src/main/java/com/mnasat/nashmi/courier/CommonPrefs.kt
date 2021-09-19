package com.mnasat.nashmi.courier

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object CommonPrefs {
    private const val SHARED_PREF = "commonPrefs"
    private const val SLOGAN = "slogan"
    lateinit var sharedPreference: SharedPreferences
    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun getSlogan(): String? =
        sharedPreference.getString(SLOGAN, "وصل بدون عمولة كل قیمة التوصیل لك")

    fun setSlogan(slogan: String?) = sharedPreference.edit {
        putString(SLOGAN, slogan)
    }

    fun clear() = sharedPreference.edit().clear().apply()
}