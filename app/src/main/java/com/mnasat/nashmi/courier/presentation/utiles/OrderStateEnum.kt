package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import androidx.annotation.StringRes
import com.mnasat.nashmi.courier.R

enum class OrderStateEnum(val status: Int, @StringRes val resId: Int) {

    SUBMITTED(1, R.string.order_submit), ASSIGNING_DRIVER(
        2, R.string.order_assiging
    ),
    DriverAssigned(3, R.string.order_assigned), PICKUP(4, R.string.order_picking_up), DELIVERING(
        5, R.string.order_delivering
    ),
    DELIVERED(6, R.string.order_delivered), Canceled(7, R.string.order_cancelled), NoDriverFound(
        8, R.string.order_no_driver_found
    ),
    CanceledBySystem(9, R.string.order_cancelled_by_system);

    companion object {
        private val map = values().associateBy(OrderStateEnum::status)
        fun fromStatus(type: Int) = map[type]


        fun getHistoryOrderStatus(context: Context, status: Int?): String {
            return when (status) {
                DELIVERED.status -> context.getString(R.string.history_order_status_suscessfull)
                CanceledBySystem.status -> context.getString(R.string.history_order_status_failed)
                else -> context.getString(R.string.history_order_status_incomplete)
            }
        }

        fun getHistoryOrderStatus(status: Int): Int {
            return when (status) {
                DELIVERED.status -> R.string.history_order_status_suscessfull
                CanceledBySystem.status -> R.string.history_order_status_failed
                else -> R.string.history_order_status_incomplete
            }
        }

    }
}