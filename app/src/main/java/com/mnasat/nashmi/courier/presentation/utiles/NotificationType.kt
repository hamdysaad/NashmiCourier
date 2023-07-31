package com.mnasat.nashmi.courier.presentation.utiles

import com.shgardi.basecore.data.StackHolderFeature

object NotificationType {

    const val CHAT_MESSAGE = "0"
    const val INVOICE_ISSUED = "2"
    const val NEW_ORDER = "3"
    const val ORDER_ARRIVED_TO_DROP = "5"
    const val order_status_updated = "6"
    const val USER_SUSPENDED = "8"
    const val USER_ACTIVATED = "9"
    const val ORDER_CANCELED_BY_SYSTEM = "11"
    const val PAYMENT = "10"
    const val CHAT_SUPPORT_MESSAGE = "13"
    const val COMPENSATION_REQUEST = "14"
    const val USER_ORDER_DELIVERED_CONFIRMATION = "18"
    const val USER_ORDER__PAID_CONFIRMATION = "19"
    const val ORDER_PAYMENT_METHOD = "20"
    const val INTERCOM_NOTIFICATION = "intercomNotification"
    const val AMOUNT_ADDED_TO_WALLET = "10"
    const val CLOSED_BY_SUPPORT = "11"
    const val USER_CHANGE_COURIER = "25"
    const val COURIER_DOCUMENTS_UPDATED = "31"
    const val FORCE_ORDER_REQUESTED = "38"

    const val PREMIUM_SHIFT_ACCEPTED = "41"
    const val PREMIUM_SHIFT_UPDATED = "42"
    const val PREMIUM_SHIFT_SUSPENDED = "53"


    const val IS_DEDICATED_COURIER = "47"
    const val RE_ASSIGN_REQUEST_APPROVED = "50"
    const val RE_ASSIGN_REQUEST_REJECTED = "51"
    const val ORDER_MANUALLY_ASSIGNED = "52"

    //=======Talqa====
//    const val SupportUpdateTalqaProgram = "56"  //Not used for now
//    const val SupportRejectTalqaProgram = "58"  //Not used for now

    const val SupportSuspendTalqaProgram = "59"
    const val SupportAcceptTalqaProgram = "57"
    const val InComingTalqaShift = "60"
    const val StackHolderFeature = "61"
    val talqaNotificationTypes = arrayOf(InComingTalqaShift, SupportAcceptTalqaProgram)


    // store
    const val ORDER_CANCELED = "4"
    const val ORDER_Completed = "6"
    const val ORDER_Confirmed = "17"
    const val Store_Submit_Order = "16"
    const val ORDER_ACCEPTED = "1"

}