package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.shgardi.basecore.data.OrderType

class ArrivalFor45Minutes(private val order: RunningOrdersResponse) : BaseArrival() {
    override fun inRange(): Boolean {
        return true
    }

    override fun isValidOrderType(): Boolean {
        return order.orderType == OrderType.FOOD
    }

    override fun isValidOrderStatus(): Boolean {
        return order.orderStatus == OrderStatus.DELIVERING
    }

    override fun isUserNotified(): Boolean {
        return order.isNotifyArrivingToDropFor45minutes ?: false
    }
}