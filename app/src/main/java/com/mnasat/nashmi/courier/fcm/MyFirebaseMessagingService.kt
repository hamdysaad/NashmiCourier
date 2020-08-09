package com.mnasat.nashmi.courier.fcm


import android.annotation.SuppressLint
import android.app.Notification
import android.app.Notification.DEFAULT_SOUND
import android.app.Notification.DEFAULT_VIBRATE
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
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.navigation.NavDeepLinkBuilder
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.supportChat.model.FloatingButtonObserver
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.NotificationType.CHAT_SUPPORT_MESSAGE
import com.mnasat.nashmi.courier.utilis.NotificationType.NEW_ORDER
import com.mnasat.nashmi.courier.utilis.NotificationType.ORDER_CANCELED_BY_SYSTEM
import com.mnasat.nashmi.courier.utilis.NotificationType.PAYMENT

//import io.intercom.android.sdk.push.IntercomPushClient


class MyFirebaseMessagingService : FirebaseMessagingService() {
    private var withSound: Boolean = false
    internal var mNotificationId = 0
    var notificationSound: Uri? = null
    var notificationBuilder: NotificationCompat.Builder? = null
    private val TAG = "FCM Service"

    override fun onNewToken(s: String) {
        super.onNewToken(s)
        Log.e("NEW_TOKEN", s)
    }


    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        /*  //intercom notification
          if (intercomPushClient.isIntercomPush(remoteMessage!!.data)) {
              showIntercomNotification(remoteMessage)
              return
          }*/

        when (remoteMessage.data[FCM_NOTIFICATION_TYPE]) {

            NotificationType.COMPENSATION_REQUEST -> {
                typeCompensationRequest(remoteMessage = remoteMessage)
            }

            NotificationType.CHAT_MESSAGE -> {
                typeChatMessage()
            }

            CHAT_SUPPORT_MESSAGE -> {
                typeChatSupportMessage(remoteMessage = remoteMessage)
            }

            ORDER_CANCELED_BY_SYSTEM -> {
                typeOrderCancelledBySystem()
            }

            NEW_ORDER -> {
                typeNewOrder(remoteMessage = remoteMessage)
            }

            NotificationType.USER_SUSPENDED -> {
                typeUserSuspend()
            }

            NotificationType.USER_ACTIVATED -> {
                typeUserActivated()
            }

            PAYMENT -> {
                typePayment(remoteMessage = remoteMessage)
            }

        }

        //silent notification
        if (remoteMessage.data["Action"] == "logout") {
            doHandlerToast(this, this.getString(R.string.signed_in_from_another_device))
            logOut()
            return
        }

        if (remoteMessage!!.data.isNotEmpty()) {
            Log.d(TAG, "Message data : " + remoteMessage.data)
            sendNotification(remoteMessage)
        }

