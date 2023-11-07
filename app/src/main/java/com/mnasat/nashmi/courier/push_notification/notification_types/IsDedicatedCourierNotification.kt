package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class IsDedicatedCourierNotification(
    private val updateDriverLocationSingle: UpdateDriverLocationSingle
) : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        val isDedicated = remoteMessage.data["IsDedicatedCourier"].toBoolean()
        updateDriverLocationSingle.setIsDedicated(isDedicated)
        sendNotification(context ,remoteMessage)
    }
}