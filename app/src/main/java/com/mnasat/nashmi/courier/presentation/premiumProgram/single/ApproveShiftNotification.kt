package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.AudioAttributes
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

    @SuppressLint("WrongConstant")
    fun sendNotification() {

        val notificationBuilder=getNotificationBuilder()
        val notificationManager: NotificationManager? =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

            val importance = NotificationManager.IMPORTANCE_MAX
            val notificationChannel = NotificationChannel(
                MyCustomNotificationHandler.NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.app_name2),
                importance
            )
            notificationChannel.enableLights(true)
            notificationChannel.lightColor = Color.RED
            notificationChannel.enableVibration(true)
            notificationChannel.setSound(null, attributes)
            notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            notificationChannel.vibrationPattern =
                longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
            notificationBuilder.setChannelId(MyCustomNotificationHandler.NOTIFICATION_CHANNEL_ID)
            notificationBuilder.build().flags = NotificationCompat.PRIORITY_HIGH
            notificationManager?.createNotificationChannel(notificationChannel)

        }

        notificationManager?.notify(mNotificationId, notificationBuilder.build())
    }

    private fun getPendingIntent(): PendingIntent? {
        val resultIntent = Intent(context, ShiftDetailsActivity::class.java).apply {
            putExtra(ShiftDetailsActivity.SHIFT_ID, 360)
        }

        return TaskStackBuilder.create(context).run {
            addNextIntentWithParentStack(resultIntent)
            getPendingIntent(0, getPendingIntentFlag())
        }
    }

    private fun getNotificationBuilder(): NotificationCompat.Builder {

        return NotificationCompat.Builder(context, CHANNEL_ID2)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(remoteMessage?.title)
            .setContentText(remoteMessage?.body)
            .setAutoCancel(true)
            .setOngoing(false)
            .setLights(Color.RED, 1000, 1000)
            .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
            .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
            .setContentIntent(getPendingIntent())
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setStyle(NotificationCompat.BigTextStyle().bigText(remoteMessage?.body))

    }

    private fun getPendingIntentFlag() = when {
        Build.VERSION.SDK_INT >= 31 -> PendingIntent.FLAG_IMMUTABLE
        Build.VERSION.SDK_INT >= 23 -> PendingIntent.FLAG_UPDATE_CURRENT
        else -> PendingIntent.FLAG_CANCEL_CURRENT
    }


}