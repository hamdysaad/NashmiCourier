package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaymentTypeUpdatedSocketListener
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class OrderPaymentMethodNotification(
    private val orderPaymentTypeUpdatedSocketListener: OrderPaymentTypeUpdatedSocketListener,
    ): NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            val orderId = remoteMessage.data["orderId"]
            orderPaymentTypeUpdatedSocketListener.notify(orderId)
            sendNotification(context, remoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}