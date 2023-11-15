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

class OrderCanceledBySystemNotification(
    private val orderCancellation: OrderCancellation,
) : NotificationHandler {

    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            SoundUtils.playOrderIsCancelledSound()
            doHandlerToast(context, context.getString(R.string.order_canceled_by_support))
            orderCancelledBySystem(remoteMessage)
            sendNotification(context, remoteMessage)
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