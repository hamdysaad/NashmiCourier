package com.mnasat.nashmi.courier.presentation.authentication

import android.content.Context
import android.content.SharedPreferences

//TODO to be refactored (I really don't know why we use this class)
object CompleteProfilePrefs {
    private const val SHARED_PREF = "completeProfilePrefs"
    lateinit var sharedPreference: SharedPreferences

    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun saveStatus(status: LoginStatus) {
        val editor = sharedPreference.edit()
        editor.apply()
        editor.putBoolean("isFirstLogin", status.isFirstLogin)
        editor.putBoolean("isSeen", status.isSeen)
        editor.commit()
    }

    fun getStatus(): LoginStatus {
        return LoginStatus(
            isSeen = sharedPreference.getBoolean("isSeen", false),
            isFirstLogin = sharedPreference.getBoolean("isFirstLogin", false)
        )
    }

    fun clear() {
        sharedPreference.edit().clear().apply()
    }

     class LoginStatus(var isFirstLogin: Boolean = false, var isSeen: Boolean = false)

}