@file:Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")

package com.mnasat.nashmi.courier.data.local.prefrences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object UserSettingPrefs {
    private const val openChangePassword = "openChangePassword"

    private const val SHARED_PREF = "USER_SETTING"
    lateinit var sharedPreference: SharedPreferences


    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }


    fun isOpenChangePassword(): Boolean {
        return sharedPreference.getBoolean(openChangePassword, false)
    }

    fun setOpenChangePassword(isOpenChangePassword: Boolean) {
        UserSettingPrefs.sharedPreference.edit {
            putBoolean(
                openChangePassword,
                isOpenChangePassword
            )
        }
    }


    fun clear() {
        sharedPreference.edit().clear().apply()
    }
}