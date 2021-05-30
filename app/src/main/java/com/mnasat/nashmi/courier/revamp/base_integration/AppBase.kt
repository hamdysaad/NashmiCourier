package com.mnasat.nashmi.courier.revamp.base_integration


import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import base.shgardi.basestructure.App
import base.shgardi.basestructure.App_base.data.ApiConstants
import base.shgardi.basestructure.App_base.data.LogoutCallback
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.huawei.push_notification.PushNotificationHandler
import base.shgardi.basestructure.localization.LocaleHelper
import com.instabug.library.Instabug
import com.instabug.library.invocation.InstabugInvocationEvent
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.revamp.base_integration.coin.appModule
import com.mnasat.nashmi.courier.revamp.base_integration.coin.repoModule
import com.mnasat.nashmi.courier.revamp.base_integration.coin.viewModelModule
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.INSTABUG_ID
import com.mnasat.nashmi.courier.utilis.LogoutUtils
import org.koin.android.ext.android.inject
import org.koin.core.module.Module
import timber.log.Timber


open  class AppBase : App() {

    override fun openInstabug() {
        Instabug.show()
    }

    override fun generateFcmToken(context: Context, callback: (String?) -> Unit ) = FCMManager.prepareFCMToken(callback = callback)

    private val logoutUtils by inject<LogoutUtils>()
    private val notificationHandler by inject<MyCustomNotificationHandler>()

    override fun onCreate() {
        super.onCreate()
        initInstaBug()

        Timber.e(ApiConstants.getBaseUrl())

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
        return listOf(appModule, viewModelModule, repoModule)
    }

    override fun getNotificationHandler(): PushNotificationHandler {
        return notificationHandler
    }

    override fun attachBase(base: Context?): Context? {
        return LocaleHelper.onAttach(base, AppCompatDelegate.getDefaultNightMode())
    }
    private fun initInstaBug() {
        Instabug.Builder(this, INSTABUG_ID)
                .setInvocationEvents(
                        InstabugInvocationEvent.SHAKE)
                .build()
    }
}