package com.mnasat.nashmi.courier.data.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class DriverStatusResponse : AppBaseResponse() {

    val response: DriverStatus? = null

    class DriverStatus {
        var isOnline: Boolean? = null
        var latitude: Double? = null
        var longitude: Double? = null
    }
}
