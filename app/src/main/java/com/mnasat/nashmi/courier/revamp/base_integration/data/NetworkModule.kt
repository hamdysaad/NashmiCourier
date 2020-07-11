package com.mnasat.nashmi.courier.revamp.base_integration.data


import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.mnasat.nashmi.courier.R
import okhttp3.Dispatcher
import okhttp3.logging.HttpLoggingInterceptor

class NetworkModule {

    fun loggingInterceptor(): HttpLoggingInterceptor {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
        return loggingInterceptor
    }

    fun dispatcher(): Dispatcher {
        val dispatcher = Dispatcher()
        dispatcher.maxRequests = 3
        return dispatcher
    }


    fun remoteConfig(): FirebaseRemoteConfig {
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        remoteConfig.setDefaults(R.xml.remote_config_defaults)
        return remoteConfig
    }


    fun cheExpiration(remoteConfig: FirebaseRemoteConfig): Long {
        val isUsingDeveloperMode = remoteConfig.info.configSettings.isDeveloperModeEnabled

        return if (isUsingDeveloperMode) {
            0
        } else {
            1800 // 30 min in seconds.
        }
    }


    fun gson(): Gson {
        return GsonBuilder()
                .setLenient()
                .create()
    }


}