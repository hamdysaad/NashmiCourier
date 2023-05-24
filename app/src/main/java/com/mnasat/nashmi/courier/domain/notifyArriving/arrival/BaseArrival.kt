package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import android.location.Location
import app.shgardi.generalconfig.GeneralConfig
import app.shgardi.generalconfig.GeneralConfigSingle
import com.mnasat.nashmi.courier.data.location.LastLocationPref
import com.mnasat.nashmi.courier.domain.models.responses.PickupLocation
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.notifyArriving.ArrivingType
import com.shgardi.shgardimap.ShgardiMapLatLng
import javax.inject.Inject

abstract class BaseArrival {

//    @Inject
//    lateinit var lastLocationPref: LastLocationPref

//    @Inject
//    lateinit var generalConfig: GeneralConfigSingle

    protected abstract fun inRange(): Boolean

    protected abstract fun isValidOrderType(): Boolean

    protected abstract fun isValidOrderStatus(): Boolean

    protected abstract fun isUserNotified(): Boolean

    protected abstract fun isFeatureOpened(): Boolean


    open fun isArrived() =
        inRange() && isValidOrderType() && isValidOrderStatus() && !isUserNotified() && isFeatureOpened()

    private fun currentLocation() = ShgardiMapLatLng()
    protected fun generalConfig() = GeneralConfigSingle.instance ?: GeneralConfig()
    protected fun isLocationInRange(location: PickupLocation?, range: Int): Boolean {
        location ?: return false
        val distance = FloatArray(2)
        Location.distanceBetween(
            location.latitude,
            location.longitude,
            currentLocation().latitude,
            currentLocation().longitude, distance
        )
        return distance[0] <= range
    }

    companion object {
        fun isOrderArrived(order: RunningOrdersResponse): ArrivingType {

            if (ArrivalToPackagePickup(order).isArrived())
                return ArrivingType.ArrivingToPackagePickup

            if (ArrivalFor45Minutes(order).isArrived())
                return ArrivingType.ArrivingIn45minutes

            if (ArrivalToDropOff(order).isArrived())
                return ArrivingType.ArrivingToDropOff

            return ArrivingType.NotArriving
        }
    }
}
