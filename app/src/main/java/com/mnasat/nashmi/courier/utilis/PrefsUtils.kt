package com.mnasat.nashmi.courier.utilis

import androidx.lifecycle.MutableLiveData
import android.content.Context
import android.content.SharedPreferences
import com.mnasat.nashmi.courier.data.User

class PrefsUtils {
    companion object {
        val user: User = User()
        val profilePicturePath = MutableLiveData<String>()


        fun getUserInfo(context: Context): User {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("USER_INFO", Context.MODE_PRIVATE)


            user.token = sharedPreference.getString("UserToken", "")!!
            user.name = sharedPreference.getString("UserName", "")!!
            user.email = sharedPreference.getString("UserEmail", "")!!
            user.gender = sharedPreference.getString("UserGender", "")!!
            user.imgLocalPath = sharedPreference.getString("UserImgLocalPath", "")!!
            user.profilePictureUrl = sharedPreference.getString("UserProfilePictureUrl", "")!!
            user.profilePicturePath = sharedPreference.getString("UserprofilePicturePath", "")!!

            return user
        }

        fun setUserInfo(user: User, context: Context) {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("USER_INFO", Context.MODE_PRIVATE)
            val editor = sharedPreference.edit()
            editor.apply()
            editor.putString("UserToken", getTokenFromsharedPreference(context))
            editor.putString("UserName", user.name)
            editor.putString("UserEmail", user.email)
            editor.putString("UserGender", user.gender)
            editor.putString("UserImgLocalPath", user.imgLocalPath)
            editor.putString("UserProfilePictureUrl", user.profilePictureUrl)
            editor.putString("UserprofilePicturePath", user.profilePicturePath)
            editor.commit()

            profilePicturePath.value = user.profilePicturePath
        }


        //check if user Logged in
        fun hasToken(context: Context): Boolean {
            val sharedPreference: SharedPreferences = context.getSharedPreferences("USER_INFO", Context.MODE_PRIVATE)
            return sharedPreference.getString("UserToken", "") != ""
        }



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