package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.content.SharedPreferences


class ServiceUtils {


    companion object{
        fun setStopService(stopService: Boolean, context: Context) {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("SERVICE_INFO", Context.MODE_PRIVATE)
            val editor = sharedPreference.edit()
            editor.apply()
            editor.putBoolean("stopService", stopService)
            editor.commit()
        }

        fun getStopService(context: Context): Boolean {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("SERVICE_INFO", Context.MODE_PRIVATE)
            return sharedPreference.getBoolean("stopService", false)
        }
    }


}