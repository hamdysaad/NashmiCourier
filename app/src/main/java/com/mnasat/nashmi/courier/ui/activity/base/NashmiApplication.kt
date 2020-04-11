package com.mnasat.nashmi.courier.ui.activity.base

import android.annotation.SuppressLint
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
//import io.intercom.android.sdk.Intercom
import android.app.AlarmManager
import android.app.PendingIntent
/*import cafe.adriel.androidaudioconverter.AndroidAudioConverter
import cafe.adriel.androidaudioconverter.callback.ILoadCallback*/
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.fcm.MyFirebaseMessagingService
import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs


class NashmiApplication : Application(), Application.ActivityLifecycleCallbacks {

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
        var isAppInForeground = true

        var accessToken: String = ""
        var refreshToken: String = ""

        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context
    }

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(this)
        FastSave.init(applicationContext)
        NotificationPrefs.init(applicationContext)
        SupportChatPrefs.init(applicationContext)
        instance = this
        context = applicationContext
//        Intercom.initialize(this, "android_sdk-8fcf45fb92073d0a54f28892ec2899b43fa94360", "t7nc7v52")
        MapsInitializer.initialize(this)
        createNotificationChannel(CHANNEL_ID)
        FCMManager.prepareFCMToken(baseContext)
        subscribeMainTopic()

//        initAudioConverter()

    }

/*    private fun initAudioConverter(){
        AndroidAudioConverter.load(this, object : ILoadCallback {
            override fun onSuccess() {
                // Great!
            }

            override fun onFailure(error: Exception) {
                // FFmpeg is not supported by device
            }
        })
    }*/

    private fun createNotificationChannel(channelType: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(channelType, getString(R.string.app_name2), NotificationManager.IMPORTANCE_HIGH)
            notificationChannel.description = "Notification Channel"

            val manager: NotificationManager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(notificationChannel)
        }
    }
}