package com.mnasat.nashmi.courier.revamp.base_integration

import android.content.Context
import base.shgardi.basestructure.App
import com.mnasat.nashmi.courier.BuildConfig
import org.koin.core.module.Module

import com.mnasat.nashmi.courier.revamp.base_integration.coin.appModule
import com.mnasat.nashmi.courier.revamp.base_integration.coin.repoModule
import com.mnasat.nashmi.courier.revamp.base_integration.coin.viewModelModule


import timber.log.Timber


open class AppBase : App() {

    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }

    override fun getAndroidContext(): Context = applicationContext


    override fun getModulesList(): List<Module> {
        return listOf(appModule , viewModelModule , repoModule)
    }

}