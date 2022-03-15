package com.mnasat.nashmi.courier.presentation.utiles

import androidx.annotation.StringRes
import com.mnasat.nashmi.courier.R

enum class OrderStateEnum(val status: Int, @StringRes val resId: Int) {

    SUBMITTED(1, R.string.order_submit),
    ASSIGNING_DRIVER(2, R.string.order_assiging),
    DriverAssigned(3, R.string.order_assigned),
    PICKUP(4, R.string.order_picking_up),
    DELIVERING(5, R.string.order_delivering),
    DELIVERED(6, R.string.order_delivered),
    Canceled(7, R.string.order_canceled),
    NoDriverFound(8, R.string.order_no_driver_found),
    CanceledBySystem(9, R.string.order_cancelled_by_system);

    companion object {
        private val map = OrderStateEnum.values().associateBy(OrderStateEnum::status)
        fun fromStatus(type: Int) = map[type]
    }
}