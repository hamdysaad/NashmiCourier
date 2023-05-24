package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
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
        return order.isNotifyArrivingToDropOff ?: false
    }

    override fun isFeatureOpened() = true

}