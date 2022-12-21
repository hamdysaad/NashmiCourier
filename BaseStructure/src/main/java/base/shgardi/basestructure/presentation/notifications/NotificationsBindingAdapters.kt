package base.shgardi.basestructure.presentation.notifications

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.BasePushNotificationType
import base.shgardi.basestructure.presentation.notifications.inbox.InboxUiState
import base.shgardi.basestructure.presentation.notifications.notifications.courier.CourierNotificationUiState
import base.shgardi.basestructure.presentation.notifications.notifications.user.UserNotificationUiState

@BindingAdapter("notificationIcon")
fun setupNotificationItem(iv: ImageView, notificationItem: UserNotificationUiState?) {

    notificationItem?.let { item ->

        when (item.pushNotificationType.toString()) {
            BasePushNotificationType.ORDER_ACCEPTED, BasePushNotificationType.AMOUNT_ADDED_TO_WALLET -> {
                iv.setImageResource(R.drawable.noti_state_order_accepted)
            }

            BasePushNotificationType.ORDER_CANCELED, BasePushNotificationType.CLOSED_BY_SUPPORT -> {
                iv.setImageResource(R.drawable.noti_state_order_cancel)
            }

            BasePushNotificationType.ORDER_ARRIVED_TO_DROP, BasePushNotificationType.ORDER_Confirmed -> {
                iv.setImageResource(R.drawable.noti_state_order_has_arrived)
            }

            BasePushNotificationType.INVOICE_ISSUED -> {
                iv.setImageResource(R.drawable.noti_state_invoice_issued)
            }

            BasePushNotificationType.ORDER_STATUS_UPDATED -> {
                iv.setImageResource(R.drawable.ic_notification_update_status)
                if (item.body.contains("Delivered", ignoreCase = true)
                    || item.body.contains("تم التوصيل", ignoreCase = true)
                ) {
                    iv.setImageResource(R.drawable.noti_state_order_completed)
                }
            }

            BasePushNotificationType.NEW_ORDER_REQUESTED -> {
                iv.setImageResource(R.drawable.noti_state_new_order)
            }

            else -> {
                iv.setImageResource(R.drawable.noti_state_order_completed)
            }
        }

    }
}


@BindingAdapter("app:courierNotificationIcon")
fun setupCourierNotificationItem(iv: ImageView, notificationItem: CourierNotificationUiState?) {
    val iconRes = notificationItem?.let { item ->
        when (item.pushNotificationType.toString()) {
            BasePushNotificationType.ORDER_ACCEPTED, BasePushNotificationType.AMOUNT_ADDED_TO_WALLET ->
                R.drawable.notification_green
            BasePushNotificationType.ORDER_CANCELED, BasePushNotificationType.INVOICE_ISSUED, BasePushNotificationType.CLOSED_BY_SUPPORT -> R.drawable.notification_red
            BasePushNotificationType.ORDER_ARRIVED_TO_DROP, BasePushNotificationType.ORDER_Confirmed -> R.drawable.notification_orange

            BasePushNotificationType.ORDER_Completed -> {
                if (item.body == "Order status is جار التوصيل")
                    R.drawable.notification_green
                else
                    R.drawable.notification_orange
            }
            else -> R.drawable.notification_orange
        }
    }?: R.drawable.notification_orange

    iv.setImageResource(iconRes)
}


@BindingAdapter("inboxIcon")
fun setItemsIconInbox(iv: ImageView, item: InboxUiState?) {
    if (!item?.pushNotificationType.toString().isNullOrEmpty()) {
        when (item?.pushNotificationType.toString()) {
            BasePushNotificationType.inboxMessageDefault -> {
                iv.setImageResource(R.drawable.default_inbox)
            }

            BasePushNotificationType.inboxMessageWinner -> {
                iv.setImageResource(R.drawable.winner_inbox)
            }

            BasePushNotificationType.inboxMessagePromoCode -> {
                iv.setImageResource(R.drawable.promocode_inbox)
            }

            BasePushNotificationType.inboxMessageVoucher -> {
                iv.setImageResource(R.drawable.voutcher_inbox)
            }

            BasePushNotificationType.inboxMessageCongratulations -> {
                iv.setImageResource(R.drawable.congratulation_inbox)
            }

            BasePushNotificationType.inboxNotificationWarning -> {
                iv.setImageResource(R.drawable.warning_inbox)
            }
        }
    }
}