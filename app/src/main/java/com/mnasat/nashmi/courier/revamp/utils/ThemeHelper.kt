package com.mnasat.nashmi.courier.revamp.utils

import android.content.Context
import base.shgardi.basestructure.base.BasePreferenceStorage


enum class Theme{
    DARK,
    LIGHT
}

object ThemeHelper {

    private val SELECTED_THEME = "Theme.Helper.Selected.theme"



    fun ChangeTheme(context: Context, theme: Theme?) {
        persist(context, theme)
    }

    fun getCurrenttTheme(context: Context): Theme? {
        return getPersistedData(context)
    }

    private fun getPersistedData(context: Context): Theme {

        val preferences = BasePreferenceStorage(context)
        return when(preferences.getString(SELECTED_THEME, Theme.LIGHT.name)){
            Theme.DARK.name -> Theme.DARK
            Theme.LIGHT.name -> Theme.LIGHT
            else -> Theme.LIGHT
        }
    }

    private fun persist(context: Context, theme: Theme?) {
        val preferences = BasePreferenceStorage(context)
        preferences.putString(SELECTED_THEME, theme?.name)
    }


}