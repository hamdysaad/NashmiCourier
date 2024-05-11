package com.mnasat.nashmi.courier.clean.domain.useCases.base


import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.example.shgardilogger.presentation.handler.ShgardiLoggerHandler
import androidx.lifecycle.map
import com.google.firebase.FirebaseApp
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
import com.shgardi.auth.domain.RefreshTokenUseCase
import com.shgardi.authentication.presentation.biometrics.BiometricsPref
import com.shgardi.basecore.data.utils.FlavorType
import com.shgardi.basecore.pref.SettingsPrefs
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.gms_hms.GmsHmsModule
import com.shgardi.intercom.initIntercom
import com.shgardi.network.*
import com.shgardi.network.networkconnection.ConnectivityLiveData
import com.shgardi.network.networkconnection.NetworkState
import com.shgardi.polygons.PolygonsGmsHms
import com.shgardi.shgardimap.ShgardiMapApp
import com.shgardi.socket.*
import com.shgardi.socket.usecases.SocketConnectionUseCase
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class NashmiApplication : LifecycleApp() , SocketApp, AppNetwork,
    PolygonsGmsHms, ShgardiMapApp {

    private lateinit var connectivityLiveData: ConnectivityLiveData

    @Inject lateinit var gmsHmsModule: GmsHmsModule
    @Inject lateinit var socketConnectionUseCase: SocketConnectionUseCase
    @Inject lateinit var refreshTokenUseCase: RefreshTokenUseCase
    @Inject lateinit var authenticate: ShgardiAuthenticate


    companion object {
        var isAppInForeground = true

        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context
    }

    override fun onCreate() {
        initShgardiLogger()
        super.onCreate()
        initFirebase()
        Timber.i("UpdateLocation, init from App class")
        NetworkModule.initNetworkModule(this)
        disableDarkMode()
        NotificationPrefs.init(applicationContext)
        SupportChatPrefs.init(applicationContext)
        UserSettingPrefs.init(applicationContext)
        CommonPrefs.init(applicationContext)
        SettingsPrefs.init(this)
        MyPrefs.init(applicationContext)
        BiometricsPref.init(applicationContext)
        context = applicationContext
        createNotificationChannel(CHANNEL_ID)
        subscribeMainTopic()
        integrateWithInterCome()
        checkInternetConnection()
    }

    private fun initShgardiLogger() {
        if (com.example.shgardilogger.BuildConfig.DEBUG.not()) return
        ShgardiLoggerHandler.getInstance().initHandler(applicationContext)
    }

    private fun disableDarkMode(){
        SettingsPrefs.setDarkModeState(AppCompatDelegate.MODE_NIGHT_NO)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }

    override fun isGmsAvailable(): Boolean {
        return gmsHmsModule.isGmsAvailable()
    }

    override fun isHmsAvailable(): Boolean {
        return gmsHmsModule.isHmsAvailable()
    }

    override fun disConnectSocket() {
        socketConnectionUseCase.disConnect()
    }

    override fun getCurrentActivity(): Activity? {
        return mCurrentActivity
    }

    private val internetConnObserver = Observer<NetworkState> {
        if (!it.isConnected) {
            startActivity(
                Intent(
                    this, NoInternetConnection::class.java
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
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
                FlavorType.DEV.value, FlavorType.STAGING.value
            )
        ) "android_sdk-2f99f73ca61c6e58235175cd2367cb3f6f5add66" // dev or stage
        else "android_sdk-066efa2d3832fbf4d08632e44a508a4e77c1b534" // "android_sdk-55ad0466df81e8cc560accb9c2383e7f021a5b47" // production

        val INTERCOM_APP_ID = if (debugEnvPrefs.getFlavorEnv() in listOf(
                FlavorType.DEV.value, FlavorType.STAGING.value
            )
        ) "erkb4h7s" // DEV OR STAGE
        else "romgpw6w" //"cp8tj2fn" //PROD


        initIntercom(INTERCOM_API_KEY, INTERCOM_APP_ID, this)
    }


    private fun createNotificationChannel(channelType: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(
                channelType, getString(R.string.app_name2), NotificationManager.IMPORTANCE_HIGH
            )
            notificationChannel.description = "Notification Channel"

            val manager: NotificationManager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(notificationChannel)
        }
    }

    override fun getSocketRefreshTokenInstance(): SocketRefreshToken {
        return object : SocketRefreshToken {
            override suspend fun  checkCallRefreshToken(){
                refreshTokenUseCase.checkCallRefreshToken()
            }
            override suspend fun refreshToken(): SocketResource<SocketAuthData> {
                return refreshTokenUseCase.refreshToken().let {
                    val data = it.data
                    it.status.toSocketStatus().let { it1 ->
                        SocketResource(
                            it1, SocketAuthData(data?.accessToken), it.message
                        )
                    }
                }
            }
        }
    }

    override fun getSocketAuthenticateInstance(): SocketAuthenticate {
        return object : SocketAuthenticate {
            override fun isHasAccessTokenAndRefreshToken(): Boolean {
                return authenticate.isHasAccessTokenAndRefreshToken()
            }

            override fun getAccessToken(): String? {
                return authenticate.getAccessToken()
            }

            override fun getOnAuthenticatedAbservable(): LiveData<Boolean>? {
                return authenticate.getOnAuthenticatedAbservable().map {
                    it.isLoggedIn
                }
            }

            override fun isLoggedIn(): Boolean {
                return authenticate.isLoggedIn()
            }
        }
    }

    override fun getNetworkAuthenticateInstance(): NetworkAuthenticate {
        return object : NetworkAuthenticate {
            override fun isHasAccessTokenAndRefreshToken(): Boolean {
                return authenticate.isHasAccessTokenAndRefreshToken()
            }

            override fun getAccessToken(): String? {
                return authenticate.getAccessToken()
            }

            override fun getOnAuthenticatedAbservable(): LiveData<Any>? {
                return authenticate.getOnAuthenticatedAbservable().map {
                    it.accessToken?:""
                }
            }

            override fun isLoggedIn(): Boolean {
                return authenticate.isLoggedIn()
            }
        }
    }

    override fun getRefreshTokenInstance(): RefreshToken {
        return object : RefreshToken {
            override suspend fun  checkCallRefreshToken(){
                refreshTokenUseCase.checkCallRefreshToken()
            }
            override suspend fun refreshToken(): NetworkResource<NetworkAuthData> {
                return refreshTokenUseCase.refreshToken().let {
                    val data = it.data
                    it.status.let { it1 ->
                        NetworkResource(it1, NetworkAuthData(data?.accessToken), it.message)
                    }
                }
            }
        }
    }

    override fun getContext(): Context {
        return this
    }

    fun Status.toSocketStatus(): SocketStatus {
        return when (this) {
            Status.SUCCESS -> SocketStatus.SUCCESS
            Status.ERROR -> SocketStatus.ERROR
            Status.LOADING -> SocketStatus.LOADING
            Status.EMPTY -> SocketStatus.EMPTY
        }
    }

    override fun getAppCheckDebugKey(): String {
        return "eyJraWQiOiJYcEhKU0EiLCJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiIxOjEzNjEzODkzNTQ1NDphbmRyb2lkOmQ1ODk1OWQxNjMzYzY1YzQiLCJhdWQiOlsicHJvamVjdHNcLzEzNjEzODkzNTQ1NCIsInByb2plY3RzXC9uYXNobWktbGl2ZS0xIl0sInByb3ZpZGVyIjoiZGVidWciLCJpc3MiOiJodHRwczpcL1wvZmlyZWJhc2VhcHBjaGVjay5nb29nbGVhcGlzLmNvbVwvMTM2MTM4OTM1NDU0IiwiZXhwIjoxNzE1NDcxNzQ4LCJpYXQiOjE3MTU0NjgxNDgsImp0aSI6InJkcmlIblVjOTVxRS1pVkNRZEJZcGp3VENGQlFJYklUYmZOZXdoVUxTNEEifQ.C8OJkcH2qZP3rox5qtGG_RiOMBdOq52KhuGTB2vxpZGaB4zdne-wqEHSRGzbghdeeA3Sy8_lfXmgHsHiDxAPOy9RfsJtj2_bU8Vbn6EUSzLMbjNNAoogCnF0n8HOkcrUcS42Ic_cpVN8igbdiWkPGuSakuCfaKC3MvoCxKCEZNbOl7-N7y11dX7_t-KBHTXy49uAOM4by6brV18MW7VYQwK-YxbIsjt461km6joEz8gqySEJ7Zcd2ZgdsqW6_njr-5PcjGB2L8YmaSKmguqgnAN5VTL43xCunPyzVivbWDlRDUmDl0N2gVOkaylDmmHTgz94OcJwLPp0dnvNoYcYSz90JJJN3ttHdEPXFB2cw4YmM1yktaMAVfRttkLeac1PZ31sO4uymS8jPvGMeKgBHRK0ZRYt-LLkyNSsluBaM2MnsY2b4ew9k3LrYzmgXvmXsjl1DXMrO5Z6MmuOdzzwi8wUvHu8P0sicelXai3Z2CCV4sZyuV1CNLJ76w5wder0"
    }

}
