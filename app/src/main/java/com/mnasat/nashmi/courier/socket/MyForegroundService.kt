package com.mnasat.nashmi.courier.socket

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.shgardi.socket.SocketService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton


class MyForegroundService  constructor() : Service() {

    private lateinit var wakeLock: PowerManager.WakeLock

    companion object {
        const val ACTION_STOP_FOREGROUND_SERVICE =
            "com.mnasat.nashmi.courier.ACTION_STOP_FOREGROUND_SERVICE"
        private const val CHANNEL_ID = "ForegroundServiceChannel"
        private const val NOTIFICATION_ID = 1
    }


    private val stopForegroundReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == ACTION_STOP_FOREGROUND_SERVICE) {
                stopForegroundService()
            }
        }
    }

    private fun stopForegroundService() {
        // Stop the foreground service
        stopForeground(true)
        stopSelf()
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, createNotification())
        registerReceiver(stopForegroundReceiver, IntentFilter(ACTION_STOP_FOREGROUND_SERVICE))

        // Acquire a partial wake lock
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MyApp:MyWakeLock")
        wakeLock.acquire(10*60*1000L /*10 minutes*/)

        // Start the service in the foreground
        startForeground(NOTIFICATION_ID, createNotification())

    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        updateLocation()

        return START_STICKY
    }

    private fun updateLocation() {
        CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                delay(3000)
                Log.e("updateLocationBG", "updateLocationBG from service")
            }
        }
    }

    override fun onBind(intent: Intent): IBinder? {
        // Return null if you don't need to bind the service with an activity
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        // Unregister the broadcast receiver
        unregisterReceiver(stopForegroundReceiver)
        wakeLock.release()

    }

    private fun createNotification(): Notification {
        createNotificationChannel()

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Foreground Service")
            .setContentText("Your service is running in the foreground.")
            .setSmallIcon(R.drawable.ic_notification)
        // Add any additional settings or actions to the notification

        return notificationBuilder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Foreground Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
