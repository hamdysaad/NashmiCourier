package com.mnasat.nashmi.courier.push_notification

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.getNotificationType
import com.mnasat.nashmi.courier.presentation.splash.SplashActivity
import com.mnasat.nashmi.courier.presentation.utiles.CHANNEL_ID2
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.presentation.utiles.SoundUtils
import com.mnasat.nashmi.courier.presentation.utiles.orderId
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import shgardi.finance.wallet.presentation.WalletCourierActivity
import timber.log.Timber


@SuppressLint("WrongConstant")
fun sendNotification(
    context: Context, remoteMessage: ShgardiRemoteMessages, withSoundB: Boolean = false
) {
    var notificationBuilder: NotificationCompat.Builder? = null
    val mNotificationId = 0
    val notificationType = remoteMessage.data["notificationType"]
    Timber.e("notificationType $notificationType")
    Timber.e("remoteMessage.data[notificationType] ${remoteMessage.data["notificationType"]}")
    Timber.e("remoteMessage.getNotificationType() ${remoteMessage.getNotificationType()}")
    if (!remoteMessage.isHasNotification) return
    else if (remoteMessage.title == null && remoteMessage.body == null) return
    val notificationSound = null
    var withSound = withSoundB
    val intent = Intent(context, SplashActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
    intent.putExtra(orderId, remoteMessage.data["orderId"])
    intent.putExtra("notificationType", notificationType)

    val pendingIntent: PendingIntent = if (notificationType == NotificationType.PAYMENT) {
        val walletIntent = Intent(context, WalletCourierActivity::class.java)
        PendingIntent.getActivity(
            context, 0, walletIntent, getPendingIntentFlag()
        )
    } else {
        PendingIntent.getActivity(context, 0, intent, getPendingIntentFlag())
    }
    /*ON NEW ORDER NOTIFICATION*/
    if (notificationType == NotificationType.NEW_ORDER) {
        try {
            withSound = remoteMessage.sound != null
            notificationBuilder =
                setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)
        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        }
    } else if (notificationType != NotificationType.PAYMENT) {
        withSound = false
        try {
            val notificationSound = Uri.parse(SoundUtils.uriString + R.raw.send_chat_message)
            val ringTone = RingtoneManager.getRingtone(NashmiApplication.context, notificationSound)
            setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)
            ringTone.play()
            onWalletUpdated()
        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        }
    } else {
        try {
            notificationBuilder =
                setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)
        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        }
    }

    try {
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION).build()

            val importance = NotificationManager.IMPORTANCE_MAX
            val notificationChannel = NotificationChannel(
                MyCustomNotificationHandler.NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.app_name2),
                importance
            )
            notificationChannel.enableLights(true)
            notificationChannel.lightColor = Color.RED
            notificationChannel.enableVibration(true)
            notificationChannel.setSound(notificationSound, attributes)
            notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            notificationChannel.vibrationPattern =
                longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
            notificationBuilder?.setChannelId(MyCustomNotificationHandler.NOTIFICATION_CHANNEL_ID)
            notificationBuilder?.build()?.flags = NotificationCompat.PRIORITY_HIGH
            notificationManager.createNotificationChannel(notificationChannel)

        }

        notificationManager.notify(mNotificationId, notificationBuilder!!.build())

        // if (withSound)
        //   ringTone.play()

    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun setNotificationBuilder(
    context: Context,
    withSound: Boolean,
    remoteMessage: ShgardiRemoteMessages,
    pendingIntent: PendingIntent
): NotificationCompat.Builder {
    val notificationBuilder: NotificationCompat.Builder?

    if (withSound) {
        notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID2).setLargeIcon(
            BitmapFactory.decodeResource(
                context.resources, R.mipmap.ic_launcher
            )
        ).setSmallIcon(R.drawable.ic_notification).setContentTitle(remoteMessage?.title)
            .setContentText(remoteMessage?.body).setAutoCancel(true).setOngoing(false)
            .setLights(Color.RED, 1000, 1000)
            .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
            .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000)).setSound(null)
            .setContentIntent(pendingIntent).setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setStyle(NotificationCompat.BigTextStyle().bigText(remoteMessage?.body))

    } else {
        notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID2).setLargeIcon(
            BitmapFactory.decodeResource(
                context.resources, R.mipmap.ic_launcher
            )
        ).setSmallIcon(R.drawable.ic_notification).setContentTitle(remoteMessage?.title)
            .setContentText(remoteMessage?.body).setAutoCancel(true).setOngoing(false)
            .setLights(Color.RED, 1000, 1000)
            .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
            .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
            .setContentIntent(pendingIntent).setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setStyle(NotificationCompat.BigTextStyle().bigText(remoteMessage?.body))

    }
    return notificationBuilder
}

private fun onWalletUpdated() {
    val mainActivityIntent = Intent(NotificationType.PAYMENT)
    LocalBroadcastManager.getInstance(NashmiApplication.context)
        .sendBroadcast(mainActivityIntent)
}

private fun getPendingIntentFlag(): Int {
    return when {
        Build.VERSION.SDK_INT >= 31 -> PendingIntent.FLAG_IMMUTABLE
        Build.VERSION.SDK_INT >= 23 -> PendingIntent.FLAG_UPDATE_CURRENT
        else -> PendingIntent.FLAG_CANCEL_CURRENT
    }
}
