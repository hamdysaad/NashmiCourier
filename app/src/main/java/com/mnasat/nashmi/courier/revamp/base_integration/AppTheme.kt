package com.mnasat.nashmi.courier.revamp.base_integration

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import base.shgardi.basestructure.base.BasePreferenceStorage


enum class AppTheme{
    DARK,
    LIGHT,
    AUTO
}

object AppThemeHelper {

    private val SELECTED_THEME = "Theme.Helper.Selected.theme"


    private fun applyTheme(context: AppCompatActivity, theme: AppTheme?) {
        when (theme) {
            AppTheme.DARK -> context.delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_YES
            AppTheme.LIGHT -> context.delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_NO
            else -> context.delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
    }

    fun ChangeTheme(context: AppCompatActivity, theme: AppTheme?) {
        persist(context, theme)
        applyTheme(context , theme)

    }

    fun getCurrenttTheme(context: Context): AppTheme? {
        return getPersistedData(
            context
        )
    }

    private fun getPersistedData(context: Context): AppTheme {

        val preferences = BasePreferenceStorage(context)
        return when(preferences.getString(SELECTED_THEME, AppTheme.DARK.name)){
            AppTheme.DARK.name -> AppTheme.DARK
            AppTheme.LIGHT.name -> AppTheme.LIGHT
            else -> AppTheme.AUTO
        }
    }

    private fun persist(context: Context, theme: AppTheme?) {
        val preferences = BasePreferenceStorage(context)
        preferences.putString(SELECTED_THEME, theme?.name)
    }

    fun initiateTheme(activity : AppCompatActivity) {
        ChangeTheme(activity , getCurrenttTheme(activity))
    }


}