package com.mnasat.nashmi.courier.base


import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import base.shgardi.basestructure.App_base.data.ApiConstants
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.MapsInitializer
import com.instabug.library.Instabug
import com.instabug.library.invocation.InstabugInvocationEvent
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.local.prefrences.MultipleOrderPrefs
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager.subscribeMainTopic
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.SupportChatPrefs
import com.mnasat.nashmi.courier.revamp.base_integration.LifecycleApp
import com.mnasat.nashmi.courier.service.signalr.connectivity.NetworkSchedulerService
import com.mnasat.nashmi.courier.presentation.utiles.CHANNEL_ID
import com.mnasat.nashmi.courier.presentation.utiles.INSTABUG_ID
import com.mnasat.nashmi.courier.presentation.utiles.INTERCOM_API_KEY
import com.mnasat.nashmi.courier.presentation.utiles.INTERCOM_APP_ID
import io.intercom.android.sdk.Intercom
import io.reactivex.plugins.RxJavaPlugins
import timber.log.Timber


class NashmiApplication : LifecycleApp() {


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

        Timber.e(ApiConstants.getBaseUrl())

        FastSave.init(applicationContext)
        NotificationPrefs.init(applicationContext)
        SupportChatPrefs.init(applicationContext)
        MultipleOrderPrefs.init(applicationContext)
        instance = this
        context = applicationContext
//        Intercom.initialize(this, "android_sdk-8fcf45fb92073d0a54f28892ec2899b43fa94360", "t7nc7v52")
        MapsInitializer.initialize(this)
        createNotificationChannel(CHANNEL_ID)
       // FCMManager.prepareFCMToken(baseContext)
        subscribeMainTopic()
        scheduleNetworkAlarmJob()
        addGeneralizedRxErrorHandler()
        initInstaBug()
        integrateWithInterCome()
    }

    private fun integrateWithInterCome() {
      Intercom.initialize(this, INTERCOM_API_KEY, INTERCOM_APP_ID)
    }

    private fun addGeneralizedRxErrorHandler() {
        RxJavaPlugins.setErrorHandler {
        }
    }

    private fun initInstaBug() {
        Instabug.Builder(this, INSTABUG_ID)
                .setInvocationEvents(
                        InstabugInvocationEvent.SHAKE)
                .build()
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private fun scheduleNetworkAlarmJob() {
        val myJob = JobInfo.Builder(0, ComponentName(this, NetworkSchedulerService::class.java))
                .setRequiresCharging(true)
                .setMinimumLatency(1000)
                .setOverrideDeadline(2000)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .build()
        val jobScheduler = getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
        jobScheduler.schedule(myJob)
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