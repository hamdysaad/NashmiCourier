package com.mnasat.nashmi.courier.utilis

import androidx.lifecycle.MutableLiveData
import android.content.Context
import android.content.SharedPreferences
import com.mnasat.nashmi.courier.data.User

class PrefsUtils {
    companion object {

        fun saveFCMToken(context:Context,token:String)
        {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("FCM", Context.MODE_PRIVATE)
            val editor = sharedPreference.edit()
            editor.apply()
            editor.putString("FCMToken", token)
            editor.commit()
        }

        fun getFCMToken(context:Context):String
        {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("FCM", Context.MODE_PRIVATE)
            return sharedPreference.getString("FCMToken", "")!!

        }
    }


}