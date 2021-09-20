package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import org.koin.core.KoinComponent
import org.koin.core.inject


class LogoutUtils(val auth: Auth) : KoinComponent {

    val profilePref by inject<ProfilePref>()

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

            SignalRService.getInstance()?.stopSocket()
            profilePref.clear()
            //CommonPrefs.clear()
            CompleteProfilePrefs.clear()
        } catch (e: Exception) {

        }

        restartToActivity(NashmiApplication.context)
    }
}

