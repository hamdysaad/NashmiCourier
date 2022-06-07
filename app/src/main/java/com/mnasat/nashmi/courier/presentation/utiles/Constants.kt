package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.App
import com.mnasat.nashmi.courier.BuildConfig.QA
import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.base.FlavorType
import com.mnasat.nashmi.courier.base.NashmiApplication

const val TRANSFER_STATUS = "TRANSFER_STATUS"
const val TRANSFER_DONE = "TRANSFER_DONE"
const val TRANSFER_FAILED = "TRANSFER_FAILED"

const val VIDEO_TUTORIAL_URL = "https://www.youtube.com/embed/YzusXluClvo?rel=0"
const val VIDEO_OPEN_AHLY_BANK_ACCOUNT_TUTORIAL = "https://www.youtube.com/embed/Kk5BpF3n5H0"
const val CREATE_AHLY_BANK_ACCOUNT_ONLINE =
    "https://new.alahlionline.com/account-opening/#/registration/onlineAccountOpening-personal"

const val APPLY_TAWAKKALNA_URL = "https://permit.shgardi.app/"

//shgardi pouch
const val VIDEO_SHGARDI_POUCH = "http://www.youtube.com/embed/WJQxHtcNVv4"
const val OPEN_EN_APPLY_POUCH = "https://web-dev.shgardi.app/en/DriverboutchRequest"
const val OPEN_AR_APPLY_POUCH = "https://web-dev.shgardi.app/ar/driverboutchrequest"

const val BANK_ALAHLI_BETA = "00612720-ca7f-4f25-974e-c4e86a27de95"
const val BANK_ALAHLI_ALPHA = "047a9707-8bd5-40ad-be8d-0ca5263609d1"

const val INSTABUG_BETA = "e981dfa1e4d1aaa2289f63a690d958af"
const val INSTABUG_ALPHA = "52b02c9a7b8b36e7cb375dc9f63d70d5"

val INSTABUG_ID = when (com.mnasat.nashmi.courier.BuildConfig.QA) {
    0, 1 -> INSTABUG_BETA // dev && stage
    else -> INSTABUG_ALPHA // live
}

val BANK_ALAHLI_ID = when (com.mnasat.nashmi.courier.BuildConfig.QA) {
    0, 1 -> BANK_ALAHLI_BETA // dev && stage
    else -> BANK_ALAHLI_ALPHA // live
}


val customCountryCodes = if (com.mnasat.nashmi.courier.BuildConfig.QA !in listOf(0, 1)
    && com.mnasat.nashmi.courier.BuildConfig.BUILD_TYPE != "debug"
) "SA" else "SA,EG"


//const val BANK_ALAHLI_ID = "047a9707-8bd5-40ad-be8d-0ca5263609d1" // live
//const val BANK_ALAHLI_ID = "00612720-ca7f-4f25-974e-c4e86a27de95" // dev && stage

//request code send from login Activity to firebase Activity
const val RC_FIREBASE_SIGN_IN: Int = 123
const val RC_OPEN_CAMERA: Int = 101
const val EASY_IMAGE_OPEN_CAMERA: Int = 9068
const val REQUEST_CAMERA_PERMISSION: Int = 150
const val REQUEST_EXTERNAL_STORE: Int = 151
const val RC_OPEN_GALLERY: Int = 1
const val TERMS_AND_CONDITIONS_URL: String = "https://www.mnasat.com/"
const val PRVACY_POLICY_URL: String = "https://www.mnasat.com/"
const val PHOTO_URL: String = "photoURL"
const val PHOTO_VIEW: Int = 2103
const val TIMEOUT = 9000L
const val ARABIC_SAUDIA = "ar-SA"
const val ENGLISH_US = "en-US"

//intercom
const val ARABIC = "ar"

var orderingURL = App.appInstance?.getBaseUrl()?.plus("ordering/")
var identityURL = App.appInstance?.getBaseUrl()?.plus("identity/")
var complaintURL = App.appInstance?.getBaseUrl()?.plus("complaint/")
var catalogURL = App.appInstance?.getBaseUrl()?.plus("catalog/")

//country codes
const val COUNTRY_CODE_EGYPT = "+20"
const val COUNTRY_CODE_SAUDI = "+966"

