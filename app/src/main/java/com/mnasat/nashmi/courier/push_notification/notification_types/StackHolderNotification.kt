package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler

class StackHolderNotification(
    private val talqaRunningShiftHandler: TalqaRunningShiftHandler
): NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        if (remoteMessage.body == null) return
        try {
            sendNotification(context, remoteMessage)
            talqaRunningShiftHandler.setStackHolderFeature(
                remoteMessage.data["IsActive"].toBoolean(),
                remoteMessage.data["StakeholdersFeature"]?.toInt() ?: 0
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}