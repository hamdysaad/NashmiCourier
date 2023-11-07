package com.mnasat.nashmi.courier.push_notification

import android.content.Context
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

interface NotificationHandler {
    fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages)
}