package base.shgardi.basestructure.socket

enum class SocketMethodListener(var method: String) {
    CONNECTION_INFO("ConnectionInfo"),
    BroadcastDriverLocationMobile("BroadcastDriverLocationMobile"),
    OrderRequested("OrderRequested"),
    RECEIVED_ORDER("RecievedOrder"),
    RECEIVE_MESSAGE("ReceiveMessage"),
    RECEIVE_MESSAGE_READ("SetMessageReadEvent"),

    DRIVER_ACCEPTED_ORDER("DriverAcceptedOrder"),
    ORDER_STATUS_UPDATED("OrderStatusUpdated"),

    ORDERS_HIT_MAP("OrdersHitMap"),
    ORDER_DECLINED("OrderDeclined"),
    ORDERED_DISMISSED("DismissOrder"),
    ORDERED_CANCELED("OrderCanceled"),
    STORE_ORDER_CANCELED("StoreOrderCanceled"),
    INVOICE_ISSUED("InvoiceIssued"),
    INVOICE_ISSUED_UPDATED("InvoiceIssuedUpdated"),
    CLOSE_ORDER_BY_SYSTEM("CloseOrderBySystem"),
    ORDER_REASSIGNED_BY_SUPPORT("OrderReAssignedBySupport"),
    RECEIVE_LIST_QUEUE("ReceiveQueueOrder"),
    REMOVE_ORDER_FROM_LIST_QUEUE("RemoveFromQueue"),
    ITEM_ADDED_TO_LIST_QUEUE("AddToQueue"),
    ADD_TO_ORDER_QUEUE("AddToOrderQueue"),
    ADD_TO_HIT_MAP("AddToHitMap"),
    SOCKET_ERROR("SocketError"),

    USER_ORDER_DELIVERED_CONFIRMATION("UserOrderDeliveredConfirmation"),
    USER_ORDER_PAYMENT_TYPE_UPDATED("UserOrderPaymentTypeUpdated"),
    USER_ORDER__PAID_CONFIRMATION("UserOrderPaidConfirmation"),
    ORDER_DROP_OFF_UPDATED("OrderUpdated"),
}