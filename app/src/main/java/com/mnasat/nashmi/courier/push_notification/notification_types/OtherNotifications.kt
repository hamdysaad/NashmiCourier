package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.presentation.base.LifecycleApp
import com.mnasat.nashmi.courier.presentation.utiles.doHandlerToast
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.App
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class OtherNotifications(
    private val app: App,
    private val logoutUtils: CourierLogoutManger,
) : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        //silent notification
        if (remoteMessage.data["Action"] == "logout") {
            val currActivity = (app as LifecycleApp).mCurrentActivity
            currActivity?.getString(R.string.signed_in_from_another_device)
                ?.let { doHandlerToast(context, it) }
            logoutUtils.logout(context)
            return
        }
        sendNotification(context, remoteMessage)
    }
}