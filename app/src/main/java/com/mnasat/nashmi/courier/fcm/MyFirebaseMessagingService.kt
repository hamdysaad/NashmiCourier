package com.mnasat.nashmi.courier.fcm


import android.app.Notification
import android.app.Notification.DEFAULT_SOUND
import android.app.Notification.DEFAULT_VIBRATE
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.appizona.yehiahd.fastsave.FastSave

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import android.content.ContentResolver
import android.net.Uri
import com.mnasat.nashmi.courier.BuildConfig
import android.os.PowerManager
import android.media.Ringtone
import android.provider.Settings
import android.view.WindowManager
import android.widget.RemoteViews
import androidx.navigation.NavDeepLinkBuilder
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.APICaller.context
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.main.refreshMainActivity
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.NotificationType.ORDER_CANCELED_BY_SYSTEM
import com.mnasat.nashmi.courier.utilis.NotificationType.PAYMENT
import io.intercom.android.sdk.push.IntercomPushClient


class MyFirebaseMessagingService : FirebaseMessagingService() {
    internal var mNotificationId = 0
    val NOTIFICATION_CHANNEL_ID = "10001"
    private val intercomPushClient = IntercomPushClient()


    override fun onNewToken(s: String?) {
        super.onNewToken(s)
        Log.e("NEW_TOKEN", s)
    }


    override fun onMessageReceived(remoteMessage: RemoteMessage?) {

        //intercom notification
        if (intercomPushClient.isIntercomPush(remoteMessage!!.data)) {
            showIntercomNotification(remoteMessage)
            return
        }

        if (remoteMessage!!.data.isNotEmpty()) {
            Log.d(TAG, "Message data : " + remoteMessage.data)
            sendNotification(remoteMessage)
        }



        if (remoteMessage.data["notificationType"] == NotificationType.NEW_ORDER){
           /* val pm = this.getSystemService(Context.POWER_SERVICE) as PowerManager
            val isScreenOn = if (Build.VERSION.SDK_INT >= 20) pm.isInteractive else pm.isScreenOn // check if screen is on
            if (!isScreenOn) {
                val wl = pm.newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "myApp:notificationLock")
                wl.acquire(3000) //set your time in milliseconds
            }*/


        }

        //silent notification
        if (remoteMessage.data["Action"] == "logout") {
            doHandlerToast(this, this.getString(R.string.signed_in_from_another_device))
            logOut()
            return
        }


        //order canceled by system
        if (remoteMessage.data["notificationType"] == NotificationType.ORDER_CANCELED_BY_SYSTEM) {
            try {
                doHandlerToast(this, "order canceled by system")
//                refreshMainActivity()
                orderCancelledBySystem()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }

        if (remoteMessage.data["notificationType"] == NotificationType.USER_SUSPENDED) {
            try {
                val intent = Intent(NashmiApplication.instance, PendingActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                NashmiApplication.instance!!.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }


        if (remoteMessage.data["notificationType"] == NotificationType.USER_ACTIVATED) {
            try {
                val intent = Intent(NashmiApplication.instance, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                NashmiApplication.instance!!.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }



        if (remoteMessage.data["notificationType"] == PAYMENT) {
            try {
                onWalletUpdated()
                sendNotification(remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }

        if (remoteMessage.notification != null) {
            Log.d(TAG, "Message body : " + remoteMessage.notification!!.body)
            sendNotification(remoteMessage)
        }


    }


    private fun onWalletUpdated() {
        val mainActivityIntent = Intent(PAYMENT)
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun orderCancelledBySystem() {
        val mainActivityIntent = Intent(ORDER_CANCELED_BY_SYSTEM)
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun sendNotification(remoteMessage: RemoteMessage) {
        val intent = Intent(this, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.putExtra("notificationType", remoteMessage.data["notificationType"])
        if (remoteMessage.data["notificationType"] == NotificationType.CHAT_MESSAGE) {
            FastSave.getInstance().saveString(NOTIFICATION_TYPE, remoteMessage.data["notificationType"])
        }


        /*val contentView = RemoteViews(packageName, R.layout.push_notification_custom_view)
        contentView.setImageViewResource(R.id.image, R.mipmap.ic_launcher)
        contentView.setTextViewText(R.id.title, "Custom notification")
        contentView.setTextViewText(R.id.text, "This is a custom layout")*/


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

        val notificationSound: Uri? = if (remoteMessage.data["notificationType"] == NotificationType.NEW_ORDER) {
            Uri.parse("android.resource://" +
                    applicationContext.packageName +
                    "/" + R.raw.order)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }

        val ringTone = RingtoneManager.getRingtone(this, notificationSound)

        try {
            val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(remoteMessage.notification!!.title)
                    .setContentText(remoteMessage.notification!!.body)
                    .setAutoCancel(true)
                    .setOngoing(true)
                    .setLights(Color.RED, 1000, 1000)
                    .setDefaults(DEFAULT_SOUND and DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
                    .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
                    .setSound(notificationSound)
                    .setContentIntent(pendingIntent)
//                    .setContent(contentView)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setPriority(NotificationCompat.PRIORITY_MAX)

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
                notificationBuilder.setChannelId(NOTIFICATION_CHANNEL_ID)
                notificationBuilder.build().flags = NotificationCompat.PRIORITY_HIGH
                notificationManager.createNotificationChannel(notificationChannel)

            }

            ringTone.play()
            notificationManager.notify(mNotificationId, notificationBuilder.build())


        } catch (e: Exception) {

        }
    }




    companion object {
        private val TAG = "FCM Service"
    }
}
