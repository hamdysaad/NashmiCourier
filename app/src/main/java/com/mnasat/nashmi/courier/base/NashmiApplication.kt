package com.mnasat.nashmi.courier.base


import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.hilt.work.HiltWorkerFactory
import androidx.lifecycle.Observer
import androidx.work.Configuration
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.SupportChatPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager.subscribeMainTopic
import com.mnasat.nashmi.courier.presentation.base.LifecycleApp
import com.mnasat.nashmi.courier.presentation.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.presentation.utiles.CHANNEL_ID
import com.mnasat.nashmi.courier.presentation.utiles.MyPrefs
import com.shgardi.basecore.data.utils.FlavorType
import com.shgardi.intercom.initIntercom
import com.shgardi.network.networkconnection.ConnectivityLiveData
import com.shgardi.network.networkconnection.NetworkState
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class NashmiApplication : LifecycleApp(), Configuration.Provider {

    private lateinit var connectivityLiveData: ConnectivityLiveData

    @Inject
    lateinit var workerFactory: HiltWorkerFactory


    companion object {
        var instance: NashmiApplication? = null
        var isAppInForeground = true
        var accessToken: String = ""
        var refreshToken: String = ""

        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context

        fun getAppInstance(): NashmiApplication? {
            return instance
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        NotificationPrefs.init(applicationContext)
        SupportChatPrefs.init(applicationContext)
        UserSettingPrefs.init(applicationContext)
        CommonPrefs.init(applicationContext)
        MyPrefs.init(applicationContext)
        context = applicationContext
        createNotificationChannel(CHANNEL_ID)
        subscribeMainTopic()
        integrateWithInterCome()
        checkInternetConnection()
    }

    override fun isGmsAvailable(): Boolean {
        TODO("Not yet implemented")
    }

    override fun isHmsAvailable(): Boolean {
        TODO("Not yet implemented")
    }

    override fun disConnectSocket() {
        TODO("Not yet implemented")
    }

    override fun getWorkManagerConfiguration() =
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private val internetConnObserver = Observer<NetworkState> {
        if (!it.isConnected) {
            startActivity(
                Intent(this, NoInternetConnection::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    private fun checkInternetConnection() {
        connectivityLiveData = ConnectivityLiveData(this)
        connectivityLiveData.observeForever(internetConnObserver)
    }

    private fun integrateWithInterCome() {

        //intercom
        val INTERCOM_API_KEY = if (debugEnvPrefs.getFlavorEnv() in listOf(
                FlavorType.DEV.value,
                FlavorType.STAGING.value
            )
        )
            "android_sdk-2f99f73ca61c6e58235175cd2367cb3f6f5add66" // dev or stage
        else
            "android_sdk-066efa2d3832fbf4d08632e44a508a4e77c1b534" // "android_sdk-55ad0466df81e8cc560accb9c2383e7f021a5b47" // production

        val INTERCOM_APP_ID = if (debugEnvPrefs.getFlavorEnv() in listOf(
                FlavorType.DEV.value,
                FlavorType.STAGING.value
            )
        )
            "erkb4h7s" // DEV OR STAGE
        else
            "romgpw6w" //"cp8tj2fn" //PROD


        initIntercom(INTERCOM_API_KEY, INTERCOM_APP_ID, this)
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