@file:Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

private const val tutorialState = "tutorialState"
private const val mainActivityCount = "introState"
private const val SHARED_PREF = "NASHMI_STATE"
var sharedPreference: SharedPreferences? = null

object MyPrefs {

    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun getTutorialState(): String? {
        return sharedPreference?.getString(tutorialState, "")
    }

    fun setTutorialState(type: String) {
        sharedPreference?.edit { putString(tutorialState, type) }
    }

    fun getMainState(): Int? {
        return sharedPreference?.getInt(mainActivityCount, 0)
    }

    fun setMainState(type: Int) {
        sharedPreference?.edit { putInt(mainActivityCount, type) }
    }

    fun clear() {
        sharedPreference?.edit()?.clear()?.apply()
    }

}