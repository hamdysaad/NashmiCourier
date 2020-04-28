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

            user.numberWithoutCountryCode = sharedPreference.getString("numberWithoutCountryCode", "")!!
            user.countryCode = sharedPreference.getInt("countryCode", 0)
            user.phoneNumber = sharedPreference.getString("phoneNumber", "")!!
            user.verified = sharedPreference.getBoolean("verified", false)
            user.enteredPassword = sharedPreference.getBoolean("enteredPassword", false)
            user.hasPassword = sharedPreference.getBoolean("hasPassword", false)
            user.isChangingPhone = sharedPreference.getBoolean("isChangingPhone", false)
            user.isForgetPassword = sharedPreference.getBoolean("isForgetPassword", false)
            user.isActivated = sharedPreference.getBoolean("isActivated", false)
            user.isSuspended = sharedPreference.getBoolean("isSuspended", false)
            user.isComplete = sharedPreference.getBoolean("isComplete", false)
            user.updateProfile = sharedPreference.getBoolean("updateProfile", false)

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

            editor.putInt("countryCode", user.countryCode)
            editor.putString("numberWithoutCountryCode", user.numberWithoutCountryCode)
            editor.putString("phoneNumber", user.phoneNumber)

            editor.putBoolean("verified", user.verified)
            editor.putBoolean("enteredPassword", user.enteredPassword)
            editor.putBoolean("hasPassword", user.hasPassword)
            editor.putBoolean("isChangingPhone", user.isChangingPhone)
            editor.putBoolean("isForgetPassword", user.isForgetPassword)
            editor.putBoolean("updateProfile", user.updateProfile)

            editor.putBoolean("isComplete", user.isComplete)
            editor.putBoolean("isActivated", user.isActivated)
            editor.putBoolean("isSuspended", user.isSuspended)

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