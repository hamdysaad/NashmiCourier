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
import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.base.authentication.config.DebugEnvPrefs
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.MapsInitializer
import com.mnasat.nashmi.courier.R
import base.shgardi.basestructure.intercom.initIntercom
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.base.signalr.connectivity.NetworkSchedulerService
import com.mnasat.nashmi.courier.data.local.prefrences.MultipleOrderPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.SupportChatPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager.subscribeMainTopic
import com.mnasat.nashmi.courier.presentation.base.LifecycleApp
import com.mnasat.nashmi.courier.presentation.utiles.CHANNEL_ID
import io.reactivex.plugins.RxJavaPlugins
import timber.log.Timber


class NashmiApplication : LifecycleApp() {


    companion object {
        // var instance: NashmiApplication? = null
        var isAppInForeground = true
        var accessToken: String = ""
        var refreshToken: String = ""

        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context

    }

    override fun onCreate() {
        super.onCreate()
        Timber.e(NetworkConstants.getBaseUrl())
        FastSave.init(applicationContext)
        NotificationPrefs.init(applicationContext)
        SupportChatPrefs.init(applicationContext)
        UserSettingPrefs.init(applicationContext)
        MultipleOrderPrefs.init(applicationContext)
        CommonPrefs.init(applicationContext)
        context = applicationContext
        MapsInitializer.initialize(this)
        createNotificationChannel(CHANNEL_ID)
        subscribeMainTopic()
        scheduleNetworkAlarmJob()
        addGeneralizedRxErrorHandler()
        integrateWithInterCome()
    }



    private fun integrateWithInterCome() {

        //intercom
        val INTERCOM_API_KEY = if (DebugEnvPrefs.getFlavorEnv() in listOf(FlavorType.DEV.value, FlavorType.STAGING.value))
            "android_sdk-2f99f73ca61c6e58235175cd2367cb3f6f5add66" // dev or stage
        else
            "android_sdk-066efa2d3832fbf4d08632e44a508a4e77c1b534" // "android_sdk-55ad0466df81e8cc560accb9c2383e7f021a5b47" // production

        val INTERCOM_APP_ID = if (DebugEnvPrefs.getFlavorEnv() in listOf(FlavorType.DEV.value, FlavorType.STAGING.value))
            "erkb4h7s" // DEV OR STAGE
        else
            "romgpw6w" //"cp8tj2fn" //PROD


        initIntercom(INTERCOM_API_KEY, INTERCOM_APP_ID,this)

    }

    private fun addGeneralizedRxErrorHandler() {
        RxJavaPlugins.setErrorHandler {
        }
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


    private fun createNotificationChannel(channelType: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(
                channelType,
                getString(R.string.app_name2),
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationChannel.description = "Notification Channel"

            val manager: NotificationManager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(notificationChannel)
        }
    }
}