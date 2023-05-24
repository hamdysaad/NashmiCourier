package com.mnasat.nashmi.courier.domain.notifyArriving.arrival

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.shgardi.basecore.data.OrderType
import javax.inject.Inject

class ArrivalToPackagePickup @Inject constructor(
    private val order: RunningOrdersResponse
) : BaseArrival() {
    override fun inRange(): Boolean {
        return isLocationInRange(order.dropOffLocation, generalConfig().distanceToPickupForNotify())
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

    override fun isFeatureOpened() = true

}