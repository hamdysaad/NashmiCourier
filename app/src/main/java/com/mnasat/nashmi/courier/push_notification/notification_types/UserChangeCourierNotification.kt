package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import timber.log.Timber

class UserChangeCourierNotification(
    private val orderCancellation: OrderCancellation,
) : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        sendNotification(context, remoteMessage)
        userChangeCourier(remoteMessage)
    }

    private fun userChangeCourier(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("userChangeCourier ${remoteMessage.data}")
        try {
            val orderId = remoteMessage.data["orderId"]
            orderCancellation.onOrderCancelledFromPushNotification(
                OrderCancellationStatus.DriverChanged(
                    orderId
                )
            )
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }
    }
}