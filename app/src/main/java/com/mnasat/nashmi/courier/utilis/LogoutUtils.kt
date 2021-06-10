package com.mnasat.nashmi.courier.utilis

import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import org.koin.core.KoinComponent
import org.koin.core.inject


class LogoutUtils(val auth: Auth) : KoinComponent {

    val profilePref by inject<ProfilePref>()

    @Synchronized
    fun logOut() {

        auth.logout()
        logoutFromIntercom()
        FastSave.getInstance().saveString(IS_TOKEN_REFRESHED, "false")
        FastSave.getInstance().clearSession()
        FirebaseAuth.getInstance().signOut()

        SignalRService.getInstance()?.stopSocket()
        try {
            profilePref.clear()
            CompleteProfilePrefs.clear()
        } catch (e: Exception) {
            
        }

        NashmiApplication.instance?.baseContext?.let { restartToActivity(it) }
    }
}

