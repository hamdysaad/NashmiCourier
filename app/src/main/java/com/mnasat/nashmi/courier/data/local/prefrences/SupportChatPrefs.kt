@file:Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")

package com.mnasat.nashmi.courier.data.local.prefrences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object SupportChatPrefs {
    private const val notificationSessionId = "notificationSessionId"
    private const val launchFromNotification = "launchFromNotification"
    private const val openedSessionId = "openedSessionId"
    private const val floatingButtonCounter = "floatingButtonCounter"
    private const val SHARED_PREF = "chatSupport"
    lateinit var sharedPreference: SharedPreferences


    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun getSessionId(): String? {
        return sharedPreference.getString(notificationSessionId, "")
    }

    fun getFloatingButtonCounter(): Int {
        return sharedPreference.getInt(floatingButtonCounter, 0)
    }

    fun getOpenedSessionId(): String? {
        return sharedPreference.getString(openedSessionId, "")
    }

    fun isLaunchFromNotification(): Boolean {
        return sharedPreference.getBoolean(launchFromNotification, false)
    }

    fun setLaunchFromNotification(isLaunchFromNotification: Boolean) {
        sharedPreference.edit { putBoolean(launchFromNotification, isLaunchFromNotification) }
    }

    fun setSessionId(type: String) {
        sharedPreference.edit { putString(notificationSessionId, type) }
    }

    fun setFloatingButtonCounter(count: Int) {
        sharedPreference.edit { putInt(floatingButtonCounter, count) }
    }

    fun setOpenedSessionId(id: String) {
        sharedPreference.edit(commit = true) { putString(openedSessionId, id) }
    }

    fun hasSessionId(): Boolean {
        return sharedPreference.contains(notificationSessionId) && sharedPreference.getString(
            notificationSessionId, ""
        ) != ""
    }

    fun hasOpenedSessionId(): Boolean {
        return sharedPreference.contains(openedSessionId) && sharedPreference.getString(
            openedSessionId, ""
        ) != ""
    }

    fun clear() {
        sharedPreference.edit().clear().apply()
    }
}