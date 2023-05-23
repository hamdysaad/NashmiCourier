package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.shgardi.basecore.data.OrderType

class ArrivalToPackagePickup(private val order: RunningOrdersResponse) : BaseArrival() {
    override fun inRange(): Boolean {
        return true
    }

    override fun isValidOrderType(): Boolean {
        return order.orderType == OrderType.PACKAGE
    }

    override fun isValidOrderStatus(): Boolean {
        return order.orderStatus == OrderStatus.DRIVER_ASSIGNED
    }

    override fun isUserNotified(): Boolean {
        return order.isNotifyArrivingToPackagePickup ?: false
    }
}