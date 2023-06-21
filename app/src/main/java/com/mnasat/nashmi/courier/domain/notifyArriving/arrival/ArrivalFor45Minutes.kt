package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.shgardi.basecore.data.OrderType
import javax.inject.Inject

class ArrivalFor45Minutes @Inject constructor(
    private val order: RunningOrdersResponse,
) : BaseArrival() {
    override fun inRange(): Boolean {
        return isLocationInRange(
            order.dropOffLocation,
            generalConfig().distanceToDropFor45minutesNotify()
        )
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

    override fun isFeatureOpened() = generalConfig().within45minutesFeature ?: false
}