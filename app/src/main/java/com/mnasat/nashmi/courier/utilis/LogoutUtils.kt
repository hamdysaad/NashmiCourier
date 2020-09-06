package com.mnasat.nashmi.courier.utilis

import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication


class LogoutUtils(val auth : Auth){


    @Synchronized
    fun logOut() {

        auth.logout()

        FastSave.getInstance().saveString(IS_TOKEN_REFRESHED, "false")
        FastSave.getInstance().clearSession()
        FirebaseAuth.getInstance().signOut()

        SignalRService.getInstance()?.stopSocket()

        NashmiApplication.instance?.baseContext?.let { restartToActivity(it) }
    }
}

