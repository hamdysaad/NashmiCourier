package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import timber.log.Timber

class OrderDeliveredConfirmationNotification : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            onUserOrderRecieveConfirmation(remoteMessage.data["orderId"])
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun onUserOrderRecieveConfirmation(s: String?) {
        Timber.e("onUserOrderRecieveConfirmationNotification")
    }
}