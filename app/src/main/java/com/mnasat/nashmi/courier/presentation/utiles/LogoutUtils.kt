package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import org.koin.core.KoinComponent
import org.koin.core.inject


class LogoutUtils(val auth: Auth) : KoinComponent {

    val profilePref by inject<ProfilePref>()
    val courierSignalRService by inject<CourierSignalRService>()

    @Synchronized
    fun logOut() {

        try {
            FastSave.getInstance().saveString(IS_FIRST_LOGIN, FALSE)
            auth.logout()
            logoutFromIntercom()
            FastSave.getInstance().saveString(IS_TOKEN_REFRESHED, "false")
            FastSave.getInstance().clearSession()

//            if (FirebaseAuth.getInstance().currentUser != null) {
//                FirebaseAuth.getInstance().signOut()
//                FirebaseApp.getInstance().delete()
//            }
            FCMManager.deleteFCMToken()

            courierSignalRService.stopSocket()
            profilePref.clear()
            //CommonPrefs.clear()
            CompleteProfilePrefs.clear()
        } catch (e: Exception) {

        }

        restartToActivity(NashmiApplication.context)
    }
}

