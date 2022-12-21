package base.shgardi.basestructure.data_layer

import android.os.Parcelable
import base.shgardi.basestructure.app_base.FCM_NOTIFICATION_TYPE
import base.shgardi.basestructure.huawei.push_notification.ShgardiRemoteMessages
import kotlinx.android.parcel.Parcelize

object BasePushNotificationType {

    const val CHAT_MESSAGE = "0"
    const val INVOICE_ISSUED = "2"
    const val NEW_ORDER_REQUESTED = "3"
    const val ORDER_ARRIVED_TO_DROP = "5"
    const val ORDER_STATUS_UPDATED = "6"
    const val DRIVER_GO_OFFLINE = "7"
    const val USER_SUSPENDED = "8"
    const val USER_ACTIVATED = "9"
    const val AMOUNT_ADDED_TO_WALLET = "10"
    const val CLOSED_BY_SUPPORT = "11"
    const val CHAT_SUPPORT_MESSAGE = "13"
    const val STORE_SUBMIT_ORDER = "16"

    // store
    const val ORDER_CANCELED = "4"
    const val ORDER_Completed = "6"
    const val ORDER_Confirmed = "17"
    const val Store_Submit_Order = "16"
    const val ORDER_ACCEPTED = "1"
    const val NO_DRIVER_FOUND = "29"
    const val Cashback = "29"


    //Inbox message
    const val inboxMessageDefault = "32"
    const val inboxMessageWinner = "33"
    const val inboxMessagePromoCode = "34"
    const val inboxMessageVoucher = "35"
    const val inboxMessageCongratulations = "36"
    const val inboxNotificationWarning = "37"


}

enum class NotificationType  {
    NOTIFICATION, INBOX
}

val inboxTypes = arrayOf(
    BasePushNotificationType.inboxMessageDefault,
    BasePushNotificationType.inboxMessageWinner,
    BasePushNotificationType.inboxMessagePromoCode,
    BasePushNotificationType.inboxMessageVoucher,
    BasePushNotificationType.inboxMessageCongratulations,
    BasePushNotificationType.inboxNotificationWarning
)


fun ShgardiRemoteMessages.getNotificationType(): NotificationType {
    return if (data[FCM_NOTIFICATION_TYPE] in inboxTypes)
        NotificationType.INBOX
    else NotificationType.NOTIFICATION
}
