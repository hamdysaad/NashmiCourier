package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class CourierDocumentsUpdatedNotification : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            sendActionToDocumentsScreen(context)
            sendNotification(context, remoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun sendActionToDocumentsScreen(context: Context) {
        LocalBroadcastManager.getInstance(context)
            .sendBroadcast(Intent(NotificationType.COURIER_DOCUMENTS_UPDATED))
    }
}