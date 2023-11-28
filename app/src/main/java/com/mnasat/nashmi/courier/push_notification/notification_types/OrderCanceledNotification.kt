package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.mnasat.nashmi.courier.presentation.utiles.SoundUtils
import com.mnasat.nashmi.courier.presentation.utiles.doHandlerToast
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import timber.log.Timber

class OrderCanceledNotification(
    private val orderCancellation: OrderCancellation,
) : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        var newRemoteMessage = remoteMessage
        try {
            SoundUtils.playOrderIsCancelledSound()
            doHandlerToast(context, context.getString(R.string.order_canceled))
            orderCancelledBySystem(newRemoteMessage)
            val data = remoteMessage.data
            val title = data["Title"] ?: ""
            val body = data["Text"] ?: ""
            val sound = data["Sound"] ?: ""
            newRemoteMessage = ShgardiRemoteMessages(
                title = title,
                sound = sound,
                body = body,
                data = remoteMessage.data,
                isHasNotification = true,
                image = remoteMessage.image
            )
            sendNotification(context, newRemoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun orderCancelledBySystem(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("orderCancelledBySystem $remoteMessage")
        val orderId = remoteMessage.data["orderId"]
        orderCancellation.onOrderCancelledFromPushNotification(
            OrderCancellationStatus.OrderCancelled(
                orderId
            )
        )
    }
}