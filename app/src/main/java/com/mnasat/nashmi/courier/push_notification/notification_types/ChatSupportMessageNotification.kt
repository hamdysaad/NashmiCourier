package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import timber.log.Timber

class ChatSupportMessageNotification: NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        Timber.e("CHAT SUPPORT MESSAGE NOTIFICATION")
    }
}