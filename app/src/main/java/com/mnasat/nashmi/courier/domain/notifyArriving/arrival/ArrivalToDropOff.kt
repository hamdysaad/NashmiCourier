package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.models.OrderType
import javax.inject.Inject

class ArrivalToDropOff @Inject constructor(
    private val order: RunningOrdersResponse
) : BaseArrival() {
    override fun inRange(): Boolean {
        return isLocationInRange(order.dropOffLocation, generalConfig().distanceToDropForNotify())
    }

    override fun isValidOrderType(): Boolean {
        return true
    }

    override fun isValidOrderStatus(): Boolean {
        return order.orderStatus == OrderStatus.DELIVERING
    }

    override fun isUserNotified(): Boolean {
        return order.isNotifyArrivingToDropOff ?: true
    }

    override fun isFeatureOpened(): Boolean {
        if (generalConfig().within45minutesFeature == true && order.orderType == OrderType.FOOD)
            return false

        return true
    }

}