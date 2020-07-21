package base.shgardi.basestructure.base

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate


enum class Theme{
    DARK,
    LIGHT,
    AUTO
}

object ThemeHelper {

    private val SELECTED_THEME = "Theme.Helper.Selected.theme"


    private fun applyTheme(context: AppCompatActivity, theme: Theme?) {
        when (theme) {
            Theme.DARK -> context.delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_YES
            Theme.LIGHT -> context.delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_NO
            else -> context.delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
    }

    fun ChangeTheme(context: AppCompatActivity, theme: Theme?) {
        persist(context, theme)
        applyTheme(context , theme)

    }

    fun getCurrenttTheme(context: Context): Theme? {
        return getPersistedData(
            context
        )
    }

    private fun getPersistedData(context: Context): Theme {

        val preferences = BasePreferenceStorage(context)
        return when(preferences.getString(SELECTED_THEME, Theme.DARK.name)){
            Theme.DARK.name -> Theme.DARK
            Theme.LIGHT.name -> Theme.LIGHT
            else -> Theme.AUTO
        }
    }

    private fun persist(context: Context, theme: Theme?) {
        val preferences = BasePreferenceStorage(context)
        preferences.putString(SELECTED_THEME, theme?.name)
    }

    fun initiateTheme(activity : AppCompatActivity) {
        ChangeTheme(activity , getCurrenttTheme(activity))
    }

}