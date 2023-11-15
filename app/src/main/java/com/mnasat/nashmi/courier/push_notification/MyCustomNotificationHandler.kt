package com.mnasat.nashmi.courier.push_notification

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Parcelable
import androidx.core.app.NotificationCompat
import androidx.databinding.ktx.BuildConfig
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.shgardilogger.data.db.notification.NotificationModel
import com.example.shgardilogger.data.db.notification.NotificationTypeEnum
import com.example.shgardilogger.presentation.handler.ShgardiLoggerHandler
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.clean.presentation.chat.CourierChatActivity
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaidSocketListener
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaymentTypeUpdatedSocketListener
import com.mnasat.nashmi.courier.getNotificationType
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.authentication.suspension.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.base.LifecycleApp
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.notifications.NotificationsActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.splash.SplashActivity
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.SoundUtils.playOrderIsCancelledSound
import com.shgardi.basecore.App
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler
import com.shgardi.intercom.handlePush
import kotlinx.android.parcel.Parcelize
import shgardi.finance.wallet.presentation.WalletCourierActivity
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MyCustomNotificationHandler @Inject constructor() {

    private var mNotificationId = 0
    private var notificationBuilder: NotificationCompat.Builder? = null
    @Inject
    lateinit var notificationFactory: NotificationFactory

    private lateinit var shgardiLoggerHandler: ShgardiLoggerHandler

    fun handleNotification(
        context: Context, shgardiRemoteMessages: ShgardiRemoteMessages
    ) {

        shgardiLoggerHandler = ShgardiLoggerHandler.getInstance()
        Timber.e("NEWNOTIFICATION - data ${shgardiRemoteMessages.data}")
        Timber.e("NEWNOTIFICATION - body ${shgardiRemoteMessages.body}")
        var remoteMessage = shgardiRemoteMessages
        AssigningLog.e(remoteMessage.data)
        NotificationsActivity.sendRefreshUnreadCountBroadCast(
            context, remoteMessage.getNotificationType()
        )

        //Intercome push
        handlePush(
            (NashmiApplication.context) as Application, shgardiRemoteMessages.data
        )

        val notificationType = remoteMessage.data["notificationType"]


        //log into shgardi logger
        logNotification(remoteMessage, notificationType)


        val notificationFactoryType = notificationType?.let {
            notificationFactory.createNotificationInstance(
                it
            )
        }
        notificationFactoryType?.handleNotification(context, remoteMessage)
    }

private fun logNotification(remoteMessage: ShgardiRemoteMessages, notificationType: String?) {
    if (BuildConfig.DEBUG.not()) return
    shgardiLoggerHandler.logNotification(
        notificationModel = NotificationModel(
            notificationTypeName = notificationType,
            notificationType = NotificationTypeEnum.PUSH.type,
            notificationHeader = remoteMessage.title,
            notificationBody = remoteMessage.body,
            notificationData = remoteMessage.data.toString(),
        )
    )
}

    private fun onWalletUpdated() {
        val mainActivityIntent = Intent(NotificationType.PAYMENT)
        LocalBroadcastManager.getInstance(NashmiApplication.context)
            .sendBroadcast(mainActivityIntent)
    }

    @SuppressLint("WrongConstant")
    fun sendNotification(
        context: Context, remoteMessage: ShgardiRemoteMessages, withSoundB: Boolean = false
    ) {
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

        val pendingIntent: PendingIntent
        if (notificationType == NotificationType.PAYMENT) {
            val walletIntent = Intent(context, WalletCourierActivity::class.java)
            pendingIntent = PendingIntent.getActivity(
                context, 0, walletIntent, getPendingIntentFlag()
            )
        } else {
            pendingIntent = PendingIntent.getActivity(context, 0, intent, getPendingIntentFlag())
        }
        /*ON NEW ORDER NOTIFICATION*/
        if (notificationType == NotificationType.NEW_ORDER) {
            try {
                withSound = remoteMessage.sound != null
                setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }
        } else if (notificationType != NotificationType.PAYMENT) {
            withSound = false
            try {
                val notificationSound = Uri.parse(SoundUtils.uriString + R.raw.send_chat_message)
                val ringTone =
                    RingtoneManager.getRingtone(NashmiApplication.context, notificationSound)
                setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)
                ringTone.play()
                onWalletUpdated()
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }
        } else {
            try {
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
                    NOTIFICATION_CHANNEL_ID, context.getString(R.string.app_name2), importance
                )
                notificationChannel.enableLights(true)
                notificationChannel.lightColor = Color.RED
                notificationChannel.enableVibration(true)
                notificationChannel.setSound(notificationSound, attributes)
                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                notificationChannel.vibrationPattern =
                    longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
                notificationBuilder?.setChannelId(NOTIFICATION_CHANNEL_ID)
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
    ) {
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
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "100012"

        const val REFRESH_UNREAD_MESSAGES_COUNT_ACTION = "refresh_unread_chat_count"
        const val ORDER_ID_TAG = "orderId"
    }

    private fun getTopActivity(context: Context): String? {
        try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val taskInfo = am.appTasks
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Timber.d("CURRENT Activity ::%s", taskInfo[0].taskInfo.baseActivity?.className)
                val componentInfo = taskInfo[0].taskInfo.baseActivity
                return componentInfo?.className
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        return ""
    }


    private fun getPendingIntentFlag(): Int {
        return when {
            Build.VERSION.SDK_INT >= 31 -> PendingIntent.FLAG_IMMUTABLE
            Build.VERSION.SDK_INT >= 23 -> PendingIntent.FLAG_UPDATE_CURRENT
            else -> PendingIntent.FLAG_CANCEL_CURRENT
        }
    }

}

@Parcelize
data class Suspend(
    val isTempSuspenden: Boolean, val suspendedTill: Long, val reason: String
) : Parcelable {}