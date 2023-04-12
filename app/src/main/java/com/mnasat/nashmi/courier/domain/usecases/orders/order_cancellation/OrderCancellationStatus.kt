package com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation

sealed class OrderCancellationStatus(val orderId : String?) {

    class OrderDismissed(orderId : String?) : OrderCancellationStatus(orderId)
    class RemoveOrderFromQueue(orderId : String?) : OrderCancellationStatus(orderId)
    class DriverChanged(orderId : String?) : OrderCancellationStatus(orderId)
    class OrderReasigned(orderId : String?) : OrderCancellationStatus(orderId)
    class StoreOrderCancelled(orderId : String?) : OrderCancellationStatus(orderId)
    class OrderCancelled(orderId : String?) : OrderCancellationStatus(orderId)
    class ClosedBySystem(orderId : String?) : OrderCancellationStatus(orderId)
    class OrderDeclined(orderId : String?) : OrderCancellationStatus(orderId)
    class OrderReassignRequestApproved(orderId : String?) : OrderCancellationStatus(orderId)


}