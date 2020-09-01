package com.mnasat.nashmi.courier.di.network

import android.content.Context
import base.shgardi.basestructure.App
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.App_base.auth.AuthPreference
import base.shgardi.basestructure.App_base.data.LogoutCallback
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.revamp.base_integration.AppBase
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.utilis.TokenAuthenticator
import com.mnasat.nashmi.courier.utilis.logOut
import dagger.Module
import dagger.Provides
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.annotation.Nullable


@Module
class NetworkModule {

    @Provides
    @NetworkScope
    fun remoteConfig(): FirebaseRemoteConfig {
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        remoteConfig.setDefaults(R.xml.remote_config_defaults)
        return remoteConfig
    }


    @Provides
    @NetworkScope
    fun cacheExpiration(remoteConfig: FirebaseRemoteConfig): Long {
        val isUsingDeveloperMode = remoteConfig.info.configSettings.isDeveloperModeEnabled
        var cacheExpiration: Long = if (isUsingDeveloperMode) {
            0
        } else {
            1800 // 30 min in seconds.
        }

        return cacheExpiration
    }

    @Provides
    @NetworkScope
    fun networkInterface(retrofit: Retrofit): ApiEndpointInterface {
        return retrofit.create(ApiEndpointInterface::class.java)
    }

    @Provides
    @NetworkScope
    fun gson(): Gson {
        return GsonBuilder()
                .setLenient()
                .create()
    }


    @Provides
    @NetworkScope
    fun tokenAuthenticator(): TokenAuthenticator {
        return TokenAuthenticator.getInstance()
    }

    @Provides
    @NetworkScope
    fun unAuthorizeIntercepter(auth: Auth): UnAuthorizeIntercepter? {
        return UnAuthorizeIntercepter.getInstance(auth , object : LogoutCallback{
            override fun onLogout() {
                logOut()
            }
        })
    }

    @Provides
    @NetworkScope
    fun auth(context: Context): Auth {
        return Auth(context , AuthPreference(context))
    }

    @Provides
    @NetworkScope
    fun context(): Context{
        return NashmiApplication.context
    }



    @Provides
    @NetworkScope
    fun retrofit(okHttpClient: OkHttpClient, gson: Gson, remoteConfig: FirebaseRemoteConfig, cacheExpiration: Long): Retrofit {

        val retrofitBuilder: Retrofit.Builder = Retrofit.Builder()
                .baseUrl(NetworkConstants.getBaseUrl())
//                .baseUrl(remoteConfig.getString("BASE_URL"))
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addCallAdapterFactory(CoroutineCallAdapterFactory())
                .client(okHttpClient)
        val retrofit: Retrofit = retrofitBuilder.build()
        remoteConfig.fetch(cacheExpiration)
        remoteConfig.activateFetched()
        return retrofit
    }


    @Provides
    @NetworkScope
    fun loggingInterceptor(): HttpLoggingInterceptor {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
        return loggingInterceptor
    }

    @Provides
    @NetworkScope
    fun dispatcher(): Dispatcher {
        val dispatcher = Dispatcher()
        dispatcher.maxRequests = 3
        //  dispatcher.maxRequestsPerHost = 1
        return dispatcher
    }

    @Provides
    @NetworkScope
    fun okHttpClient(unAuthorizeIntercepter: UnAuthorizeIntercepter? , loggingInterceptor: HttpLoggingInterceptor, dispatcher: Dispatcher): OkHttpClient {

        return OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .apply {
                    unAuthorizeIntercepter?.let { addInterceptor(it) }
                }
                .dispatcher(dispatcher)
                .addInterceptor(loggingInterceptor)
                .build()
    }


}
