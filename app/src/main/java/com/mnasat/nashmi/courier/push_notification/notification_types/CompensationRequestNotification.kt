package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.presentation.utiles.NOTIFICATION_COMPENSATION_ID
import com.mnasat.nashmi.courier.presentation.utiles.NOTIFICATION_COMPENSATION_ID_KEY
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class CompensationRequestNotification: NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        val compensationId = remoteMessage.data[NOTIFICATION_COMPENSATION_ID_KEY]
        NotificationPrefs.setNotificationType(NotificationType.COMPENSATION_REQUEST)
        NotificationPrefs.setParameter(NOTIFICATION_COMPENSATION_ID, compensationId)
        sendNotification(context, remoteMessage)
    }
}