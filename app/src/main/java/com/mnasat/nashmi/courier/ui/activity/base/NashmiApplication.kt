package com.mnasat.nashmi.courier.ui.activity.base


import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.App_base.data.ApiConstants
import base.shgardi.basestructure.base.FlavorType
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.MapsInitializer
import com.instabug.library.Instabug
import com.instabug.library.invocation.InstabugInvocationEvent
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.MultipleOrderPrefs
import com.mnasat.nashmi.courier.di.network.DaggerNetworkComponent
import com.mnasat.nashmi.courier.di.network.NetworkComponent
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.fcm.FCMManager.subscribeMainTopic
import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.revamp.base_integration.AppBase
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.service.signalr.connectivity.NetworkSchedulerService
import com.mnasat.nashmi.courier.utilis.CHANNEL_ID
import com.mnasat.nashmi.courier.utilis.INSTABUG_ID
import io.reactivex.plugins.RxJavaPlugins
import org.koin.android.ext.android.inject
import timber.log.Timber


class NashmiApplication : AppBase(), Application.ActivityLifecycleCallbacks {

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

        lateinit var networkComponent: NetworkComponent




    }

    override fun onCreate() {
        super.onCreate()

        Timber.e( ApiConstants.getBaseUrl())

        registerActivityLifecycleCallbacks(this)
        FastSave.init(applicationContext)
        NotificationPrefs.init(applicationContext)
        SupportChatPrefs.init(applicationContext)
        MultipleOrderPrefs.init(applicationContext)
        instance = this
        context = applicationContext
//        Intercom.initialize(this, "android_sdk-8fcf45fb92073d0a54f28892ec2899b43fa94360", "t7nc7v52")
        MapsInitializer.initialize(this)
        createNotificationChannel(CHANNEL_ID)
        FCMManager.prepareFCMToken(baseContext)
        subscribeMainTopic()
        scheduleNetworkAlarmJob()
        addGeneralizedRxErrorHandler()
        initInstaBug()
        networkComponent = DaggerNetworkComponent.builder().build()

//       val insstance =  SignalRService.getInstance()

//        initAudioConverter()


        /**
         * Manual Initialization of the Sentry Android SDK
         * @Context - Instance of the Android Context
         * @Options - Call back function that you need to provide to be able to modify the options.
         * The call back function is provided with the options loaded from the manifest.
         */
//        SentryAndroid.init(this) { options: SentryAndroidOptions ->
//            // Add a callback that will be used before the event is sent to Sentry.
//            // With this callback, you can modify the event or, when returning null, also discard the event.
//            options.beforeSend = BeforeSendCallback { event: SentryEvent, hint: Any? ->
//                if (SentryLevel.DEBUG == event.level)
//                    return@BeforeSendCallback null
//                else
//                    return@BeforeSendCallback event
//            }
//        }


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