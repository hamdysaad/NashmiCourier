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
import io.intercom.android.sdk.Intercom
import android.app.AlarmManager
import android.app.PendingIntent
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.fcm.MyFirebaseMessagingService


class NashmiApplication : Application(),Application.ActivityLifecycleCallbacks {

    override fun onActivityPaused(activity: Activity?) {

    }

    override fun onActivityResumed(activity: Activity?) {
    }

    override fun onActivityStarted(activity: Activity?) {
    }

    override fun onActivitySaveInstanceState(activity: Activity?, outState: Bundle?) {
    }

    override fun onActivityStopped(activity: Activity?) {
//        relaunchNotificationService()
    }

    override fun onActivityCreated(activity: Activity?, savedInstanceState: Bundle?) {
    }

    override fun onActivityDestroyed(activity: Activity?) {

    }

    companion object {
        var instance: NashmiApplication? = null
        var socketService: SocketService? = null
    }

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
        FastSave.init(applicationContext)
        instance = this
        Intercom.initialize(this, "android_sdk-8fcf45fb92073d0a54f28892ec2899b43fa94360", "t7nc7v52")
        MapsInitializer.initialize(this)
        createNotificationChannel(CHANNEL_ID)
//        createNotificationChannel(CHANNEL_CLICK)
        FCMManager.prepareFCMToken(baseContext)
        subscribeMainTopic()
    }

    /*fun relaunchNotificationService(){
        val restartService = Intent(applicationContext, MyFirebaseMessagingService::class.java)
        val pendingIntent = PendingIntent.getService(applicationContext, 1, restartService, PendingIntent.FLAG_ONE_SHOT)
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.set(AlarmManager.ELAPSED_REALTIME, 5000, pendingIntent)
    }*/

    private fun createNotificationChannel(channelType : String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(channelType, getString(R.string.app_name2), NotificationManager.IMPORTANCE_HIGH)
            notificationChannel.description = "Notification Channel"

            val manager: NotificationManager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(notificationChannel)
        }
    }
}