//map pickup location
const val TAG_FETCHED_LAT: String = "lat"
const val TAG_FETCHED_LNG: String = "lng"
const val TAG_FETCHED_RESULT_RECEIVER: String = "receiverTag"
const val TAG_CITY_NAME: String = "cityName"
const val DEFAULT_FETCHED_LAT: Double = 30.0
const val DEFAULT_FETCHED_LNG: Double = 30.0
const val RC_FETSH_ADDRESS_RECEIVER: Int = 0
const val RC_PICKUP_LOCATION_ACTIVITY: Int = 104
const val RESULT_FULL_ADDRESS: String = "FullAddress"

//Backend Constants
const val USER_TYPE: String = "Driver"
const val DEVICE_TYPE: String = "Android"
const val DEVICE_ID: String = "0000"
const val GENDER_MALE: String = "Male"
const val GENDER_FEMALE: String = "Female"
const val STATUS_SUCCESS: String = "Success"
const val STATUS_Failure: String = "Failure"
const val OBSERVALABL_INITIAL_VALUE: String = "initial Value"
const val COUNTRY_CODE: String = "country_code"
const val PHONE_NUMBER: String = "phone_number"
const val PHONE_NUMBER_WITHOUT_COUNTRY_CODE: String = "phone_number_without_country_code"
const val FIREBASE_VERIFICATION_ID: String = "firebase_verification_id"

const val RESTART_CYCLE: String = "restart_cycle"
const val ORDER_PER_WEEK_DATE_TO: String = "order_per_week_date_to"
const val ORDER_DATE: String = "order_date"
const val CAMERA_PERMISSION: Int = 555
const val REQUEST = 112
const val REQUEST_PERMISSION_CODE = 1
const val USER_ACCESS_TOKEN = "user_access_token"
const val IS_TOKEN_REFRESHED = "is_token_refreshed"
const val IS_TOKEN_BEING_REFRESHED = "is_token_refreshed"
const val FIREBASE_TOKEN = "firebase_token"
const val IS_MOBILE_VERIFIED = "is_mobile_verified"
const val USER_VERIFICATION_ID = "user_verification_id"
const val USER_CURRENT_LAT = "user_current_lat"

var USER_CACHED_LAT = "user_cached_lat"
const val CHANNEL_ID = "NOTIFICATION_CHANNEL"
const val CHANNEL_ID2 = "NOTIFICATION_CHANNEL2"
const val CHANNEL_CLICK = "NOTIFICATION_CLICK"
const val NOTIFICATION_INTENT = "NOTIFICATION_INTENT"
const val ORDER_DETAILS = "order_details"
const val LIST_QUEUE_ORDER_DETAILS = "list_queue_order_details"
const val UPDATE_LOCATION = "update_location"
const val PENDING_INTENT_REQUEST_CODE = 5
const val NOTIFICATION_DATA = "notification_data"
const val UPDATED_LOCATION_LAT = "updated_location_lat"
const val UPDATED_LOCATION_LNG = "updated_location_lng"
const val NOTIFICATION_TYPE = "notification_type"

var REQUESTED_ORDER_DETAILS = "requested_order_details"
var DRIVER_STATE_OBEJCT = "driver_state_object"
const val USER_NAME = "user_name"
const val USER_EMAIL = "user_email"
const val USER_COUNTRY_CODE = "phone_country_code"
var USER_PHONE_NUMBER = "user_phone_number"
var DRIVER_PHONE_NUMBER = "driver_phone_number"
var USER_IMAGE = "user_image"
var NATIONAL_ID_IMAGE = "user_phone_number"
var IS_FIRST_INSTALL = "is_first_install"
const val REFRESH_TOKEN = "refresh_token"
const val LANGUAGE_CHANGED = "language_changed"
const val PICKUP_LAT = "pickup_lat"
const val PICKUP_LNG = "pickup_lng"
const val DROPOFF_LAT = "dropoff_lat"
const val DROPOFF_LNG = "dropoff_lng"
const val CURRENT_LAT = "current_lat"
const val CURRENT_LNG = "current_lng"
const val ORDER_NUMBER = "order_number"
const val STOP_FOREGROUND_ACTION = "stop_foreground_action"


var FCM_NOTIFICATION_TYPE: String = "notificationType"

