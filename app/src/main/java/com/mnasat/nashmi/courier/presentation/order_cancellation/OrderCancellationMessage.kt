package com.mnasat.nashmi.courier.presentation.order_cancellation

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus

class OrderCancellationMessage {

    fun getCancelMessage(state : OrderCancellationStatus?) =  when(state){
        is OrderCancellationStatus.OrderDismissed, is OrderCancellationStatus.RemoveOrderFromQueue -> R.string.order_assigned_to_another_driver
        is OrderCancellationStatus.StoreOrderCancelled-> R.string.order_canceled_from_store
        is OrderCancellationStatus.ClosedBySystem-> R.string.order_cancelled_by_system
        is OrderCancellationStatus.DriverChanged-> R.string.driver_changed
        is OrderCancellationStatus.OrderReasigned-> R.string.order_reassigned_by_support
        else -> R.string.order_cancelled
    }

}