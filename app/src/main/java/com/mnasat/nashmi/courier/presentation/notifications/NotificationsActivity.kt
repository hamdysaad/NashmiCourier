package com.mnasat.nashmi.courier.presentation.notifications

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.NotificationType
import base.shgardi.basestructure.presentation.notifications.AbstractNotificationsActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotificationsActivity: AbstractNotificationsActivity() {

    override val userType: Int
        get() = UserType.DRIVER.typeId


    companion object {

        fun start(
            context: Context,
            resultLauncher: ActivityResultLauncher<Intent>? = null,
            initialNotificationsCount: Int = 0,
            initialInboxCount: Int = 0,
            startOnTab: Int = 0,
        ) {
            val intent = Intent(context, NotificationsActivity::class.java).apply {
                putExtra(INITIAL_NOTIFICATIONS_COUNT_TAG, initialNotificationsCount)
                putExtra(INITIAL_INBOX_COUNT_TAG, initialInboxCount)
                putExtra(START_ON_TAB_POSITION_TAG, startOnTab)
            }

            if (resultLauncher != null)
                resultLauncher.launch(intent)
            else context.startActivity(intent)
        }

        fun sendRefreshUnreadCountBroadCast(context: Context,type: NotificationType) {
            AbstractNotificationsActivity.sendRefreshUnreadCountBroadCast(context,type)
        }

    }

}