package com.mnasat.nashmi.courier.repo.remote.retrofit

/**
 * Created by shehab on 11/2/2019.
 */

object ApiUrls {

//    const val BASE_URL = "http://192.168.43.96/"
//    const val BASE_URL = "https://api.nashmi.co/"
//    const val BASE_URL = "http://dev.nashmi.co/"
    const val BASE_URL = "http://stage.nashmi.co/"
    const val SUPPORT_SOCKET_URL = BASE_URL + "chat"
    const val COMPLETE_PROFILE = "identity/api/2.0/Account/Driver/Profile"
    const val FAQ = "common/api/1.0/Faq/driver/faqs"
    const val DRIVER_STATUS = "ordering/api/1.0/Drivers/status"
    const val UPDATE_FCM_TOKEN = "identity/api/2.0/Account/FcmToken"
    const val REFRESH_TOKEN = "identity/api/2.0/Account/RefreshToken"
    const val CHANGE_LANGUAGE = "identity/api/2.0/Account/Language"
    const val LOGOUT = "identity/api/2.0/Account/Logout"
    const val LOGIN = "identity/api/2.0/Account/login"
    const val COMPLAINS = "complaint/api/1.0/Complaints"
    const val SUGGEST = "complaint/api/1.0/Proposals"
    const val ORDER_STATUS = "ordering/api/1.0/Orders/State"
    const val DRIVER_STATE = "commonquery/api/1/CommonQuery/Driver/State"
    const val BALANCE = "nwallet/api/1/NWallet"
    const val USER_ACTIVATION_STATUS = "identity/api/2.0/Account/GetUserActivationStatus"
    const val REGIONS = "location/api/1.0/Area/utilities"
    const val ORDERS_IDS = "ordering/api/1/Orders/GetOrdersIds"
    const val GOOGLE_MAPS_DIRECTIONS_API = "https://maps.googleapis.com/maps/api/"
    const val MY_ORDERS = "commonquery/api/1/CommonQuery/Driver/myOrderPaginated"
    const val PROFILE = "identity/api/2.0/Account/profile"
    const val CANCELLATION_REASONS = "ordering/api/1.0/CancellationReason/CancelationReasons"
    const val RATE = "rating/api/1/OrderRating/orderrate"
    const val CHAT = "ordering/api/1.0/Chat/GetChats"
    const val ORDERS_PER_YEAR = "ordering/api/1/Orders/ListOrdersPerYear"
    const val ORDERS_PER_WEEK = "ordering/api/1/Orders/ListOrdersPerWeek"
    const val ORDERS_PER_DAY = "ordering/api/1/Orders/ListOrdersPerDay"
    const val ORDER_ID = "orderId"
    const val ORDER_DETAILS = "commonquery/api/1/CommonQuery/Order/GetOrder"
    const val BANK_ACCOUNT = "payments/api/1/BankAccount"
    const val GET_BANK_ACCOUNT = "payments/api/1/BankAccount/page"
//    const val GET_BANK_ACCOUNT = "payments/api/1/BankAccount/GetByUser"
    const val GET_BANKS_LIST = "payments/api/1/Bank/All"
    const val GET_COMPLAIN_REASONS = "complaint/api/1/ComplaintTypes/GetAllLight"
    const val UPDATE_PERSONAL_PROFILE = "identity/api/2.0/Account/driver/profile"
    const val SET_BANK_ACCOUNT_PRIMARY= "payments/api/1.0/BankAccount/setAsPrimary"
    const val DELETE_BANK_ACCOUNT= "payments/api/1.0/BankAccount"
    const val SET_USER_PASSWORD= "identity/api/2.0/Account/profile/SetUserPassword"
    const val VALIDATE_PHONE_NUMBER= "identity/api/2.0/Account/profile/validatephoneNumber"
    const val CHECK_PHONE_NUMBER_WITH_PASSWORD= "identity/api/2.0/Account/profile/CheckPhoneNumberWithPassword"
    const val HAS_PASSWORD= "identity/api/2.0/Account/profile/HasPassword"
    const val CHANGE_PASSWORD= "identity/api/2.0/Account/profile/ChangeUserPassword"
    const val LOGIN_WITH_PASSWORD= "identity/api/2.0/Account/LoginWithPassword"
    const val CHANGE_PHONE_NUMBER= "identity/api/2.0/Account/profile/phoneNumber"
    const val FORGET_PASSWORD= "identity/api/2.0/Account/profile/ForgetUserPassword"


}
