package com.mnasat.nashmi.courier.presentation.base


import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.data.LogoutCallback
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.localization.LocaleHelper
import base.shgardi.basestructure.socket.BaseSocket
import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletActivity
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.di.coin.*
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.socket.CourierSocket
import org.koin.android.ext.android.inject
import org.koin.core.module.Module
import timber.log.Timber
import javax.inject.Inject


abstract class AppBase : App() {

    private val socketInstance by inject<CourierSocket>()
    private val logoutManger by inject<CourierLogoutManger>()

    override fun generateFcmToken(context: Context, callback: (String?) -> Unit) =
        FCMManager.prepareFCMToken(callback = callback)

    private val notificationHandler by inject<MyCustomNotificationHandler>()

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }

    override fun getAndroidContext(): Context = applicationContext


    override fun getLogoutCallback(): LogoutCallback {
        return object : LogoutCallback {
            override fun onLogout() {
                Timber.e("getLogoutCallback")
               logoutManger.logout(this@AppBase)
            }
        }
    }

    override fun getBuildType(): FlavorType {
        return when (BuildConfig.QA) {
            FlavorType.DEV.value -> FlavorType.DEV
            FlavorType.STAGING.value -> FlavorType.STAGING
            FlavorType.PROD.value -> FlavorType.PROD
            else -> FlavorType.DEV
        }
    }

    override fun getIsDebugBuild(): Boolean = BuildConfig.DEBUG


    override fun getModulesList(): List<Module> {
        return listOf(
            getCourierAppModule(this),
            viewModelModule,
            repoModule,
            useCasesModule,
            dataSourceModule
        )
    }

    override fun attachBase(base: Context?): Context? {
        return LocaleHelper.onAttach(base, AppCompatDelegate.getDefaultNightMode())
    }

    override fun getSocketInstance(): BaseSocket = getCourierSocketInstance()

    fun getCourierSocketInstance() = socketInstance

    override fun getChargeWalletSchema(): String {
        return getString(R.string.courier_charge_WalletSchema_Callback)
    }

//    override fun getBaseUrl(): String {
//        val flavorType = DebugEnvPrefs.getFlavorEnv()
//        if(flavorType ==   FlavorType.PROD.value )
//            return "https://prelive.shgardi.app/"
//
//        return super.getBaseUrl()
//    }
}