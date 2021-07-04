package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginActivity
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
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
            CompleteProfilePrefs.clear()
        } catch (e: Exception) {

        }

        restartToActivity(NashmiApplication.context)
    }
}

