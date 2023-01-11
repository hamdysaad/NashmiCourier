package base.shgardi.basestructure.utils

import android.content.Context
import android.content.SharedPreferences

object FCMSharedPrefs {
    private const val SHARED_PREF = "FCM_PREFS"
    var sharedPreference: SharedPreferences? = null

    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun saveFCM(fcm: String?) {
        sharedPreference?.edit()?.apply {
            apply()
            putString("FCM", fcm)
            commit()
        }
    }

    fun clear() {
        sharedPreference?.edit()?.apply {
            clear()
            apply()
            commit()
        }
    }

    fun getFcm() = sharedPreference?.getString("FCM", "")

}