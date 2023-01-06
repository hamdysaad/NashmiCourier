package base.shgardi.basestructure.huawei.location_handler

import android.annotation.SuppressLint

open class AppFusedHmsLocation(
    locationResolveForResult: LocationResolveForResult,
    locationPermissionHandler: LocationPermissionHandler,
) : AppFusedCurrentLocationHmsLocation(locationResolveForResult , locationPermissionHandler) {

    @SuppressLint("MissingPermission")
    override fun getLastLocationFromProvider() {
        requestUpdateLocation()
    }

}