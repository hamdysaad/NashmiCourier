package com.mnasat.nashmi.courier.socket

import com.example.shgardilogger.presentation.socket.SocketLogger
import com.example.shgardilogger.presentation.socket.SocketLoggerImpl
import com.mnasat.nashmi.courier.clean.domain.useCases.base.signalr.enums.SocketMethodListener
import com.shgardi.socket.BaseSocket


class CourierSocket private constructor(socketHandler: SocketLogger) : BaseSocket(socketHandler) {

    var receivedOrderCallback: ((Any?) -> Unit)? = null
    var forceAssignedCallback: ((Any?) -> Unit)? = null
    var storePickupConfirmationCallback: ((Any?) -> Unit)? = null
    var storeNotConfirmedPickupCallback: ((Any?) -> Unit)? = null
    var orderRequestedCallback: ((Any?) -> Unit)? = null
    var orderStatusUpdatedCallback: ((Any?) -> Unit)? = null
    var orderHitMapCallback: ((Any?) -> Unit)? = null
    var orderDeclineCallback: ((Any?) -> Unit)? = null
    var isCourierSuspendedCallback: ((Any?) -> Unit)? = null
    var orderDismissedCallback: ((Any?) -> Unit)? = null
    var orderedCanceledCallback: ((Any?) -> Unit)? = null
    var driverChangedCallback: ((Any?) -> Unit)? = null
    var storeOrderCanceledCallback: ((Any?) -> Unit)? = null
    var orderDropOffUpdatedCallback: ((Any?) -> Unit)? = null
    var invoiceIssuedCallback: ((Any?) -> Unit)? = null
    var invoiceIssuedUpdatedCallback: ((Any?) -> Unit)? = null
    var closeOrderBySystemCallback: ((Any?) -> Unit)? = null
    var orderReassignedBySupportCallback: ((Any?) -> Unit)? = null
    var receiveListQueueCallback: ((Any?) -> Unit)? = null
    var removeOrderFromListQueueCallback: ((Any?) -> Unit)? = null
    var itemAddedToListQueueCallback: ((Any?) -> Unit)? = null
    var addToOrderQueueCallback: ((Any?) -> Unit)? = null
    var addToHitMapCallback: ((Any?) -> Unit)? = null
    var driverAcceptedOrderCallback: ((Any?) -> Unit)? = null
    var userOrderDeliveredConfirmationCallback: ((Any?) -> Unit)? = null
    var userOrderPaymentTypeUpdatedCallback: ((Any?) -> Unit)? = null
    var userOrderPaidConfirmationCallback: ((Any?) -> Unit)? = null
    var approveDriverReassignRequestCallback: ((Any?) -> Unit)? = null
    var orderCanceledByDriverCallback: ((Any?) -> Unit)? = null
    var forceDriverAcceptedOrder: ((Any?) -> Unit)? = null

    private val methodsListeners = listOf(
        SocketMethodListener.RECEIVED_ORDER to { receivedOrderCallback },
        SocketMethodListener.FORCE_ASSIGNED to { forceAssignedCallback },
        SocketMethodListener.STORE_PICKUP_CONFIRMATION to { storePickupConfirmationCallback },
        SocketMethodListener.StoreNotConfirmedPickup to { storeNotConfirmedPickupCallback },
        SocketMethodListener.OrderRequested to { orderRequestedCallback },
        SocketMethodListener.ORDER_STATUS_UPDATED to { orderStatusUpdatedCallback },
        SocketMethodListener.ORDERS_HIT_MAP to { orderHitMapCallback },
        SocketMethodListener.ORDER_DECLINED to { orderDeclineCallback },
        SocketMethodListener.IS_SUSPENDED to { isCourierSuspendedCallback },
        SocketMethodListener.IS_SUSPENDED to { isCourierSuspendedCallback },
        SocketMethodListener.ORDERED_DISMISSED to { orderDismissedCallback },
        SocketMethodListener.ORDERED_CANCELED to { orderedCanceledCallback },
        SocketMethodListener.DRIVER_CHANGED to { driverChangedCallback },
        SocketMethodListener.STORE_ORDER_CANCELED to { storeOrderCanceledCallback },
        SocketMethodListener.STORE_ORDER_CANCELED to { storeOrderCanceledCallback },
        SocketMethodListener.ORDER_DROP_OFF_UPDATED to { orderDropOffUpdatedCallback },
        SocketMethodListener.INVOICE_ISSUED to { invoiceIssuedCallback },
        SocketMethodListener.INVOICE_ISSUED_UPDATED to { invoiceIssuedUpdatedCallback },
        SocketMethodListener.CLOSE_ORDER_BY_SYSTEM to { closeOrderBySystemCallback },
        SocketMethodListener.ORDER_REASSIGNED_BY_SUPPORT to { orderReassignedBySupportCallback },
        SocketMethodListener.RECEIVE_LIST_QUEUE to { receiveListQueueCallback },
        SocketMethodListener.REMOVE_ORDER_FROM_LIST_QUEUE to { removeOrderFromListQueueCallback },
        SocketMethodListener.ITEM_ADDED_TO_LIST_QUEUE to { itemAddedToListQueueCallback },
        SocketMethodListener.ADD_TO_ORDER_QUEUE to { addToOrderQueueCallback },
        SocketMethodListener.ADD_TO_HIT_MAP to { addToHitMapCallback },
        SocketMethodListener.DRIVER_ACCEPTED_ORDER to { driverAcceptedOrderCallback },
        SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION to { userOrderDeliveredConfirmationCallback },
        SocketMethodListener.USER_ORDER_PAYMENT_TYPE_UPDATED to { userOrderPaymentTypeUpdatedCallback },
        SocketMethodListener.USER_ORDER__PAID_CONFIRMATION to { userOrderPaidConfirmationCallback },
        SocketMethodListener.APPROVE_DRIVER_REASSIGN_REQUEST to { approveDriverReassignRequestCallback },
        SocketMethodListener.OrderCanceledByDriver to { userOrderPaidConfirmationCallback },
        SocketMethodListener.FORCE_DRIVER_ACCEPTED_ORDER to { forceDriverAcceptedOrder }
    )

    override fun getMethodsListeners(): List<Pair<String, () -> ((Any?) -> Unit)?>> {
        return methodsListeners.map { it.first.method to it.second }.toMutableList()
    }


    override fun enableTryConnection(): Boolean {
        return false
    }


    companion object {
        private var instance: CourierSocket? = null

        @Synchronized
        fun getInstance(socketHandler: SocketLogger): CourierSocket = synchronized(this) {
            instance ?: CourierSocket(socketHandler).let {
                instance = it
                it
            }
        }
    }


}