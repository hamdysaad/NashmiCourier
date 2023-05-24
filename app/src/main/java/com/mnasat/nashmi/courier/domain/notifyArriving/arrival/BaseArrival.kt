package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import android.location.Location
import app.shgardi.generalconfig.GeneralConfig
import app.shgardi.generalconfig.GeneralConfigSingle
import com.mnasat.nashmi.courier.domain.models.responses.PickupLocation
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.notifyArriving.ArrivingType
import com.mnasat.nashmi.courier.domain.notifyArriving.NotifyArrivalLog

abstract class BaseArrival {

//    @Inject
//    lateinit var lastLocationPref: LastLocationPref

//    @Inject
//    lateinit var generalConfig: GeneralConfigSingle

    private var lastUpdatedLocation: Location? = null

    protected abstract fun inRange(): Boolean

    protected abstract fun isValidOrderType(): Boolean

    protected abstract fun isValidOrderStatus(): Boolean

    protected abstract fun isUserNotified(): Boolean

    protected abstract fun isFeatureOpened(): Boolean


    private fun isArrivalConditionsAchieved() =
        inRange() && isValidOrderType() && isValidOrderStatus() && !isUserNotified() && isFeatureOpened()

    fun isArrived(): Boolean {
        logIsArrivedStatus()
        return isArrivalConditionsAchieved()
    }


    private fun logIsArrivedStatus() {
        NotifyArrivalLog.e(
            this::class.java.simpleName
                    + " [inRange-" + inRange()
                    + ", isValidOrderType-" + isValidOrderType()
                    + ", isValidOrderStatus-" + isValidOrderStatus()
                    + ", isFeatureOpened-" + isFeatureOpened()
                    + ", isUserNotified-" + isUserNotified()
                    + " --- TotalState " + isArrivalConditionsAchieved() + "]"
        )
    }


    fun location(location: Location?): BaseArrival {
        this.lastUpdatedLocation = location
        return this
    }

    protected fun generalConfig() = GeneralConfigSingle.instance ?: GeneralConfig()
    protected fun isLocationInRange(destination: PickupLocation?, range: Int): Boolean {
        destination ?: return false
        lastUpdatedLocation ?: return false
        val distance = FloatArray(2)
        Location.distanceBetween(
            destination.latitude,
            destination.longitude,
            lastUpdatedLocation?.latitude ?: return false,
            lastUpdatedLocation?.longitude ?: return false,
            distance
        )
        return distance[0] <= range
    }

    companion object {
        fun isOrderArrived(
            order: RunningOrdersResponse,
            location: Location?
        ): ArrivingType {

            if (ArrivalToPackagePickup(order).location(location).isArrived())
                return ArrivingType.ArrivingToPackagePickup

            if (ArrivalFor45Minutes(order).location(location).isArrived())
                return ArrivingType.ArrivingIn45minutes

            if (ArrivalToDropOff(order).location(location).isArrived())
                return ArrivingType.ArrivingToDropOff

            return ArrivingType.NotArriving
        }
    }
}