        if (remoteMessage.notification != null) {
            Log.d(TAG, "Message body : " + remoteMessage.notification!!.body)
            sendNotification(remoteMessage)
        }


    }

    private fun typePayment(remoteMessage: RemoteMessage) {
        try {
            onWalletUpdated()
            sendNotification(remoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return
    }

    private fun typeUserActivated() {
        try {
            val intent = Intent(NashmiApplication.instance, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            NashmiApplication.instance!!.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return
    }

    private fun typeUserSuspend() {
        try {
            val intent = Intent(NashmiApplication.instance, PendingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            NashmiApplication.instance!!.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return
    }

    private fun typeNewOrder(remoteMessage: RemoteMessage) {
        try {
            NewOrder(remoteMessage)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun typeOrderCancelledBySystem() {
        try {
            doHandlerToast(this, this.getString(R.string.order_canceled_by_support))
            orderCancelledBySystem()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun typeChatSupportMessage(remoteMessage: RemoteMessage) {
        SupportChatPrefs.setSessionId(remoteMessage.data["chatSessionId"]!!)
        SoundUtils.playReceiveSupportMessageSound()
        FloatingButtonObserver.isVisible.postValue(true)
        FloatingButtonObserver.notificationCount.postValue(++FloatingButtonObserver.count)
    }

    private fun typeChatMessage() {
        try {
            SoundUtils.playReceiveChatMessageSound()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun typeCompensationRequest(remoteMessage: RemoteMessage) {
        val compensationId = remoteMessage.data[NOTIFICATION_COMPENSATION_ID_KEY]
        NotificationPrefs.setNotificationType(NotificationType.COMPENSATION_REQUEST)
        NotificationPrefs.setParameter(NOTIFICATION_COMPENSATION_ID, compensationId)
        sendNotification(remoteMessage)

    }


    private fun onWalletUpdated() {
        val mainActivityIntent = Intent(PAYMENT)
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun orderCancelledBySystem() {
        val mainActivityIntent = Intent(ORDER_CANCELED_BY_SYSTEM)
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun NewOrder(remoteMessage: RemoteMessage) {
        val mainActivityIntent = Intent(NEW_ORDER).putExtra("fcmOrderId", remoteMessage.data["orderId"])
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    @SuppressLint("WrongConstant")
    private fun sendNotification(remoteMessage: RemoteMessage) {
        val intent = Intent(this, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.putExtra("notificationType", remoteMessage.data["notificationType"])
        if (remoteMessage.data["notificationType"] == NotificationType.CHAT_MESSAGE) {
            FastSave.getInstance().saveString(NOTIFICATION_TYPE, remoteMessage.data["notificationType"])
            FastSave.getInstance().saveString(ORDER_ID, remoteMessage.data["orderId"])
        }


        val pendingIntent: PendingIntent
        if (remoteMessage.data["notificationType"] == PAYMENT) {
            pendingIntent = NavDeepLinkBuilder(this)
                    .setComponentName(MainActivity::class.java)
                    .setGraph(R.navigation.nav_graph)
                    .setDestination(R.id.walletFragment)
                    .createPendingIntent()
        } else {
            pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT/*Flag indicating that this PendingIntent can be used only once.*/)
        }

        if (remoteMessage.data["notificationType"] != NEW_ORDER) {

//            withSound = true
//            notificationSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
//            try {
//                setNotificationBuilder(withSound, remoteMessage, pendingIntent)
//            } catch (e: KotlinNullPointerException) {
//                e.printStackTrace()
//            }

            withSound = false
            try {
                val notificationSound = Uri.parse(SoundUtils.uriString + R.raw.ring_tone_new_order)
                val ringTone = RingtoneManager.getRingtone(NashmiApplication.instance, notificationSound)
                setNotificationBuilder(withSound, remoteMessage, pendingIntent)
                ringTone.play()
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }


        } else if (remoteMessage.data["notificationType"] != PAYMENT) {
            withSound = false
            try {
                val notificationSound = Uri.parse(SoundUtils.uriString + R.raw.send_chat_message)
                val ringTone = RingtoneManager.getRingtone(NashmiApplication.instance, notificationSound)

                setNotificationBuilder(withSound, remoteMessage, pendingIntent)
                ringTone.play()
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }
        } else {
            withSound = false
            try {
                setNotificationBuilder(withSound, remoteMessage, pendingIntent)
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }

        }

        val ringTone = RingtoneManager.getRingtone(this, notificationSound)

        try {

            val notificationManager: NotificationManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attributes = AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build()

                val importance = NotificationManager.IMPORTANCE_MAX
                val notificationChannel = NotificationChannel(NOTIFICATION_CHANNEL_ID, getString(R.string.app_name2), importance)
                notificationChannel.enableLights(true)
                notificationChannel.lightColor = Color.RED
                notificationChannel.enableVibration(true)
                notificationChannel.setSound(notificationSound, attributes)
                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                notificationChannel.vibrationPattern = longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
                assert(notificationManager != null)
                notificationBuilder!!.setChannelId(NOTIFICATION_CHANNEL_ID)
                notificationBuilder!!.build().flags = NotificationCompat.PRIORITY_HIGH
                notificationManager.createNotificationChannel(notificationChannel)

            }

            if (withSound)
                ringTone.play()
            notificationManager.notify(mNotificationId, notificationBuilder!!.build())

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setNotificationBuilder(withSound: Boolean, remoteMessage: RemoteMessage, pendingIntent: PendingIntent) {
        if (withSound) {
            notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID2)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setLargeIcon(BitmapFactory.decodeResource(this.resources,
                            R.mipmap.ic_launcher))
                    .setContentTitle(remoteMessage.notification!!.title)
                    .setContentText(remoteMessage.notification!!.body)
                    .setAutoCancel(true)
                    .setOngoing(false)
                    .setLights(Color.RED, 1000, 1000)
                    .setDefaults(DEFAULT_SOUND and DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
                    .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))

                    //this addition
                    .setSound(notificationSound)

                    .setContentIntent(pendingIntent)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setStyle(androidx.media.app.NotificationCompat.MediaStyle())

        } else {
            notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID2)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setLargeIcon(BitmapFactory.decodeResource(this.resources,
                            R.mipmap.ic_launcher))
                    .setContentTitle(remoteMessage.notification!!.title)
                    .setContentText(remoteMessage.notification!!.body)
                    .setAutoCancel(true)
                    .setOngoing(false)
                    .setLights(Color.RED, 1000, 1000)
                    .setDefaults(DEFAULT_SOUND and DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
                    .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
                    .setContentIntent(pendingIntent)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setStyle(androidx.media.app.NotificationCompat.MediaStyle())

        }

    }


    companion object {
        val NOTIFICATION_CHANNEL_ID = "100012"

    }
}
