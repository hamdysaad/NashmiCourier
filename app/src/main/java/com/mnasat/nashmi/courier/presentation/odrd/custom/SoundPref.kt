package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object SoundPref {
    var sharedPreference: SharedPreferences? = null
    private const val SHARED_PREF = "NAV_SOUND_STATE"
    private const val IS_ACTIVE = "isActive"

    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun save(isActive: Boolean) {
        sharedPreference?.edit { putBoolean(IS_ACTIVE, isActive) }
    }

    fun read(): Boolean {
        return sharedPreference?.getBoolean(IS_ACTIVE, true) ?: true
    }

    fun clear() {
        sharedPreference?.edit()?.clear()?.apply()
    }


}