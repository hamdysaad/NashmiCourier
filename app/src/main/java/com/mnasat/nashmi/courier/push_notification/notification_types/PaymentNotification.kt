package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class PaymentNotification: NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            onWalletUpdated()
            sendNotification(context, remoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    private fun onWalletUpdated() {
        val mainActivityIntent = Intent(NotificationType.PAYMENT)
        LocalBroadcastManager.getInstance(context)
            .sendBroadcast(mainActivityIntent)
    }
}