package com.mnasat.nashmi.courier.presentation.generalsocketlistener

import androidx.lifecycle.asLiveData
import base.shgardi.basestructure.app_base.auth.Auth
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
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