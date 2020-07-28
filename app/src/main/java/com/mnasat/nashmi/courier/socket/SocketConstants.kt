package com.mnasat.nashmi.courier.socket

const val SOCKET_URL = "http://api.nashmi.co/socket"


//socket methods
const val SEND_MESSAGE = "SendMessage"
const val SEND_MESSAGE_GROUP = "SendMessageGroup"
const val UPDATE_DRIVER_LOCATION = "UpdateDriverLocation"
const val DRIVER_CANCEL_ORDER = "DriverCancelOrder"
const val ACCEPT_ORDER = "AcceptOrder"
const val ACCEPT_ORDER_FROM_LIST_QUEUE = "AcceptOrderFromQueue"
const val DECLINE_ORDER = "DeclineOrder"
const val ORDER_LIST_QUEUE = "OrderQueue"

/*Invocation methods*/
const val UPDATE_ORDER_STATE = "UpdateOrderStatus"
const val ShowUserConfirmed = "ShowUserConfirmed"


//Tags
const val SOCKET_TAG = "testSocket"



const val ADD_TO_HIT_MAP = "AddToHitMap"

const val GENERAL_ERROR = 2
const val INVALID_TOKEN = 0

