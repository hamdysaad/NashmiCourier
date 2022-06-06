package com.mnasat.nashmi.courier.presentation.generalsocketlistener

import android.content.Intent
import androidx.lifecycle.asLiveData
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.suspention.TempSuspendedActivity
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
import com.mnasat.nashmi.courier.presentation.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.socket.CourierSocket

class CourierSuspendEventSingle(val courierSignalRService: CourierSocket, val auth: Auth) {


    init {
        courierSignalRService.isCourierSuspended.asLiveData().observeForever {
            onCourierSuspended(it)
        }
    }

    /* From socket or onCourierSuspended */
    private fun onCourierSuspended(isCourierSuspended: IsCourierSuspended?) {
        //We will handle the suspension data from push notification only
    }

}