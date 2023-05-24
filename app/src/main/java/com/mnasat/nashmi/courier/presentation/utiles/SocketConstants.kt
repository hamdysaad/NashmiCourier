package com.mnasat.nashmi.courier.presentation.utiles

const val SOCKET_URL = "http://api.nashmi.co/socket"


const val SOCKET_ERROR = "SocketError"
const val RECEIVED_ORDER = "RecievedOrder"
const val UNAUTHORIZED = 0
const val DISALLOWED_OPERATION = 1
const val GENERAL_ERROR = 2
const val DUPLICATE_CONNECTIONS = 4
const val ISSUE_INVOICE = "IssueInvoice"


//socket methods
const val SEND_MESSAGE = "SendMessage"
const val SEND_MESSAGE_GROUP = "SendMessageGroup"
//const val UPDATE_DRIVER_LOCATION = "UpdateDriverLocation"
const val UPDATE_DRIVER_LOCATION = "UpdateDriverLocation_V2"
const val DRIVER_CANCEL_ORDER = "DriverCancelOrder"
const val ACCEPT_ORDER = "AcceptOrder"
const val ACCEPT_ORDER_FROM_LIST_QUEUE = "AcceptOrderFromQueue"
const val DECLINE_ORDER = "DeclineOrder"
const val ORDER_LIST_QUEUE = "OrderQueue"

/*Invocation methods*/
const val UPDATE_ORDER_STATE = "UpdateOrderStatus"
const val NotifyArrivingToDropFor45minutes = "NotifyArrivingToDropFor45minutes"
const val NotifyArrivingToPackagePickup = "NotifyArrivingToPackagePickup"
const val NotifyArrivingToDropOff = "NotifyArrivingToDropOff"
const val ShowUserConfirmed = "ShowUserConfirmed"
const val ShowStorePickupConfirmed = "ShowStorePickupConfirmed"
const val AskUserToPayOrder = "PayTheOrderNotice"


//Tags
const val SOCKET_TAG = "testSocket"

const val ADD_TO_HIT_MAP = "AddToHitMap"

const val INVALID_TOKEN = 0