var APP_LANGUAGE: String = "app_lang"
var IS_FCM_TOKEN_SENT: String = "is_fcm_token_sent"
var IS_SUSPENDED: String = "is_suspended"
var ORDER_ID: String = "order_id"
var orderId: String = "orderId"
var IS_RUNNING: String = "is_running"
var ORDER_TYPE: String = "order_type"
var DELIVERY_FEE: String = "delivery_fee"
var INTERCOM_ORDER_ID: String = "OrderId"
var INTERCOM_USER_TYPE: String = "UserType"
var LOCATION: String = "location"
var MAKE_COMPLAINT_BUNDLE: String = "make_complaint_bundle"
var FROM_CHAT_ACTIONS: String = "from_chat_actions"
var NAVIGATE_TO_FAQ: String = "navigate_to_faq"
var NAVIGATE_TO_LEGAL: String = "navigate_to_legal"


var HTTP_401: String = "HTTP 401 Unauthorized"
var HTTP_400: String = "HTTP 400 Unauthorized"
var ARG_COURIER: String = "arg_courier"
var ORDER_FROM_LIST_QUEUE: String = "order_from_list_queue"
var ORDER_ID_LIST_QUEUE: String = "order_id_list_queue"
var DELIVERY_FEE_ORDER_INTEGRATION: String = "delivery_fee_integration"
var ORDER_IS_FROM_QUEUE: String = "ORDER_IS_FROM_QUEUE"
var IS_FIRST_LOGIN: String = "is_first_login"
const val FROM_COMPLETE_PROFILE: String = "from_complete_profile"
const val TRUE: Int = 10289
const val FALSE: String = "false"
var ARG_TRANASCTION_DETAILS: String = "arg_tranasction_details"
var ARG_WALLET_VALUE: String = "arg_wallet_value"
var NOTIFICATION_COMPENSATION_ID: String = "NotificationCompensationId"
var NOTIFICATION_COMPENSATION_ID_KEY: String = "compensationId"


var ARG_LAUNCH_SUPPORT: String = "SupportLauncherType"
var ARG_BUYER_INFO: String = "argBuyerInfo"
var ARG_ORDER_ID: String = "argOrderId"
const val ARG_SET_PICKUP: String = "arg_set_pickup"
const val ARG_SET_DROPOFF: String = "arg_set_dropoff"
const val ARG_COMPENSATION_ID: String = "arg_compensation_id"
const val CHAT_SESSION_DATA: String = "chat_session_data"

@kotlin.jvm.JvmField
var IS_PROFILE_COMPLETED: String = "is_profile_completed"
const val REQUEST_NETWORK_PERMISSIONS = 1001
const val REQUEST_CALL_PERMISSIONS = 1
const val ACCESS_NOTIFICATIONS_POLICY = 125
const val SELECT_IMAGE = 600
const val ISSUING_INVOICE = 620
const val SHARE_LOCATION = 630
const val CANCEL_ORDER = 640
const val MAKE_COMPLAINT = 650
const val BACK = 660
const val PUSH_NOTIFICATION_BACK = 45468
const val CURRENT_ORDER_DETAILS = 670
const val ORDER_CANCELLED = 12519
const val IS_ISSUE_INVOICED = "is_issue_invoiced"
const val INVOICE_MULTIPLE = "invoice_multiple"
const val DRIVER_HAS_ORDER_ASSIGNED = "driver_has_order_assigned"
const val DRIVER_DOESNT_HAVE_ORDER = "driver_doesnt_have_order"

var TUTORIALS_BUNDLE: String = "tutorials_bundle"
var ARG_SETTING_TUTORIAL: String = "arg_setting_tutorial"
var TUTORIAL_STATE: String = "tutorial_state"
var DISPLAYED: String = "displayed"
var REMOVED_ORDER_ID_FROM_LIST_QUEUE: String = "removed_order_id_from_list_queue"

const val TWO_SECOND = 2000L

//support Socket Methods
const val SUPPORT_SEND_MESSAGE = "SendMessage"
const val SUPPORT_RECEIVE_MESSAGE = "ReceiveMessage"
const val SUPPORT_CLOSE_MESSAGE = "CloseMessage"
const val FORGET_PASSWORD = "forget_password"
const val FROM_CHANGE_PHONE_NUMBER = "from_change_phone_number"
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


const val EXTRA_FEES = 3
const val ORDER_PACKAGE = 2
const val BANK_ACCOUNTS = 1
const val SELECT_BANK_ACCOUNT_WITH_DRAW = 2