package base.shgardi.basestructure.huawei.location_handler

import android.location.Location
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.location.LocationCallback

class AppFusedCurrentLocationGmsUpdateLocation(
    locationResolveForResult: LocationResolveForResult,
    locationPermissionHandler: LocationPermissionHandler) : AppFusedCurrentLocationGmsLocation(locationResolveForResult , locationPermissionHandler) {


    override fun onRequestUpdatesSuccess(param: LocationCallback) {}

    override fun getLastLocationFromProvider() {
        requestUpdateLocation()
    }

    override fun onSetLocationSuccess(location: Location?) {
        listeners.forEach {
            if (location == null)
                it.onError()
            else
                it.onSuccess(location)
        }
    }

//    override fun setError() {
//        val resource = Resource.error(null, null)
//        this.resource = resource
//        while (listeners.isNotEmpty())
//            listeners.peek()?.onError()
//    }
}