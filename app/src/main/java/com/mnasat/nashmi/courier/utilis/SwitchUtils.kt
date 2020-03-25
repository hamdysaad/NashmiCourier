package com.mnasat.nashmi.courier.utilis

import android.content.Context
import android.content.SharedPreferences
import com.mnasat.nashmi.courier.data.User

class SwitchUtils {
    companion object{
        fun isSwitchConnected(context: Context): Boolean {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("SWITCH_STATUS", Context.MODE_PRIVATE)
            return sharedPreference.getBoolean("SWITCH_STATUS", false)!!
        }

        fun setSwitchConnected(context: Context, isConnected: Boolean) {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("SWITCH_STATUS", Context.MODE_PRIVATE)
            val editor = sharedPreference.edit()
            editor.apply()
            editor.putBoolean("SWITCH_STATUS", isConnected)
            editor.commit()
        }
    }
}