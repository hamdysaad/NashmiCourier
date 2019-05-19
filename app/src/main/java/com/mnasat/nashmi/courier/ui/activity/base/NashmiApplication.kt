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
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.iid.FirebaseInstanceId
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.fcm.FCMManager.subscribeMainTopic
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.utilis.CHANNEL_CLICK
import com.mnasat.nashmi.courier.utilis.CHANNEL_ID
import com.mnasat.nashmi.courier.utilis.PrefsUtils
import io.fabric.sdk.android.Fabric

class NashmiApplication : Application() {

    companion object {
        var instance: NashmiApplication? = null
        var socketService: SocketService? = null
    }

    override fun onCreate() {
        super.onCreate()
        FastSave.init(applicationContext)
        instance = this
        MapsInitializer.initialize(this)
        createNotificationChannel(CHANNEL_ID)
        createNotificationChannel(CHANNEL_CLICK)
        FCMManager.prepareFCMToken(baseContext)
        subscribeMainTopic()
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