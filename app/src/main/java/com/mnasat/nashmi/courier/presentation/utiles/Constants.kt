package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.App

const val VIDEO_TUTORIAL_URL = "https://www.youtube.com/embed/YzusXluClvo?rel=0"
const val VIDEO_OPEN_AHLY_BANK_ACCOUNT_TUTORIAL = "https://www.youtube.com/embed/Kk5BpF3n5H0"
const val PERMIT_SHGARDI_APP = "https://permit.shgardi.app/"
const val CREATE_AHLY_BANK_ACCOUNT_ONLINE =
    "https://new.alahlionline.com/account-opening/#/registration/onlineAccountOpening-personal"

const val PHOTO_URL: String = "photoURL"
const val TIMEOUT = 9000L
const val ARABIC_SAUDIA = "ar-SA"

var orderingURL = App.appInstance?.getBaseUrl()?.plus("ordering/")
var identityURL = App.appInstance?.getBaseUrl()?.plus("identity/")
var complaintURL = App.appInstance?.getBaseUrl()?.plus("complaint/")
var LoyaltyURL = App.appInstance?.getImageBaseUrl()?.plus("loyalty/")

//Backend Constants
const val USER_TYPE: String = "Driver"
const val GENDER_MALE: String = "Male"
const val STATUS_SUCCESS: String = "Success"
const val OBSERVALABL_INITIAL_VALUE: String = "initial Value"
const val PHONE_NUMBER: String = "phone_number"

const val CHANNEL_ID = "NOTIFICATION_CHANNEL"
const val CHANNEL_ID2 = "NOTIFICATION_CHANNEL2"
const val ORDER_DETAILS = "order_details"
const val UPDATE_LOCATION = "update_location"
const val UPDATED_LOCATION_LAT = "updated_location_lat"
const val UPDATED_LOCATION_LNG = "updated_location_lng"
const val NOTIFICATION_TYPE = "notification_type"

var USER_IMAGE = "user_image"
const val ORDER_NUMBER = "order_number"


var FCM_NOTIFICATION_TYPE: String = "notificationType"

var IS_FCM_TOKEN_SENT: String = "is_fcm_token_sent"
var ORDER_ID: String = "order_id"
var orderId: String = "orderId"
var IS_RUNNING: String = "is_running"
var ORDER_TYPE: String = "order_type"
var MAKE_COMPLAINT_BUNDLE: String = "make_complaint_bundle"
var FROM_CHAT_ACTIONS: String = "from_chat_actions"


var ORDER_ID_LIST_QUEUE: String = "order_id_list_queue"
var DELIVERY_FEE_ORDER_INTEGRATION: String = "delivery_fee_integration"
var ORDER_IS_FROM_QUEUE: String = "ORDER_IS_FROM_QUEUE"
var ARG_TRANASCTION_DETAILS: String = "arg_tranasction_details"
var NOTIFICATION_COMPENSATION_ID: String = "NotificationCompensationId"
var NOTIFICATION_COMPENSATION_ID_KEY: String = "compensationId"


var ARG_LAUNCH_SUPPORT: String = "SupportLauncherType"
var ARG_BUYER_INFO: String = "argBuyerInfo"
var ARG_ORDER_ID: String = "argOrderId"
const val ARG_COMPENSATION_ID: String = "arg_compensation_id"
const val CHAT_SESSION_DATA: String = "chat_session_data"

const val REQUEST_NETWORK_PERMISSIONS = 1001
const val REQUEST_CALL_PERMISSIONS = 1
const val ORDER_CANCELLED = 12519

var TUTORIALS_BUNDLE: String = "tutorials_bundle"
var ARG_SETTING_TUTORIAL: String = "arg_setting_tutorial"
var TUTORIAL_STATE: String = "tutorial_state"
var DISPLAYED: String = "displayed"

//support Socket Methods
const val SUPPORT_SEND_MESSAGE = "SendMessage"
const val ARG_SPECIFIC_MAIN_TAB = "argMainTabs"
const val ARG_ISSUE_INVOICE = "argIssueInvoice"

val EXTRA_ORDER_ID: String = "extra_order_id"
val EXTRA_ORDER_TYPE: String = "extra_order_type"
val EXTRA_ORDER_STATUES: String = "extra_order_statues"


val ORDER_FINISHED: String = "ORDER_FINISHED"


const val NOTIFICATION_ACTIVITY_REQUEST_CODE = 9999

// Order status
const val ORDER_SUBMITTED = 1
const val ORDER_ASSIGNING = 2
const val ORDER_ACCEPTED = 3
const val ORDER_PICKING_UP = 4
const val ORDER_DELIVERING = 5
const val ORDER_DELIVERED = 6
const val ORDER_STATUS_CANCELLED = 7
const val ORDER_CANCELLED_BY_SYSTEM = 8
const val ORDER_CANCELLED_BY_SUPPORT = 9
const val ORDER_CANCELLED_BY_PARTNER = 10
const val CancelledByShgardi = 11


const val EXTRA_FEES = 3
const val ORDER_PACKAGE = 2
const val BANK_ACCOUNTS = 1
const val SELECT_BANK_ACCOUNT_WITH_DRAW = 2
const val REDEEM_DIALOG_CASHBACK: Int = 0
const val REDEEM_DIALOG_WALLET: Int = 1
