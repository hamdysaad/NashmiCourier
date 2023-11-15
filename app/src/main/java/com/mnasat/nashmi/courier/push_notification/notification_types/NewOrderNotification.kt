package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.google.gson.Gson
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.SoundUtils
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import timber.log.Timber
import javax.inject.Inject

class NewOrderNotification @Inject constructor(
    private val ordersQueue: OrdersQueue,
): NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        var newRemoteMessage: ShgardiRemoteMessages = remoteMessage
        try {
            if (remoteMessage.isHasNotification.not()) {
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
            }

            sendNotification(context, newRemoteMessage, false)
            SoundUtils.playNewOrder()
            newOrder(remoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun newOrder(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("NewOrder ${remoteMessage.data}")
        try {
            val orderModel = Gson().fromJson(remoteMessage.data["order"], OrderModel::class.java)
            ordersQueue.newOrderFromPushNotification(orderModel)
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }
    }
}