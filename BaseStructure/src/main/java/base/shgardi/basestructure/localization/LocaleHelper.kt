package base.shgardi.basestructure.localization

import android.annotation.TargetApi
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import base.shgardi.basestructure.base.BasePreferenceStorage
import java.util.*

object LocaleHelper {
    private const val SELECTED_LANGUAGE = "Locale.Helper.Selected.Language"
    @JvmStatic
    fun onAttach(context: Context?): Context? {
        val lang = getPersistedData(context, Locale.getDefault().language)
        return setLocale(context, lang)
    }

    @JvmStatic
    fun onAttach(context: Context?, defaultLanguage: String): Context? {
        val lang = getPersistedData(context, defaultLanguage)
        return setLocale(context, lang)
    }


    @JvmStatic
    fun getLanguage(context: Context? = null): String? {
        context ?: return Locale.getDefault().language
        return getPersistedData(context, Locale.getDefault().language)
    }


    @JvmStatic
    val language: String
        get() = Locale.getDefault().language

    @JvmStatic
    fun setLocale(context: Context?, language: String): Context? {
        persist(context, language)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            updateResources(context, language)
        } else updateResourcesLegacy(context, language)
    }

    private fun getPersistedData(context: Context?, defaultLanguage: String): String {
        val preferences = BasePreferenceStorage(context)
        return preferences.getString(SELECTED_LANGUAGE, defaultLanguage) ?: defaultLanguage
    }

    private fun persist(context: Context?, language: String?) {
        val preferences = BasePreferenceStorage(context)
        preferences.putString(SELECTED_LANGUAGE, language)
    }

    @TargetApi(Build.VERSION_CODES.N)
    private fun updateResources(context: Context?, language: String): Context? {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val configuration = Configuration()
        configuration.setLocale(locale)
        configuration.uiMode =
            context?.resources?.configuration?.uiMode ?: Configuration.UI_MODE_NIGHT_UNDEFINED
        configuration.setLayoutDirection(locale)
        return context?.createConfigurationContext(configuration)
    }

    @Suppress("DEPRECATION")
    private fun updateResourcesLegacy(context: Context?, language: String): Context? {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val resources = context?.resources
        val configuration = Configuration()
        configuration.locale = locale
        configuration.uiMode =
            context?.resources?.configuration?.uiMode ?: Configuration.UI_MODE_NIGHT_UNDEFINED
        configuration.setLayoutDirection(locale)
        resources?.updateConfiguration(configuration, resources.displayMetrics)
        return context
    }

    @JvmStatic
    fun isArabic(context: Context?): Boolean {
        return getLanguage(context).equals("ar", ignoreCase = true)
    }
}