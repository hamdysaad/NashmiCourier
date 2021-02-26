package com.mnasat.nashmi.courier

import android.location.Location
import base.shgardi.basestructure.huawei.location_handler.BaseLocationHandler
import base.shgardi.basestructure.huawei.location_handler.LocationPermissionHandler
import base.shgardi.basestructure.huawei.location_handler.UpdateLocationHandler

var baseHandler: BaseLocationHandler? = null

fun mRequestLocationUpdates(locationPermision: LocationPermissionHandler?,
                            onDenyCallback: (() -> Unit)?,
                            onSuccess: ((Location?) -> Unit)?) {
    if (baseHandler != null) {
        stopLocationUpdates()
        baseHandler = null
    }
    baseHandler = UpdateLocationHandler.requestUpdateLocation(locationPermision, onDenyCallback, onSuccess)
}

fun stopLocationUpdates() {
    baseHandler?.stopLocationUpdates()
}