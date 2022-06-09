package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.domain.usecaes.socket.SocketConnectionUseCase
import base.shgardi.basestructure.intercom.logoutFromIntercom
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import org.koin.core.KoinComponent
import org.koin.core.inject
import javax.inject.Inject


class LogoutUtils @Inject constructor(val auth: ShgardiAuthenticate) : KoinComponent {

    val profilePref by inject<ProfilePref>()
    val socketConnectionUseCase by inject<SocketConnectionUseCase>()

    @Synchronized
    fun logOut() {
        try {
            FastSave.getInstance().saveString(IS_FIRST_LOGIN, FALSE)
            auth.logout()
            logoutFromIntercom()
            FastSave.getInstance().saveString(IS_TOKEN_REFRESHED, "false")
            FastSave.getInstance().clearSession()


            FCMManager.deleteFCMToken()

            socketConnectionUseCase.disConnect()
            profilePref.clear()
            //CommonPrefs.clear()

        } catch (e: Exception) {

        }

        restartToActivity(NashmiApplication.context)
    }
}

