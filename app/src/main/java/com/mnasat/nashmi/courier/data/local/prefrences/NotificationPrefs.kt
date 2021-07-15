@file:Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")

package com.mnasat.nashmi.courier.data.local.prefrences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object NotificationPrefs {
    private const val notificationType = "notificationType"
    private const val SHARED_PREF = "NOTIFICATION_STATE"
    lateinit var sharedPreference: SharedPreferences


    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun getNotificationType(): String {
        return sharedPreference.getString(notificationType, "")!!
    }

    fun setNotificationType(type: String) {
        sharedPreference.edit { putString(notificationType, type) }
    }

    fun hasNotification(): Boolean {
        return sharedPreference.contains(notificationType) && sharedPreference.getString(
            notificationType, "") != ""
    }

    fun clear() {
        sharedPreference.edit().clear().apply()
    }

    fun setParameter(parameter: String, compensationId: String?) {
        sharedPreference.edit { putString(parameter, compensationId) }
    }

    fun getParameter(notificationCompensationId: String): String {
        return sharedPreference.getString(notificationCompensationId, "")!!

    }
}