package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import base.shgardi.basestructure.huawei.push_notification.ShgardiRemoteMessages
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.activity.ShiftDetailsActivity
import com.mnasat.nashmi.courier.presentation.utiles.CHANNEL_ID2
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler

class ApproveShiftNotification(
    private val context: Context,
    private val remoteMessage: ShgardiRemoteMessages?
) {
    private var mNotificationId = 0

    fun sendNotification() {
        val notificationBuilder = getNotificationBuilder()
        val notificationManager: NotificationManager? =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationBuilder.setChannelId(MyCustomNotificationHandler.NOTIFICATION_CHANNEL_ID)
        notificationManager?.notify(mNotificationId, notificationBuilder.build())
    }

    private fun getPendingIntent(): PendingIntent? {
        val resultIntent = Intent(context, ShiftDetailsActivity::class.java).apply {
            putExtra(ShiftDetailsActivity.SHIFT_ID, getShiftId())
        }

        return TaskStackBuilder.create(context).run {
            addNextIntentWithParentStack(resultIntent)
            getPendingIntent(0, getPendingIntentFlag())
        }
    }

    private fun getShiftId(): Int {
        return remoteMessage?.data?.get("DriverShiftId")?.toIntOrNull() ?: 0
    }

    private fun getNotificationBuilder(): NotificationCompat.Builder {

        return NotificationCompat.Builder(context, CHANNEL_ID2)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(remoteMessage?.title)
            .setContentText(remoteMessage?.body)
            .setAutoCancel(true)
            .setOngoing(false)
            .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
            .setContentIntent(getPendingIntent())
            .setStyle(NotificationCompat.BigTextStyle().bigText(remoteMessage?.body))

    }

    private fun getPendingIntentFlag() = when {
        Build.VERSION.SDK_INT >= 31 -> PendingIntent.FLAG_IMMUTABLE
        Build.VERSION.SDK_INT >= 23 -> PendingIntent.FLAG_UPDATE_CURRENT
        else -> PendingIntent.FLAG_CANCEL_CURRENT
    }


}