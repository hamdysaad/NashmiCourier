package com.mnasat.nashmi.courier.presentation.notifications

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.shgardi.basecore.data.UserType
import com.shgardi.notifications.AbstractNotificationsActivity
import com.shgardi.notifications.NotificationType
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

        fun sendRefreshUnreadCountBroadCast(
            context: Context,
            type: NotificationType
        ) {
            AbstractNotificationsActivity.sendRefreshUnreadCountBroadCast(context,type)
        }

    }

}