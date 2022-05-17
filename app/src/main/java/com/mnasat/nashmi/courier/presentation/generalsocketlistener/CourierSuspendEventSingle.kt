package com.mnasat.nashmi.courier.presentation.generalsocketlistener

import android.content.Intent
import androidx.lifecycle.asLiveData
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentication.CourierAuthenticationActivity
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivity

class CourierSuspendEventSingle(val courierSignalRService: CourierSignalRService, val auth: Auth) {


    init {
        courierSignalRService.isCourierSuspended.asLiveData().observeForever {
            onCourierSuspended(it)
        }
    }

    /* From socket or onCourierSuspended */
    private fun onCourierSuspended(isCourierSuspended : IsCourierSuspended?) {
        if (isCourierSuspended?.isSuspend == true) {
            val intent = Intent(NashmiApplication.context, PendingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            NashmiApplication.context.startActivity(intent)
        } else {
            if (auth.isLoggedIn()) {
                val intent = Intent(NashmiApplication.context, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                NashmiApplication.context.startActivity(intent)
            } else {
//                val intent = Intent(
//                    NashmiApplication.context,
//                    //CourierLoginWithPhoneActivity::class.java
//                    CourierAuthenticationActivity::class.java
//                )
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                NashmiApplication.context.startActivity(intent)
                CourierAuthenticationActivity.start(NashmiApplication.context, AuthScreenName.VerifyAccount)
            }
        }

    }

}