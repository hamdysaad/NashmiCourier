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
import com.mnasat.nashmi.courier.utilis.CHANNEL_ID
import com.mnasat.nashmi.courier.utilis.NOTIFICATION_TYPE
import com.mnasat.nashmi.courier.utilis.NotificationType
import android.content.ContentResolver
import android.net.Uri
import com.mnasat.nashmi.courier.BuildConfig
import android.os.PowerManager
import android.media.Ringtone




class MyFirebaseMessagingService : FirebaseMessagingService() {
    internal var mNotificationId = 0
    val NOTIFICATION_CHANNEL_ID = "10001"

    override fun onNewToken(s: String?) {
        super.onNewToken(s)
        Log.e("NEW_TOKEN", s)
    }




    override fun onMessageReceived(remoteMessage: RemoteMessage?) {

//        wakeScreenWhenNotificationReceived()

        if (remoteMessage!!.data.isNotEmpty()) {
            Log.d(TAG, "Message data : " + remoteMessage.data)
            sendNotification(remoteMessage)
        }

        if (remoteMessage.notification != null) {
            Log.d(TAG, "Message body : " + remoteMessage.notification!!.body)
            sendNotification(remoteMessage)
        }
    }


    private fun sendNotification(remoteMessage: RemoteMessage) {
        val intent = Intent(this, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.putExtra("notificationType", remoteMessage.data["notificationType"])
        if (remoteMessage.data["notificationType"] == NotificationType.CHAT_MESSAGE) {
            FastSave.getInstance().saveString(NOTIFICATION_TYPE, remoteMessage.data["notificationType"])
        }

        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT/*Flag indicating that this PendingIntent can be used only once.*/)
        val notificationSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val r = RingtoneManager.getRingtone(this, notificationSound)
       /* val sound = Uri.parse("android.resource://" +
                getApplicationContext().packageName +
                "/" + R.raw.chimes_glassy)*/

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
/*
        with(NotificationManagerCompat.from(this)) {
            notify(System.currentTimeMillis().toInt(), notificationBuilder.build())*/

        val notificationManager: NotificationManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val attributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()

            val importance = NotificationManager.IMPORTANCE_HIGH
            val notificationChannel = NotificationChannel(NOTIFICATION_CHANNEL_ID, getString(R.string.app_name2), importance)
            notificationChannel.enableLights(true)
            notificationChannel.lightColor = Color.RED
            notificationChannel.enableVibration(true)
            notificationChannel.setSound(notificationSound, attributes)
            notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            notificationChannel.vibrationPattern = longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
            assert(notificationManager != null)
            notificationBuilder.setChannelId(NOTIFICATION_CHANNEL_ID)
            notificationManager.createNotificationChannel(notificationChannel)
        }

        r.play()



        notificationManager.notify(mNotificationId, notificationBuilder.build())
    }


    private fun wakeScreenWhenNotificationReceived(){
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        val isScreenOn = pm.isScreenOn
        Log.e("screen on.................................", "" + isScreenOn)
        if (isScreenOn == false) {
            val wl = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.ON_AFTER_RELEASE, "MyLock")
            wl.acquire(10000)
            val wl_cpu = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MyCpuLock")

            wl_cpu.acquire(10000)
        }
    }

    companion object {
        private val TAG = "FCM Service"
    }
}
