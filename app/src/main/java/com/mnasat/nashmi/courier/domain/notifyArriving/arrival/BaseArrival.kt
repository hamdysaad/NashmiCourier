package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.notifyArriving.ArrivingType

abstract class BaseArrival {

    protected abstract fun inRange(): Boolean

    protected abstract fun isValidOrderType(): Boolean

    protected abstract fun isValidOrderStatus(): Boolean

    protected abstract fun isUserNotified(): Boolean

    fun isArrived() = inRange() && isValidOrderType() && isValidOrderStatus() && !isUserNotified()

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
