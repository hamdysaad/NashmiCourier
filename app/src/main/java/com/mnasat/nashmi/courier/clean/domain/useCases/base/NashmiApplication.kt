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
import androidx.lifecycle.map
import app.shgardilogger.presentation.handler.ShgardiLoggerHandler
import com.mnasat.nashmi.courier.BuildConfig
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
import com.shgardi.basecore.data.DeviceTypeEnum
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
class NashmiApplication : LifecycleApp(), SocketApp, AppNetwork,
    PolygonsGmsHms, ShgardiMapApp {

    private lateinit var connectivityLiveData: ConnectivityLiveData

    @Inject
    lateinit var gmsHmsModule: GmsHmsModule
    @Inject
    lateinit var socketConnectionUseCase: SocketConnectionUseCase
    @Inject
    lateinit var refreshTokenUseCase: RefreshTokenUseCase
    @Inject
    lateinit var authenticate: ShgardiAuthenticate


    companion object {
        var isAppInForeground = true

        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context
    }

    override fun onCreate() {
        initShgardiLogger()
        NetworkModule.initNetworkModule(this)
        super.onCreate()
        initFirebase()
        Timber.i("UpdateLocation, init from App class")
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
        if (getIsDebugBuild().not()) return
        ShgardiLoggerHandler.getInstance().initHandler(applicationContext)
    }

    private fun disableDarkMode() {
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

    override fun getHuaweiAppId(): String = "104175219"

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
            override suspend fun checkCallRefreshToken() {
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
                    it.accessToken ?: ""
                }
            }

            override fun isLoggedIn(): Boolean {
                return authenticate.isLoggedIn()
            }
        }
    }

    override fun getRefreshTokenInstance(): RefreshToken {
        return object : RefreshToken {
            override suspend fun checkCallRefreshToken() {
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

    override fun getIsDebugBuild(): Boolean {
        return BuildConfig.DEBUG
    }

    override fun getBaseUrl(): String {
        return when (getFlavorType()) {
            FlavorType.DEV.value -> "https://api-dev.shgardi.app/"
            FlavorType.STAGING.value -> "https://api-stage.shgardi.app/"
            FlavorType.PROD.value -> "https://api.shgardi.app/"
            else -> "https://api.shgardi.app/"
        }
    }

    override fun getSocketUrl(): String {
        return getBaseUrl() + "socket"
    }

    override fun isDevRelease(): Boolean {
        return !getIsDebugBuild() && getBuildType() == FlavorType.DEV
    }

    override fun getNetworkUserType(): Int {
        return getUserType().typeId
    }

    override fun getNetworkDeviceType(): Int {
        return if (isGmsAvailable()) DeviceTypeEnum.GMS.typeId else DeviceTypeEnum.HMS.typeId
    }

    override fun getUserTypeString(): String {
        return getUserType().typeName
    }

    override fun getTenantId(): String = getTenantIdByCountryCode()

    fun Status.toSocketStatus(): SocketStatus {
        return when (this) {
            Status.SUCCESS -> SocketStatus.SUCCESS
            Status.ERROR -> SocketStatus.ERROR
            Status.LOADING -> SocketStatus.LOADING
            Status.EMPTY -> SocketStatus.EMPTY
        }
    }

}
