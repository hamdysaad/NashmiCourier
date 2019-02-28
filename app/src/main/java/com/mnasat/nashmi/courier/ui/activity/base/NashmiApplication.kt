package com.mnasat.nashmi.courier.ui.activity.base

import android.app.Activity
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import com.appizona.yehiahd.fastsave.FastSave
import com.crashlytics.android.Crashlytics
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.utilis.CHANNEL_CLICK
import com.mnasat.nashmi.courier.utilis.CHANNEL_ID
import io.fabric.sdk.android.Fabric

class NashmiApplication : Application() {


    companion object {
        var socketService: SocketService? = null
        val mConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                socketService = (service as SocketService.LocalBinder).service
            }
            override fun onServiceDisconnected(name: ComponentName) {
                socketService = null
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        FastSave.init(applicationContext)
        startSocketService()

        createNotificationChannel(CHANNEL_ID)
        createNotificationChannel(CHANNEL_CLICK)

        if (applicationContext == null){
            val intent = Intent(applicationContext, SocketService::class.java)
            applicationContext.stopService(intent)
        }
    }



    private fun startSocketService() {
        val socketServiceIntent = Intent(this, SocketService::class.java)


        startService(socketServiceIntent)
        bindService(socketServiceIntent, mConnection, Context.BIND_AUTO_CREATE)
    }


    private fun createNotificationChannel(channelType : String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            var notificationChannel = NotificationChannel(channelType, "Nashmi", NotificationManager.IMPORTANCE_DEFAULT)
            notificationChannel.description = "Notification Channel"

            var manager: NotificationManager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(notificationChannel)
        }
    }



}