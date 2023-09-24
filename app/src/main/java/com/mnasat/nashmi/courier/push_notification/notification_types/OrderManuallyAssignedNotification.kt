package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class OrderManuallyAssignedNotification(
    private val ordersQueue: OrdersQueue,
    private val runningOrders: RunningOrders,
    ): NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            ordersQueue.refresh()
            runningOrders.refresh()
            sendNotification(context, remoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}