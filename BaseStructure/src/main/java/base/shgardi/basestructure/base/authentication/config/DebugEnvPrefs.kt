package base.shgardi.basestructure.base.authentication.config

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import base.shgardi.basestructure.App
import base.shgardi.basestructure.base.FlavorType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DebugEnvPrefs @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val FLAVOR_TYPE_PREF = "flavor_type_pref"
        private const val SHARED_PREF = "DEBUG_ENV_PREF"
    }

    fun getDefaultEnv(): Int {
        return (context.applicationContext as App).getBuildType().value
    }

    var sharedPreference: SharedPreferences =
        context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)


    fun getFlavorEnv(): Int {
        return sharedPreference.getInt(FLAVOR_TYPE_PREF, getDefaultEnv())
    }

    fun setDebugEnv(env: Int) {
        sharedPreference.edit(commit = true) {
            putInt(FLAVOR_TYPE_PREF, env)
        }
    }

    fun clear() {
        sharedPreference.edit()?.clear()?.apply()
    }

    fun getFlavorName(): String {
        return when (getFlavorEnv()) {
            FlavorType.DEV.value -> "Dev"
            FlavorType.STAGING.value -> "Stage"
            FlavorType.PROD.value -> "Live"
            else -> "Unknown"
        }
    }


}