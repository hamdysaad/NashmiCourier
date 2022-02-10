@file:Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")

package com.mnasat.nashmi.courier.data.local.prefrences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem

object UserSettingPrefs {
    private const val openChangePassword = "openChangePassword"
    private const val viewRewardItem = "viewRewardItem"

    private const val SHARED_PREF = "USER_SETTING"
    private const val REWARD_UNREAD_SET = "REWARD_UNREAD_SET"
    lateinit var sharedPreference: SharedPreferences


    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }


    fun isOpenChangePassword(): Boolean {
        return sharedPreference.getBoolean(openChangePassword, false)
    }

    fun setOpenChangePassword(isOpenChangePassword: Boolean) {
        sharedPreference.edit {
            putBoolean(
                openChangePassword,
                isOpenChangePassword
            )
        }
    }

    fun setNewRewardItem(reward: CourierRewardItem?) :Boolean{

        val currentSet : ArrayList<String?>? =
            sharedPreference.getStringSet(REWARD_UNREAD_SET, emptySet())?.toMutableList() as ArrayList<String?>?
        if (currentSet?.contains(reward?.id.plus(reward?.status)) == true)
            return true

        currentSet?.add(reward?.id.plus(reward?.status))
        sharedPreference.edit {
            putStringSet(
                REWARD_UNREAD_SET,
                currentSet?.toSet()
            ).apply()
        }
        return false
    }



    fun clear() {
        sharedPreference.edit().clear().apply()
    }
}