package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.shgardi.basecore.data.OrderType

class ArrivalToDropOff(private val order: RunningOrdersResponse) : BaseArrival() {
    override fun inRange(): Boolean {
        return true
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
}