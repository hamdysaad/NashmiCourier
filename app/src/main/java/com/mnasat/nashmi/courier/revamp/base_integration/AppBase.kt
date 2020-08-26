package com.mnasat.nashmi.courier.revamp.base_integration

import android.content.Context
import android.util.Log
import base.shgardi.basestructure.App
import base.shgardi.basestructure.App_base.data.ApiConstants
import base.shgardi.basestructure.App_base.data.LogoutCallback
import base.shgardi.basestructure.base.FlavorType
import com.mnasat.nashmi.courier.BuildConfig
import org.koin.core.module.Module

import com.mnasat.nashmi.courier.revamp.base_integration.coin.appModule
import com.mnasat.nashmi.courier.revamp.base_integration.coin.repoModule
import com.mnasat.nashmi.courier.revamp.base_integration.coin.viewModelModule
import com.mnasat.nashmi.courier.utilis.logOut


import timber.log.Timber


open class AppBase : App() {

    override fun onCreate() {
        super.onCreate()

        Timber.e( ApiConstants.getBaseUrl())

//        if (BuildConfig.DEBUG) {
//            Timber.plant(Timber.DebugTree())
//        }
    }

    override fun getAndroidContext(): Context = applicationContext


    override fun getLogoutCallback(): LogoutCallback {
       return object : LogoutCallback{
           override fun onLogout() {
               logOut()
           }

       }
    }

    override fun getBuildType(): FlavorType = when( BuildConfig.QA){
        FlavorType.DEV.value -> FlavorType.DEV
        FlavorType.STAGING.value -> FlavorType.STAGING
        else-> FlavorType.PROD

    }


    override fun getModulesList(): List<Module> {
        return listOf(appModule , viewModelModule , repoModule)
    }

}