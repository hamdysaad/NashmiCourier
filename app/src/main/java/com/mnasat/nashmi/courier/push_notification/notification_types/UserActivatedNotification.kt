package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import android.content.Intent
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class UserActivatedNotification(
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val profilePref: ProfilePref
) : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        handleUserActivation(context, remoteMessage)
    }

    private fun handleUserActivation(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            updateDriverLocationSingle.refreshGetCurrentLocation()
            val isActivated = remoteMessage.data["isActivated"]?.toBoolean()
            val title = remoteMessage.data["title"]
            val message = remoteMessage.data["message"]
                ?: (if (isActivated == true) context.getString(R.string.user_activated) else context.getString(
                    R.string.user_deactived_msg
                ))

            profilePref.setUserInfo(profilePref.getUserInfo().apply {
                this.isActivated = isActivated
            })

            context.sendBroadcast(Intent(MainActivity.USER_ACTIVATED_INTENT_FILTER).apply {
                putExtra(MainActivity.IS_ACTIVE_TAG, isActivated)
            })

            sendNotification(
                context = context, remoteMessage = ShgardiRemoteMessages(
                    data = HashMap<String, String>().toMutableMap(),
                    body = message,
                    title = title,
                    isHasNotification = true,
                    sound = null,
                    image = remoteMessage.image
                ), withSoundB = true
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}