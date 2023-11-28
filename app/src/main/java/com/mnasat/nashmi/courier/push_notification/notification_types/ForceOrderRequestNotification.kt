package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class ForceOrderRequestNotification(
    private val profilePref: ProfilePref,
    private val auth: ShgardiAuthenticate,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,

    ) : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        var newRemoteMessage: ShgardiRemoteMessages = remoteMessage
        if (auth.isLoggedIn().not()) return
        if (profilePref.getUserInfo().isSuspended == true) return
        updateDriverLocationSingle.blockForceAssign()
        AssigningLog.e("notification = FORCE_ORDER_REQUESTED")
        try {
            if (remoteMessage.isHasNotification.not()) {
                val data = remoteMessage.data
                val title = data["Title"] ?: ""
                val body = data["Text"] ?: ""
                val sound = data["Sound"] ?: ""
                newRemoteMessage = ShgardiRemoteMessages(
                    title = title,
                    sound = sound,
                    body = body,
                    data = remoteMessage.data,
                    isHasNotification = true,
                    image = remoteMessage.image
                )
            }

            (context as? NashmiApplication)?.isApplicationActive ?: return
            sendNotification(context, newRemoteMessage, false)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}