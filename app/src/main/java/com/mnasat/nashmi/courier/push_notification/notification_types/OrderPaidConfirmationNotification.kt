package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaidSocketListener
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class OrderPaidConfirmationNotification(
    private val orderPaidListenerUseCase: OrderPaidSocketListener,
    ) : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            val orderId = remoteMessage.data["orderId"]
            orderPaidListenerUseCase.notify(orderId ?: return)
            sendNotification(context, remoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}