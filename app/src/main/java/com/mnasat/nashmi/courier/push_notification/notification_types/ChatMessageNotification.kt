package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import android.content.Intent
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.clean.presentation.chat.CourierChatActivity
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.presentation.utiles.SoundUtils
import com.mnasat.nashmi.courier.push_notification.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import timber.log.Timber

class ChatMessageNotification : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        onNewChatMessage(remoteMessage, context)
    }

    private fun onNewChatMessage(remoteMessage: ShgardiRemoteMessages, context: Context) {
        val currentActivity = (context as? NashmiApplication)?.mCurrentActivity
        try {
            NotificationPrefs.setNotificationType(NotificationType.CHAT_MESSAGE)
            SoundUtils.playReceiveChatMessageSound()
            val orderId = remoteMessage.data["orderId"].toString()
            Timber.d("notification message ${remoteMessage.data}")
            Timber.d("message body }")
            CourierChatActivity.sendNewMessagesFromNotificationBroadcast(context, orderId)
            if (currentActivity !is CourierChatActivity || currentActivity.getOrderId() != orderId) {
                sendNotification(context, remoteMessage)
                context.sendBroadcast(Intent(MyCustomNotificationHandler.REFRESH_UNREAD_MESSAGES_COUNT_ACTION).apply {
                    putExtra(MyCustomNotificationHandler.ORDER_ID_TAG, getRealOrderId(orderId))
                })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getRealOrderId(messageJson: String): String? {
        return try {
            val json = Gson().fromJson(messageJson, JsonObject::class.java)
            json["OrderId"].asString
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }

    }
}