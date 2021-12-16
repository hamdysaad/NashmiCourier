package com.mnasat.nashmi.courier.presentation.base


import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import base.shgardi.basestructure.App
import base.shgardi.basestructure.App_base.data.LogoutCallback
import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.base.authentication.config.DebugEnvPrefs
import base.shgardi.basestructure.huawei.push_notification.PushNotificationHandler
import base.shgardi.basestructure.localization.LocaleHelper
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.di.coin.appModule
import com.mnasat.nashmi.courier.di.coin.repoModule
import com.mnasat.nashmi.courier.di.coin.useCasesModule
import com.mnasat.nashmi.courier.di.coin.useCaseModule
import com.mnasat.nashmi.courier.di.coin.viewModelModule
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.generalsocketlistener.CourierSuspendEventSingle
import com.mnasat.nashmi.courier.presentation.utiles.LogoutUtils
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import org.koin.android.ext.android.inject
import org.koin.core.module.Module
import timber.log.Timber


open  class AppBase : App() {


    override fun generateFcmToken(context: Context, callback: (String?) -> Unit ) = FCMManager.prepareFCMToken(callback = callback)

    private val logoutUtils by inject<LogoutUtils>()
    private val notificationHandler by inject<MyCustomNotificationHandler>()

    override fun onCreate() {
        super.onCreate()
    //    initInstaBug()

        Timber.e(NetworkConstants.getBaseUrl())

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }

    override fun getAndroidContext(): Context = applicationContext


    override fun getLogoutCallback(): LogoutCallback {
        return object : LogoutCallback {
            override fun onLogout() {
                Timber.e("getLogoutCallback")
                logoutUtils.logOut()
            }
        }
    }

    override fun getBuildType(): FlavorType {
        return when(BuildConfig.QA){
            FlavorType.DEV.value -> FlavorType.DEV
            FlavorType.DEV_NEW.value -> FlavorType.DEV_NEW
            FlavorType.STAGING.value -> FlavorType.STAGING
            FlavorType.PROD.value -> FlavorType.PROD
            FlavorType.AWS.value -> FlavorType.AWS
            else  -> FlavorType.DEV
        }
    }

    override fun getIsDebugBuild(): Boolean = BuildConfig.DEBUG

    override val isDebug: Boolean
        get() = BuildConfig.DEBUG

    override fun getModulesList(): List<Module> {
        return listOf(appModule, viewModelModule, repoModule, useCaseModule,useCasesModule)
    }

    override fun getNotificationHandler(): PushNotificationHandler {
        return notificationHandler
    }

    override fun attachBase(base: Context?): Context? {
        return LocaleHelper.onAttach(base, AppCompatDelegate.getDefaultNightMode())
    }
    private fun initInstaBug() {
//        Instabug.Builder(this, INSTABUG_ID)
//                .setInvocationEvents(
//                        InstabugInvocationEvent.SHAKE)
//                .build()
    }

//    override fun getBaseUrl(): String {
//        val flavorType = DebugEnvPrefs.getFlavorEnv()
//        if(flavorType ==   FlavorType.PROD.value )
//            return "https://prelive.shgardi.app/"
//
//        return super.getBaseUrl()
//    }
}