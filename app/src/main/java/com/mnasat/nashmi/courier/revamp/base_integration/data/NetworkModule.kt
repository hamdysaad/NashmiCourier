package com.mnasat.nashmi.courier.revamp.base_integration.data


import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.di.network.NetworkScope
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.utilis.TokenAuthenticator
import dagger.Provides
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    fun remoteConfig(): FirebaseRemoteConfig {
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        remoteConfig.setDefaults(R.xml.remote_config_defaults)
        return remoteConfig
    }

    fun networkInterface(retrofit: Retrofit): ApiEndpointInterface {
        return retrofit.create(ApiEndpointInterface::class.java)
    }

    fun retrofit(
            okHttpClient: OkHttpClient,
            gson: Gson,
            remoteConfig: FirebaseRemoteConfig,
            cacheExpiration: Long
    ): Retrofit {

        val retrofitBuilder: Retrofit.Builder = Retrofit.Builder()
                .baseUrl(NetworkConstants.getBaseUrl())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addCallAdapterFactory(CoroutineCallAdapterFactory())
                .client(okHttpClient)
        val retrofit: Retrofit = retrofitBuilder.build()
        remoteConfig.fetch(cacheExpiration)
        return retrofit
    }


    fun okHttpClient(
            tokenAuthenticator: UnAuthorizeIntercepter,
            loggingInterceptor: HttpLoggingInterceptor,
            dispatcher: Dispatcher
    ): OkHttpClient {

        return OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(tokenAuthenticator)
                .dispatcher(dispatcher)
                .addInterceptor(loggingInterceptor)
                .build()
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