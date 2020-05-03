package com.mnasat.nashmi.courier.socket

const val SOCKET_URL = "http://api.nashmi.co/socket"


//socket methods
const val REQUEST_ORDER = "RequestOrder"
const val SEND_MESSAGE = "SendMessage"
const val RECEIVED_ORDER = "RecievedOrder"
const val RECEIVE_MESSAGE = "ReceiveMessage"
const val ORDER_ACCEPTED = "OrderAccepted"
const val DRIVER_ACCEPTED_ORDER = "DriverAcceptedOrder"
const val UPDATE_DRIVER_LOCATION = "UpdateDriverLocation"
const val CONNECTION_INFO = "ConnectionInfo"
const val UPDATE_ORDER_STATUS = "UpdateOrderStatus"
const val ORDER_STATUS_UPDATED = "OrderStatusUpdated"
const val ORDERS_HIT_MAP = "OrdersHitMap"
const val ORDER_DECLINED = "OrderDeclined"
const val ORDERED_DISMISSED = "DismissOrder"
const val ORDERED_CANCELED = "OrderCanceled"
const val STORE_ORDER_CANCELED = "StoreOrderCanceled"
const val DRIVER_CANCEL_ORDER = "DriverCancelOrder"
const val INVOICE_ISSUED = "InvoiceIssued"
const val INVOICE_ISSUED_UPDATED = "InvoiceIssuedUpdated"
const val ACCEPT_ORDER = "AcceptOrder"
const val ACCEPT_ORDER_FROM_LIST_QUEUE = "AcceptOrderFromQueue"
const val DECLINE_ORDER = "DeclineOrder"
//Tags
const val SOCKET_TAG = "testSocket"
const val CLOSE_ORDER_BY_SYSTEM = "CloseOrderBySystem"
const val ORDER_REASSIGNED_BY_SUPPORT = "OrderReAssignedBySupport"
const val ORDER_LIST_QUEUE = "OrderQueue"
const val RECEIVE_LIST_QUEUE = "ReceiveQueueOrder"
const val REMOVE_ORDER_FROM_LIST_QUEUE = "RemoveFromQueue"
const val ITEM_ADDED_TO_LIST_QUEUE = "AddToQueue"
const val ADD_TO_ORDER_QUEUE = "AddToOrderQueue"
const val ADD_TO_HIT_MAP = "AddToHitMap"

const val GENERAL_ERROR = 2
const val INVALID_TOKEN = 0

