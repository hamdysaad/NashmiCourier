package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.assigning.AssigningSound
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import com.shgardi.basecore.utils.toJsonObject
import com.shgardi.basecore.utils.toJsonString
import timber.log.Timber

class OrderManuallyAssignedNotification(
    private val ordersQueue: OrdersQueue,
    private val runningOrders: RunningOrders,
    private val shgardiRemoteMessages: ShgardiRemoteMessages,
    ): NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            Timber.e("OrderManuallyAssignedNotification remoteMessage:${remoteMessage.toJsonString()}")
            ordersQueue.refresh()
            runningOrders.refresh()
            sendNotification(context, remoteMessage)
            val orderId = shgardiRemoteMessages.body?.toJsonObject()?.get("orderId")?.asString
            val sound = shgardiRemoteMessages.toJsonObject()?.get("sound")?.asString
            Timber.e("OrderManuallyAssignedNotification remoteMessage:${remoteMessage.toJsonString()}")
            AssigningSound.play(orderId, sound ?: "")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}